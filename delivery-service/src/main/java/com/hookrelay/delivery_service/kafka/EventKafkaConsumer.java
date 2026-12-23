package com.hookrelay.delivery_service.kafka;

import com.hookrelay.delivery_service.dto.EventCreatedMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

@Service
public class EventKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventKafkaConsumer.class);

//    public EventKafkaConsumer(ObjectMapper objectMapper) {
//        this.objectMapper = objectMapper;
//    }

    @KafkaListener(
            topics = "hookrelay.events",
            groupId = "hookrelay-delivery-group"
    )
    public void consume(EventCreatedMessage message) {
//    public void consume(String message) {


        log.info("========== KAFKA MESSAGE RECEIVED ==========");
        log.info("Message: {}", message.toString());
        log.info("============================================");


//        try {
//
////            EventCreatedMessage event =
////                    objectMapper.readValue(
////                            message,
////                            EventCreatedMessage.class
////                    );
//
//            log.info(
//                    "Event received. EventId={}, EventType={}, TenantId={}",
//                    event.eventId(),
//                    event.eventType(),
//                    event.tenantId()
//            );
//
//        } catch (Exception exception) {
//
//            log.error(
//                    "Failed to deserialize incoming Kafka event",
//                    exception
//            );
//
//            throw exception;
//        }
    }
}