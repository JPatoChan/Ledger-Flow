/**
 * TanStack Query hooks for all API endpoints
 * Provides type-safe, cached data fetching with built-in error handling
 */
import { useQuery, useMutation, useQueryClient, } from '@tanstack/react-query';
import { api } from '@/api/client';
// ============================================================================
// QUERY KEY FACTORY (for consistent cache keys)
// ============================================================================
export const queryKeys = {
    // Transactions
    transactions: {
        all: ['transactions'],
        internal: (params) => [
            'transactions',
            'internal',
            params,
        ],
        external: (params) => [
            'transactions',
            'external',
            params,
        ],
    },
    // Reconciliation
    reconciliation: {
        all: ['reconciliation'],
        results: (params) => [
            'reconciliation',
            'results',
            params,
        ],
        detail: (id) => ['reconciliation', 'detail', id],
    },
    // Anomalies
    anomalies: {
        all: ['anomalies'],
        list: (params) => [
            'anomalies',
            'list',
            params,
        ],
        detail: (id) => ['anomalies', 'detail', id],
    },
    // Reports
    reports: {
        all: ['reports'],
        summary: ['reports', 'summary'],
        reconciliation: ['reports', 'reconciliation'],
        anomalies: ['reports', 'anomalies'],
        volumeOverTime: ['reports', 'volumeOverTime'],
        discrepancies: ['reports', 'discrepancies'],
        rejectedRecords: ['reports', 'rejectedRecords'],
    },
    // Batch
    batch: {
        all: ['batch'],
        stats: ['batch', 'stats'],
        jobStatus: (jobId) => ['batch', 'jobStatus', jobId],
    },
    // Generator
    generator: {
        all: ['generator'],
    },
};
// ============================================================================
// TRANSACTION HOOKS
// ============================================================================
export function useInternalTransactions(params, options) {
    return useQuery({
        queryKey: queryKeys.transactions.internal(params),
        queryFn: () => api.transactions.getInternalTransactions(params),
        staleTime: 1000 * 60 * 5, // 5 minutes
        gcTime: 1000 * 60 * 10, // 10 minutes
        ...options,
    });
}
export function useExternalTransactions(params, options) {
    return useQuery({
        queryKey: queryKeys.transactions.external(params),
        queryFn: () => api.transactions.getExternalTransactions(params),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
// ============================================================================
// RECONCILIATION HOOKS
// ============================================================================
export function useReconciliationResults(params, options) {
    return useQuery({
        queryKey: queryKeys.reconciliation.results(params),
        queryFn: () => api.reconciliation.getResults(params),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useReconciliationDetail(id, options) {
    return useQuery({
        queryKey: queryKeys.reconciliation.detail(id),
        queryFn: () => api.reconciliation.getResultById(id),
        enabled: !!id,
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useExecuteReconciliation() {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: () => api.reconciliation.executeReconciliation(),
        onSuccess: () => {
            // Invalidate relevant queries
            queryClient.invalidateQueries({
                queryKey: queryKeys.reconciliation.all,
            });
            queryClient.invalidateQueries({
                queryKey: queryKeys.reports.all,
            });
        },
    });
}
// ============================================================================
// ANOMALY HOOKS
// ============================================================================
export function useAnomalies(params, options) {
    return useQuery({
        queryKey: queryKeys.anomalies.list(params),
        queryFn: () => api.anomalies.getAnomalies(params),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useAnomalyDetail(id, options) {
    return useQuery({
        queryKey: queryKeys.anomalies.detail(id),
        queryFn: () => api.anomalies.getAnomalyById(id),
        enabled: !!id,
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useDetectAnomalies() {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: () => api.anomalies.detectAnomalies(),
        onSuccess: () => {
            queryClient.invalidateQueries({
                queryKey: queryKeys.anomalies.all,
            });
            queryClient.invalidateQueries({
                queryKey: queryKeys.reports.all,
            });
        },
    });
}
// ============================================================================
// REPORT HOOKS
// ============================================================================
export function useSummaryReport(options) {
    return useQuery({
        queryKey: queryKeys.reports.summary,
        queryFn: () => api.reports.getSummaryReport(),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useReconciliationReport(options) {
    return useQuery({
        queryKey: queryKeys.reports.reconciliation,
        queryFn: () => api.reports.getReconciliationReport(),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useAnomalyReport(options) {
    return useQuery({
        queryKey: queryKeys.reports.anomalies,
        queryFn: () => api.reports.getAnomalyReport(),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useVolumeOverTime(options) {
    return useQuery({
        queryKey: queryKeys.reports.volumeOverTime,
        queryFn: () => api.reports.getVolumeOverTime(),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useDiscrepancySummary(options) {
    return useQuery({
        queryKey: queryKeys.reports.discrepancies,
        queryFn: () => api.reports.getDiscrepancySummary(),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
export function useRejectedRecordSummary(options) {
    return useQuery({
        queryKey: queryKeys.reports.rejectedRecords,
        queryFn: () => api.reports.getRejectedRecordSummary(),
        staleTime: 1000 * 60 * 5,
        gcTime: 1000 * 60 * 10,
        ...options,
    });
}
// ============================================================================
// BATCH HOOKS
// ============================================================================
export function useBatchStats(options) {
    return useQuery({
        queryKey: queryKeys.batch.stats,
        queryFn: () => api.batch.getStats(),
        staleTime: 1000 * 60 * 1, // 1 minute (more frequent updates for batch status)
        gcTime: 1000 * 60 * 5,
        ...options,
    });
}
export function useJobStatus(jobId, options) {
    return useQuery({
        queryKey: queryKeys.batch.jobStatus(jobId),
        queryFn: () => api.batch.getJobStatus(jobId),
        enabled: !!jobId,
        staleTime: 1000 * 30, // 30 seconds
        gcTime: 1000 * 60,
        ...options,
    });
}
export function useIngestTransactions() {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: () => api.batch.ingestTransactions(),
        onSuccess: () => {
            queryClient.invalidateQueries({
                queryKey: queryKeys.transactions.all,
            });
            queryClient.invalidateQueries({
                queryKey: queryKeys.batch.all,
            });
            queryClient.invalidateQueries({
                queryKey: queryKeys.reports.all,
            });
        },
    });
}
// ============================================================================
// GENERATOR HOOKS
// ============================================================================
export function useGenerateDataset() {
    return useMutation({
        mutationFn: (p) => api.generator.createDataset(p),
    });
}
//# sourceMappingURL=hooks.js.map