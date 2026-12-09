package com.ledgerflow.batch;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/batch")
public class BatchHistoryController {
    private final JobExplorer explorer;

    public BatchHistoryController(JobExplorer explorer) {
        this.explorer = explorer;
    }

    @GetMapping("/executions")
    public List<ExecutionSummary> executions() {
        return explorer.getJobInstances("importJob", 0, 20).stream()
                .flatMap(instance -> explorer.getJobExecutions(instance).stream())
                .map(ExecutionSummary::from)
                .toList();
    }

    public record ExecutionSummary(Long id, String status, LocalDateTime startedAt, LocalDateTime endedAt,
                                   long readCount, long writeCount, long skipCount) {
        static ExecutionSummary from(JobExecution execution) {
            return new ExecutionSummary(execution.getId(), execution.getStatus().name(),
                    execution.getStartTime(), execution.getEndTime(),
                    execution.getStepExecutions().stream().mapToLong(step -> step.getReadCount()).sum(),
                    execution.getStepExecutions().stream().mapToLong(step -> step.getWriteCount()).sum(),
                    execution.getStepExecutions().stream().mapToLong(step -> step.getSkipCount()).sum());
        }
    }
}
