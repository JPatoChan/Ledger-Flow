/**
 * Recent Batch Executions table component
 */

import { useBatchStats } from '@/api/hooks';
import { Badge, EmptyState } from '@/components/common/Common';
import styles from './RecentBatchExecutions.module.css';

export interface BatchStats {
  internalTransactions?: number;
  externalTransactions?: number;
  rejectedRecords?: number;
  internalProcessed?: number;
  externalProcessed?: number;
  internalRejected?: number;
  externalRejected?: number;
}

export function RecentBatchExecutions() {
  const { data: stats, isPending, isError } = useBatchStats();

  if (isPending) {
    return <div className={styles.loading}>Loading batch statistics...</div>;
  }

  if (isError) {
    return <div className={styles.error}>Failed to load batch statistics</div>;
  }

  if (!stats) {
    return (
      <EmptyState
        title="No batch executions"
        description="Batch jobs have not been executed yet."
      />
    );
  }

  const typedStats = stats as BatchStats;

  return (
    <div className={styles.table}>
      <div className={styles.row}>
        <div className={styles.cell}>
          <span className={styles.label}>Internal Transactions</span>
          <span className={styles.value}>{typedStats.internalTransactions}</span>
        </div>
        <div className={styles.cell}>
          <span className={styles.label}>External Transactions</span>
          <span className={styles.value}>{typedStats.externalTransactions}</span>
        </div>
        <div className={styles.cell}>
          <span className={styles.label}>Rejected Records</span>
          <span className={styles.value}>{typedStats.rejectedRecords}</span>
        </div>
        <div className={styles.cell}>
          <span className={styles.label}>Internal Processed</span>
          <span className={styles.value}>{typedStats.internalProcessed}</span>
        </div>
        <div className={styles.cell}>
          <span className={styles.label}>External Processed</span>
          <span className={styles.value}>{typedStats.externalProcessed}</span>
        </div>
        <div className={styles.cell}>
          <span className={styles.label}>Internal Rejected</span>
          <Badge variant="warning" size="sm">
            {typedStats.internalRejected}
          </Badge>
        </div>
        <div className={styles.cell}>
          <span className={styles.label}>External Rejected</span>
          <Badge variant="warning" size="sm">
            {typedStats.externalRejected}
          </Badge>
        </div>
      </div>
    </div>
  );
}
