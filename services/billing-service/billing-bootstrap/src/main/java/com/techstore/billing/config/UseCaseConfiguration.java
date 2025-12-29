package com.techstore.billing.config;

import com.techstore.billing.application.mapper.InvoiceMapper;
import com.techstore.billing.application.usecase.*;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.billing.domain.port.OrderServicePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Use Cases (Application Layer)
 */
@Configuration
public class UseCaseConfiguration {

    @Bean
    public GenerateInvoiceUseCase generateInvoiceUseCase(
            InvoiceRepositoryPort invoiceRepository,
            OrderServicePort orderService,
            InvoiceMapper mapper) {
        return new GenerateInvoiceUseCase(invoiceRepository, orderService, mapper);
    }

    @Bean
    public GetInvoiceByIdUseCase getInvoiceByIdUseCase(
            InvoiceRepositoryPort invoiceRepository,
            InvoiceMapper mapper) {
        return new GetInvoiceByIdUseCase(invoiceRepository, mapper);
    }

    @Bean
    public GetAllInvoicesUseCase getAllInvoicesUseCase(
            InvoiceRepositoryPort invoiceRepository,
            InvoiceMapper mapper) {
        return new GetAllInvoicesUseCase(invoiceRepository, mapper);
    }

    @Bean
    public MarkInvoiceAsPaidUseCase markInvoiceAsPaidUseCase(
            InvoiceRepositoryPort invoiceRepository,
            InvoiceMapper mapper) {
        return new MarkInvoiceAsPaidUseCase(invoiceRepository, mapper);
    }

    @Bean
    public CalculateInvoiceStatisticsUseCase calculateInvoiceStatisticsUseCase(
            InvoiceRepositoryPort invoiceRepository) {
        return new CalculateInvoiceStatisticsUseCase(invoiceRepository);
    }

    @Bean
    public InvoiceMapper invoiceMapper() {
        return new InvoiceMapper();
    }
}