package org.knnk.pos.common.observability;

import org.knnk.pos.common.events.DomainEventRepository;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/** Surfaces the outbox backlog in /actuator/health. */
@Component
public class OutboxHealthIndicator implements HealthIndicator {

    private final DomainEventRepository repository;

    public OutboxHealthIndicator(DomainEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public Health health() {
        long pending = repository.countByStatus("PENDING");
        long failed = repository.countByStatus("FAILED");
        return Health.up()
                .withDetail("pending", pending)
                .withDetail("failed", failed)
                .build();
    }
}
