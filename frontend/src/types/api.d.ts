/**
 * Type definitions for Ledger-Flow API contracts
 * Generated from verified backend DTOs and entities
 */
export interface PageInfo {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
}
export interface PagedResponse<T> {
    content: T[];
    pageable: {
        pageNumber: number;
        pageSize: number;
        sort: Array<{
            property: string;
            direction: string;
        }>;
    };
    totalPages: number;
    totalElements: number;
    number: number;
    size: number;
    numberOfElements: number;
    first: boolean;
    last: boolean;
    empty: boolean;
}
export interface Account {
    id: string;
    name: string;
    accountNumber: string;
    currencyCode: string;
    status: 'ACTIVE' | 'INACTIVE';
    createdAt: string;
    updatedAt: string;
}
export interface InternalTransaction {
    id: string;
    accountId: string;
    businessRef: string | null;
    transactionType: string;
    amount: string;
    currencyCode: string;
    postingDate: string;
    createdAt: string;
    status: 'PROCESSED' | 'REJECTED' | 'PENDING';
    description?: string | null;
}
export interface ExternalTransaction {
    id: string;
    accountId: string;
    statementRef: string | null;
    transactionType: string;
    amount: string;
    currencyCode: string;
    postingDate: string;
    createdAt: string;
    status: 'PROCESSED' | 'REJECTED' | 'PENDING';
    description?: string | null;
}
export interface RejectedTransaction {
    id: string;
    sourceType: 'INTERNAL' | 'EXTERNAL';
    rejectionReason: string;
    transactionData: Record<string, unknown>;
    rejectedAt: string;
    jobExecutionId?: string;
    details?: string | null;
}
export type ReconciliationStatus = 'MATCHED' | 'AMOUNT_MISMATCH' | 'CURRENCY_MISMATCH' | 'DATE_MISMATCH' | 'MISSING_EXTERNAL' | 'MISSING_INTERNAL';
export interface ReconciliationResult {
    id: string;
    accountId: string;
    internalTransactionId: string | null;
    externalTransactionId: string | null;
    status: ReconciliationStatus;
    explanation: string;
    discrepancyAmount: string | null;
    discrepancyCurrency: string | null;
    dateDifference: number | null;
    createdAt: string;
    resolvedAt: string | null;
}
export type AnomalySeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export interface AnomalyRecord {
    id: string;
    transactionId: string;
    ruleId: string;
    severity: AnomalySeverity;
    explanation: string;
    createdAt: string;
    metadata?: Record<string, unknown>;
}
export interface SummaryReport {
    totalTransactions: number;
    totalInternalTransactions: number;
    totalExternalTransactions: number;
    totalRejectedRecords: number;
    transactionCountByType: Record<string, number>;
    transactionTotalsByCurrency: Record<string, string>;
}
export interface ReconciliationReport {
    totalReconciliations: number;
    matchedCount: number;
    unmatchedCount: number;
    successRate: number;
    countByStatus: Record<string, number>;
    amountMismatchCount: number;
    currencyMismatchCount: number;
    dateMismatchCount: number;
    missingExternalCount: number;
    missingInternalCount: number;
}
export interface AnomalyReport {
    totalAnomalies: number;
    countBySeverity: Record<string, number>;
    countByRule: Record<string, number>;
}
export interface TransactionVolume {
    date: string;
    count: number;
    totalAmount: string;
    internalCount?: number;
    externalCount?: number;
    internalAmount?: string;
    externalAmount?: string;
}
export interface DiscrepancySummary {
    totalDiscrepanciesByCurrency: Record<string, string>;
    recordsWithDiscrepancies: number;
}
export interface RejectedRecordSummary {
    totalRejected: number;
    countByReason: Record<string, number>;
}
export interface BatchExecutionStats {
    jobName: string;
    recordsProcessed: number;
    recordsSkipped: number;
    recordsFailed: number;
    executionDurationMs: number;
    status: string;
    executionTime: string;
    jobExecutionId?: string;
    createTime?: string;
    startTime?: string | null;
    endTime?: string | null;
    exitStatus?: {
        exitCode: string;
        exitDescription?: string;
    };
}
export interface GeneratedDatasetResponse {
    status: 'success' | 'error';
    datasetSize?: number;
    seed?: number;
    outputDirectory?: string;
    accountsFile?: string;
    internalTransactionsFile?: string;
    externalTransactionsFile?: string;
    accountCount?: number;
    internalTransactionCount?: number;
    externalTransactionCount?: number;
    message?: string;
}
export interface BatchStatsResponse {
    internalTransactions: number;
    externalTransactions: number;
    rejectedRecords: number;
    internalProcessed: number;
    externalProcessed: number;
    internalRejected: number;
    externalRejected: number;
}
export interface JobExecutionResponse {
    message: string;
    jobExecutionId: string;
    status?: string;
    error?: string;
}
export interface ApiError {
    code: string;
    message: string;
    statusCode?: number;
    timestamp?: string;
    path?: string;
    details?: Record<string, unknown>;
}
export interface ApiResponse<T> {
    data?: T;
    error?: ApiError;
    status: 'success' | 'error';
}
//# sourceMappingURL=api.d.ts.map