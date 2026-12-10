/**
 * Common UI components
 */

import { forwardRef, HTMLAttributes } from 'react';
import styles from './Common.module.css';

// ============================================================================
// BUTTON
// ============================================================================

export interface ButtonProps
  extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'danger' | 'ghost';
  size?: 'sm' | 'md' | 'lg';
  isLoading?: boolean;
}

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  (
    {
      variant = 'primary',
      size = 'md',
      isLoading = false,
      disabled,
      children,
      className,
      ...props
    },
    ref
  ) => {
    const variantClass = styles[`button-${variant}`];
    const sizeClass = styles[`button-${size}`];
    return (
      <button
        ref={ref}
        disabled={disabled || isLoading}
        className={`${styles.button} ${variantClass} ${sizeClass} ${className || ''}`}
        {...props}
      >
        {isLoading ? '...' : children}
      </button>
    );
  }
);

Button.displayName = 'Button';

// ============================================================================
// CARD
// ============================================================================

export interface CardProps extends HTMLAttributes<HTMLDivElement> {
  variant?: 'default' | 'elevated';
}

export const Card = forwardRef<HTMLDivElement, CardProps>(
  ({ variant = 'default', className, children, ...props }, ref) => {
    const variantClass = styles[`card-${variant}`];
    return (
      <div
        ref={ref}
        className={`${styles.card} ${variantClass} ${className || ''}`}
        {...props}
      >
        {children}
      </div>
    );
  }
);

Card.displayName = 'Card';

// ============================================================================
// BADGE / STATUS INDICATOR
// ============================================================================

export interface BadgeProps extends HTMLAttributes<HTMLSpanElement> {
  variant?: 'success' | 'warning' | 'error' | 'info' | 'neutral';
  size?: 'sm' | 'md';
}

export const Badge = forwardRef<HTMLSpanElement, BadgeProps>(
  ({ variant = 'neutral', size = 'md', className, children, ...props }, ref) => {
    const variantClass = styles[`badge-${variant}`];
    const sizeClass = styles[`badge-${size}`];
    return (
      <span
        ref={ref}
        className={`${styles.badge} ${variantClass} ${sizeClass} ${className || ''}`}
        {...props}
      >
        {children}
      </span>
    );
  }
);

Badge.displayName = 'Badge';

// ============================================================================
// INPUT
// ============================================================================

export interface InputProps
  extends React.InputHTMLAttributes<HTMLInputElement> {
  error?: string;
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ error, className, ...props }, ref) => {
    return (
      <div className={styles.inputWrapper}>
        <input
          ref={ref}
          className={`${styles.input} ${error ? styles['input-error'] : ''} ${
            className || ''
          }`}
          {...props}
        />
        {error && <span className={styles.inputError}>{error}</span>}
      </div>
    );
  }
);

Input.displayName = 'Input';

// ============================================================================
// SELECT
// ============================================================================

export interface SelectProps
  extends React.SelectHTMLAttributes<HTMLSelectElement> {
  error?: string;
  options: Array<{ value: string; label: string }>;
}

export const Select = forwardRef<HTMLSelectElement, SelectProps>(
  ({ error, options, className, ...props }, ref) => {
    return (
      <div className={styles.selectWrapper}>
        <select
          ref={ref}
          className={`${styles.select} ${error ? styles['select-error'] : ''} ${
            className || ''
          }`}
          {...props}
        >
          {options.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
        {error && <span className={styles.selectError}>{error}</span>}
      </div>
    );
  }
);

Select.displayName = 'Select';

// ============================================================================
// LOADING SKELETON
// ============================================================================

export interface SkeletonProps extends HTMLAttributes<HTMLDivElement> {
  width?: string | number;
  height?: string | number;
  count?: number;
}

export function Skeleton({
  width = '100%',
  height = 20,
  count = 1,
  className,
  ...props
}: SkeletonProps) {
  return (
    <>
      {Array.from({ length: count }).map((_, i) => (
        <div
          key={i}
          className={`${styles.skeleton} ${className || ''}`}
          style={{
            width: typeof width === 'number' ? `${width}px` : width,
            height: typeof height === 'number' ? `${height}px` : height,
          }}
          {...props}
        />
      ))}
    </>
  );
}

// ============================================================================
// EMPTY STATE
// ============================================================================

export interface EmptyStateProps extends HTMLAttributes<HTMLDivElement> {
  title: string;
  description?: string;
  action?: React.ReactNode;
}

export function EmptyState({
  title,
  description,
  action,
  className,
  ...props
}: EmptyStateProps) {
  return (
    <div className={`${styles.emptyState} ${className || ''}`} {...props}>
      <div className={styles.emptyStateIcon}>📭</div>
      <h3 className={styles.emptyStateTitle}>{title}</h3>
      {description && <p className={styles.emptyStateDescription}>{description}</p>}
      {action && <div className={styles.emptyStateAction}>{action}</div>}
    </div>
  );
}

// ============================================================================
// ERROR STATE
// ============================================================================

export interface ErrorStateProps extends HTMLAttributes<HTMLDivElement> {
  error: string;
  action?: React.ReactNode;
}

export function ErrorState({ error, action, className, ...props }: ErrorStateProps) {
  return (
    <div className={`${styles.errorState} ${className || ''}`} {...props}>
      <div className={styles.errorStateIcon}>⚠️</div>
      <p className={styles.errorStateMessage}>{error}</p>
      {action && <div className={styles.errorStateAction}>{action}</div>}
    </div>
  );
}

// ============================================================================
// PAGE HEADER
// ============================================================================

export interface PageHeaderProps extends HTMLAttributes<HTMLDivElement> {
  title: string;
  description?: string;
  action?: React.ReactNode;
}

export function PageHeader({
  title,
  description,
  action,
  className,
  ...props
}: PageHeaderProps) {
  return (
    <div className={`${styles.pageHeader} ${className || ''}`} {...props}>
      <div className={styles.pageHeaderContent}>
        <h1 className={styles.pageTitle}>{title}</h1>
        {description && (
          <p className={styles.pageDescription}>{description}</p>
        )}
      </div>
      {action && <div className={styles.pageHeaderAction}>{action}</div>}
    </div>
  );
}
