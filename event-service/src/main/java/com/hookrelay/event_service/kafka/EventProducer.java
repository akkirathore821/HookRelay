//
//package com.hookrelay.event_service.kafka;
//
//import com.hookrelay.event_service.dto.EventCreatedMessage;
//import com.hookrelay.event_service.entity.Event;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.stereotype.Service;
//
//import static com.hookrelay.event_service.constants.constants.Constants.Create_HookRelay_Events_Topic;
//
//@Service
//public class EventProducer {
//
//    private static final Logger log =
//            LoggerFactory.getLogger(EventProducer.class);
//
//    private final KafkaTemplate<String, Object> kafkaTemplate;
//
//    public EventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
//        this.kafkaTemplate = kafkaTemplate;
//    }
//
//    public void publish(Event event) {
//
//        EventCreatedMessage message = new EventCreatedMessage(
//                event.getId(),
//                event.getTenantId(),
//                event.getEventType(),
//                event.getPayload().toString(),
//                event.getCreatedAt()
//        );
//
//        String messageKey = event.getId().toString();
//
//        try {
//            kafkaTemplate.send(
//                    Create_HookRelay_Events_Topic,
//                    messageKey,
//                    message.toString()
//            ).whenComplete((result, exception) -> {
//
//                if (exception != null) {
//                    log.error("Kafka publishing failed. EventId={}",
//                            event.getId(), exception);
//                } else {
//                    log.info(
//                            "Kafka publishing successful. EventId={}, Topic={}, Partition={}, Offset={}",
//                            event.getId(),
//                            result.getRecordMetadata().topic(),
//                            result.getRecordMetadata().partition(),
//                            result.getRecordMetadata().offset()
//                    );
//                }
//            });
//
//        } catch (Exception exception) {
//            log.error("Kafka send failed immediately. EventId={}",
//                    event.getId(), exception);
//        }
//    }
//}
