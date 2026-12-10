/**
 * Top navigation bar component
 */

import { Menu } from 'lucide-react';
import styles from './TopBar.module.css';

interface TopBarProps {
  onToggleSidebar: () => void;
}

export function TopBar({ onToggleSidebar }: TopBarProps) {
  return (
    <div className={styles.topBar}>
      <button
        className={styles.toggleButton}
        onClick={onToggleSidebar}
        aria-label="Toggle sidebar"
      >
        <Menu size={20} />
      </button>
      <div className={styles.spacer} />
      <div className={styles.userArea}>
        <span className={styles.username}>Demo User</span>
      </div>
    </div>
  );
}
