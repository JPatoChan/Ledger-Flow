package com.ledgerflow.batch;

import com.ledgerflow.transaction.TransactionRecord;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.stereotype.Component;

@Component
public class TransactionParser {
    private final DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();

    public TransactionRecord parse(String line) {
        try {
            FieldSet fields = tokenizer.tokenize(line);
            if (fields.getFieldCount() != 5) {
                throw new IllegalArgumentException();
            }
            UUID id = UUID.fromString(fields.readString(0));
            String account = fields.readString(1);
            LocalDate date = LocalDate.parse(fields.readString(2));
            BigDecimal amount = new BigDecimal(fields.readString(3)).setScale(2, RoundingMode.UNNECESSARY);
            String currency = fields.readString(4);
            if (account.isBlank() || account.length() > 64 || amount.precision() > 19
                    || !currency.matches("[A-Z]{3}")) {
                throw new IllegalArgumentException();
            }
            return new TransactionRecord(id, account, date, amount, currency);
        } catch (RuntimeException ex) {
            throw new InvalidTransactionException("Invalid transaction record");
        }
    }
}
