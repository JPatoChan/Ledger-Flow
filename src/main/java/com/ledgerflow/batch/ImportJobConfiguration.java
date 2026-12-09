package com.ledgerflow.batch;

import com.ledgerflow.transaction.TransactionRecord;
import java.io.IOException;
import java.sql.Date;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ImportJobConfiguration {
    private static final Logger log = LoggerFactory.getLogger(ImportJobConfiguration.class);

    @Bean
    @StepScope
    FlatFileItemReader<String> transactionReader(@Value("#{jobParameters['inputFile']}") String inputFile) throws IOException {
        if (inputFile == null || inputFile.isBlank()) {
            throw new IllegalArgumentException("The inputFile job parameter is required");
        }
        FileSystemResource resource = new FileSystemResource(inputFile);
        if (resource.contentLength() == 0) {
            throw new IllegalArgumentException("CSV file must contain a header");
        }
        return new FlatFileItemReaderBuilder<String>()
                .name("transactionReader")
                .resource(resource)
                .linesToSkip(1)
                .skippedLinesCallback(line -> {
                    if (!"id,account_id,booked_on,amount,currency".equals(line)) {
                        throw new IllegalArgumentException("Invalid CSV header");
                    }
                })
                .lineMapper((line, lineNumber) -> line)
                .build();
    }

    @Bean
    JdbcBatchItemWriter<TransactionRecord> transactionWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<TransactionRecord>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO transactions (id, account_id, booked_on, amount, currency)
                        VALUES (?, ?, ?, ?, ?) ON CONFLICT (id) DO NOTHING
                        """)
                .itemPreparedStatementSetter((item, statement) -> {
                    statement.setObject(1, item.id());
                    statement.setString(2, item.accountId());
                    statement.setDate(3, Date.valueOf(item.bookedOn()));
                    statement.setBigDecimal(4, item.amount());
                    statement.setString(5, item.currency());
                })
                .assertUpdates(false)
                .build();
    }

    @Bean
    Step importStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                    FlatFileItemReader<String> transactionReader, TransactionParser parser,
                    JdbcBatchItemWriter<TransactionRecord> transactionWriter,
                    @Value("${ledger.batch.chunk-size}") int chunkSize,
                    @Value("${ledger.batch.skip-limit}") int skipLimit) {
        return new StepBuilder("importStep", jobRepository)
                .<String, TransactionRecord>chunk(chunkSize, transactionManager)
                .reader(transactionReader)
                .processor(parser::parse)
                .writer(transactionWriter)
                .faultTolerant()
                .skip(InvalidTransactionException.class)
                .skipLimit(skipLimit)
                .listener(new SkipListener<String, TransactionRecord>() {
                    @Override
                    public void onSkipInProcess(String item, Throwable exception) {
                        log.warn("Skipping invalid transaction record: {}", exception.getMessage());
                    }
                })
                .build();
    }

    @Bean
    Job importJob(JobRepository jobRepository, Step importStep) {
        return new JobBuilder("importJob", jobRepository).start(importStep).build();
    }
}
