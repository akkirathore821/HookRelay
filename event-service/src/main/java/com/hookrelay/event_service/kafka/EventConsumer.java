//package com.hookrelay.event_service.kafka;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Service;
//
//@Service
//public class EventConsumer {
//
//    private static final Logger log =
//            LoggerFactory.getLogger(EventConsumer.class);
//
//    @KafkaListener(
//            topics = "hookrelay.events",
//            groupId = "hookrelay-event-consumer-group"
//    )
//    public void consume(String message) {
//
//        log.info("========== KAFKA MESSAGE RECEIVED ==========");
//        log.info("Message: {}", message);
//        log.info("============================================");
//
////        throw new RuntimeException("Simulated processing failure");
//
//    }
//}
