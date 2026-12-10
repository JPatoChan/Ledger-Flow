/**
 * Centralized Axios API client with interceptors, error handling, and type safety
 */
import { AxiosInstance, AxiosResponse } from 'axios';
export declare class ApiClientError extends Error {
    code: string;
    statusCode?: number | undefined;
    response?: unknown | undefined;
    constructor(code: string, message: string, statusCode?: number | undefined, response?: unknown | undefined);
}
export declare const apiClient: AxiosInstance;
/**
 * Wraps an API call and normalizes errors
 */
export declare function executeApiCall<T>(fn: () => Promise<AxiosResponse<T>>): Promise<T>;
/**
 * Utility to construct query parameters, filtering out null/undefined values
 */
export declare function buildQueryParams(params: Record<string, unknown>): Record<string, unknown>;
/**
 * Extract page info from paginated response
 */
export declare function getPageInfo(response: AxiosResponse<unknown>): {
    page: number;
    pageSize: number;
    totalPages: number;
    totalElements: number;
};
export declare const api: {
    /**
     * Transaction endpoints
     */
    transactions: {
        getInternalTransactions(params?: {
            accountId?: string;
            page?: number;
            size?: number;
        }): Promise<any>;
        getExternalTransactions(params?: {
            accountId?: string;
            page?: number;
            size?: number;
        }): Promise<any>;
    };
    /**
     * Reconciliation endpoints
     */
    reconciliation: {
        executeReconciliation(): Promise<any>;
        getResults(params?: {
            page?: number;
            size?: number;
        }): Promise<any>;
        getResultById(id: string): Promise<any>;
    };
    /**
     * Anomaly detection endpoints
     */
    anomalies: {
        detectAnomalies(): Promise<any>;
        getAnomalies(params?: {
            page?: number;
            size?: number;
        }): Promise<any>;
        getAnomalyById(id: string): Promise<any>;
    };
    /**
     * Reporting endpoints
     */
    reports: {
        getSummaryReport(): Promise<any>;
        getReconciliationReport(): Promise<any>;
        getAnomalyReport(): Promise<any>;
        getVolumeOverTime(): Promise<any>;
        getDiscrepancySummary(): Promise<any>;
        getRejectedRecordSummary(): Promise<any>;
    };
    /**
     * Batch operations endpoints
     */
    batch: {
        ingestTransactions(): Promise<any>;
        getStats(): Promise<any>;
        getJobStatus(jobId: string): Promise<any>;
    };
    /**
     * Data generation endpoints
     */
    generator: {
        createDataset(params?: {
            size?: number;
            seed?: number;
        }): Promise<any>;
    };
};
export type ApiClient = typeof api;
//# sourceMappingURL=client.d.ts.map