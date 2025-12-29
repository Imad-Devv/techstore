package com.techstore.order.config;

import com.techstore.order.application.mapper.OrderMapper;
import com.techstore.order.application.usecase.*;
import com.techstore.order.domain.port.OrderRepositoryPort;
import com.techstore.order.domain.port.ProductServicePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Use Cases (Application Layer)
 * Explicitly declares Use Cases as Spring Beans
 */
@Configuration
public class UseCaseConfiguration {

    @Bean
    public CreateOrderUseCase createOrderUseCase(
            OrderRepositoryPort orderRepository,
            ProductServicePort productService,
            OrderMapper mapper) {
        return new CreateOrderUseCase(orderRepository, productService, mapper);
    }

    @Bean
    public ConfirmOrderUseCase confirmOrderUseCase(
            OrderRepositoryPort orderRepository,
            OrderMapper mapper) {
        return new ConfirmOrderUseCase(orderRepository, mapper);
    }

    @Bean
    public CancelOrderUseCase cancelOrderUseCase(
            OrderRepositoryPort orderRepository,
            ProductServicePort productService,
            OrderMapper mapper) {
        return new CancelOrderUseCase(orderRepository, productService, mapper);
    }

    @Bean
    public ShipOrderUseCase shipOrderUseCase(
            OrderRepositoryPort orderRepository,
            OrderMapper mapper) {
        return new ShipOrderUseCase(orderRepository, mapper);
    }

    @Bean
    public DeliverOrderUseCase deliverOrderUseCase(
            OrderRepositoryPort orderRepository,
            OrderMapper mapper) {
        return new DeliverOrderUseCase(orderRepository, mapper);
    }

    @Bean
    public GetOrderByIdUseCase getOrderByIdUseCase(
            OrderRepositoryPort orderRepository,
            OrderMapper mapper) {
        return new GetOrderByIdUseCase(orderRepository, mapper);
    }

    @Bean
    public GetAllOrdersUseCase getAllOrdersUseCase(
            OrderRepositoryPort orderRepository,
            OrderMapper mapper) {
        return new GetAllOrdersUseCase(orderRepository, mapper);
    }

    @Bean
    public GetOrdersByCustomerUseCase getOrdersByCustomerUseCase(
            OrderRepositoryPort orderRepository,
            OrderMapper mapper) {
        return new GetOrdersByCustomerUseCase(orderRepository, mapper);
    }

    @Bean
    public GetOrdersByStatusUseCase getOrdersByStatusUseCase(
            OrderRepositoryPort orderRepository,
            OrderMapper mapper) {
        return new GetOrdersByStatusUseCase(orderRepository, mapper);
    }

    @Bean
    public OrderMapper orderMapper() {
        return new OrderMapper();
    }
}