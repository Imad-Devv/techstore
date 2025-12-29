package com.techstore.billing.application.usecase;

import com.techstore.billing.application.dto.InvoiceResponse;
import com.techstore.billing.application.mapper.InvoiceMapper;
import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceItem;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.billing.domain.port.OrderServicePort;
import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.BusinessRuleViolationException;
import com.techstore.common.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Use Case: Generate invoice for a delivered order
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GenerateInvoiceUseCase implements UseCase<UUID, InvoiceResponse> {

    private final InvoiceRepositoryPort invoiceRepository;
    private final OrderServicePort orderService;
    private final InvoiceMapper mapper;

    @Override
    @Transactional
    public InvoiceResponse execute(UUID orderId) {
        log.info("Generating invoice for order: {}", orderId);

        // 1. Vérifier qu'une facture n'existe pas déjà
        if (invoiceRepository.existsByOrderId(orderId)) {
            throw new BusinessRuleViolationException(
                "Invoice already exists for order: " + orderId);
        }

        // 2. Récupérer les détails de la commande depuis Order Service
        OrderServicePort.OrderInfo orderInfo = orderService.getOrderById(orderId);

        // 3. Créer les items de facture
        List<InvoiceItem> invoiceItems = orderInfo.items().stream()
                .map(orderItem -> new InvoiceItem(
                        orderItem.productId(),
                        orderItem.productName(),
                        orderItem.quantity(),
                        Money.of(orderItem.unitPrice(), orderItem.currency())
                ))
                .collect(Collectors.toList());

        // 4. Créer la facture
        Invoice invoice = new Invoice(
                orderInfo.orderId(),
                orderInfo.customerId(),
                LocalDate.now(),
                invoiceItems
        );

        // 5. Finaliser la facture (passer en ISSUED)
        invoice.issue();

        // 6. Sauvegarder (génère et publie les events)
        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Invoice generated successfully: {}", savedInvoice.getInvoiceNumber());

        return mapper.toResponse(savedInvoice);
    }
}