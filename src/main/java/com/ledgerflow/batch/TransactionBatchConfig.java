package com.ledgerflow.batch;

import com.ledgerflow.transaction.InternalTransaction;
import com.ledgerflow.transaction.ExternalTransaction;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class TransactionBatchConfig {

    @Bean
    public Job ingestTransactionsJob(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                                     Step internalTransactionStep, Step externalTransactionStep) {
        return new JobBuilder("ingestTransactionsJob", jobRepository)
            .start(internalTransactionStep)
            .next(externalTransactionStep)
            .build();
    }

    @Bean
    public Step internalTransactionStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                                        InternalTransactionProcessor processor, ItemWriter<InternalTransaction> writer) {
        return new StepBuilder("internalTransactionStep", jobRepository)
            .<String, InternalTransaction>chunk(100, transactionManager)
            .reader(new InternalTransactionReader())
            .processor(processor)
            .writer(writer)
            .faultTolerant()
            .skipLimit(Integer.MAX_VALUE)
            .skip(Exception.class)
            .build();
    }

    @Bean
    public Step externalTransactionStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                                        ExternalTransactionProcessor processor, ItemWriter<ExternalTransaction> writer) {
        return new StepBuilder("externalTransactionStep", jobRepository)
            .<String, ExternalTransaction>chunk(100, transactionManager)
            .reader(new ExternalTransactionReader())
            .processor(processor)
            .writer(writer)
            .faultTolerant()
            .skipLimit(Integer.MAX_VALUE)
            .skip(Exception.class)
            .build();
    }
}
