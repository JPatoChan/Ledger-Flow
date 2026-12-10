/**
 * TanStack Query hooks for all API endpoints
 * Provides type-safe, cached data fetching with built-in error handling
 */
import { UseQueryOptions } from '@tanstack/react-query';
import { ApiClientError } from '@/api/client';
export declare const queryKeys: {
    transactions: {
        all: readonly ["transactions"];
        internal: (params?: Record<string, unknown>) => readonly ["transactions", "internal", Record<string, unknown> | undefined];
        external: (params?: Record<string, unknown>) => readonly ["transactions", "external", Record<string, unknown> | undefined];
    };
    reconciliation: {
        all: readonly ["reconciliation"];
        results: (params?: Record<string, unknown>) => readonly ["reconciliation", "results", Record<string, unknown> | undefined];
        detail: (id: string) => readonly ["reconciliation", "detail", string];
    };
    anomalies: {
        all: readonly ["anomalies"];
        list: (params?: Record<string, unknown>) => readonly ["anomalies", "list", Record<string, unknown> | undefined];
        detail: (id: string) => readonly ["anomalies", "detail", string];
    };
    reports: {
        all: readonly ["reports"];
        summary: readonly ["reports", "summary"];
        reconciliation: readonly ["reports", "reconciliation"];
        anomalies: readonly ["reports", "anomalies"];
        volumeOverTime: readonly ["reports", "volumeOverTime"];
        discrepancies: readonly ["reports", "discrepancies"];
        rejectedRecords: readonly ["reports", "rejectedRecords"];
    };
    batch: {
        all: readonly ["batch"];
        stats: readonly ["batch", "stats"];
        jobStatus: (jobId: string) => readonly ["batch", "jobStatus", string];
    };
    generator: {
        all: readonly ["generator"];
    };
};
export declare function useInternalTransactions(params?: {
    accountId?: string;
    page?: number;
    size?: number;
}, options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useExternalTransactions(params?: {
    accountId?: string;
    page?: number;
    size?: number;
}, options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useReconciliationResults(params?: {
    page?: number;
    size?: number;
}, options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useReconciliationDetail(id: string, options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useExecuteReconciliation(): import("@tanstack/react-query").UseMutationResult<unknown, ApiClientError, void, unknown>;
export declare function useAnomalies(params?: {
    page?: number;
    size?: number;
}, options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useAnomalyDetail(id: string, options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useDetectAnomalies(): import("@tanstack/react-query").UseMutationResult<unknown, ApiClientError, void, unknown>;
export declare function useSummaryReport(options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useReconciliationReport(options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useAnomalyReport(options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useVolumeOverTime(options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useDiscrepancySummary(options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useRejectedRecordSummary(options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useBatchStats(options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useJobStatus(jobId: string, options?: UseQueryOptions<unknown, ApiClientError>): import("@tanstack/react-query").UseQueryResult<unknown, ApiClientError>;
export declare function useIngestTransactions(): import("@tanstack/react-query").UseMutationResult<unknown, ApiClientError, void, unknown>;
export declare function useGenerateDataset(): import("@tanstack/react-query").UseMutationResult<unknown, ApiClientError, {
    size?: number;
    seed?: number;
}, unknown>;
//# sourceMappingURL=hooks.d.ts.map