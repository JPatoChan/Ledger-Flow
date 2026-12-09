package com.ledgerflow.web;

import com.ledgerflow.anomaly.AnomalyDetectionService;
import com.ledgerflow.anomaly.AnomalyRecord;
import com.ledgerflow.anomaly.AnomalyRecordRepository;
import com.ledgerflow.web.dto.AnomalyRecordDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/anomalies")
public class AnomalyDetectionController {
    private final AnomalyDetectionService detectionService;
    private final AnomalyRecordRepository anomalyRepository;

    public AnomalyDetectionController(AnomalyDetectionService detectionService,
                                     AnomalyRecordRepository anomalyRepository) {
        this.detectionService = detectionService;
        this.anomalyRepository = anomalyRepository;
    }

    @PostMapping("/detect")
    public ResponseEntity<?> detectAnomalies() {
        try {
            detectionService.detectAnomalies();
            return ResponseEntity.ok(new ExecutionResponse("Anomaly detection completed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse("Anomaly detection failed: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<Page<AnomalyRecordDTO>> getAnomalies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AnomalyRecord> anomalies = anomalyRepository.findAll(pageable);
        return ResponseEntity.ok(anomalies.map(a -> toDTO(a)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnomalyRecordDTO> getAnomalyDetail(@PathVariable UUID id) {
        return anomalyRepository.findById(id)
            .map(a -> ResponseEntity.ok(toDTO(a)))
            .orElse(ResponseEntity.notFound().build());
    }

    private AnomalyRecordDTO toDTO(AnomalyRecord anomaly) {
        return new AnomalyRecordDTO(
            anomaly.getId(),
            anomaly.getTransactionId(),
            anomaly.getRuleId(),
            anomaly.getSeverity().name(),
            anomaly.getExplanation(),
            anomaly.getCreatedAt()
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
