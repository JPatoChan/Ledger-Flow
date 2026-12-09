package com.ledgerflow.web;

import com.ledgerflow.reconciliation.ReconciliationService;
import com.ledgerflow.reconciliation.ReconciliationResult;
import com.ledgerflow.reconciliation.ReconciliationResultRepository;
import com.ledgerflow.web.dto.ReconciliationResultDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/reconciliation")
public class ReconciliationController {
    private final ReconciliationService reconciliationService;
    private final ReconciliationResultRepository reconciliationRepository;

    public ReconciliationController(ReconciliationService reconciliationService,
                                  ReconciliationResultRepository reconciliationRepository) {
        this.reconciliationService = reconciliationService;
        this.reconciliationRepository = reconciliationRepository;
    }

    @PostMapping("/execute")
    public ResponseEntity<?> executeReconciliation() {
        try {
            reconciliationService.reconcileAllAccounts();
            return ResponseEntity.ok(new ExecutionResponse("Reconciliation completed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse("Reconciliation failed: " + e.getMessage()));
        }
    }

    @GetMapping("/results")
    public ResponseEntity<Page<ReconciliationResultDTO>> getReconciliationResults(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ReconciliationResult> results = reconciliationRepository.findAll(pageable);
        return ResponseEntity.ok(results.map(r -> toDTO(r)));
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<ReconciliationResultDTO> getReconciliationDetail(@PathVariable UUID id) {
        return reconciliationRepository.findById(id)
            .map(r -> ResponseEntity.ok(toDTO(r)))
            .orElse(ResponseEntity.notFound().build());
    }

    private ReconciliationResultDTO toDTO(ReconciliationResult result) {
        return new ReconciliationResultDTO(
            result.getId(),
            result.getAccountId(),
            result.getInternalTransactionId(),
            result.getExternalTransactionId(),
            result.getStatus(),
            result.getExplanation(),
            result.getDiscrepancyAmount(),
            result.getDiscrepancyCurrency(),
            result.getDateDifference(),
            result.getCreatedAt(),
            result.getResolvedAt()
        );
    }

    public static class ExecutionResponse {
        public String message;
        public ExecutionResponse(String message) { this.message = message; }
    }

    public static class ErrorResponse {
        public String error;
        public ErrorResponse(String error) { this.error = error; }
    }
}
