package com.ledgerflow.batch;

import org.springframework.batch.item.ItemReader;

public class InternalTransactionReader implements ItemReader<String> {
    @Override
    public String read() throws Exception {
        return null;
    }
}
