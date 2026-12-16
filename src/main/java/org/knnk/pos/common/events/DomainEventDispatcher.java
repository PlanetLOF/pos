package org.knnk.pos.common.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DomainEventDispatcher {

    private static final Logger log = LoggerFactory.getLogger(DomainEventDispatcher.class);

    private final DomainEventRepository repository;
    private final DomainEventProcessor processor;

    public DomainEventDispatcher(DomainEventRepository repository, DomainEventProcessor processor) {
        this.repository = repository;
        this.processor = processor;
    }

    @Scheduled(fixedDelayString = "${app.events.poll-interval-ms:2000}")
    public void dispatchPending() {
        for (DomainEventRecord event : repository.findTop50ByStatusOrderByCreatedAtAsc("PENDING")) {
            try {
                processor.process(event.getId());
            } catch (Exception ex) {
                log.warn("Domain event {} ({}) failed: {}", event.getId(), event.getEventType(), ex.getMessage());
                processor.recordFailure(event.getId(), ex.getMessage());
            }
        }
    }
}
