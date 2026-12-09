package com.ledgerflow.batch;

import com.ledgerflow.transaction.InternalTransaction;
import com.ledgerflow.transaction.InternalTransactionRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
public class InternalTransactionWriter implements ItemWriter<InternalTransaction> {
    private final InternalTransactionRepository repository;

    public InternalTransactionWriter(InternalTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void write(Chunk<? extends InternalTransaction> items) throws Exception {
        repository.saveAll(items);
    }
}
