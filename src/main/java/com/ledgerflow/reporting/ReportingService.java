package com.ledgerflow.reporting;

import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import com.ledgerflow.transaction.RejectedTransactionRepository;
import com.ledgerflow.reconciliation.ReconciliationResultRepository;
import com.ledgerflow.reconciliation.ReconciliationStatus;
import com.ledgerflow.anomaly.AnomalyRecordRepository;
import com.ledgerflow.anomaly.AnomalySeverity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportingService {
    private final InternalTransactionRepository internalRepository;
    private final ExternalTransactionRepository externalRepository;
    private final RejectedTransactionRepository rejectedRepository;
    private final ReconciliationResultRepository reconciliationRepository;
    private final AnomalyRecordRepository anomalyRepository;

    public ReportingService(InternalTransactionRepository internalRepository,
                           ExternalTransactionRepository externalRepository,
                           RejectedTransactionRepository rejectedRepository,
                           ReconciliationResultRepository reconciliationRepository,
                           AnomalyRecordRepository anomalyRepository) {
        this.internalRepository = internalRepository;
        this.externalRepository = externalRepository;
        this.rejectedRepository = rejectedRepository;
        this.reconciliationRepository = reconciliationRepository;
        this.anomalyRepository = anomalyRepository;
    }

    public ReportingDTO.SummaryReport generateSummaryReport() {
        long internalCount = internalRepository.count();
        long externalCount = externalRepository.count();
        long rejectedCount = rejectedRepository.count();
        
        var report = new ReportingDTO.SummaryReport(internalCount + externalCount, internalCount, 
                                                     externalCount, rejectedCount);
        
        var internalTxns = internalRepository.findAll();
        var txnsByType = internalTxns.stream()
            .collect(Collectors.groupingBy(t -> t.getTransactionType(), Collectors.counting()));
        report.transactionCountByType.putAll(txnsByType);
        
        var totalsByCurrency = internalTxns.stream()
            .collect(Collectors.groupingBy(t -> t.getCurrencyCode(),
                Collectors.reducing(BigDecimal.ZERO, t -> t.getAmount(), BigDecimal::add)));
        for (var entry : totalsByCurrency.entrySet()) {
            report.transactionTotalsByCurrency.put(entry.getKey(), entry.getValue().setScale(2));
        }
        
        return report;
    }

    public ReportingDTO.ReconciliationReport generateReconciliationReport() {
        long total = reconciliationRepository.count();
        long matched = reconciliationRepository.countByStatus(ReconciliationStatus.MATCHED);
        
        var report = new ReportingDTO.ReconciliationReport(total, matched);
        
        for (var status : ReconciliationStatus.values()) {
            long count = reconciliationRepository.countByStatus(status);
            report.countByStatus.put(status.name(), count);
        }
        
        report.amountMismatchCount = reconciliationRepository.countByStatus(ReconciliationStatus.AMOUNT_MISMATCH);
        report.currencyMismatchCount = reconciliationRepository.countByStatus(ReconciliationStatus.CURRENCY_MISMATCH);
        report.dateMismatchCount = reconciliationRepository.countByStatus(ReconciliationStatus.DATE_MISMATCH);
        report.missingExternalCount = reconciliationRepository.countByStatus(ReconciliationStatus.MISSING_EXTERNAL);
        report.missingInternalCount = reconciliationRepository.countByStatus(ReconciliationStatus.MISSING_INTERNAL);
        
        return report;
    }

    public ReportingDTO.AnomalyReport generateAnomalyReport() {
        long total = anomalyRepository.count();
        var report = new ReportingDTO.AnomalyReport(total);
        
        for (var severity : AnomalySeverity.values()) {
            long count = anomalyRepository.countBySeverity(severity);
            report.countBySeverity.put(severity.name(), count);
        }
        
        var anomalies = anomalyRepository.findAll();
        var countByRule = anomalies.stream()
            .collect(Collectors.groupingBy(a -> a.getRuleId(), Collectors.counting()));
        report.countByRule.putAll(countByRule);
        
        return report;
    }

    public List<ReportingDTO.TransactionVolume> generateTransactionVolumeOverTime() {
        var internalTxns = internalRepository.findAll();
        return internalTxns.stream()
            .collect(Collectors.groupingBy(t -> t.getPostingDate(),
                Collectors.collectingAndThen(Collectors.toList(), txns -> {
                    long total = txns.stream()
                        .map(t -> t.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .longValue();
                    return new ReportingDTO.TransactionVolume(
                        txns.get(0).getPostingDate().toString(),
                        (long) txns.size(),
                        String.valueOf(total)
                    );
                })))
            .values()
            .stream()
            .sorted(Comparator.comparing(v -> v.date))
            .collect(Collectors.toList());
    }

    public ReportingDTO.DiscrepancySummary generateDiscrepancySummary() {
        var summary = new ReportingDTO.DiscrepancySummary();
        
        var reconResults = reconciliationRepository.findAll().stream()
            .filter(r -> r.getDiscrepancyAmount() != null)
            .collect(Collectors.toList());
        
        summary.recordsWithDiscrepancies = reconResults.size();
        
        var discrepanciesByCurrency = reconResults.stream()
            .collect(Collectors.groupingBy(r -> r.getDiscrepancyCurrency(),
                Collectors.reducing(BigDecimal.ZERO, r -> r.getDiscrepancyAmount(), BigDecimal::add)));
        
        for (var entry : discrepanciesByCurrency.entrySet()) {
            summary.totalDiscrepanciesByCurrency.put(entry.getKey(), entry.getValue().setScale(2));
        }
        
        return summary;
    }

    public ReportingDTO.RejectedRecordSummary generateRejectedRecordSummary() {
        var summary = new ReportingDTO.RejectedRecordSummary();
        summary.totalRejected = rejectedRepository.count();
        
        var rejected = rejectedRepository.findAll();
        var countByReason = rejected.stream()
            .collect(Collectors.groupingBy(r -> r.getRejectionReason(), Collectors.counting()));
        summary.countByReason.putAll(countByReason);
        
        return summary;
    }
}
