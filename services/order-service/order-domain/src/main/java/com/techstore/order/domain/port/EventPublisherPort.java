package com.techstore.order.domain.port;

/**
 * Output Port pour publier des événements
 * L'implémentation utilisera RabbitMQ/Kafka
 */
public interface EventPublisherPort {

    /**
     * Publish a domain event
     * @param event the domain event to publish
     */
    void publish(Object event);
}