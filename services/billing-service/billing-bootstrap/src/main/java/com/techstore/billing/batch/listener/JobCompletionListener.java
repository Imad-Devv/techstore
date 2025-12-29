package com.techstore.billing.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Listener for Job lifecycle events
 * Logs job start, completion, and statistics
 */
@Slf4j
@Component
public class JobCompletionListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("╔══════════════════════════════════════════════════════════════╗");
        log.info("║   BILLING JOB STARTED                                      ║");
        log.info("╠══════════════════════════════════════════════════════════════╣");
        log.info("║  Job Name: {}", String.format("%-48s", jobExecution.getJobInstance().getJobName()) + "║");
        log.info("║  Job ID: {}", String.format("%-50s", jobExecution.getJobId()) + "║");
        log.info("║  Start Time: {}", String.format("%-44s", jobExecution.getStartTime()) + "║");
        log.info("╚══════════════════════════════════════════════════════════════╝");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Duration duration = Duration.between(
                jobExecution.getStartTime(),
                jobExecution.getEndTime()
        );

        BatchStatus status = jobExecution.getStatus();

        log.info("╔══════════════════════════════════════════════════════════════╗");
        log.info("║  {} BILLING JOB {}                                    ║",
                status == BatchStatus.COMPLETED ? "✅" : "❌",
                status == BatchStatus.COMPLETED ? "COMPLETED SUCCESSFULLY" : "FAILED");
        log.info("╠══════════════════════════════════════════════════════════════╣");
        log.info("║  Job Name: {}", String.format("%-48s", jobExecution.getJobInstance().getJobName()) + "║");
        log.info("║  Status: {}", String.format("%-50s", status) + "║");
        log.info("║  Duration: {}", String.format("%-48s", formatDuration(duration)) + "║");
        log.info("║  End Time: {}", String.format("%-46s", jobExecution.getEndTime()) + "║");
        log.info("╠══════════════════════════════════════════════════════════════╣");

        // Statistics from context
        var context = jobExecution.getExecutionContext();
        if (context.containsKey("totalInvoices")) {
            log.info("║   Statistics:                                               ║");
            log.info("║    - Total Invoices: {}", String.format("%-39s", context.get("totalInvoices")) + "║");
            log.info("║    - Paid Invoices: {}", String.format("%-40s", context.get("paidInvoices")) + "║");
            log.info("║    - Total Revenue: {}", String.format("%-40s", context.get("totalRevenue")) + "║");
        }

        if (context.containsKey("overdueInvoices")) {
            log.info("║   Notifications:                                            ║");
            log.info("║    - Overdue Invoices: {}", String.format("%-36s", context.get("overdueInvoices")) + "║");
            log.info("║    - Notifications Sent: {}", String.format("%-34s", context.get("notificationsSent")) + "║");
        }

        if (status != BatchStatus.COMPLETED) {
            log.error("║    Errors occurred during job execution                     ║");
            jobExecution.getAllFailureExceptions().forEach(ex -> {
                log.error("║    - {}", String.format("%-53s", ex.getMessage()) + "║");
            });
        }

        log.info("╚══════════════════════════════════════════════════════════════╝");
    }

    private String formatDuration(Duration duration) {
        long seconds = duration.getSeconds();
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d min %d sec", minutes, seconds);
    }
}