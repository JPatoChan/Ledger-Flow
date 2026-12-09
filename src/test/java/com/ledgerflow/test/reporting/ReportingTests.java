package com.ledgerflow.test.reporting;

import com.ledgerflow.account.Account;
import com.ledgerflow.account.AccountRepository;
import com.ledgerflow.transaction.InternalTransaction;
import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.transaction.ExternalTransaction;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import com.ledgerflow.transaction.RejectedTransaction;
import com.ledgerflow.transaction.RejectedTransactionRepository;
import com.ledgerflow.reconciliation.ReconciliationResult;
import com.ledgerflow.reconciliation.ReconciliationResultRepository;
import com.ledgerflow.reconciliation.ReconciliationStatus;
import com.ledgerflow.anomaly.AnomalyRecord;
import com.ledgerflow.anomaly.AnomalyRecordRepository;
import com.ledgerflow.anomaly.AnomalySeverity;
import com.ledgerflow.reporting.ReportingService;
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
class ReportingTests {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private InternalTransactionRepository internalRepository;
    @Autowired
    private ExternalTransactionRepository externalRepository;
    @Autowired
    private RejectedTransactionRepository rejectedRepository;
    @Autowired
    private ReconciliationResultRepository reconciliationRepository;
    @Autowired
    private AnomalyRecordRepository anomalyRepository;
    @Autowired
    private ReportingService reportingService;

    private Account testAccount;
    private static final LocalDate TEST_DATE = LocalDate.of(2024, 1, 15);
    private static final Instant TEST_INSTANT = Instant.parse("2024-01-15T00:00:00Z");

    @BeforeEach
    void setUp() {
        testAccount = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(testAccount);
    }

    @Test
    void testSummaryReportAccuracy() {
        for (int i = 0; i < 5; i++) {
            var txn = new InternalTransaction(testAccount, "SUM" + i, "DEPOSIT",
                new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
            txn.setStatus("PROCESSED");
            internalRepository.save(txn);
        }

        var report = reportingService.generateSummaryReport();
        assertEquals(5, report.totalInternalTransactions);
        assertTrue(report.transactionTotalsByCurrency.containsKey("USD"));
    }

    @Test
    void testReconciliationReportCalculations() {
        var internal = new InternalTransaction(testAccount, "REC001", "DEPOSIT",
            new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
        internal.setStatus("PROCESSED");
        internalRepository.save(internal);

        var matched = new ReconciliationResult(testAccount.getId(), internal.getId(),
            ReconciliationStatus.MATCHED, "Test match");
        reconciliationRepository.save(matched);

        var unmatched = new ReconciliationResult(testAccount.getId(), internal.getId(),
            ReconciliationStatus.MISSING_EXTERNAL, "Test mismatch");
        reconciliationRepository.save(unmatched);

        var report = reportingService.generateReconciliationReport();
        assertEquals(2, report.totalReconciliations);
        assertEquals(1, report.matchedCount);
        assertEquals(1, report.unmatchedCount);
        assertTrue(report.successRate > 0);
    }

    @Test
    void testAnomalyReportBySeverity() {
        var txn = new InternalTransaction(testAccount, "ANOM001", "DEPOSIT",
            new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
        txn.setStatus("PROCESSED");
        internalRepository.save(txn);

        var highSeverity = new AnomalyRecord(txn.getId(), "RULE1", AnomalySeverity.HIGH, "Test high");
        anomalyRepository.save(highSeverity);

        var lowSeverity = new AnomalyRecord(txn.getId(), "RULE2", AnomalySeverity.LOW, "Test low");
        anomalyRepository.save(lowSeverity);

        var report = reportingService.generateAnomalyReport();
        assertEquals(2, report.totalAnomalies);
        assertEquals(1, report.countBySeverity.get("HIGH"));
        assertEquals(1, report.countBySeverity.get("LOW"));
    }

    @Test
    void testTransactionVolumeOverTime() {
        for (int i = 0; i < 3; i++) {
            var txn = new InternalTransaction(testAccount, "VOL" + i, "DEPOSIT",
                new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
            txn.setStatus("PROCESSED");
            internalRepository.save(txn);
        }

        var volume = reportingService.generateTransactionVolumeOverTime();
        assertTrue(volume.size() > 0);
        assertEquals(TEST_DATE.toString(), volume.get(0).date);
        assertEquals(3, volume.get(0).count);
    }

    @Test
    void testDiscrepancySummary() {
        var internal = new InternalTransaction(testAccount, "DISC001", "DEPOSIT",
            new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
        internal.setStatus("PROCESSED");
        internalRepository.save(internal);

        var result = new ReconciliationResult(testAccount.getId(), internal.getId(),
            ReconciliationStatus.AMOUNT_MISMATCH, "Test discrepancy");
        result.setDiscrepancyAmount(new BigDecimal("10.50"));
        result.setDiscrepancyCurrency("USD");
        reconciliationRepository.save(result);

        var summary = reportingService.generateDiscrepancySummary();
        assertEquals(1, summary.recordsWithDiscrepancies);
        assertTrue(summary.totalDiscrepanciesByCurrency.containsKey("USD"));
    }

    @Test
    void testRejectedRecordSummary() {
        var rejected = new RejectedTransaction("INTERNAL", "test data", "Invalid amount");
        rejectedRepository.save(rejected);

        var rejected2 = new RejectedTransaction("INTERNAL", "test data 2", "Invalid account");
        rejectedRepository.save(rejected2);

        var summary = reportingService.generateRejectedRecordSummary();
        assertEquals(2, summary.totalRejected);
        assertTrue(summary.countByReason.containsKey("Invalid amount"));
        assertTrue(summary.countByReason.containsKey("Invalid account"));
    }

    @Test
    void testEmptyDatasetReporting() {
        var report = reportingService.generateSummaryReport();
        assertEquals(0, report.totalTransactions);
        assertEquals(0, report.totalRejectedRecords);

        var reconReport = reportingService.generateReconciliationReport();
        assertEquals(0, reconReport.totalReconciliations);
        assertEquals(0.0, reconReport.successRate);

        var anomReport = reportingService.generateAnomalyReport();
        assertEquals(0, anomReport.totalAnomalies);
    }

    @Test
    void testMonetaryCurrencySegregation() {
        var usdTxn = new InternalTransaction(testAccount, "USD001", "DEPOSIT",
            new BigDecimal("100.00"), "USD", TEST_DATE, TEST_INSTANT);
        usdTxn.setStatus("PROCESSED");
        internalRepository.save(usdTxn);

        var eurTxn = new InternalTransaction(testAccount, "EUR001", "DEPOSIT",
            new BigDecimal("50.00"), "EUR", TEST_DATE, TEST_INSTANT);
        eurTxn.setStatus("PROCESSED");
        internalRepository.save(eurTxn);

        var report = reportingService.generateSummaryReport();
        assertTrue(report.transactionTotalsByCurrency.containsKey("USD"));
        assertTrue(report.transactionTotalsByCurrency.containsKey("EUR"));
    }
}
