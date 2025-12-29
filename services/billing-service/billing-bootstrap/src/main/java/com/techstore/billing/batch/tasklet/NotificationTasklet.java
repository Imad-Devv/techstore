package com.techstore.billing.batch.tasklet;

import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceStatus;
import com.techstore.billing.domain.port.EventPublisherPort;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tasklet: Send notifications for overdue invoices
 * In a real system, this would send emails or push notifications
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationTasklet implements Tasklet {

    private final InvoiceRepositoryPort invoiceRepository;
    private final EventPublisherPort eventPublisher;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("=== Starting Notification Task ===");

        // 1. Trouver les factures en retard
        LocalDate today = LocalDate.now();
        List<Invoice> overdueInvoices = invoiceRepository.findOverdueInvoices(today);

        log.info("Found {} overdue invoices", overdueInvoices.size());

        // 2. Marquer comme OVERDUE si nécessaire
        int updatedCount = 0;
        for (Invoice invoice : overdueInvoices) {
            if (invoice.getStatus() == InvoiceStatus.ISSUED) {
                try {
                    invoice.markAsOverdue();
                    invoiceRepository.save(invoice);
                    updatedCount++;
                    
                    log.info("Marked invoice {} as OVERDUE (due date: {})", 
                            invoice.getInvoiceNumber(), invoice.getDueDate());
                } catch (Exception e) {
                    log.error("Failed to mark invoice {} as overdue", 
                            invoice.getInvoiceNumber(), e);
                }
            }
        }

        log.info("Updated {} invoices to OVERDUE status", updatedCount);

        // 3. Publier un événement de notification (exemple)
        if (!overdueInvoices.isEmpty()) {
            publishOverdueNotification(overdueInvoices);
        }

        // 4. Stocker le résultat dans le context
        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .put("overdueInvoices", overdueInvoices.size());
        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .put("notificationsSent", updatedCount);

        log.info("=== Notification Task Completed ===");

        return RepeatStatus.FINISHED;
    }

    /**
     * Publish a notification event to Kafka
     * In production, this would trigger email/SMS sending
     */
    private void publishOverdueNotification(List<Invoice> overdueInvoices) {
        Map<String, Object> notificationEvent = new HashMap<>();
        notificationEvent.put("eventType", "OverdueInvoicesDetected");
        notificationEvent.put("count", overdueInvoices.size());
        notificationEvent.put("invoiceIds", overdueInvoices.stream()
                .map(Invoice::getId)
                .toList());

        try {
            eventPublisher.publish(notificationEvent);
            log.info("Published overdue notification event for {} invoices", 
                    overdueInvoices.size());
        } catch (Exception e) {
            log.error("Failed to publish notification event", e);
        }
    }
}