package com.techstore.billing.batch.tasklet;

import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceStatus;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.common.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Tasklet: Calculate and log invoice statistics
 * This is a simple, single-task step (not chunk-oriented)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StatisticsTasklet implements Tasklet {

    private final InvoiceRepositoryPort invoiceRepository;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("=== Starting Statistics Calculation ===");

        // 1. Période : dernier mois
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(1);

        log.info("Calculating statistics from {} to {}", startDate, endDate);

        // 2. Récupérer toutes les factures de la période
        List<Invoice> invoices = invoiceRepository.findByInvoiceDateBetween(startDate, endDate);

        // 3. Calculer les statistiques
        long totalInvoices = invoices.size();
        
        long issuedInvoices = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.ISSUED)
                .count();

        long paidInvoices = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.PAID)
                .count();

        long overdueInvoices = invoices.stream()
                .filter(Invoice::isOverdue)
                .count();

        Money totalRevenue = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.PAID)
                .map(Invoice::getTotalWithTax)
                .reduce(Money.euro(0), Money::add);

        Money totalTax = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.PAID)
                .map(Invoice::getTaxAmount)
                .reduce(Money.euro(0), Money::add);

        Money pendingRevenue = invoices.stream()
                .filter(inv -> inv.getStatus() == InvoiceStatus.ISSUED || inv.getStatus() == InvoiceStatus.OVERDUE)
                .map(Invoice::getTotalWithTax)
                .reduce(Money.euro(0), Money::add);

        // 4. Logger les résultats
        log.info("=== Invoice Statistics ({} to {}) ===", startDate, endDate);
        log.info("Total Invoices: {}", totalInvoices);
        log.info("  - Issued: {}", issuedInvoices);
        log.info("  - Paid: {}", paidInvoices);
        log.info("  - Overdue: {}", overdueInvoices);
        log.info("Total Revenue (Paid): {} {}", 
                totalRevenue.getAmount(), totalRevenue.getCurrency().getCurrencyCode());
        log.info("Total Tax Collected: {} {}", 
                totalTax.getAmount(), totalTax.getCurrency().getCurrencyCode());
        log.info("Pending Revenue: {} {}", 
                pendingRevenue.getAmount(), pendingRevenue.getCurrency().getCurrencyCode());
        log.info("===========================================");

        // 5. Stocker les stats dans le context pour les listeners
        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .put("totalInvoices", totalInvoices);
        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .put("totalRevenue", totalRevenue.getAmount().toString());
        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .put("paidInvoices", paidInvoices);

        return RepeatStatus.FINISHED;
    }
}