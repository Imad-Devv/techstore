package com.techstore.billing.domain.port;

/**
 * Output Port for publishing domain events
 */
public interface EventPublisherPort {
    void publish(Object event);
}