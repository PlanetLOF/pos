package org.knnk.pos.common.observability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.knnk.pos.common.events.DomainEventRepository;
import org.springframework.boot.health.contributor.Status;

class OutboxHealthIndicatorTest {

    @Test
    void reportsOutboxBacklog() {
        DomainEventRepository repository = mock(DomainEventRepository.class);
        when(repository.countByStatus("PENDING")).thenReturn(3L);
        when(repository.countByStatus("FAILED")).thenReturn(1L);

        var health = new OutboxHealthIndicator(repository).health();

        assertEquals(Status.UP, health.getStatus());
        assertEquals(3L, health.getDetails().get("pending"));
        assertEquals(1L, health.getDetails().get("failed"));
    }
}
