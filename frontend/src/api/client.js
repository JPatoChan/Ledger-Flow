/**
 * Centralized Axios API client with interceptors, error handling, and type safety
 */
import axios, { AxiosError, } from 'axios';
import { getEnvVariable } from '@/env';
// ============================================================================
// API CLIENT CONFIGURATION
// ============================================================================
const API_BASE_URL = getEnvVariable('VITE_API_URL');
const REQUEST_TIMEOUT = 30000; // 30 seconds
const RETRY_ATTEMPTS = 3;
const RETRY_DELAY = 1000; // 1 second
// ============================================================================
// ERROR HANDLING
// ============================================================================
export class ApiClientError extends Error {
    constructor(code, message, statusCode, response) {
        super(message);
        Object.defineProperty(this, "code", {
            enumerable: true,
            configurable: true,
            writable: true,
            value: code
        });
        Object.defineProperty(this, "statusCode", {
            enumerable: true,
            configurable: true,
            writable: true,
            value: statusCode
        });
        Object.defineProperty(this, "response", {
            enumerable: true,
            configurable: true,
            writable: true,
            value: response
        });
        this.name = 'ApiClientError';
    }
}
function normalizeError(error) {
    if (error instanceof AxiosError) {
        // Handle server error response
        if (error.response?.data) {
            const data = error.response.data;
            return {
                code: data.code || error.code || 'UNKNOWN_ERROR',
                message: data.message || error.message || 'An error occurred',
                statusCode: error.response.status,
                path: error.config?.url,
            };
        }
        // Handle request but no response (network error)
        if (error.request && !error.response) {
            return {
                code: 'NETWORK_ERROR',
                message: 'Network request failed. Please check your connection.',
                statusCode: undefined,
            };
        }
        // Handle error in request setup
        return {
            code: error.code || 'REQUEST_ERROR',
            message: error.message || 'Request failed',
            statusCode: error.status,
        };
    }
    // Handle other error types
    if (error instanceof Error) {
        return {
            code: 'UNKNOWN_ERROR',
            message: error.message || 'An unexpected error occurred',
        };
    }
    return {
        code: 'UNKNOWN_ERROR',
        message: 'An unexpected error occurred',
    };
}
// ============================================================================
// AXIOS INSTANCE CREATION
// ============================================================================
function createApiClient() {
    const instance = axios.create({
        baseURL: API_BASE_URL,
        timeout: REQUEST_TIMEOUT,
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
        },
    });
    // ========================================================================
    // REQUEST INTERCEPTOR
    // ========================================================================
    instance.interceptors.request.use((config) => {
        // Add trace ID for debugging
        config.headers['X-Request-ID'] = generateRequestId();
        // Log requests in development
        if (import.meta.env.DEV) {
            console.debug(`[API] ${config.method?.toUpperCase()} ${config.url}`, {
                params: config.params,
                data: config.data,
            });
        }
        return config;
    }, (error) => {
        return Promise.reject(error);
    });
    // ========================================================================
    // RESPONSE INTERCEPTOR
    // ========================================================================
    instance.interceptors.response.use((response) => {
        // Log successful responses in development
        if (import.meta.env.DEV) {
            console.debug(`[API] Response ${response.status}`, {
                url: response.config.url,
                data: response.data,
            });
        }
        return response;
    }, async (error) => {
        const config = error.config;
        if (!config) {
            return Promise.reject(normalizeError(error));
        }
        // Don't retry mutations (POST, PUT, DELETE, PATCH)
        const isIdempotent = ['GET', 'HEAD', 'OPTIONS'].includes(config.method?.toUpperCase() || '');
        // Retry logic for safe, idempotent requests
        if (isIdempotent && error.response?.status === 503) {
            const retryCount = config._retryCount || 0;
            if (retryCount < RETRY_ATTEMPTS) {
                config._retryCount = retryCount + 1;
                // Exponential backoff
                const delay = RETRY_DELAY * Math.pow(2, retryCount);
                if (import.meta.env.DEV) {
                    console.warn(`[API] Retrying ${config.url} (attempt ${retryCount + 1})`);
                }
                await new Promise((resolve) => setTimeout(resolve, delay));
                return instance(config);
            }
        }
        return Promise.reject(normalizeError(error));
    });
    return instance;
}
// ============================================================================
// API CLIENT INSTANCE
// ============================================================================
export const apiClient = createApiClient();
// ============================================================================
// UTILITY FUNCTIONS
// ============================================================================
function generateRequestId() {
    return `${Date.now()}-${Math.random().toString(36).substring(2, 9)}`;
}
/**
 * Wraps an API call and normalizes errors
 */
export async function executeApiCall(fn) {
    try {
        const response = await fn();
        return response.data;
    }
    catch (error) {
        const normalizedError = normalizeError(error);
        throw new ApiClientError(normalizedError.code, normalizedError.message, normalizedError.statusCode, error);
    }
}
/**
 * Utility to construct query parameters, filtering out null/undefined values
 */
export function buildQueryParams(params) {
    return Object.entries(params).reduce((acc, [key, value]) => {
        if (value !== null && value !== undefined && value !== '') {
            acc[key] = value;
        }
        return acc;
    }, {});
}
/**
 * Extract page info from paginated response
 */
export function getPageInfo(response) {
    const data = response.data;
    return {
        page: data.number || 0,
        pageSize: data.size || 20,
        totalPages: data.totalPages || 0,
        totalElements: data.totalElements || 0,
    };
}
// ============================================================================
// API ENDPOINTS MODULES
// ============================================================================
export const api = {
    /**
     * Transaction endpoints
     */
    transactions: {
        getInternalTransactions(params) {
            return executeApiCall(() => apiClient.get('/api/transactions/internal', {
                params: buildQueryParams(params || {}),
            }));
        },
        getExternalTransactions(params) {
            return executeApiCall(() => apiClient.get('/api/transactions/external', {
                params: buildQueryParams(params || {}),
            }));
        },
    },
    /**
     * Reconciliation endpoints
     */
    reconciliation: {
        executeReconciliation() {
            return executeApiCall(() => apiClient.post('/api/reconciliation/execute'));
        },
        getResults(params) {
            return executeApiCall(() => apiClient.get('/api/reconciliation/results', {
                params: buildQueryParams(params || {}),
            }));
        },
        getResultById(id) {
            return executeApiCall(() => apiClient.get(`/api/reconciliation/results/${id}`));
        },
    },
    /**
     * Anomaly detection endpoints
     */
    anomalies: {
        detectAnomalies() {
            return executeApiCall(() => apiClient.post('/api/anomalies/detect'));
        },
        getAnomalies(params) {
            return executeApiCall(() => apiClient.get('/api/anomalies', {
                params: buildQueryParams(params || {}),
            }));
        },
        getAnomalyById(id) {
            return executeApiCall(() => apiClient.get(`/api/anomalies/${id}`));
        },
    },
    /**
     * Reporting endpoints
     */
    reports: {
        getSummaryReport() {
            return executeApiCall(() => apiClient.get('/api/reports/summary'));
        },
        getReconciliationReport() {
            return executeApiCall(() => apiClient.get('/api/reports/reconciliation'));
        },
        getAnomalyReport() {
            return executeApiCall(() => apiClient.get('/api/reports/anomalies'));
        },
        getVolumeOverTime() {
            return executeApiCall(() => apiClient.get('/api/reports/volume-over-time'));
        },
        getDiscrepancySummary() {
            return executeApiCall(() => apiClient.get('/api/reports/discrepancies'));
        },
        getRejectedRecordSummary() {
            return executeApiCall(() => apiClient.get('/api/reports/rejected-records'));
        },
    },
    /**
     * Batch operations endpoints
     */
    batch: {
        ingestTransactions() {
            return executeApiCall(() => apiClient.post('/api/batch/ingest'));
        },
        getStats() {
            return executeApiCall(() => apiClient.get('/api/batch/stats'));
        },
        getJobStatus(jobId) {
            return executeApiCall(() => apiClient.get(`/api/batch/status/${jobId}`));
        },
    },
    /**
     * Data generation endpoints
     */
    generator: {
        createDataset(params) {
            return executeApiCall(() => apiClient.post('/api/generator/create-dataset', null, {
                params: buildQueryParams(params || {}),
            }));
        },
    },
};
//# sourceMappingURL=client.js.map