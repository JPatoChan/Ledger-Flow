package com.ledgerflow.test.anomaly;

import com.ledgerflow.account.Account;
import com.ledgerflow.account.AccountRepository;
import com.ledgerflow.transaction.InternalTransaction;
import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.anomaly.AnomalyDetectionService;
import com.ledgerflow.anomaly.AnomalyRecordRepository;
import com.ledgerflow.anomaly.AnomalySeverity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AnomalyDetectionTests {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private InternalTransactionRepository transactionRepository;
    @Autowired
    private AnomalyRecordRepository anomalyRepository;
    @Autowired
    private AnomalyDetectionService detectionService;

    private Account testAccount;
    private static final LocalDate TEST_DATE = LocalDate.of(2024, 1, 15);
    private static final Instant TEST_INSTANT = Instant.parse("2024-01-15T00:00:00Z");

    @BeforeEach
    void setUp() {
        testAccount = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(testAccount);
    }

    @Test
    void testLargeTransactionDetection() {
        var txn = new InternalTransaction(testAccount, "LARGE001", "TRANSFER",
            new BigDecimal("50000.00"), "USD", TEST_DATE, TEST_INSTANT);
        txn.setStatus("PROCESSED");
        transactionRepository.save(txn);

        detectionService.detectAnomalies();

        var anomalies = anomalyRepository.findAll();
        assertTrue(anomalies.stream()
            .anyMatch(a -> a.getRuleId().equals("LARGE_TRANSACTION")));
    }

    @Test
    void testDuplicateReferenceDetection() {
        var txn1 = new InternalTransaction(testAccount, "DUP001", "DEPOSIT",
            new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
        txn1.setStatus("PROCESSED");
        transactionRepository.save(txn1);

        var txn2 = new InternalTransaction(testAccount, "DUP001", "DEPOSIT",
            new BigDecimal("100.00"), "USD", TEST_DATE.plusDays(1), TEST_INSTANT);
        txn2.setStatus("PROCESSED");
        transactionRepository.save(txn2);

        detectionService.detectAnomalies();

        var anomalies = anomalyRepository.findAll();
        assertTrue(anomalies.stream()
            .anyMatch(a -> a.getRuleId().equals("DUPLICATE_REFERENCE")));
        assertEquals(2, anomalies.stream()
            .filter(a -> a.getRuleId().equals("DUPLICATE_REFERENCE"))
            .count());
    }

    @Test
    void testUnusualFrequencyDetection() {
        for (int i = 0; i < 25; i++) {
            var txn = new InternalTransaction(testAccount, "FREQ" + i, "DEPOSIT",
                new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
            txn.setStatus("PROCESSED");
            transactionRepository.save(txn);
        }

        detectionService.detectAnomalies();

        var anomalies = anomalyRepository.findAll();
        assertTrue(anomalies.stream()
            .anyMatch(a -> a.getRuleId().equals("UNUSUAL_FREQUENCY")));
    }

    @Test
    void testInvalidAmountDetection() {
        var txn = new InternalTransaction(testAccount, "INVALID001", "DEPOSIT",
            BigDecimal.ZERO, "USD", TEST_DATE, TEST_INSTANT);
        txn.setStatus("PROCESSED");
        transactionRepository.save(txn);

        detectionService.detectAnomalies();

        var anomalies = anomalyRepository.findAll();
        assertTrue(anomalies.stream()
            .anyMatch(a -> a.getRuleId().equals("INVALID_AMOUNT")));
    }

    @Test
    void testIdempotentAnomalyDetection() {
        var txn = new InternalTransaction(testAccount, "IDEMPOTENT001", "TRANSFER",
            new BigDecimal("50000.00"), "USD", TEST_DATE, TEST_INSTANT);
        txn.setStatus("PROCESSED");
        transactionRepository.save(txn);

        detectionService.detectAnomalies();
        long firstRunCount = anomalyRepository.count();

        detectionService.detectAnomalies();
        long secondRunCount = anomalyRepository.count();

        assertEquals(firstRunCount, secondRunCount);
    }

    @Test
    void testSeverityLevels() {
        var largeTransaction = new InternalTransaction(testAccount, "HIGH_SEV", "TRANSFER",
            new BigDecimal("100000.00"), "USD", TEST_DATE, TEST_INSTANT);
        largeTransaction.setStatus("PROCESSED");
        transactionRepository.save(largeTransaction);

        detectionService.detectAnomalies();

        var anomalies = anomalyRepository.findAll();
        var highSeverity = anomalies.stream()
            .filter(a -> a.getSeverity() == AnomalySeverity.HIGH)
            .count();
        assertTrue(highSeverity > 0);
    }
}
