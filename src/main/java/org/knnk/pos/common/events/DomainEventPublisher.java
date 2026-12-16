package org.knnk.pos.common.events;

import java.util.UUID;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/** Serializes a domain event into the outbox within the caller's transaction. */
@Service
public class DomainEventPublisher {

    private final DomainEventRepository repository;
    private final ObjectMapper objectMapper;

    public DomainEventPublisher(DomainEventRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public void publish(String aggregateType, UUID aggregateId, String eventType, Object payload) {
        DomainEventRecord event = new DomainEventRecord();
        event.setAggregateType(aggregateType);
        event.setAggregateId(aggregateId);
        event.setEventType(eventType);
        event.setPayload(objectMapper.writeValueAsString(payload));
        event.setStatus("PENDING");
        repository.save(event);
    }
}
