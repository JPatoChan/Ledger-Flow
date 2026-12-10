import { jsx as _jsx, jsxs as _jsxs, Fragment as _Fragment } from "react/jsx-runtime";
/**
 * Overview Dashboard - Main application page
 * Displays key metrics, transaction volume, reconciliation status, and batch execution
 */
import { RefreshCw, AlertCircle, TrendingUp } from 'lucide-react';
import { useSummaryReport, useReconciliationReport, useVolumeOverTime, useAnomalyReport, } from '@/api/hooks';
import { PageHeader, Button, Card, Skeleton, ErrorState, } from '@/components/common/Common';
import { formatNumber, formatPercentage } from '@/utils/formatting';
import { KPICard } from './components/KPICard';
import { TransactionVolumeChart } from './components/TransactionVolumeChart';
import { ReconciliationStatusChart } from './components/ReconciliationStatusChart';
import { RecentBatchExecutions } from './components/RecentBatchExecutions';
import styles from './OverviewPage.module.css';
export function OverviewPage() {
    // Fetch dashboard data
    const summaryReport = useSummaryReport();
    const reconciliationReport = useReconciliationReport();
    const volumeOverTime = useVolumeOverTime();
    const anomalyReport = useAnomalyReport();
    const isLoading = summaryReport.isPending ||
        reconciliationReport.isPending ||
        volumeOverTime.isPending ||
        anomalyReport.isPending;
    const hasError = summaryReport.isError ||
        reconciliationReport.isError ||
        volumeOverTime.isError ||
        anomalyReport.isError;
    const handleRefresh = () => {
        summaryReport.refetch();
        reconciliationReport.refetch();
        volumeOverTime.refetch();
        anomalyReport.refetch();
    };
    const summaryData = summaryReport.data;
    const reconciliationData = reconciliationReport.data;
    const anomalyData = anomalyReport.data;
    return (_jsxs("div", { className: styles.overview, children: [_jsx(PageHeader, { title: "Operations Overview", description: "Real-time view of transaction processing, reconciliation, and system health", action: _jsxs(Button, { variant: "secondary", size: "sm", onClick: handleRefresh, isLoading: isLoading, children: [_jsx(RefreshCw, { size: 16 }), "Refresh"] }) }), hasError && (_jsx(ErrorState, { error: "Failed to load dashboard data. Please try again.", action: _jsx(Button, { onClick: handleRefresh, children: "Retry" }) })), !hasError && (_jsxs(_Fragment, { children: [_jsx("div", { className: styles.kpiGrid, children: isLoading ? (_jsx(_Fragment, { children: _jsx(Skeleton, { height: 120, count: 4 }) })) : (_jsxs(_Fragment, { children: [_jsx(KPICard, { label: "Total Transactions", value: formatNumber(summaryData?.totalTransactions || 0), icon: TrendingUp }), _jsx(KPICard, { label: "Reconciliation Match Rate", value: formatPercentage(reconciliationData?.successRate || 0, {
                                        minimumFractionDigits: 1,
                                        maximumFractionDigits: 1,
                                    }), icon: TrendingUp }), _jsx(KPICard, { label: "Unmatched Records", value: formatNumber(reconciliationData?.unmatchedCount || 0), variant: "warning", icon: AlertCircle }), _jsx(KPICard, { label: "Detected Anomalies", value: formatNumber(anomalyData?.totalAnomalies || 0), variant: "error", icon: AlertCircle })] })) }), _jsxs("div", { className: styles.chartsGrid, children: [_jsx(Card, { children: isLoading ? (_jsx(Skeleton, { height: 300, count: 1 })) : (_jsxs(_Fragment, { children: [_jsx("h3", { className: styles.chartTitle, children: "Transaction Volume" }), _jsx(TransactionVolumeChart, { data: volumeOverTime.data || [] })] })) }), _jsx(Card, { children: isLoading ? (_jsx(Skeleton, { height: 300, count: 1 })) : (_jsxs(_Fragment, { children: [_jsx("h3", { className: styles.chartTitle, children: "Reconciliation Status" }), _jsx(ReconciliationStatusChart, { data: {
                                                matched: reconciliationData?.matchedCount || 0,
                                                unmatched: reconciliationData?.unmatchedCount || 0,
                                            } })] })) })] }), _jsxs(Card, { className: styles.recentExecutions, children: [_jsx("h3", { className: styles.chartTitle, children: "Recent Batch Executions" }), isLoading ? (_jsx(Skeleton, { height: 200, count: 1 })) : (_jsx(RecentBatchExecutions, {}))] })] }))] }));
}
//# sourceMappingURL=OverviewPage.js.map