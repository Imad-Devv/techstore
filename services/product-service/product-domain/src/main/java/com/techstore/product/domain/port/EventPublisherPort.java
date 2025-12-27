package com.techstore.product.domain.port;

/**
 * Output port for publishing domain events.
 * Implementation will be in infrastructure layer (Kafka adapter).
 */
public interface EventPublisherPort {

    /**
     * Publish a domain event
     * @param event the domain event to publish
     */
    void publish(Object event);
}