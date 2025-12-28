package com.techstore.order.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.order.application.dto.OrderResponse;
import com.techstore.order.application.mapper.OrderMapper;
import com.techstore.order.domain.port.OrderRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Use Case : Récupérer les commandes d'un client
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetOrdersByCustomerUseCase implements UseCase<UUID, List<OrderResponse>> {

    private final OrderRepositoryPort orderRepository;
    private final OrderMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> execute(UUID customerId) {
        log.debug("Getting orders for customer: {}", customerId);

        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }
}