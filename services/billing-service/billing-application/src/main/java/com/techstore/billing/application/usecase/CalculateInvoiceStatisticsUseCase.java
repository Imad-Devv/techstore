package com.techstore.billing.application.usecase;

import com.techstore.billing.application.dto.InvoiceStatisticsResponse;
import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceStatus;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.common.application.UseCase;
import com.techstore.common.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Use Case: Calculate invoice statistics for a period
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CalculateInvoiceStatisticsUseCase {

    private final InvoiceRepositoryPort invoiceRepository;

    @Transactional(readOnly = true)
    public InvoiceStatisticsResponse execute(LocalDate startDate, LocalDate endDate) {
        log.info("Calculating invoice statistics from {} to {}", startDate, endDate);

        List<Invoice> invoices = invoiceRepository.findByInvoiceDateBetween(startDate, endDate);

        long totalInvoices = invoices.size();
        
        long paidInvoices = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.PAID)
                .count();

        long overdueInvoices = invoices.stream()
                .filter(Invoice::isOverdue)
                .count();

        Money totalRevenue = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.PAID)
                .map(Invoice::getTotalAmount)
                .reduce(Money.euro(0), Money::add);

        Money totalTax = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.PAID)
                .map(Invoice::getTaxAmount)
                .reduce(Money.euro(0), Money::add);

        return InvoiceStatisticsResponse.builder()
                .periodStart(startDate)
                .periodEnd(endDate)
                .totalInvoices(totalInvoices)
                .paidInvoices(paidInvoices)
                .overdueInvoices(overdueInvoices)
                .totalRevenue(totalRevenue.getAmount())
                .totalTax(totalTax.getAmount())
                .currency(totalRevenue.getCurrency().getCurrencyCode())
                .build();
    }
}