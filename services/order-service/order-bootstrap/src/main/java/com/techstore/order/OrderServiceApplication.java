package com.techstore.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Order Service Bootstrap Application
 */
@SpringBootApplication(scanBasePackages = "com.techstore")
@EnableDiscoveryClient
@EnableJpaRepositories(basePackages = "com.techstore.order.infrastructure.persistence.jpa.repository")
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}