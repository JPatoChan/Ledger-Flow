package com.ledgerflow.batch;

import com.ledgerflow.transaction.ExternalTransaction;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
public class ExternalTransactionWriter implements ItemWriter<ExternalTransaction> {
    private final ExternalTransactionRepository repository;

    public ExternalTransactionWriter(ExternalTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void write(Chunk<? extends ExternalTransaction> items) throws Exception {
        repository.saveAll(items);
    }
}
