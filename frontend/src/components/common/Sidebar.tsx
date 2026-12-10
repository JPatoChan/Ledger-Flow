/**
 * Sidebar navigation component
 */

import { Link, useLocation } from 'react-router-dom';
import {
  Home,
  TrendingUp,
  Upload,
  RefreshCw,
  AlertCircle,
  FileText,
  Settings,
  X,
} from 'lucide-react';
import styles from './Sidebar.module.css';

interface SidebarProps {
  isOpen: boolean;
  onToggle: () => void;
}

const navigationItems = [
  { label: 'Overview', path: '/', icon: Home },
  { label: 'Transactions', path: '/transactions', icon: TrendingUp },
  { label: 'Data Ingestion', path: '/ingestion', icon: Upload },
  { label: 'Reconciliation', path: '/reconciliation', icon: RefreshCw },
  { label: 'Batch Processing', path: '/batch', icon: TrendingUp },
  { label: 'Anomalies', path: '/anomalies', icon: AlertCircle },
  { label: 'Reporting', path: '/reporting', icon: FileText },
  { label: 'Settings', path: '/settings', icon: Settings },
];

export function Sidebar({ isOpen, onToggle }: SidebarProps) {
  const location = useLocation();

  return (
    <>
      {/* Mobile overlay */}
      {isOpen && (
        <div className={styles.overlay} onClick={onToggle} />
      )}

      {/* Sidebar */}
      <aside className={`${styles.sidebar} ${isOpen ? styles.open : styles.closed}`}>
        {/* Header */}
        <div className={styles.header}>
          <div className={styles.logo}>
            <div className={styles.monogram}>LF</div>
            <span className={styles.title}>Ledger-Flow</span>
          </div>
          <button
            className={styles.closeButton}
            onClick={onToggle}
            aria-label="Close sidebar"
          >
            <X size={20} />
          </button>
        </div>

        {/* Navigation */}
        <nav className={styles.nav}>
          <ul className={styles.navList}>
            {navigationItems.map((item) => {
              const Icon = item.icon;
              const isActive = location.pathname === item.path;

              return (
                <li key={item.path}>
                  <Link
                    to={item.path}
                    className={`${styles.navItem} ${isActive ? styles.active : ''}`}
                    onClick={() => {
                      // Close sidebar on mobile after navigation
                      if (window.innerWidth < 768) {
                        onToggle();
                      }
                    }}
                  >
                    <Icon size={20} />
                    <span>{item.label}</span>
                  </Link>
                </li>
              );
            })}
          </ul>
        </nav>

        {/* Footer */}
        <div className={styles.footer}>
          <div className={styles.demoIndicator}>
            <span className={styles.badge}>DEMO</span>
            <span className={styles.text}>Synthetic data</span>
          </div>
        </div>
      </aside>
    </>
  );
}
