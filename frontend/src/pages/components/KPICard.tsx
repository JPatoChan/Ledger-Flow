/**
 * KPI Card component for displaying key metrics
 */

import { LucideIcon } from 'lucide-react';
import styles from './KPICard.module.css';

export interface KPICardProps {
  label: string;
  value: string | number;
  icon?: LucideIcon;
  variant?: 'default' | 'warning' | 'error' | 'success';
  trend?: { value: number; label: string };
}

export function KPICard({
  label,
  value,
  icon: Icon,
  variant = 'default',
  trend,
}: KPICardProps) {
  return (
    <div className={`${styles.card} ${styles[`card-${variant}`]}`}>
      <div className={styles.header}>
        <span className={styles.label}>{label}</span>
        {Icon && <Icon size={20} className={styles.icon} />}
      </div>
      <div className={styles.value}>{value}</div>
      {trend && (
        <div className={styles.trend}>
          <span className={styles.trendValue}>
            {trend.value > 0 ? '↑' : '↓'} {Math.abs(trend.value)}%
          </span>
          <span className={styles.trendLabel}>{trend.label}</span>
        </div>
      )}
    </div>
  );
}
