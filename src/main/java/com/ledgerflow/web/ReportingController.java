package com.ledgerflow.web;

import com.ledgerflow.reporting.ReportingService;
import com.ledgerflow.reporting.ReportingDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {
    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ReportingDTO.SummaryReport> getSummaryReport() {
        return ResponseEntity.ok(reportingService.generateSummaryReport());
    }

    @GetMapping("/reconciliation")
    public ResponseEntity<ReportingDTO.ReconciliationReport> getReconciliationReport() {
        return ResponseEntity.ok(reportingService.generateReconciliationReport());
    }

    @GetMapping("/anomalies")
    public ResponseEntity<ReportingDTO.AnomalyReport> getAnomalyReport() {
        return ResponseEntity.ok(reportingService.generateAnomalyReport());
    }

    @GetMapping("/volume-over-time")
    public ResponseEntity<?> getVolumeOverTime() {
        return ResponseEntity.ok(reportingService.generateTransactionVolumeOverTime());
    }

    @GetMapping("/discrepancies")
    public ResponseEntity<ReportingDTO.DiscrepancySummary> getDiscrepancySummary() {
        return ResponseEntity.ok(reportingService.generateDiscrepancySummary());
    }

    @GetMapping("/rejected-records")
    public ResponseEntity<ReportingDTO.RejectedRecordSummary> getRejectedRecordSummary() {
        return ResponseEntity.ok(reportingService.generateRejectedRecordSummary());
    }
}
