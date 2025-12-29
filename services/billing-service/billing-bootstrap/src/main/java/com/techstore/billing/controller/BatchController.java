package com.techstore.billing.controller;

import com.techstore.billing.scheduler.BillingJobScheduler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST Controller for manual batch job execution
 */
@Slf4j
@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchController {

    private final BillingJobScheduler billingJobScheduler;

    /**
     * Manually trigger billing job
     * POST /api/batch/billing/run
     */
    @PostMapping("/billing/run")
    public ResponseEntity<Map<String, String>> runBillingJob() {
        log.info("REST request to manually run billing job");

        try {
            billingJobScheduler.runManually();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Billing job started successfully"
            ));

        } catch (Exception e) {
            log.error("Failed to start billing job", e);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to start billing job: " + e.getMessage()
            ));
        }
    }
}