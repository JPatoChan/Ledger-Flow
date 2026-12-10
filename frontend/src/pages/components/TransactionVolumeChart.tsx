/**
 * Transaction Volume Chart component
 */

import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from 'recharts';
import styles from './TransactionVolumeChart.module.css';

export interface TransactionVolumeData {
  date: string;
  internalCount?: number;
  externalCount?: number;
  count?: number;
  totalAmount?: string;
}

export interface TransactionVolumeChartProps {
  data: TransactionVolumeData[];
}

export function TransactionVolumeChart({ data }: TransactionVolumeChartProps) {
  if (!data || data.length === 0) {
    return <div className={styles.empty}>No data available</div>;
  }

  // Format data for chart
  const chartData = data.map((item) => ({
    ...item,
    date: new Date(item.date).toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
    }),
  }));

  return (
    <ResponsiveContainer width="100%" height={300}>
      <BarChart data={chartData} margin={{ top: 20, right: 30, left: 0, bottom: 20 }}>
        <CartesianGrid strokeDasharray="3 3" stroke="var(--color-border)" />
        <XAxis
          dataKey="date"
          stroke="var(--color-text-secondary)"
          style={{ fontSize: '12px' }}
        />
        <YAxis
          stroke="var(--color-text-secondary)"
          style={{ fontSize: '12px' }}
        />
        <Tooltip
          contentStyle={{
            background: 'var(--color-surface)',
            border: `1px solid var(--color-border)`,
            borderRadius: 'var(--radius-sm)',
          }}
          labelStyle={{ color: 'var(--color-text-primary)' }}
          formatter={(value) => {
            const num = Number(value);
            return isNaN(num) ? value : num.toLocaleString();
          }}
        />
        {data[0]?.internalCount !== undefined && data[0]?.externalCount !== undefined ? (
          <>
            <Legend />
            <Bar dataKey="internalCount" fill="var(--color-primary)" name="Internal" />
            <Bar dataKey="externalCount" fill="var(--color-graphite)" name="External" />
          </>
        ) : (
          <Bar dataKey="count" fill="var(--color-primary)" name="Transactions" />
        )}
      </BarChart>
    </ResponsiveContainer>
  );
}
