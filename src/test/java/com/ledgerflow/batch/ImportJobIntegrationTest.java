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
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class ImportJobIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @Autowired JobLauncher launcher;
    @Autowired Job importJob;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @TempDir Path temp;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("ledger.batch.chunk-size", () -> 2);
    }

    @Test
    void importsValidRowsSkipsInvalidRowsAndIsIdempotent() throws Exception {
        jdbc.execute("DELETE FROM transactions");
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

    @Test
    void restartsAfterAWriterFailureFromTheLastCommittedChunk() throws Exception {
        Path csv = temp.resolve("restart.csv");
        Files.writeString(csv, """
                id,account_id,booked_on,amount,currency
                10000000-0000-0000-0000-000000000001,account,2024-01-02,1.00,USD
                10000000-0000-0000-0000-000000000002,account,2024-01-02,2.00,USD
                10000000-0000-0000-0000-000000000003,account,2024-01-02,9999.99,USD
                """);
        var parameters = new JobParametersBuilder().addString("inputFile", csv.toString()).toJobParameters();
        jdbc.execute("ALTER TABLE transactions ADD CONSTRAINT test_failure CHECK (amount <> 9999.99)");
        try {
            assertEquals(BatchStatus.FAILED, launcher.run(importJob, parameters).getStatus());
            assertEquals(2, jdbc.queryForObject("SELECT count(*) FROM transactions WHERE id::text LIKE '10000000%'", Integer.class));
        } finally {
            jdbc.execute("ALTER TABLE transactions DROP CONSTRAINT test_failure");
        }
        var restarted = launcher.run(importJob, parameters);
        assertEquals(BatchStatus.COMPLETED, restarted.getStatus());
        assertEquals(1, restarted.getStepExecutions().iterator().next().getReadCount());
        assertEquals(3, jdbc.queryForObject("SELECT count(*) FROM transactions WHERE id::text LIKE '10000000%'", Integer.class));
    }

    @Test
    void validatesApiPageSize() throws Exception {
        mvc.perform(get("/api/transactions").param("size", "201")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/transactions").param("size", "1")).andExpect(status().isOk());
        mvc.perform(get("/api/batch/executions")).andExpect(status().isOk());
    }
}
