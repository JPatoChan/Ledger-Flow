package com.ledgerflow.generator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class SyntheticDataGenerator {
    private static final String[] CURRENCIES = {"USD", "EUR", "GBP", "JPY"};
    private static final String[] TRANSACTION_TYPES = {"DEPOSIT", "WITHDRAWAL", "TRANSFER", "PAYMENT", "REFUND"};
    private static final String[] ACCOUNT_PREFIXES = {"ACC", "BUS", "SAV"};
    private static final BigDecimal[] AMOUNT_RANGES = {
        new BigDecimal("100"),    // Small
        new BigDecimal("1000"),   // Medium
        new BigDecimal("5000"),   // Large
        new BigDecimal("10000"),  // Very large
        new BigDecimal("50000")   // Extremely large
    };

    private final Random random;
    private final int datasetSize;
    private final File outputDir;

    public SyntheticDataGenerator(int datasetSize, long seed, String outputDir) {
        this.datasetSize = datasetSize;
        this.random = new Random(seed);
        this.outputDir = new File(outputDir);
        if (!this.outputDir.exists()) {
            this.outputDir.mkdirs();
        }
    }

    public GeneratedDataset generate() throws IOException {
        List<Account> accounts = generateAccounts();
        List<InternalTransactionRecord> internalTxns = generateInternalTransactions(accounts);
        List<ExternalTransactionRecord> externalTxns = generateExternalTransactions(internalTxns, accounts);

        writeAccountsCSV(accounts);
        writeInternalTransactionsCSV(internalTxns);
        writeExternalTransactionsCSV(externalTxns);

        return new GeneratedDataset(
            new File(outputDir, "accounts.csv"),
            new File(outputDir, "internal_transactions.csv"),
            new File(outputDir, "external_transactions.csv"),
            accounts.size(),
            internalTxns.size(),
            externalTxns.size()
        );
    }

    private List<Account> generateAccounts() {
        List<Account> accounts = new ArrayList<>();
        int numAccounts = Math.max(1, datasetSize / 100);
        
        for (int i = 0; i < numAccounts; i++) {
            String prefix = ACCOUNT_PREFIXES[random.nextInt(ACCOUNT_PREFIXES.length)];
            String accountNumber = prefix + String.format("%08d", i + 1);
            String accountName = "Account " + (i + 1);
            String currency = CURRENCIES[random.nextInt(CURRENCIES.length)];
            accounts.add(new Account(accountNumber, accountName, currency));
        }
        return accounts;
    }

    private List<InternalTransactionRecord> generateInternalTransactions(List<Account> accounts) {
        List<InternalTransactionRecord> transactions = new ArrayList<>();
        LocalDate baseDate = LocalDate.now().minus(90, ChronoUnit.DAYS);

        for (int i = 0; i < datasetSize; i++) {
            Account account = accounts.get(random.nextInt(accounts.size()));
            String txnType = TRANSACTION_TYPES[random.nextInt(TRANSACTION_TYPES.length)];
            BigDecimal amount = generateAmount();
            LocalDate date = baseDate.plus(random.nextInt(90), ChronoUnit.DAYS);
            Instant timestamp = date.atStartOfDay().plusSeconds(random.nextInt(86400)).toInstant(java.time.ZoneOffset.UTC);
            String businessRef = "INT" + String.format("%010d", i + 1);

            transactions.add(new InternalTransactionRecord(
                UUID.randomUUID(),
                account.accountNumber,
                businessRef,
                txnType,
                amount,
                account.currency,
                date,
                timestamp
            ));
        }

        return transactions;
    }

    private List<ExternalTransactionRecord> generateExternalTransactions(
            List<InternalTransactionRecord> internalTxns, List<Account> accounts) {
        List<ExternalTransactionRecord> transactions = new ArrayList<>();
        int extIndex = 0;

        for (InternalTransactionRecord intTxn : internalTxns) {
            if (random.nextDouble() < 0.9) {
                // Match with internal transaction
                ExternalTransactionRecord extTxn = new ExternalTransactionRecord(
                    UUID.randomUUID(),
                    intTxn.accountNumber,
                    "EXT" + String.format("%010d", extIndex + 1),
                    intTxn.transactionType,
                    intTxn.amount,
                    intTxn.currency,
                    intTxn.postingDate,
                    intTxn.postingTimestamp
                );
                transactions.add(extTxn);
                extIndex++;

                // Occasionally add duplicates or missing external transactions
                if (random.nextDouble() < 0.05) {
                    transactions.add(extTxn);
                    extIndex++;
                }
            } else {
                // Missing external transaction (internal only)
            }
        }

        // Add some extra external transactions not in internal
        for (int i = 0; i < datasetSize / 50; i++) {
            Account account = accounts.get(random.nextInt(accounts.size()));
            ExternalTransactionRecord extTxn = new ExternalTransactionRecord(
                UUID.randomUUID(),
                account.accountNumber,
                "EXT" + String.format("%010d", extIndex + 1),
                TRANSACTION_TYPES[random.nextInt(TRANSACTION_TYPES.length)],
                generateAmount(),
                account.currency,
                LocalDate.now().minus(random.nextInt(90), ChronoUnit.DAYS),
                Instant.now()
            );
            transactions.add(extTxn);
            extIndex++;
        }

        return transactions;
    }

    private BigDecimal generateAmount() {
        BigDecimal base = AMOUNT_RANGES[random.nextInt(AMOUNT_RANGES.length)];
        BigDecimal multiplier = new BigDecimal(random.nextDouble() * 10 + 0.5);
        boolean isNegative = random.nextBoolean();
        BigDecimal amount = base.multiply(multiplier).setScale(2, java.math.RoundingMode.HALF_UP);
        return isNegative ? amount.negate() : amount;
    }

    private void writeAccountsCSV(List<Account> accounts) throws IOException {
        File file = new File(outputDir, "accounts.csv");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("account_number,account_name,currency_code\n");
            for (Account acc : accounts) {
                writer.write(String.format("%s,%s,%s\n", acc.accountNumber, acc.accountName, acc.currency));
            }
        }
    }

    private void writeInternalTransactionsCSV(List<InternalTransactionRecord> transactions) throws IOException {
        File file = new File(outputDir, "internal_transactions.csv");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("account_number,business_ref,transaction_type,amount,currency_code,posting_date,posting_timestamp\n");
            for (InternalTransactionRecord txn : transactions) {
                writer.write(String.format("%s,%s,%s,%.2f,%s,%s,%s\n",
                    txn.accountNumber, txn.businessRef, txn.transactionType, txn.amount,
                    txn.currency, txn.postingDate, txn.postingTimestamp));
            }
        }
    }

    private void writeExternalTransactionsCSV(List<ExternalTransactionRecord> transactions) throws IOException {
        File file = new File(outputDir, "external_transactions.csv");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("account_number,statement_ref,transaction_type,amount,currency_code,posting_date,posting_timestamp\n");
            for (ExternalTransactionRecord txn : transactions) {
                writer.write(String.format("%s,%s,%s,%.2f,%s,%s,%s\n",
                    txn.accountNumber, txn.statementRef, txn.transactionType, txn.amount,
                    txn.currency, txn.postingDate, txn.postingTimestamp));
            }
        }
    }

    // Inner classes for CSV records
    static class Account {
        String accountNumber;
        String accountName;
        String currency;

        Account(String accountNumber, String accountName, String currency) {
            this.accountNumber = accountNumber;
            this.accountName = accountName;
            this.currency = currency;
        }
    }

    static class InternalTransactionRecord {
        UUID id;
        String accountNumber;
        String businessRef;
        String transactionType;
        BigDecimal amount;
        String currency;
        LocalDate postingDate;
        Instant postingTimestamp;

        InternalTransactionRecord(UUID id, String accountNumber, String businessRef, String transactionType,
                                 BigDecimal amount, String currency, LocalDate postingDate, Instant postingTimestamp) {
            this.id = id;
            this.accountNumber = accountNumber;
            this.businessRef = businessRef;
            this.transactionType = transactionType;
            this.amount = amount;
            this.currency = currency;
            this.postingDate = postingDate;
            this.postingTimestamp = postingTimestamp;
        }
    }

    static class ExternalTransactionRecord {
        UUID id;
        String accountNumber;
        String statementRef;
        String transactionType;
        BigDecimal amount;
        String currency;
        LocalDate postingDate;
        Instant postingTimestamp;

        ExternalTransactionRecord(UUID id, String accountNumber, String statementRef, String transactionType,
                                 BigDecimal amount, String currency, LocalDate postingDate, Instant postingTimestamp) {
            this.id = id;
            this.accountNumber = accountNumber;
            this.statementRef = statementRef;
            this.transactionType = transactionType;
            this.amount = amount;
            this.currency = currency;
            this.postingDate = postingDate;
            this.postingTimestamp = postingTimestamp;
        }
    }
}
