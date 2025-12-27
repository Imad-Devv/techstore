package com.techstore.common.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Base interface for all domain events.
 * Domain events represent something that happened in the domain.
 */
public interface DomainEvent {

    /**
     * Unique identifier for this event
     */
    UUID getEventId();

    /**
     * When this event occurred
     */
    Instant getOccurredOn();

    /**
     * Type of the event (used for routing)
     */
    String getEventType();

    /**
     * Aggregate ID related to this event
     */
    UUID getAggregateId();
}