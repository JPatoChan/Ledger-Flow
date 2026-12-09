package com.ledgerflow.generator;

import java.io.File;

public class GeneratedDataset {
    private final File accountsFile;
    private final File internalTransactionsFile;
    private final File externalTransactionsFile;
    private final int accountCount;
    private final int internalTransactionCount;
    private final int externalTransactionCount;

    public GeneratedDataset(File accountsFile, File internalTransactionsFile, File externalTransactionsFile,
                           int accountCount, int internalTransactionCount, int externalTransactionCount) {
        this.accountsFile = accountsFile;
        this.internalTransactionsFile = internalTransactionsFile;
        this.externalTransactionsFile = externalTransactionsFile;
        this.accountCount = accountCount;
        this.internalTransactionCount = internalTransactionCount;
        this.externalTransactionCount = externalTransactionCount;
    }

    public File getAccountsFile() {
        return accountsFile;
    }

    public File getInternalTransactionsFile() {
        return internalTransactionsFile;
    }

    public File getExternalTransactionsFile() {
        return externalTransactionsFile;
    }

    public int getAccountCount() {
        return accountCount;
    }

    public int getInternalTransactionCount() {
        return internalTransactionCount;
    }

    public int getExternalTransactionCount() {
        return externalTransactionCount;
    }
}
