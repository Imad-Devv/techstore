package com.techstore.order.infrastructure.rest.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.order.domain.port.ProductServicePort;
import org.junit.jupiter.api.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;

class ProductServiceRestClientTest {

    private WireMockServer wireMockServer;
    private ProductServiceRestClient client;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(8089);
        wireMockServer.start();
        configureFor("localhost", 8089);

        client = new ProductServiceRestClient(WebClient.builder());
        // Inject URL via reflection ou setter
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void shouldGetProductInfoSuccessfully() {
        // Given
        UUID productId = UUID.randomUUID();
        
        stubFor(get(urlEqualTo("/api/products/" + productId))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                                "id": "%s",
                                "name": "Laptop",
                                "price": 999.99,
                                "currency": "EUR",
                                "stock": 10
                            }
                            """.formatted(productId))));

        // When
        ProductServicePort.ProductInfo result = client.getProductInfo(productId);

        // Then
        assertThat(result.name()).isEqualTo("Laptop");
        assertThat(result.price()).isEqualTo(999.99);
        assertThat(result.availableStock()).isEqualTo(10);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        // Given
        UUID productId = UUID.randomUUID();
        
        stubFor(get(urlEqualTo("/api/products/" + productId))
                .willReturn(aResponse().withStatus(404)));

        // When & Then
        assertThatThrownBy(() -> client.getProductInfo(productId))
                .isInstanceOf(EntityNotFoundException.class);
    }
}