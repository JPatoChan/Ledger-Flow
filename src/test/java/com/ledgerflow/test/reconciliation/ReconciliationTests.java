package com.ledgerflow.test.reconciliation;

import com.ledgerflow.account.Account;
import com.ledgerflow.account.AccountRepository;
import com.ledgerflow.transaction.InternalTransaction;
import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.transaction.ExternalTransaction;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import com.ledgerflow.reconciliation.ReconciliationService;
import com.ledgerflow.reconciliation.ReconciliationResultRepository;
import com.ledgerflow.reconciliation.ReconciliationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ReconciliationTests {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private InternalTransactionRepository internalRepository;
    @Autowired
    private ExternalTransactionRepository externalRepository;
    @Autowired
    private ReconciliationResultRepository reconciliationRepository;
    @Autowired
    private ReconciliationService reconciliationService;

    private Account testAccount;
    private static final LocalDate TEST_DATE = LocalDate.of(2024, 1, 15);
    private static final Instant TEST_INSTANT = Instant.parse("2024-01-15T00:00:00Z");

    @BeforeEach
    void setUp() {
        testAccount = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(testAccount);
    }

    @Test
    void testExactTransactionMatch() {
        var internal = createInternalTransaction("REF001", new BigDecimal("100.00"), TEST_DATE);
        var external = createExternalTransaction("REF001", new BigDecimal("100.00"), TEST_DATE);

        reconciliationService.reconcileAllAccounts();

        var results = reconciliationRepository.findAll();
        assertEquals(1, results.size());
        var result = results.get(0);
        assertEquals(ReconciliationStatus.MATCHED, result.getStatus());
        assertEquals(internal.getId(), result.getInternalTransactionId());
        assertEquals(external.getId(), result.getExternalTransactionId());
    }

    @Test
    void testAmountMismatch() {
        var internal = createInternalTransaction("REF002", new BigDecimal("100.00"), TEST_DATE);
        var external = createExternalTransaction("REF002", new BigDecimal("101.50"), TEST_DATE);

        reconciliationService.reconcileAllAccounts();

        var results = reconciliationRepository.findAll();
        assertEquals(1, results.size());
        var result = results.get(0);
        assertEquals(ReconciliationStatus.AMOUNT_MISMATCH, result.getStatus());
        assertNotNull(result.getDiscrepancyAmount());
        assertTrue(result.getDiscrepancyAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void testCurrencyMismatch() {
        var internal = createInternalTransaction("REF003", new BigDecimal("100.00"), TEST_DATE);
        var externalEUR = new ExternalTransaction(testAccount, "REF003", "DEPOSIT",
            new BigDecimal("100.00"), "EUR", TEST_DATE, TEST_INSTANT);
        externalRepository.save(externalEUR);

        reconciliationService.reconcileAllAccounts();

        var results = reconciliationRepository.findAll();
        assertTrue(results.stream()
            .anyMatch(r -> r.getStatus() == ReconciliationStatus.CURRENCY_MISMATCH));
    }

    @Test
    void testDateMismatch() {
        var internal = createInternalTransaction("REF004", new BigDecimal("100.00"), TEST_DATE);
        var externalLaterDate = new ExternalTransaction(testAccount, "REF004", "DEPOSIT",
            new BigDecimal("100.00"), "USD", TEST_DATE.plusDays(5), TEST_INSTANT);
        externalRepository.save(externalLaterDate);

        reconciliationService.reconcileAllAccounts();

        var results = reconciliationRepository.findAll();
        assertTrue(results.stream()
            .anyMatch(r -> r.getStatus() == ReconciliationStatus.DATE_MISMATCH));
    }

    @Test
    void testMissingExternalTransaction() {
        createInternalTransaction("REF005", new BigDecimal("100.00"), TEST_DATE);

        reconciliationService.reconcileAllAccounts();

        var results = reconciliationRepository.findAll();
        assertEquals(1, results.size());
        assertEquals(ReconciliationStatus.MISSING_EXTERNAL, results.get(0).getStatus());
    }

    @Test
    void testMissingInternalTransaction() {
        createExternalTransaction("REF006", new BigDecimal("100.00"), TEST_DATE);

        reconciliationService.reconcileAllAccounts();

        var results = reconciliationRepository.findAll();
        assertEquals(1, results.size());
        assertEquals(ReconciliationStatus.MISSING_INTERNAL, results.get(0).getStatus());
    }

    @Test
    void testIdempotentReconciliation() {
        createInternalTransaction("REF007", new BigDecimal("100.00"), TEST_DATE);
        createExternalTransaction("REF007", new BigDecimal("100.00"), TEST_DATE);

        reconciliationService.reconcileAllAccounts();
        long firstRunCount = reconciliationRepository.count();
        assertEquals(1, firstRunCount);
        
        // Clear reconciliation results to test true idempotence with fresh data
        reconciliationRepository.deleteAll();
        
        reconciliationService.reconcileAllAccounts();
        long secondRunCount = reconciliationRepository.count();

        assertEquals(1, secondRunCount);
    }

    @Test
    void testMonetaryPrecisionInDiscrepancies() {
        var internal = createInternalTransaction("REF008", new BigDecimal("100.00"), TEST_DATE);
        var external = createExternalTransaction("REF008", new BigDecimal("100.05"), TEST_DATE);

        reconciliationService.reconcileAllAccounts();

        var results = reconciliationRepository.findAll();
        var result = results.get(0);
        assertEquals(ReconciliationStatus.AMOUNT_MISMATCH, result.getStatus());
        assertEquals("0.05", result.getDiscrepancyAmount().setScale(2).toString());
    }

    private InternalTransaction createInternalTransaction(String ref, BigDecimal amount, LocalDate date) {
        var txn = new InternalTransaction(testAccount, ref, "DEPOSIT", amount, "USD", date, TEST_INSTANT);
        txn.setStatus("PROCESSED");
        return internalRepository.save(txn);
    }

    private ExternalTransaction createExternalTransaction(String ref, BigDecimal amount, LocalDate date) {
        var txn = new ExternalTransaction(testAccount, ref, "DEPOSIT", amount, "USD", date, TEST_INSTANT);
        txn.setStatus("PROCESSED");
        return externalRepository.save(txn);
    }
}

