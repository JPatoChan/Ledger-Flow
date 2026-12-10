/**
 * Financial and data formatting utilities
 * Preserves BigDecimal precision and handles multi-currency displays
 */
/**
 * Format a numeric value as currency with appropriate decimal places
 * Preserves BigDecimal precision when input is a string
 */
export declare function formatCurrency(value: string | number | null | undefined, currencyCode?: string, options?: {
    showSymbol?: boolean;
    minimumFractionDigits?: number;
    maximumFractionDigits?: number;
}): string;
/**
 * Format multiple currencies as a summary string
 * Example: "USD 1,000.00, EUR 500.50"
 */
export declare function formatMultiCurrency(amounts: Record<string, string | number>, options?: {
    showSymbol?: boolean;
}): string;
/**
 * Parse a currency string and extract the numeric value
 * Handles various formats: "$1,234.56", "€1234,56", "1234.56", etc.
 */
export declare function parseCurrencyString(value: string): number | null;
/**
 * Format a number with thousand separators
 */
export declare function formatNumber(value: string | number | null | undefined, options?: {
    minimumFractionDigits?: number;
    maximumFractionDigits?: number;
}): string;
/**
 * Format a large number with abbreviations (K, M, B)
 */
export declare function formatCompactNumber(value: number | string): string;
/**
 * Format a percentage value
 */
export declare function formatPercentage(value: string | number | null | undefined, options?: {
    minimumFractionDigits?: number;
    maximumFractionDigits?: number;
}): string;
/**
 * Format an ISO date string to a readable date
 */
export declare function formatDate(value: string | Date | null | undefined, formatStr?: string): string;
/**
 * Format an ISO datetime to a readable datetime
 */
export declare function formatDateTime(value: string | Date | null | undefined, formatStr?: string): string;
/**
 * Format a date as relative time (e.g., "2 hours ago")
 */
export declare function formatRelativeTime(value: string | Date | null | undefined): string;
/**
 * Format duration in milliseconds to a readable string
 */
export declare function formatDuration(durationMs: number | null | undefined): string;
/**
 * Convert reconciliation status to readable label
 */
export declare function getReconciliationStatusLabel(status: string): string;
/**
 * Get semantic CSS class for reconciliation status
 */
export declare function getReconciliationStatusClass(status: string): string;
/**
 * Convert anomaly severity to readable label
 */
export declare function getAnomalySeverityLabel(severity: string): string;
/**
 * Get semantic CSS class for anomaly severity
 */
export declare function getAnomalySeverityClass(severity: string): string;
/**
 * Convert transaction status to readable label
 */
export declare function getTransactionStatusLabel(status: string): string;
/**
 * Get semantic CSS class for transaction status
 */
export declare function getTransactionStatusClass(status: string): string;
/**
 * Add two BigDecimal values represented as strings
 * Returns result as string to preserve precision
 */
export declare function addDecimal(a: string | number, b: string | number): string;
/**
 * Multiply two values and preserve decimal places
 */
export declare function multiplyDecimal(a: string | number, b: string | number, decimals?: number): string;
/**
 * Calculate percentage of a value
 */
export declare function calculatePercentage(value: string | number, total: string | number): number;
//# sourceMappingURL=formatting.d.ts.map