package com.ledgerflow.batch;

import com.ledgerflow.account.Account;
import com.ledgerflow.account.AccountRepository;
import com.ledgerflow.transaction.ExternalTransaction;
import com.ledgerflow.transaction.RejectedTransaction;
import com.ledgerflow.transaction.RejectedTransactionRepository;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class ExternalTransactionProcessor implements ItemProcessor<String, ExternalTransaction> {
    private final AccountRepository accountRepository;
    private final RejectedTransactionRepository rejectedRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public ExternalTransactionProcessor(AccountRepository accountRepository,
                                        RejectedTransactionRepository rejectedRepository) {
        this.accountRepository = accountRepository;
        this.rejectedRepository = rejectedRepository;
    }

    @Override
    public ExternalTransaction process(String line) throws Exception {
        try {
            String[] fields = line.split(",");
            if (fields.length < 7) {
                rejectRecord(line, "Insufficient fields");
                return null;
            }

            String accountNumber = fields[0].trim();
            String statementRef = fields[1].trim();
            String transactionType = fields[2].trim();
            String amountStr = fields[3].trim();
            String currencyCode = fields[4].trim();
            String postingDateStr = fields[5].trim();
            String postingTimestampStr = fields[6].trim();

            Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));

            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) == 0) {
                rejectRecord(line, "Amount cannot be zero");
                return null;
            }

            LocalDate postingDate = LocalDate.parse(postingDateStr, DATE_FORMATTER);
            Instant postingTimestamp = Instant.parse(postingTimestampStr);

            ExternalTransaction txn = new ExternalTransaction(
                account, statementRef, transactionType, amount, currencyCode, postingDate, postingTimestamp
            );
            txn.setStatus("PROCESSED");
            return txn;

        } catch (Exception e) {
            rejectRecord(line, "Processing error: " + e.getMessage());
            return null;
        }
    }

    private void rejectRecord(String data, String reason) {
        RejectedTransaction rejected = new RejectedTransaction("EXTERNAL", data, reason);
        rejectedRepository.save(rejected);
    }
}
