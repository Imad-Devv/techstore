package com.techstore.order.infrastructure.messaging.consumer;

import com.techstore.order.infrastructure.messaging.dto.OrderCreatedEventDto;
import com.techstore.order.infrastructure.messaging.dto.OrderStatusEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderEventConsumer {

    @KafkaListener(
            topics = "order-events",
            groupId = "order-event-logger"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEventDto event) {
        log.info("Received OrderCreatedEvent: orderId={}, customer={}, total={} {}",
                event.getOrderId(),
                event.getCustomerId(),
                event.getTotalAmount(),
                event.getCurrency());
    }

    @KafkaListener(
            topics = "order-status-events",
            groupId = "order-status-logger"
    )
    public void consumeOrderStatusEvent(OrderStatusEventDto event) {
        log.info("Received OrderStatusEvent: orderId={}, status={}, type={}",
                event.getOrderId(),
                event.getStatus(),
                event.getEventType());
    }
}
