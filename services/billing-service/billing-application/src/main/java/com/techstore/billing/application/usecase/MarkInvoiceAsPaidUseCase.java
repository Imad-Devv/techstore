package com.techstore.billing.application.usecase;

import com.techstore.billing.application.dto.InvoiceResponse;
import com.techstore.billing.application.mapper.InvoiceMapper;
import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MarkInvoiceAsPaidUseCase implements UseCase<UUID, InvoiceResponse> {

    private final InvoiceRepositoryPort invoiceRepository;
    private final InvoiceMapper mapper;

    @Override
    @Transactional
    public InvoiceResponse execute(UUID invoiceId) {
        log.info("Marking invoice as paid: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new EntityNotFoundException("Invoice", invoiceId));

        invoice.markAsPaid();

        Invoice paidInvoice = invoiceRepository.save(invoice);

        log.info("Invoice marked as paid: {}", paidInvoice.getInvoiceNumber());

        return mapper.toResponse(paidInvoice);
    }
}