package com.techstore.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Configuration for Rate Limiting
 */
@Configuration
public class RateLimitConfiguration {

    /**
     * Rate limit by IP address
     * Each IP address has its own rate limit bucket
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // Get client IP address
            String hostAddress = exchange.getRequest()
                    .getRemoteAddress()
                    .getAddress()
                    .getHostAddress();
            
            return Mono.just(hostAddress);
        };
    }

    /**
     * Alternative: Rate limit by User ID (requires authentication)
     * Uncomment if you have authentication in place
     */
    // @Bean
    // public KeyResolver userIdKeyResolver() {
    //     return exchange -> exchange.getPrincipal()
    //             .map(Principal::getName)
    //             .defaultIfEmpty("anonymous");
    // }

    /**
     * Alternative: Global rate limit (all users share same bucket)
     * Useful for protecting backend from total overload
     */
    // @Bean
    // public KeyResolver globalKeyResolver() {
    //     return exchange -> Mono.just("global");
    // }
}