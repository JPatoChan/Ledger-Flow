/**
 * Reconciliation Status Chart component
 */

import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip } from 'recharts';
import styles from './ReconciliationStatusChart.module.css';

export interface ReconciliationStatusData {
  matched: number;
  unmatched: number;
}

export interface ReconciliationStatusChartProps {
  data: ReconciliationStatusData;
}

export function ReconciliationStatusChart({ data }: ReconciliationStatusChartProps) {
  const chartData = [
    { name: 'Matched', value: data.matched },
    { name: 'Unmatched', value: data.unmatched },
  ];

  const total = data.matched + data.unmatched;
  const matchRate = total > 0 ? ((data.matched / total) * 100).toFixed(1) : 0;

  return (
    <div className={styles.container}>
      <ResponsiveContainer width="100%" height={250}>
        <PieChart>
          <Pie
            data={chartData}
            cx="50%"
            cy="50%"
            innerRadius={60}
            outerRadius={90}
            fill="var(--color-primary)"
            dataKey="value"
            label={(entry) => `${entry.name}`}
          >
            <Cell fill="var(--color-primary)" />
            <Cell fill="var(--color-warning)" />
          </Pie>
          <Tooltip
            formatter={(value: unknown) => `${value} records`}
            contentStyle={{
              background: 'var(--color-surface)',
              border: `1px solid var(--color-border)`,
              borderRadius: 'var(--radius-sm)',
            }}
            labelStyle={{ color: 'var(--color-text-primary)' }}
          />
        </PieChart>
      </ResponsiveContainer>
      <div className={styles.stats}>
        <div className={styles.stat}>
          <span className={styles.label}>Match Rate</span>
          <span className={styles.value}>{matchRate}%</span>
        </div>
      </div>
    </div>
  );
}
