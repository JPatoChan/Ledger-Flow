package com.ledgerflow.shared;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health check and status endpoints
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public HealthStatus getHealth() {
        return new HealthStatus("UP", "Ledger-Flow application is running");
    }

    public record HealthStatus(String status, String message) {
    }

}
