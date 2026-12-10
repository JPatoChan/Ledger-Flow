/**
 * Overview Dashboard - Main application page
 * Displays key metrics, transaction volume, reconciliation status, and batch execution
 */

import { RefreshCw, AlertCircle, TrendingUp } from 'lucide-react';
import {
  useSummaryReport,
  useReconciliationReport,
  useVolumeOverTime,
  useAnomalyReport,
} from '@/api/hooks';
import {
  PageHeader,
  Button,
  Card,
  Skeleton,
  ErrorState,
} from '@/components/common/Common';
import { formatNumber, formatPercentage } from '@/utils/formatting';
import { KPICard } from './components/KPICard';
import { TransactionVolumeChart, TransactionVolumeData } from './components/TransactionVolumeChart';
import { ReconciliationStatusChart } from './components/ReconciliationStatusChart';
import { RecentBatchExecutions } from './components/RecentBatchExecutions';
import styles from './OverviewPage.module.css';

type SummaryReport = {
  totalTransactions?: number;
  totalInternalTransactions?: number;
  totalExternalTransactions?: number;
  totalRejectedRecords?: number;
  transactionCountByType?: Record<string, number>;
  transactionTotalsByCurrency?: Record<string, string>;
};

type ReconciliationReport = {
  totalReconciliations?: number;
  matchedCount?: number;
  unmatchedCount?: number;
  successRate?: number;
  countByStatus?: Record<string, number>;
};

type AnomalyReport = {
  totalAnomalies?: number;
  countBySeverity?: Record<string, number>;
  countByRule?: Record<string, number>;
};

export function OverviewPage() {
  // Fetch dashboard data
  const summaryReport = useSummaryReport();
  const reconciliationReport = useReconciliationReport();
  const volumeOverTime = useVolumeOverTime();
  const anomalyReport = useAnomalyReport();

  const isLoading =
    summaryReport.isPending ||
    reconciliationReport.isPending ||
    volumeOverTime.isPending ||
    anomalyReport.isPending;

  const hasError =
    summaryReport.isError ||
    reconciliationReport.isError ||
    volumeOverTime.isError ||
    anomalyReport.isError;

  const handleRefresh = () => {
    summaryReport.refetch();
    reconciliationReport.refetch();
    volumeOverTime.refetch();
    anomalyReport.refetch();
  };

  const summaryData = summaryReport.data as SummaryReport | undefined;
  const reconciliationData = reconciliationReport.data as ReconciliationReport | undefined;
  const anomalyData = anomalyReport.data as AnomalyReport | undefined;

  return (
    <div className={styles.overview}>
      {/* Page header */}
      <PageHeader
        title="Operations Overview"
        description="Real-time view of transaction processing, reconciliation, and system health"
        action={
          <Button
            variant="secondary"
            size="sm"
            onClick={handleRefresh}
            isLoading={isLoading}
          >
            <RefreshCw size={16} />
            Refresh
          </Button>
        }
      />

      {/* Error state */}
      {hasError && (
        <ErrorState
          error="Failed to load dashboard data. Please try again."
          action={<Button onClick={handleRefresh}>Retry</Button>}
        />
      )}

      {/* KPI Cards */}
      {!hasError && (
        <>
          <div className={styles.kpiGrid}>
            {isLoading ? (
              <>
                <Skeleton height={120} count={4} />
              </>
            ) : (
              <>
                <KPICard
                  label="Total Transactions"
                  value={formatNumber(summaryData?.totalTransactions || 0)}
                  icon={TrendingUp}
                />
                <KPICard
                  label="Reconciliation Match Rate"
                  value={formatPercentage(reconciliationData?.successRate || 0, {
                    minimumFractionDigits: 1,
                    maximumFractionDigits: 1,
                  })}
                  icon={TrendingUp}
                />
                <KPICard
                  label="Unmatched Records"
                  value={formatNumber(reconciliationData?.unmatchedCount || 0)}
                  variant="warning"
                  icon={AlertCircle}
                />
                <KPICard
                  label="Detected Anomalies"
                  value={formatNumber(anomalyData?.totalAnomalies || 0)}
                  variant="error"
                  icon={AlertCircle}
                />
              </>
            )}
          </div>

          {/* Charts and Tables */}
          <div className={styles.chartsGrid}>
            {/* Transaction Volume Chart */}
            <Card>
              {isLoading ? (
                <Skeleton height={300} count={1} />
              ) : (
                <>
                  <h3 className={styles.chartTitle}>Transaction Volume</h3>
                  <TransactionVolumeChart data={(volumeOverTime.data as TransactionVolumeData[] | undefined) || []} />
                </>
              )}
            </Card>

            {/* Reconciliation Status Chart */}
            <Card>
              {isLoading ? (
                <Skeleton height={300} count={1} />
              ) : (
                <>
                  <h3 className={styles.chartTitle}>Reconciliation Status</h3>
                  <ReconciliationStatusChart
                    data={{
                      matched: reconciliationData?.matchedCount || 0,
                      unmatched: reconciliationData?.unmatchedCount || 0,
                    }}
                  />
                </>
              )}
            </Card>
          </div>

          {/* Recent Batch Executions */}
          <Card className={styles.recentExecutions}>
            <h3 className={styles.chartTitle}>Recent Batch Executions</h3>
            {isLoading ? (
              <Skeleton height={200} count={1} />
            ) : (
              <RecentBatchExecutions />
            )}
          </Card>
        </>
      )}
    </div>
  );
}
