package com.ledgerflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Application startup test
 */
@SpringBootTest(properties = {
        "spring.flyway.enabled=false",
        "spring.batch.job.enabled=false"
})
@ActiveProfiles("test")
class LedgerFlowApplicationTests {

    @Test
    void contextLoads() {
        assertDoesNotThrow(() -> {
            // Context loads successfully
        });
    }

}
