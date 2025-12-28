package com.techstore.order.infrastructure.rest.client;

import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.common.domain.exception.InsufficientStockException;
import com.techstore.order.domain.port.ProductServicePort;
import com.techstore.order.infrastructure.rest.dto.ProductResponseDto;
import com.techstore.order.infrastructure.rest.dto.UpdateStockRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

/**
 * REST Client implementation for communicating with Product Service.
 * Implements the ProductServicePort from domain layer.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductServiceRestClient implements ProductServicePort {

    private final WebClient.Builder webClientBuilder;

    @Value("${app.product-service.url:http://product-service}")
    private String productServiceUrl;

    @Value("${app.product-service.timeout:5}")
    private int timeoutSeconds;

    /**
     * Récupère les informations d'un produit
     * GET /api/products/{id}
     */
    @Override
    public ProductInfo getProductInfo(UUID productId) {
        log.debug("Fetching product info for: {}", productId);

        try {
            ProductResponseDto dto = webClientBuilder.build()
                    .get()
                    .uri(productServiceUrl + "/api/products/{id}", productId)
                    .retrieve()
                    .bodyToMono(ProductResponseDto.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();

            if (dto == null) {
                throw new EntityNotFoundException("Product", productId);
            }

            log.debug("Product info fetched successfully: {}", dto.getName());

            return new ProductInfo(
                    dto.getId(),
                    dto.getName(),
                    dto.getPrice().doubleValue(),
                    dto.getCurrency(),
                    dto.getStock()
            );

        } catch (WebClientResponseException.NotFound e) {
            log.error("Product not found: {}", productId);
            throw new EntityNotFoundException("Product", productId);
        } catch (WebClientResponseException e) {
            log.error("Error fetching product info for: {} - Status: {}, Body: {}",
                    productId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch product info: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error fetching product info for: {}", productId, e);
            throw new RuntimeException("Failed to fetch product info: " + e.getMessage(), e);
        }
    }

    /**
     * Réserve le stock (décrémente)
     * PATCH /api/products/{id}/stock
     */
    @Override
    public void reserveStock(UUID productId, int quantity) {
        log.debug("Reserving stock: {} units of product {}", quantity, productId);

        UpdateStockRequestDto request = UpdateStockRequestDto.builder()
                .quantity(quantity)
                .operation("DECREMENT")
                .build();

        try {
            ProductResponseDto response = webClientBuilder.build()
                    .patch()
                    .uri(productServiceUrl + "/api/products/{id}/stock", productId)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("Error from Product Service when reserving stock: Status={}, Body={}",
                                                clientResponse.statusCode(), errorBody);

                                        // 400 Bad Request généralement = stock insuffisant
                                        if (clientResponse.statusCode().value() == 400) {
                                            return Mono.error(new InsufficientStockException(
                                                    "Product " + productId, quantity, 0));
                                        }

                                        return Mono.error(new RuntimeException(
                                                "Product Service error: " + errorBody));
                                    })
                    )
                    .bodyToMono(ProductResponseDto.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();

            if (response != null) {
                log.info("Stock reserved successfully: {} units of product {}, new stock: {}",
                        quantity, productId, response.getStock());
            }

        } catch (WebClientResponseException.BadRequest e) {
            log.error("Bad request when reserving stock for product {}: {}",
                    productId, e.getResponseBodyAsString());
            throw new InsufficientStockException("Product " + productId, quantity, 0);

        } catch (WebClientResponseException.NotFound e) {
            log.error("Product not found when reserving stock: {}", productId);
            throw new EntityNotFoundException("Product", productId);

        } catch (InsufficientStockException e) {
            // Re-throw as-is
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error reserving stock for product: {}", productId, e);
            throw new RuntimeException("Failed to reserve stock: " + e.getMessage(), e);
        }
    }

    /**
     * Libère le stock (incrémente)
     * PATCH /api/products/{id}/stock
     */
    @Override
    public void releaseStock(UUID productId, int quantity) {
        log.debug("Releasing stock: {} units of product {}", quantity, productId);

        UpdateStockRequestDto request = UpdateStockRequestDto.builder()
                .quantity(quantity)
                .operation("INCREMENT")
                .build();

        try {
            ProductResponseDto response = webClientBuilder.build()
                    .patch()
                    .uri(productServiceUrl + "/api/products/{id}/stock", productId)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ProductResponseDto.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();

            if (response != null) {
                log.info("Stock released successfully: {} units of product {}, new stock: {}",
                        quantity, productId, response.getStock());
            }

        } catch (WebClientResponseException e) {
            log.error("Error releasing stock for product {}: Status={}, Body={}",
                    productId, e.getStatusCode(), e.getResponseBodyAsString());
            // On ne throw pas d'exception ici car c'est une opération de compensation
            // En production, on pourrait :
            // - Utiliser un pattern Saga avec compensation
            // - Publier un event de compensation échoué
            // - Retry avec backoff exponentiel

        } catch (Exception e) {
            log.error("Unexpected error releasing stock for product: {}", productId, e);
            // Ne pas propager l'erreur pour ne pas bloquer l'annulation de commande
        }
    }
}