import { RefreshCw, TrendingUp, AlertCircle } from 'lucide-react';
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
import { KPICard } from './components/KPICard';
import {
  TransactionVolumeChart,
  TransactionVolumeData,
} from './components/TransactionVolumeChart';
import { ReconciliationStatusChart } from './components/ReconciliationStatusChart';
import styles from './OverviewPage.module.css';

type Breakdown = Record<string, number>;

type Summary = {
  totalTransactions: number;
  totalRejectedRecords: number;
  transactionCountByType: Breakdown;
  transactionTotalsByCurrency: Record<string, string | number>;
};

type Reconciliation = {
  matchedCount: number;
  unmatchedCount: number;
  successRate: number;
  countByStatus: Breakdown;
};

type Anomalies = {
  totalAnomalies: number;
  countBySeverity: Breakdown;
  countByRule: Breakdown;
};

function BreakdownCard({
  title,
  data,
}: {
  title: string;
  data: Breakdown;
}) {
  const entries = Object.entries(data);
  const total = entries.reduce((sum, [, value]) => sum + value, 0);

  return (
    <Card>
      <h3 className={styles.chartTitle}>{title}</h3>
      {entries.map(([label, value]) => (
        <div key={label} style={{ marginBottom: 16 }}>
          <div style={{
            display: 'flex',
            justifyContent: 'space-between',
            marginBottom: 6,
            fontSize: 13,
          }}>
            <span>{label.replace(/_/g, ' ')}</span>
            <strong>{value.toLocaleString()}</strong>
          </div>
          <div style={{
            height: 8,
            borderRadius: 4,
            background: 'rgba(128,128,128,0.15)',
            overflow: 'hidden',
          }}>
            <div style={{
              height: '100%',
              width: `${total ? value / total * 100 : 0}%`,
              background: '#C4A23D',
              borderRadius: 4,
            }} />
          </div>
        </div>
      ))}
      {!entries.length && <p>No records available.</p>}
    </Card>
  );
}

export function ReportingPage() {
  const summary = useSummaryReport();
  const reconciliation = useReconciliationReport();
  const volume = useVolumeOverTime();
  const anomalies = useAnomalyReport();

  const queries = [summary, reconciliation, volume, anomalies];
  const loading = queries.some(q => q.isPending);
  const error = queries.some(q => q.isError);
  const refresh = () => queries.forEach(q => q.refetch());

  const s = summary.data as Summary | undefined;
  const r = reconciliation.data as Reconciliation | undefined;
  const a = anomalies.data as Anomalies | undefined;

  return (
    <div className={`${styles.overview} ${styles.compactReporting}`}>
      <PageHeader
        title="Financial Reporting"
        description="Transaction analytics, reconciliation performance, and data quality insights"
        action={
          <Button variant="secondary" size="sm"
            onClick={refresh} isLoading={loading}>
            <RefreshCw size={16} /> Refresh
          </Button>
        }
      />

      {error ? (
        <ErrorState
          error="Unable to load reporting data."
          action={<Button onClick={refresh}>Retry</Button>}
        />
      ) : loading ? (
        <Skeleton height={150} count={4} />
      ) : (
        <>
          <div className={styles.kpiGrid}>
            <KPICard
              label="Total Transactions"
              value={(s?.totalTransactions ?? 0).toLocaleString()}
              icon={TrendingUp}
            />
            <KPICard
              label="Match Rate"
              value={`${(r?.successRate ?? 0).toFixed(1)}%`}
              icon={TrendingUp}
            />
            <KPICard
              label="Rejected Records"
              value={String(s?.totalRejectedRecords ?? 0)}
              variant="warning"
              icon={AlertCircle}
            />
            <KPICard
              label="Detected Anomalies"
              value={String(a?.totalAnomalies ?? 0)}
              variant="error"
              icon={AlertCircle}
            />
          </div>

          <Card>
            <h3 className={styles.chartTitle}>
              Transaction Totals by Currency
            </h3>
            {Object.entries(s?.transactionTotalsByCurrency ?? {}).map(
              ([currency, amount]) => (
                <div key={currency}>
                  <span>{currency}</span>
                  <h2>{Number(amount).toLocaleString('en-US', {
                    style: 'currency',
                    currency,
                  })}</h2>
                </div>
              )
            )}
          </Card>

          <div className={styles.chartsGrid}>
            <Card>
              <h3 className={styles.chartTitle}>Transaction Volume</h3>
              <TransactionVolumeChart
                data={(volume.data as TransactionVolumeData[] | undefined) ?? []}
              />
            </Card>
            <Card>
              <h3 className={styles.chartTitle}>Reconciliation Performance</h3>
              <ReconciliationStatusChart data={{
                matched: r?.matchedCount ?? 0,
                unmatched: r?.unmatchedCount ?? 0,
              }} />
            </Card>
            <BreakdownCard
              title="Transaction Types"
              data={s?.transactionCountByType ?? {}}
            />
            <BreakdownCard
              title="Reconciliation Outcomes"
              data={r?.countByStatus ?? {}}
            />
            <BreakdownCard
              title="Anomaly Severity"
              data={a?.countBySeverity ?? {}}
            />
            <BreakdownCard
              title="Anomalies by Detection Rule"
              data={a?.countByRule ?? {}}
            />
          </div>
        </>
      )}
    </div>
  );
}
