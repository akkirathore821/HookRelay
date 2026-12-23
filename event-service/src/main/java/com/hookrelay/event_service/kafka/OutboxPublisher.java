package com.hookrelay.event_service.kafka;

import com.hookrelay.event_service.entity.OutboxEvent;
import com.hookrelay.event_service.service.OutboxClaimService;
import com.hookrelay.event_service.service.OutboxStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxClaimService outboxClaimService;
    private final OutboxStatusService outboxStatusService;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public OutboxPublisher(KafkaTemplate<String, String> kafkaTemplate, OutboxClaimService outboxClaimService, OutboxStatusService outboxStatusService) {
        this.kafkaTemplate = kafkaTemplate;
        this.outboxClaimService = outboxClaimService;
        this.outboxStatusService = outboxStatusService;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingMessages() {

        List<OutboxEvent> pendingEvents = outboxClaimService.claimPendingEvents();

        for (OutboxEvent event : pendingEvents) {

            try {
                kafkaTemplate.send(
                        event.getTopic(),
                        event.getMessageKey(),
                        event.getPayload()
                ).get(10, TimeUnit.SECONDS);

                outboxStatusService.markPublished(event.getId());

                log.info(
                        "Outbox event published. EventId={}  Payload={}",
                        event.getEventId(),
                        event.getPayload()
                );

            } catch (InterruptedException exception) {

                outboxStatusService.markFailed(event.getId(), exception.getMessage());
                Thread.currentThread().interrupt();

                log.error("Outbox publishing interrupted. EventId={}", event.getEventId(), exception);

                break;

            } catch (Exception exception) {

                outboxStatusService.markFailed(
                        event.getId(),
                        exception.getMessage()
                );

                log.error(
                        "Outbox publishing failed. EventId={}",
                        event.getEventId(),
                        exception
                );
            }
        }
    }
}