package com.techstore.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Product Service - Main Application
 *
 * Microservice for managing products and categories in the TechStore platform.
 *
 * Architecture: Hexagonal (Ports & Adapters)
 * - Domain: Pure business logic
 * - Application: Use cases
 * - Infrastructure: Adapters (REST, JPA, Kafka, etc.)
 * - Bootstrap: Configuration and startup
 */
@SpringBootApplication(scanBasePackages = "com.techstore")
@EnableDiscoveryClient
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}