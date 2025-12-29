package com.techstore.billing.config;

import com.techstore.billing.batch.listener.JobCompletionListener;
import com.techstore.billing.batch.listener.StepExecutionListenerImpl;
import com.techstore.billing.batch.processor.InvoiceItemProcessor;
import com.techstore.billing.batch.reader.OrderItemReader;
import com.techstore.billing.batch.tasklet.NotificationTasklet;
import com.techstore.billing.batch.tasklet.StatisticsTasklet;
import com.techstore.billing.batch.writer.InvoiceItemWriter;
import com.techstore.billing.domain.port.OrderServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch Job Configuration for Billing
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class BillingJobConfiguration {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    // Components
    private final OrderItemReader orderItemReader;
    private final InvoiceItemProcessor invoiceItemProcessor;
    private final InvoiceItemWriter invoiceItemWriter;
    private final StatisticsTasklet statisticsTasklet;
    private final NotificationTasklet notificationTasklet;
    private final JobCompletionListener jobCompletionListener;
    private final StepExecutionListenerImpl stepExecutionListener;

    /**
     * Step 1: Generate invoices for delivered orders
     * Chunk-oriented processing: Read -> Process -> Write
     */
    @Bean
    public Step generateInvoicesStep() {
        return new StepBuilder("generateInvoicesStep", jobRepository)
                .<OrderServicePort.OrderInfo, OrderServicePort.OrderInfo>chunk(10, transactionManager)
                .reader(orderItemReader)
                .processor(invoiceItemProcessor)
                .writer(invoiceItemWriter)
                .listener(stepExecutionListener)
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(5)
                .build();
    }

    /**
     * Step 2: Calculate statistics
     * Tasklet: Simple single task
     */
    @Bean
    public Step calculateStatisticsStep() {
        return new StepBuilder("calculateStatisticsStep", jobRepository)
                .tasklet(statisticsTasklet, transactionManager)
                .listener(stepExecutionListener)
                .build();
    }

    /**
     * Step 3: Send notifications
     * Tasklet: Publish events to Kafka
     */
    @Bean
    public Step sendNotificationsStep() {
        return new StepBuilder("sendNotificationsStep", jobRepository)
                .tasklet(notificationTasklet, transactionManager)
                .listener(stepExecutionListener)
                .build();
    }

    /**
     * Complete Billing Job
     * Sequential execution: Step1 -> Step2 -> Step3
     */
    @Bean
    public Job billingJob() {
        return new JobBuilder("billingJob", jobRepository)
                .listener(jobCompletionListener)
                .start(generateInvoicesStep())
                .next(calculateStatisticsStep())
                .next(sendNotificationsStep())
                .build();
    }
}