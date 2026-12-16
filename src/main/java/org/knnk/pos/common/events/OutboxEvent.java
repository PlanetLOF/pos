package org.knnk.pos.common.events;

/** Application event handed to listeners by the outbox dispatcher. */
public record OutboxEvent(String eventType, String payload) {
}
