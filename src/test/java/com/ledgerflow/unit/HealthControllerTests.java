package com.ledgerflow.unit;

import com.ledgerflow.shared.HealthController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for health controller
 */
class HealthControllerTests {

    private final HealthController healthController = new HealthController();

    @Test
    void getHealthReturnsStatus() {
        HealthController.HealthStatus status = healthController.getHealth();
        
        assertNotNull(status);
        assertEquals("UP", status.status());
        assertNotNull(status.message());
    }

    @Test
    void getHealthReturnsCorrectMessage() {
        HealthController.HealthStatus status = healthController.getHealth();
        
        assertEquals("Ledger-Flow application is running", status.message());
    }

}
