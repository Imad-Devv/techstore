package com.techstore.order.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration for WebClient with Eureka load balancing
 */
@Configuration
public class WebClientConfiguration {

    /**
     * WebClient with Load Balancer (Eureka integration)
     * Permet d'appeler les services par leur nom logique: http://product-service/...
     */
    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}