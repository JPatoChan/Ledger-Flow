/**
 * Breadcrumb navigation component
 */

import { useLocation, Link } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';
import styles from './Breadcrumbs.module.css';

const breadcrumbMap: Record<string, string> = {
  '/': 'Overview',
  '/transactions': 'Transactions',
  '/ingestion': 'Data Ingestion',
  '/reconciliation': 'Reconciliation',
  '/batch': 'Batch Processing',
  '/anomalies': 'Anomalies',
  '/reporting': 'Reporting',
  '/settings': 'Settings',
};

export function Breadcrumbs() {
  const location = useLocation();

  // Don't show breadcrumbs on the home page
  if (location.pathname === '/') {
    return null;
  }

  const pathSegments = location.pathname
    .split('/')
    .filter(Boolean)
    .map((segment, index, array) => ({
      path: '/' + array.slice(0, index + 1).join('/'),
      label: breadcrumbMap['/' + array.slice(0, index + 1).join('/')] || segment,
    }));

  return (
    <nav className={styles.breadcrumbs} aria-label="Breadcrumb">
      <Link to="/" className={styles.link}>
        Home
      </Link>

      {pathSegments.map((segment, index) => (
        <div key={segment.path} className={styles.separator}>
          <ChevronRight size={16} />
          {index === pathSegments.length - 1 ? (
            <span className={styles.current}>{segment.label}</span>
          ) : (
            <Link to={segment.path} className={styles.link}>
              {segment.label}
            </Link>
          )}
        </div>
      ))}
    </nav>
  );
}
