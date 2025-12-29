package com.techstore.billing.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceStatisticsResponse {
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private long totalInvoices;
    private long paidInvoices;
    private long overdueInvoices;
    private BigDecimal totalRevenue;
    private BigDecimal totalTax;
    private String currency;
}