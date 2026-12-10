/**
 * TanStack Query hooks for all API endpoints
 * Provides type-safe, cached data fetching with built-in error handling
 */

import {
  useQuery,
  useMutation,
  useQueryClient,
  UseQueryOptions,
} from '@tanstack/react-query';
import { api, ApiClientError } from '@/api/client';

// ============================================================================
// QUERY KEY FACTORY (for consistent cache keys)
// ============================================================================

export const queryKeys = {
  // Transactions
  transactions: {
    all: ['transactions'] as const,
    internal: (params?: Record<string, unknown>) => [
      'transactions',
      'internal',
      params,
    ] as const,
    external: (params?: Record<string, unknown>) => [
      'transactions',
      'external',
      params,
    ] as const,
  },

  // Reconciliation
  reconciliation: {
    all: ['reconciliation'] as const,
    results: (params?: Record<string, unknown>) => [
      'reconciliation',
      'results',
      params,
    ] as const,
    detail: (id: string) => ['reconciliation', 'detail', id] as const,
  },

  // Anomalies
  anomalies: {
    all: ['anomalies'] as const,
    list: (params?: Record<string, unknown>) => [
      'anomalies',
      'list',
      params,
    ] as const,
    detail: (id: string) => ['anomalies', 'detail', id] as const,
  },

  // Reports
  reports: {
    all: ['reports'] as const,
    summary: ['reports', 'summary'] as const,
    reconciliation: ['reports', 'reconciliation'] as const,
    anomalies: ['reports', 'anomalies'] as const,
    volumeOverTime: ['reports', 'volumeOverTime'] as const,
    discrepancies: ['reports', 'discrepancies'] as const,
    rejectedRecords: ['reports', 'rejectedRecords'] as const,
  },

  // Batch
  batch: {
    all: ['batch'] as const,
    stats: ['batch', 'stats'] as const,
    jobStatus: (jobId: string) => ['batch', 'jobStatus', jobId] as const,
  },

  // Generator
  generator: {
    all: ['generator'] as const,
  },
};

// ============================================================================
// TRANSACTION HOOKS
// ============================================================================

export function useInternalTransactions(
  params?: { accountId?: string; page?: number; size?: number },
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.transactions.internal(params),
    queryFn: () => api.transactions.getInternalTransactions(params),
    staleTime: 1000 * 60 * 5, // 5 minutes
    gcTime: 1000 * 60 * 10, // 10 minutes
    ...options,
  });
}

export function useExternalTransactions(
  params?: { accountId?: string; page?: number; size?: number },
  options?: UseQueryOptions<unknown, ApiClientError>
) {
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

export function useReconciliationResults(
  params?: { page?: number; size?: number },
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.reconciliation.results(params),
    queryFn: () => api.reconciliation.getResults(params),
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
    ...options,
  });
}

export function useReconciliationDetail(
  id: string,
  options?: UseQueryOptions<unknown, ApiClientError>
) {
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
  return useMutation<unknown, ApiClientError, void, unknown>({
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

export function useAnomalies(
  params?: { page?: number; size?: number },
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.anomalies.list(params),
    queryFn: () => api.anomalies.getAnomalies(params),
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
    ...options,
  });
}

export function useAnomalyDetail(
  id: string,
  options?: UseQueryOptions<unknown, ApiClientError>
) {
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
  return useMutation<unknown, ApiClientError, void, unknown>({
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

export function useSummaryReport(
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.reports.summary,
    queryFn: () => api.reports.getSummaryReport(),
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
    ...options,
  });
}

export function useReconciliationReport(
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.reports.reconciliation,
    queryFn: () => api.reports.getReconciliationReport(),
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
    ...options,
  });
}

export function useAnomalyReport(
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.reports.anomalies,
    queryFn: () => api.reports.getAnomalyReport(),
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
    ...options,
  });
}

export function useVolumeOverTime(
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.reports.volumeOverTime,
    queryFn: () => api.reports.getVolumeOverTime(),
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
    ...options,
  });
}

export function useDiscrepancySummary(
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.reports.discrepancies,
    queryFn: () => api.reports.getDiscrepancySummary(),
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
    ...options,
  });
}

export function useRejectedRecordSummary(
  options?: UseQueryOptions<unknown, ApiClientError>
) {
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

export function useBatchStats(
  options?: UseQueryOptions<unknown, ApiClientError>
) {
  return useQuery({
    queryKey: queryKeys.batch.stats,
    queryFn: () => api.batch.getStats(),
    staleTime: 1000 * 60 * 1, // 1 minute (more frequent updates for batch status)
    gcTime: 1000 * 60 * 5,
    ...options,
  });
}

export function useJobStatus(
  jobId: string,
  options?: UseQueryOptions<unknown, ApiClientError>
) {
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
  return useMutation<unknown, ApiClientError, void, unknown>({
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
  return useMutation<unknown, ApiClientError, { size?: number; seed?: number }, unknown>({
    mutationFn: (p) =>
      api.generator.createDataset(p),
  });
}
