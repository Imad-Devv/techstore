package com.techstore.billing.infrastructure.rest.controller;

import com.techstore.billing.application.dto.InvoiceResponse;
import com.techstore.billing.application.dto.InvoiceStatisticsResponse;
import com.techstore.billing.application.usecase.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Invoice operations
 */
@Slf4j
@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final GenerateInvoiceUseCase generateInvoiceUseCase;
    private final GetInvoiceByIdUseCase getInvoiceByIdUseCase;
    private final GetAllInvoicesUseCase getAllInvoicesUseCase;
    private final MarkInvoiceAsPaidUseCase markInvoiceAsPaidUseCase;
    private final CalculateInvoiceStatisticsUseCase calculateStatisticsUseCase;

    /**
     * Generate invoice for an order
     * POST /api/invoices/generate?orderId={orderId}
     */
    @PostMapping("/generate")
    public ResponseEntity<InvoiceResponse> generateInvoice(@RequestParam UUID orderId) {
        log.info("REST request to generate invoice for order: {}", orderId);

        InvoiceResponse response = generateInvoiceUseCase.execute(orderId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get invoice by ID
     * GET /api/invoices/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> getInvoiceById(@PathVariable UUID id) {
        log.debug("REST request to get invoice: {}", id);

        InvoiceResponse response = getInvoiceByIdUseCase.execute(id);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all invoices
     * GET /api/invoices
     */
    @GetMapping
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices() {
        log.debug("REST request to get all invoices");

        List<InvoiceResponse> response = getAllInvoicesUseCase.execute(null);

        return ResponseEntity.ok(response);
    }

    /**
     * Mark invoice as paid
     * PUT /api/invoices/{id}/pay
     */
    @PutMapping("/{id}/pay")
    public ResponseEntity<InvoiceResponse> markAsPaid(@PathVariable UUID id) {
        log.info("REST request to mark invoice as paid: {}", id);

        InvoiceResponse response = markInvoiceAsPaidUseCase.execute(id);

        return ResponseEntity.ok(response);
    }

    /**
     * Get invoice statistics for a period
     * GET /api/invoices/statistics?startDate=2025-01-01&endDate=2025-12-31
     */
    @GetMapping("/statistics")
    public ResponseEntity<InvoiceStatisticsResponse> getStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("REST request to get statistics from {} to {}", startDate, endDate);

        InvoiceStatisticsResponse response = calculateStatisticsUseCase.execute(startDate, endDate);

        return ResponseEntity.ok(response);
    }
}