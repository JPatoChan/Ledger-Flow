package com.ledgerflow.anomaly;

import com.ledgerflow.transaction.InternalTransaction;
import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.reconciliation.ReconciliationResultRepository;
import com.ledgerflow.reconciliation.ReconciliationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AnomalyDetectionService {
    private final InternalTransactionRepository transactionRepository;
    private final AnomalyRecordRepository anomalyRepository;
    private final ReconciliationResultRepository reconciliationRepository;
    
    private final BigDecimal largeTransactionThreshold;
    private final int frequencyThreshold;

    public AnomalyDetectionService(InternalTransactionRepository transactionRepository,
                                  AnomalyRecordRepository anomalyRepository,
                                  ReconciliationResultRepository reconciliationRepository) {
        this.transactionRepository = transactionRepository;
        this.anomalyRepository = anomalyRepository;
        this.reconciliationRepository = reconciliationRepository;
        this.largeTransactionThreshold = BigDecimal.valueOf(10000);
        this.frequencyThreshold = 20;
    }

    public void detectAnomalies() {
        var transactions = transactionRepository.findAll();
        
        detectLargeTransactions(transactions);
        detectDuplicateReferences(transactions);
        detectUnusualFrequency(transactions);
        detectReconciliationDiscrepancies(transactions);
        detectInvalidAmounts(transactions);
    }

    private void detectLargeTransactions(List<InternalTransaction> transactions) {
        for (var txn : transactions) {
            if (txn.getAmount().abs().compareTo(largeTransactionThreshold) > 0) {
                String explanation = String.format("Transaction amount %s exceeds threshold of %s",
                    txn.getAmount(), largeTransactionThreshold);
                createAnomalyIfNotExists(txn.getId(), "LARGE_TRANSACTION", AnomalySeverity.HIGH, explanation);
            }
        }
    }

    private void detectDuplicateReferences(List<InternalTransaction> transactions) {
        var refCounts = transactions.stream()
            .collect(Collectors.groupingBy(t -> t.getBusinessRef(), Collectors.counting()));
        
        for (var txn : transactions) {
            if (refCounts.get(txn.getBusinessRef()) > 1) {
                String explanation = String.format("Duplicate reference detected: %s appears %d times",
                    txn.getBusinessRef(), refCounts.get(txn.getBusinessRef()));
                createAnomalyIfNotExists(txn.getId(), "DUPLICATE_REFERENCE", AnomalySeverity.MEDIUM, explanation);
            }
        }
    }

    private void detectUnusualFrequency(List<InternalTransaction> transactions) {
        var txnsByDate = transactions.stream()
            .collect(Collectors.groupingBy(InternalTransaction::getPostingDate, Collectors.counting()));
        
        for (var entry : txnsByDate.entrySet()) {
            if (entry.getValue() > frequencyThreshold) {
                for (var txn : transactions) {
                    if (txn.getPostingDate().equals(entry.getKey())) {
                        String explanation = String.format(
                            "Unusual frequency: %d transactions on %s (threshold: %d)",
                            entry.getValue(), entry.getKey(), frequencyThreshold);
                        createAnomalyIfNotExists(txn.getId(), "UNUSUAL_FREQUENCY", 
                            AnomalySeverity.LOW, explanation);
                    }
                }
            }
        }
    }

    private void detectReconciliationDiscrepancies(List<InternalTransaction> transactions) {
        for (var txn : transactions) {
            var reconResults = reconciliationRepository.findAll().stream()
                .filter(r -> r.getInternalTransactionId() != null && 
                           r.getInternalTransactionId().equals(txn.getId()))
                .collect(Collectors.toList());
            
            for (var recon : reconResults) {
                if (recon.getStatus() == ReconciliationStatus.AMOUNT_MISMATCH ||
                    recon.getStatus() == ReconciliationStatus.CURRENCY_MISMATCH ||
                    recon.getStatus() == ReconciliationStatus.DATE_MISMATCH) {
                    String explanation = String.format(
                        "Reconciliation discrepancy: %s - %s",
                        recon.getStatus(), recon.getExplanation());
                    createAnomalyIfNotExists(txn.getId(), "RECONCILIATION_MISMATCH", 
                        AnomalySeverity.MEDIUM, explanation);
                }
            }
        }
    }

    private void detectInvalidAmounts(List<InternalTransaction> transactions) {
        for (var txn : transactions) {
            if (txn.getAmount().scale() > 2 || (txn.getAmount().compareTo(BigDecimal.ZERO) == 0)) {
                String explanation = String.format(
                    "Invalid amount: %s (scale: %d, value: %s)",
                    txn.getAmount(), txn.getAmount().scale(),
                    txn.getAmount().compareTo(BigDecimal.ZERO) == 0 ? "zero" : "exceeds 2 decimal places");
                createAnomalyIfNotExists(txn.getId(), "INVALID_AMOUNT", AnomalySeverity.HIGH, explanation);
            }
        }
    }

    private void createAnomalyIfNotExists(UUID transactionId, String ruleId, AnomalySeverity severity, String explanation) {
        if (!anomalyRepository.existsByTransactionIdAndRuleId(transactionId, ruleId)) {
            var anomaly = new AnomalyRecord(transactionId, ruleId, severity, explanation);
            anomalyRepository.save(anomaly);
        }
    }
}
