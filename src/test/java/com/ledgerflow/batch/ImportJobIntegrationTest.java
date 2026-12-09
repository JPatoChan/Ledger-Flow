package com.ledgerflow.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class ImportJobIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @Autowired JobLauncher launcher;
    @Autowired Job importJob;
    @Autowired JdbcTemplate jdbc;
    @TempDir Path temp;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void importsValidRowsSkipsInvalidRowsAndIsIdempotent() throws Exception {
        Path csv = temp.resolve("transactions.csv");
        Files.writeString(csv, """
                id,account_id,booked_on,amount,currency
                a0b7ad88-bc3a-42e5-ac83-a130f87148f4,account,2024-01-02,12.30,USD
                malformed,account,2024-01-02,12.30,USD
                a0b7ad88-bc3a-42e5-ac83-a130f87148f4,account,2024-01-02,12.30,USD
                """);
        var first = launcher.run(importJob, new JobParametersBuilder().addString("inputFile", csv.toString())
                .addLong("run", 1L).toJobParameters());
        assertEquals(BatchStatus.COMPLETED, first.getStatus());
        assertEquals(1, first.getStepExecutions().iterator().next().getSkipCount());
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM transactions", Integer.class));
        var second = launcher.run(importJob, new JobParametersBuilder().addString("inputFile", csv.toString())
                .addLong("run", 2L).toJobParameters());
        assertEquals(BatchStatus.COMPLETED, second.getStatus());
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM transactions", Integer.class));
    }

    @Test
    void rejectsAnIncorrectHeader() throws Exception {
        Path csv = temp.resolve("bad-header.csv");
        Files.writeString(csv, "wrong,header\n");
        var execution = launcher.run(importJob, new JobParametersBuilder().addString("inputFile", csv.toString())
                .toJobParameters());
        assertEquals(BatchStatus.FAILED, execution.getStatus());
    }
}
