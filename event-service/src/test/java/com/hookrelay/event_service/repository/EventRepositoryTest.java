package com.hookrelay.event_service.repository;

import com.hookrelay.event_service.entity.Event;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:5432/hookrelay_test",
        "spring.datasource.username=akshayrathore",
        "spring.datasource.password=root",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class EventRepositoryTest {

    @Autowired
    private EventRepository eventRepository;

    @Test
    void shouldSaveAndRetrieveEvent() {

        Event event = new Event();
        ObjectMapper objectMapper = new ObjectMapper();

        event.setTenantId(UUID.randomUUID());
        event.setEventType("order.created");
        event.setPayload(objectMapper.readTree("""
    {
        "userId": 101,
        "action": "CREATED"
    }
    """));

        Event savedEvent = eventRepository.save(event);

        assertNotNull(savedEvent.getId());

        Event retrievedEvent = eventRepository
                .findById(savedEvent.getId())
                .orElseThrow();

        assertEquals(
                "order.created",
                retrievedEvent.getEventType()
        );

        assertEquals(
                "PENDING",
                retrievedEvent.getStatus()
        );
    }
}
