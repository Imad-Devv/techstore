package com.techstore.product.infrastructure.messaging.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for ProductStockUpdated event published to Kafka
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockUpdatedEventDto {

    @JsonProperty("event_id")
    private UUID eventId;

    @JsonProperty("event_type")
    private String eventType;

    @JsonProperty("occurred_on")
    private Instant occurredOn;

    @JsonProperty("product_id")
    private UUID productId;

    @JsonProperty("product_name")
    private String productName;

    @JsonProperty("old_stock")
    private int oldStock;

    @JsonProperty("new_stock")
    private int newStock;

    @JsonProperty("operation")
    private String operation;
}