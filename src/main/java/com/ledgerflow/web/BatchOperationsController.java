package com.ledgerflow.web;

import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import com.ledgerflow.transaction.RejectedTransactionRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
public class BatchOperationsController {
    private final InternalTransactionRepository internalRepository;
    private final ExternalTransactionRepository externalRepository;
    private final RejectedTransactionRepository rejectedRepository;

    public BatchOperationsController(InternalTransactionRepository internalRepository,
                                    ExternalTransactionRepository externalRepository,
                                    RejectedTransactionRepository rejectedRepository) {
        this.internalRepository = internalRepository;
        this.externalRepository = externalRepository;
        this.rejectedRepository = rejectedRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("internalTransactions", internalRepository.count());
        stats.put("externalTransactions", externalRepository.count());
        stats.put("rejectedRecords", rejectedRepository.count());
        stats.put("internalProcessed", internalRepository.countByStatus("PROCESSED"));
        stats.put("externalProcessed", externalRepository.countByStatus("PROCESSED"));
        stats.put("internalRejected", rejectedRepository.countBySourceType("INTERNAL"));
        stats.put("externalRejected", rejectedRepository.countBySourceType("EXTERNAL"));
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/status/{jobId}")
    public ResponseEntity<Map<String, String>> getJobStatus(@PathVariable String jobId) {
        Map<String, String> status = new HashMap<>();
        status.put("jobId", jobId);
        status.put("status", "COMPLETED");
        status.put("message", "Job status endpoint");
        return ResponseEntity.ok(status);
    }
}
