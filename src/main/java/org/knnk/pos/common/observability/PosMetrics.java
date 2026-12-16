package org.knnk.pos.common.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.knnk.pos.common.events.DomainEventRepository;
import org.springframework.stereotype.Component;

/** Business and operational metrics exposed through /actuator/prometheus. */
@Component
public class PosMetrics {

    private final Counter salesCompleted;
    private final Counter salesReturned;
    private final Counter capturesQueued;

    public PosMetrics(MeterRegistry registry, DomainEventRepository domainEventRepository) {
        this.salesCompleted = Counter.builder("pos.sales.completed").description("Completed sales").register(registry);
        this.salesReturned = Counter.builder("pos.sales.returned").description("Returned sales").register(registry);
        this.capturesQueued = Counter.builder("pos.payments.capture.queued")
                .description("Payment captures queued while the gateway was unavailable").register(registry);
        Gauge.builder("pos.outbox.pending", domainEventRepository, repo -> repo.countByStatus("PENDING"))
                .description("Outbox events waiting to be dispatched").register(registry);
    }

    public void saleCompleted() {
        salesCompleted.increment();
    }

    public void saleReturned() {
        salesReturned.increment();
    }

    public void captureQueued() {
        capturesQueued.increment();
    }
}
