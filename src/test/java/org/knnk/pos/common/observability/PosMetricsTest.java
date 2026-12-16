package org.knnk.pos.common.observability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.knnk.pos.common.events.DomainEventRepository;

class PosMetricsTest {

    SimpleMeterRegistry registry = new SimpleMeterRegistry();
    DomainEventRepository repository = mock(DomainEventRepository.class);

    @Test
    void countersIncrement() {
        PosMetrics metrics = new PosMetrics(registry, repository);
        metrics.saleCompleted();
        metrics.saleCompleted();
        metrics.saleReturned();
        metrics.captureQueued();

        assertEquals(2.0, registry.get("pos.sales.completed").counter().count());
        assertEquals(1.0, registry.get("pos.sales.returned").counter().count());
        assertEquals(1.0, registry.get("pos.payments.capture.queued").counter().count());
    }

    @Test
    void outboxBacklogIsGauged() {
        when(repository.countByStatus("PENDING")).thenReturn(7L);
        new PosMetrics(registry, repository);
        assertEquals(7.0, registry.get("pos.outbox.pending").gauge().value());
    }
}
