
package com.hookrelay.delivery_service.kafka;

import com.hookrelay.delivery_service.dto.EventCreatedMessage;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;
import tools.jackson.databind.ObjectMapper;

public class Jackson3JsonDeSerializer
        implements Deserializer<EventCreatedMessage> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public EventCreatedMessage deserialize(String topic, byte[] data) {

        if (data == null || data.length == 0) {
            return null;
        }

        try {
            return objectMapper.readValue(data, EventCreatedMessage.class);

        } catch (Exception e) {
            throw new SerializationException(
                    "Failed to deserialize Kafka message from topic: " + topic,
                    e
            );
        }
    }
}
