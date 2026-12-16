package org.knnk.pos.common.events;

import java.time.Instant;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Processes one outbox event per transaction. If a listener fails, the whole
 * transaction rolls back (event stays PENDING); the failure is then recorded
 * in its own transaction by {@link #recordFailure}.
 */
@Component
public class DomainEventProcessor {

    private static final int MAX_ATTEMPTS = 5;

    private final DomainEventRepository repository;
    private final ApplicationEventPublisher publisher;

    public DomainEventProcessor(DomainEventRepository repository, ApplicationEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public void process(UUID eventId) {
        DomainEventRecord event = repository.findById(eventId).orElseThrow();
        if (!"PENDING".equals(event.getStatus())) {
            return;
        }
        publisher.publishEvent(new OutboxEvent(event.getEventType(), event.getPayload()));
        event.setStatus("PROCESSED");
        event.setProcessedAt(Instant.now());
        repository.save(event);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(UUID eventId, String error) {
        repository.findById(eventId).ifPresent(event -> {
            int attempts = event.getAttempts() + 1;
            event.setAttempts(attempts);
            event.setLastError(error == null ? null : error.substring(0, Math.min(error.length(), 1000)));
            if (attempts >= MAX_ATTEMPTS) {
                event.setStatus("FAILED");
            }
            repository.save(event);
        });
    }
}
