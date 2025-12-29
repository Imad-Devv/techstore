package com.techstore.billing.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Scheduler for automatic execution of billing job
 * Runs daily at configured time
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BillingJobScheduler {

    private final JobLauncher jobLauncher;
    private final Job billingJob;

    /**
     * Schedule billing job execution
     * Cron: Every day at 2:00 AM
     * 
     * Cron format: second minute hour day month weekday
     * Example: "0 0 2 * * *" = 2:00 AM every day
     * 
     * For testing, use: "0 *"/5 * * * *" = Every 5 minutes */
    @Scheduled(cron = "${app.billing.schedule:0 */5 * * * *}")
    public void runBillingJob() {
        log.info("🕐 Scheduled billing job triggered at {}", LocalDateTime.now());

        try {
            // Create unique job parameters (required for each execution)
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .addString("executionType", "scheduled")
                    .toJobParameters();

            // Launch the job
            var execution = jobLauncher.run(billingJob, jobParameters);

            log.info("Billing job execution completed with status: {}", 
                    execution.getStatus());

        } catch (Exception e) {
            log.error("Failed to execute scheduled billing job", e);
        }
    }

    /**
     * Manual trigger endpoint for testing
     * Can be called via REST or during development
     */
    public void runManually() {
        log.info("🔧 Manual billing job triggered");

        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .addString("executionType", "manual")
                    .toJobParameters();

            var execution = jobLauncher.run(billingJob, jobParameters);

            log.info("Manual job execution completed with status: {}", 
                    execution.getStatus());

        } catch (Exception e) {
            log.error("Failed to execute manual billing job", e);
        }
    }
}