package com.techstore.billing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Billing Service Bootstrap Application
 * Handles invoice generation and batch processing
 */
@SpringBootApplication(scanBasePackages = "com.techstore")
@EnableDiscoveryClient
@EnableScheduling
@EnableJpaRepositories(basePackages = "com.techstore.billing.infrastructure.persistence.jpa.repository")
public class BillingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }
}