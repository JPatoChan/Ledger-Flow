package com.ledgerflow.reporting;

import java.util.*;

public class ReportingDTO {
    public static class SummaryReport {
        public long totalTransactions;
        public long totalInternalTransactions;
        public long totalExternalTransactions;
        public long totalRejectedRecords;
        public Map<String, Long> transactionCountByType = new HashMap<>();
        public Map<String, Object> transactionTotalsByCurrency = new HashMap<>();
        
        public SummaryReport(long totalTransactions, long internalTxns, long externalTxns, long rejectedRecords) {
            this.totalTransactions = totalTransactions;
            this.totalInternalTransactions = internalTxns;
            this.totalExternalTransactions = externalTxns;
            this.totalRejectedRecords = rejectedRecords;
        }
    }

    public static class ReconciliationReport {
        public long totalReconciliations;
        public long matchedCount;
        public long unmatchedCount;
        public double successRate;
        public Map<String, Long> countByStatus = new HashMap<>();
        public long amountMismatchCount;
        public long currencyMismatchCount;
        public long dateMismatchCount;
        public long missingExternalCount;
        public long missingInternalCount;
        
        public ReconciliationReport(long total, long matched) {
            this.totalReconciliations = total;
            this.matchedCount = matched;
            this.unmatchedCount = total - matched;
            this.successRate = total > 0 ? (double) matched / total * 100 : 0;
        }
    }

    public static class AnomalyReport {
        public long totalAnomalies;
        public Map<String, Long> countBySeverity = new HashMap<>();
        public Map<String, Long> countByRule = new HashMap<>();
        
        public AnomalyReport(long total) {
            this.totalAnomalies = total;
        }
    }

    public static class TransactionVolume {
        public String date;
        public long count;
        public String totalAmount;
        
        public TransactionVolume(String date, long count, String totalAmount) {
            this.date = date;
            this.count = count;
            this.totalAmount = totalAmount;
        }
    }

    public static class BatchExecutionStats {
        public String jobName;
        public long recordsProcessed;
        public long recordsSkipped;
        public long recordsFailed;
        public long executionDurationMs;
        public String status;
        public String executionTime;
        
        public BatchExecutionStats(String jobName, long processed, long skipped, long failed, 
                                   long durationMs, String status, String executionTime) {
            this.jobName = jobName;
            this.recordsProcessed = processed;
            this.recordsSkipped = skipped;
            this.recordsFailed = failed;
            this.executionDurationMs = durationMs;
            this.status = status;
            this.executionTime = executionTime;
        }
    }

    public static class RejectedRecordSummary {
        public long totalRejected;
        public Map<String, Long> countByReason = new HashMap<>();
    }

    public static class DiscrepancySummary {
        public Map<String, Object> totalDiscrepanciesByCurrency = new HashMap<>();
        public long recordsWithDiscrepancies;
    }
}
