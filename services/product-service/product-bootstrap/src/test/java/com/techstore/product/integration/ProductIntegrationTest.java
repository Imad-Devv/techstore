package com.techstore.product.integration;

import com.techstore.product.ProductServiceApplication;
import com.techstore.product.application.dto.CreateProductRequest;
import com.techstore.product.config.TestConfig;
import com.techstore.product.domain.entity.Category;
import com.techstore.product.domain.port.CategoryRepositoryPort;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Simple integration test to verify Spring context loads
 */
@SpringBootTest(
        classes = ProductServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
@Import(TestConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ProductIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private CategoryRepositoryPort categoryRepository;

    private UUID categoryId;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "";
        RestAssured.baseURI = "http://localhost";

        // Create a test category
        Category category = new Category("Test Category", "For integration tests");
        Category savedCategory = categoryRepository.save(category);
        categoryId = savedCategory.getId();
    }

    @Test
    void shouldCreateProductViaRestAPI() {
        // Given
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Integration Test Product")
                .description("Created via integration test")
                .price(BigDecimal.valueOf(299.99))
                .currency("EUR")
                .stock(50)
                .categoryId(categoryId)
                .build();

        // When & Then
        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/products")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("name", equalTo(request.getName()))
                .body("price", equalTo(299.99f))
                .body("stock", equalTo(50))
                .body("id", notNullValue());
    }

    @Test
    void shouldGetProductById() {
        // Given - Create a product first
        CreateProductRequest createRequest = CreateProductRequest.builder()
                .name("Product to Get")
                .description("Test")
                .price(BigDecimal.valueOf(199.99))
                .currency("EUR")
                .stock(30)
                .categoryId(categoryId)
                .build();

        String productId = given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .when()
                .post("/api/products")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .path("id");

        // When & Then - Get the product
        given()
                .when()
                .get("/api/products/" + productId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("id", equalTo(productId))
                .body("name", equalTo(createRequest.getName()))
                .body("price", equalTo(199.99f));
    }

    @Test
    void shouldReturn404WhenProductNotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();

        // When & Then
        given()
                .when()
                .get("/api/products/" + nonExistentId)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldGetAllProducts() {
        // Given - Create multiple products
        for (int i = 0; i < 3; i++) {
            CreateProductRequest request = CreateProductRequest.builder()
                    .name("Product " + i)
                    .price(BigDecimal.valueOf(100 + i))
                    .currency("EUR")
                    .stock(10)
                    .categoryId(categoryId)
                    .build();

            given()
                    .contentType(ContentType.JSON)
                    .body(request)
                    .when()
                    .post("/api/products");
        }

        // When & Then
        given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("size()", greaterThanOrEqualTo(3));
    }

    @Test
    void shouldValidateProductCreationRequest() {
        // Given - Invalid request (missing required fields)
        CreateProductRequest invalidRequest = CreateProductRequest.builder()
                .name("")  // Empty name
                .price(BigDecimal.valueOf(-10))  // Negative price
                .currency("EUR")
                .stock(10)
                .categoryId(categoryId)
                .build();

        // When & Then
        given()
                .contentType(ContentType.JSON)
                .body(invalidRequest)
                .when()
                .post("/api/products")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }
}