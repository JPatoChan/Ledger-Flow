package com.ledgerflow.test.integration;

import com.ledgerflow.account.Account;
import com.ledgerflow.account.AccountRepository;
import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import com.ledgerflow.transaction.RejectedTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class BatchProcessingIntegrationTests {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private InternalTransactionRepository internalRepository;

    @Autowired
    private ExternalTransactionRepository externalRepository;

    @Autowired
    private RejectedTransactionRepository rejectedRepository;

    @BeforeEach
    void setup() {
        rejectedRepository.deleteAll();
        externalRepository.deleteAll();
        internalRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void testAccountCreation() {
        Account account = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(account);

        assertTrue(accountRepository.findByAccountNumber("ACC001").isPresent());
        Account retrieved = accountRepository.findByAccountNumber("ACC001").get();
        assertEquals("Test Account", retrieved.getAccountName());
        assertEquals("USD", retrieved.getCurrencyCode());
    }

    @Test
    void testInternalTransactionPersistence() {
        Account account = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(account);

        var txn = new com.ledgerflow.transaction.InternalTransaction(
            account, "REF001", "TRANSFER", new BigDecimal("100.50"), "USD",
            java.time.LocalDate.now(), java.time.Instant.now()
        );
        txn.setStatus("PROCESSED");
        internalRepository.save(txn);

        assertEquals(1, internalRepository.count());
        assertEquals(1, internalRepository.countByStatus("PROCESSED"));
    }

    @Test
    void testExternalTransactionPersistence() {
        Account account = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(account);

        var txn = new com.ledgerflow.transaction.ExternalTransaction(
            account, "STMT001", "DEPOSIT", new BigDecimal("500.00"), "USD",
            java.time.LocalDate.now(), java.time.Instant.now()
        );
        txn.setStatus("PROCESSED");
        externalRepository.save(txn);

        assertEquals(1, externalRepository.count());
        assertEquals(1, externalRepository.countByStatus("PROCESSED"));
    }

    @Test
    void testRejectedTransactionRecording() {
        var rejected = new com.ledgerflow.transaction.RejectedTransaction(
            "INTERNAL", "ACC001,REF001,INVALID_DATA", "Invalid amount format"
        );
        rejectedRepository.save(rejected);

        assertEquals(1, rejectedRepository.count());
        assertEquals(1, rejectedRepository.countBySourceType("INTERNAL"));
    }

    @Test
    void testPaginatedTransactionRetrieval() {
        Account account = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(account);

        for (int i = 1; i <= 150; i++) {
            var txn = new com.ledgerflow.transaction.InternalTransaction(
                account, "REF" + i, "TRANSFER", BigDecimal.TEN, "USD",
                java.time.LocalDate.now(), java.time.Instant.now()
            );
            txn.setStatus("PROCESSED");
            internalRepository.save(txn);
        }

        var page = internalRepository.findByAccountId(
            account.getId(),
            org.springframework.data.domain.PageRequest.of(0, 50)
        );

        assertEquals(150, page.getTotalElements());
        assertEquals(3, page.getTotalPages());
        assertEquals(50, page.getContent().size());
    }

    @Test
    void testMonetaryPrecisionInTransaction() {
        Account account = new Account("ACC001", "Test Account", "USD");
        accountRepository.save(account);

        var txn = new com.ledgerflow.transaction.InternalTransaction(
            account, "REF001", "TRANSFER", new BigDecimal("0.01"), "USD",
            java.time.LocalDate.now(), java.time.Instant.now()
        );
        txn.setStatus("PROCESSED");
        internalRepository.save(txn);

        var retrieved = internalRepository.findAll().get(0);
        assertEquals(0, retrieved.getAmount().compareTo(new BigDecimal("0.01")));
    }
}
