//
//package com.hookrelay.event_service.kafka;
//
//import org.apache.kafka.common.errors.SerializationException;
//import org.apache.kafka.common.serialization.Deserializer;
//import tools.jackson.databind.ObjectMapper;
//
//public class Jackson3JsonDeSerializer
//        implements Deserializer<Object> {
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Override
//    public Object deserialize(String topic, byte[] data) {
//
//        if (data == null || data.length == 0) {
//            return null;
//        }
//
//        try {
//            return objectMapper.readValue(data, Object.class);
//
//        } catch (Exception e) {
//            throw new SerializationException(
//                    "Failed to deserialize Kafka message from topic: " + topic,
//                    e
//            );
//        }
//    }
//}
