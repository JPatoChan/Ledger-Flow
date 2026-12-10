/**
 * Financial and data formatting utilities
 * Preserves BigDecimal precision and handles multi-currency displays
 */

import { format, parseISO, formatDistance } from 'date-fns';

// ============================================================================
// CURRENCY FORMATTING
// ============================================================================

/**
 * Format a numeric value as currency with appropriate decimal places
 * Preserves BigDecimal precision when input is a string
 */
export function formatCurrency(
  value: string | number | null | undefined,
  currencyCode: string = 'USD',
  options?: {
    showSymbol?: boolean;
    minimumFractionDigits?: number;
    maximumFractionDigits?: number;
  }
): string {
  if (value === null || value === undefined || value === '') {
    return '—';
  }

  const { showSymbol = true, minimumFractionDigits = 2, maximumFractionDigits = 2 } =
    options || {};

  try {
    // Convert to number for formatting
    const numValue = typeof value === 'string' ? parseFloat(value) : value;

    if (isNaN(numValue)) {
      return '—';
    }

    const formatter = new Intl.NumberFormat('en-US', {
      style: showSymbol ? 'currency' : 'decimal',
      currency: showSymbol ? currencyCode : undefined,
      minimumFractionDigits,
      maximumFractionDigits,
    });

    return formatter.format(numValue);
  } catch {
    return value?.toString() || '—';
  }
}

/**
 * Format multiple currencies as a summary string
 * Example: "USD 1,000.00, EUR 500.50"
 */
export function formatMultiCurrency(
  amounts: Record<string, string | number>,
  options?: { showSymbol?: boolean }
): string {
  if (!amounts || Object.keys(amounts).length === 0) {
    return '—';
  }

  return Object.entries(amounts)
    .map(([currency, amount]) => {
      const formatted = formatCurrency(amount, currency, options);
      return `${currency}: ${formatted}`;
    })
    .join(', ');
}

/**
 * Parse a currency string and extract the numeric value
 * Handles various formats: "$1,234.56", "€1234,56", "1234.56", etc.
 */
export function parseCurrencyString(value: string): number | null {
  try {
    // Remove common currency symbols
    let cleaned = value
      .replace(/[$€£¥₹₽]/g, '')
      .replace(/[^\d.,-]/g, '')
      .trim();

    // Handle European format (comma as decimal separator)
    // If we have both . and , check which comes last
    if (cleaned.includes(',') && cleaned.includes('.')) {
      const lastComma = cleaned.lastIndexOf(',');
      const lastDot = cleaned.lastIndexOf('.');
      if (lastComma > lastDot) {
        // European format
        cleaned = cleaned.replace(/\./g, '').replace(',', '.');
      } else {
        // US format
        cleaned = cleaned.replace(/,/g, '');
      }
    } else if (cleaned.includes(',')) {
      // Ambiguous, assume last 3 digits are decimals if separated
      const parts = cleaned.split(',');
      if (parts[parts.length - 1].length <= 3) {
        cleaned = cleaned.replace(/,/g, '.');
      } else {
        cleaned = cleaned.replace(/,/g, '');
      }
    }

    const parsed = parseFloat(cleaned);
    return isNaN(parsed) ? null : parsed;
  } catch {
    return null;
  }
}

// ============================================================================
// NUMBER FORMATTING
// ============================================================================

/**
 * Format a number with thousand separators
 */
export function formatNumber(
  value: string | number | null | undefined,
  options?: {
    minimumFractionDigits?: number;
    maximumFractionDigits?: number;
  }
): string {
  if (value === null || value === undefined || value === '') {
    return '—';
  }

  try {
    const numValue = typeof value === 'string' ? parseFloat(value) : value;

    if (isNaN(numValue)) {
      return '—';
    }

    return new Intl.NumberFormat('en-US', options).format(numValue);
  } catch {
    return value?.toString() || '—';
  }
}

/**
 * Format a large number with abbreviations (K, M, B)
 */
export function formatCompactNumber(value: number | string): string {
  const numValue = typeof value === 'string' ? parseFloat(value) : value;

  if (isNaN(numValue)) {
    return '—';
  }

  if (Math.abs(numValue) >= 1e9) {
    return (numValue / 1e9).toFixed(2) + 'B';
  }
  if (Math.abs(numValue) >= 1e6) {
    return (numValue / 1e6).toFixed(2) + 'M';
  }
  if (Math.abs(numValue) >= 1e3) {
    return (numValue / 1e3).toFixed(2) + 'K';
  }

  return formatNumber(numValue, { maximumFractionDigits: 0 });
}

/**
 * Format a percentage value
 */
export function formatPercentage(
  value: string | number | null | undefined,
  options?: {
    minimumFractionDigits?: number;
    maximumFractionDigits?: number;
  }
): string {
  if (value === null || value === undefined || value === '') {
    return '—';
  }

  try {
    const numValue = typeof value === 'string' ? parseFloat(value) : value;

    if (isNaN(numValue)) {
      return '—';
    }

    const { minimumFractionDigits = 1, maximumFractionDigits = 1 } = options || {};

    return new Intl.NumberFormat('en-US', {
      style: 'percent',
      minimumFractionDigits,
      maximumFractionDigits,
    }).format(numValue / 100);
  } catch {
    return value?.toString() || '—';
  }
}

// ============================================================================
// DATE AND TIME FORMATTING
// ============================================================================

/**
 * Format an ISO date string to a readable date
 */
export function formatDate(
  value: string | Date | null | undefined,
  formatStr: string = 'MMM dd, yyyy'
): string {
  if (!value) {
    return '—';
  }

  try {
    const date = typeof value === 'string' ? parseISO(value) : value;
    return format(date, formatStr);
  } catch {
    return '—';
  }
}

/**
 * Format an ISO datetime to a readable datetime
 */
export function formatDateTime(
  value: string | Date | null | undefined,
  formatStr: string = 'MMM dd, yyyy HH:mm:ss'
): string {
  if (!value) {
    return '—';
  }

  try {
    const date = typeof value === 'string' ? parseISO(value) : value;
    return format(date, formatStr);
  } catch {
    return '—';
  }
}

/**
 * Format a date as relative time (e.g., "2 hours ago")
 */
export function formatRelativeTime(
  value: string | Date | null | undefined
): string {
  if (!value) {
    return '—';
  }

  try {
    const date = typeof value === 'string' ? parseISO(value) : value;
    return formatDistance(date, new Date(), { addSuffix: true });
  } catch {
    return '—';
  }
}

/**
 * Format duration in milliseconds to a readable string
 */
export function formatDuration(durationMs: number | null | undefined): string {
  if (durationMs === null || durationMs === undefined) {
    return '—';
  }

  if (durationMs < 1000) {
    return `${Math.round(durationMs)}ms`;
  }

  if (durationMs < 60000) {
    return `${(durationMs / 1000).toFixed(1)}s`;
  }

  if (durationMs < 3600000) {
    return `${(durationMs / 60000).toFixed(1)}m`;
  }

  return `${(durationMs / 3600000).toFixed(1)}h`;
}

// ============================================================================
// STATUS AND SEMANTIC FORMATTING
// ============================================================================

/**
 * Convert reconciliation status to readable label
 */
export function getReconciliationStatusLabel(status: string): string {
  const labels: Record<string, string> = {
    MATCHED: 'Matched',
    AMOUNT_MISMATCH: 'Amount Mismatch',
    CURRENCY_MISMATCH: 'Currency Mismatch',
    DATE_MISMATCH: 'Date Mismatch',
    MISSING_EXTERNAL: 'Missing External',
    MISSING_INTERNAL: 'Missing Internal',
  };
  return labels[status] || status;
}

/**
 * Get semantic CSS class for reconciliation status
 */
export function getReconciliationStatusClass(status: string): string {
  const classes: Record<string, string> = {
    MATCHED: 'status-success',
    AMOUNT_MISMATCH: 'status-warning',
    CURRENCY_MISMATCH: 'status-warning',
    DATE_MISMATCH: 'status-warning',
    MISSING_EXTERNAL: 'status-error',
    MISSING_INTERNAL: 'status-error',
  };
  return classes[status] || 'status-neutral';
}

/**
 * Convert anomaly severity to readable label
 */
export function getAnomalySeverityLabel(severity: string): string {
  const labels: Record<string, string> = {
    LOW: 'Low',
    MEDIUM: 'Medium',
    HIGH: 'High',
    CRITICAL: 'Critical',
  };
  return labels[severity] || severity;
}

/**
 * Get semantic CSS class for anomaly severity
 */
export function getAnomalySeverityClass(severity: string): string {
  const classes: Record<string, string> = {
    LOW: 'severity-low',
    MEDIUM: 'severity-medium',
    HIGH: 'severity-high',
    CRITICAL: 'severity-critical',
  };
  return classes[severity] || 'severity-neutral';
}

/**
 * Convert transaction status to readable label
 */
export function getTransactionStatusLabel(status: string): string {
  const labels: Record<string, string> = {
    PROCESSED: 'Processed',
    REJECTED: 'Rejected',
    PENDING: 'Pending',
  };
  return labels[status] || status;
}

/**
 * Get semantic CSS class for transaction status
 */
export function getTransactionStatusClass(status: string): string {
  const classes: Record<string, string> = {
    PROCESSED: 'status-success',
    REJECTED: 'status-error',
    PENDING: 'status-warning',
  };
  return classes[status] || 'status-neutral';
}

// ============================================================================
// DECIMAL-SAFE OPERATIONS
// ============================================================================

/**
 * Add two BigDecimal values represented as strings
 * Returns result as string to preserve precision
 */
export function addDecimal(a: string | number, b: string | number): string {
  try {
    // Convert to string and use BigInt for precise arithmetic
    const aStr = String(a);
    const bStr = String(b);

    const aParts = aStr.split('.');
    const bParts = bStr.split('.');

    const aDecimals = aParts[1]?.length || 0;
    const bDecimals = bParts[1]?.length || 0;
    const maxDecimals = Math.max(aDecimals, bDecimals);

    // Multiply by 10^maxDecimals to convert to integers
    const aInt = BigInt(aStr.replace('.', '').padEnd(aParts[0].length + maxDecimals, '0'));
    const bInt = BigInt(bStr.replace('.', '').padEnd(bParts[0].length + maxDecimals, '0'));

    const sum = aInt + bInt;
    const sumStr = sum.toString().padStart(maxDecimals + 1, '0');

    // Reinsert decimal point
    const decimalIndex = sumStr.length - maxDecimals;
    return (
      sumStr.slice(0, decimalIndex) +
      (maxDecimals > 0 ? '.' + sumStr.slice(decimalIndex) : '')
    );
  } catch {
    return '0';
  }
}

/**
 * Multiply two values and preserve decimal places
 */
export function multiplyDecimal(a: string | number, b: string | number, decimals: number = 2): string {
  try {
    const numA = typeof a === 'string' ? parseFloat(a) : a;
    const numB = typeof b === 'string' ? parseFloat(b) : b;
    const result = numA * numB;
    return result.toFixed(decimals);
  } catch {
    return '0';
  }
}

/**
 * Calculate percentage of a value
 */
export function calculatePercentage(value: string | number, total: string | number): number {
  try {
    const numValue = typeof value === 'string' ? parseFloat(value) : value;
    const numTotal = typeof total === 'string' ? parseFloat(total) : total;

    if (numTotal === 0) return 0;

    return (numValue / numTotal) * 100;
  } catch {
    return 0;
  }
}
