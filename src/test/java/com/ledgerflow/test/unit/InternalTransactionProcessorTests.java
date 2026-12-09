package com.ledgerflow.test.unit;

import com.ledgerflow.account.Account;
import com.ledgerflow.account.AccountRepository;
import com.ledgerflow.batch.InternalTransactionProcessor;
import com.ledgerflow.transaction.RejectedTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InternalTransactionProcessorTests {
    
    @Mock
    private AccountRepository accountRepository;
    
    @Mock
    private RejectedTransactionRepository rejectedRepository;

    @Test
    void testValidTransactionProcessing() throws Exception {
        Account account = new Account("ACC001", "Account 001", "USD");
        
        when(accountRepository.findByAccountNumber("ACC001"))
            .thenReturn(Optional.of(account));

        InternalTransactionProcessor processor = new InternalTransactionProcessor(accountRepository, rejectedRepository);
        String line = "ACC001,REF001,TRANSFER,100.50,USD,2024-01-15,2024-01-15T10:30:00Z";

        var result = processor.process(line);

        assertNotNull(result);
        assertEquals("PROCESSED", result.getStatus());
        assertEquals(new BigDecimal("100.50"), result.getAmount());
        assertEquals("USD", result.getCurrencyCode());
    }

    @Test
    void testZeroAmountRejection() throws Exception {
        Account account = new Account("ACC001", "Account 001", "USD");
        
        when(accountRepository.findByAccountNumber("ACC001"))
            .thenReturn(Optional.of(account));

        InternalTransactionProcessor processor = new InternalTransactionProcessor(accountRepository, rejectedRepository);
        String line = "ACC001,REF001,TRANSFER,0.00,USD,2024-01-15,2024-01-15T10:30:00Z";

        var result = processor.process(line);

        assertNull(result);
        verify(rejectedRepository, times(1)).save(any());
    }

    @Test
    void testInvalidAccountRejection() throws Exception {
        when(accountRepository.findByAccountNumber("INVALID"))
            .thenReturn(Optional.empty());

        InternalTransactionProcessor processor = new InternalTransactionProcessor(accountRepository, rejectedRepository);
        String line = "INVALID,REF001,TRANSFER,100.50,USD,2024-01-15,2024-01-15T10:30:00Z";

        var result = processor.process(line);

        assertNull(result);
        verify(rejectedRepository, times(1)).save(any());
    }

    @Test
    void testMalformedCSVRejection() throws Exception {
        InternalTransactionProcessor processor = new InternalTransactionProcessor(accountRepository, rejectedRepository);
        String line = "ACC001,INCOMPLETE";

        var result = processor.process(line);

        assertNull(result);
        verify(rejectedRepository, times(1)).save(any());
    }

    @Test
    void testInvalidDateRejection() throws Exception {
        Account account = new Account("ACC001", "Account 001", "USD");
        
        when(accountRepository.findByAccountNumber("ACC001"))
            .thenReturn(Optional.of(account));

        InternalTransactionProcessor processor = new InternalTransactionProcessor(accountRepository, rejectedRepository);
        String line = "ACC001,REF001,TRANSFER,100.50,USD,INVALID-DATE,2024-01-15T10:30:00Z";

        var result = processor.process(line);

        assertNull(result);
        verify(rejectedRepository, times(1)).save(any());
    }

    @Test
    void testInvalidAmountRejection() throws Exception {
        Account account = new Account("ACC001", "Account 001", "USD");
        
        when(accountRepository.findByAccountNumber("ACC001"))
            .thenReturn(Optional.of(account));

        InternalTransactionProcessor processor = new InternalTransactionProcessor(accountRepository, rejectedRepository);
        String line = "ACC001,REF001,TRANSFER,NOT_A_NUMBER,USD,2024-01-15,2024-01-15T10:30:00Z";

        var result = processor.process(line);

        assertNull(result);
        verify(rejectedRepository, times(1)).save(any());
    }
}
