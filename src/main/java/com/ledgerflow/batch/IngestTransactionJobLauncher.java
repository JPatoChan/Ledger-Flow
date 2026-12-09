package com.ledgerflow.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class IngestTransactionJobLauncher {
    private final JobLauncher jobLauncher;
    private final Job ingestTransactionsJob;

    public IngestTransactionJobLauncher(JobLauncher jobLauncher, Job ingestTransactionsJob) {
        this.jobLauncher = jobLauncher;
        this.ingestTransactionsJob = ingestTransactionsJob;
    }

    public String launchIngestionJob() throws Exception {
        var jobParameters = new JobParametersBuilder()
            .addLong("time", Instant.now().toEpochMilli())
            .toJobParameters();
        
        var execution = jobLauncher.run(ingestTransactionsJob, jobParameters);
        return String.valueOf(execution.getId());
    }
}
