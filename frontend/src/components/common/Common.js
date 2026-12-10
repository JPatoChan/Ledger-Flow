import { jsx as _jsx, jsxs as _jsxs, Fragment as _Fragment } from "react/jsx-runtime";
/**
 * Common UI components
 */
import { forwardRef } from 'react';
import styles from './Common.module.css';
export const Button = forwardRef(({ variant = 'primary', size = 'md', isLoading = false, disabled, children, className, ...props }, ref) => {
    const variantClass = styles[`button-${variant}`];
    const sizeClass = styles[`button-${size}`];
    return (_jsx("button", { ref: ref, disabled: disabled || isLoading, className: `${styles.button} ${variantClass} ${sizeClass} ${className || ''}`, ...props, children: isLoading ? '...' : children }));
});
Button.displayName = 'Button';
export const Card = forwardRef(({ variant = 'default', className, children, ...props }, ref) => {
    const variantClass = styles[`card-${variant}`];
    return (_jsx("div", { ref: ref, className: `${styles.card} ${variantClass} ${className || ''}`, ...props, children: children }));
});
Card.displayName = 'Card';
export const Badge = forwardRef(({ variant = 'neutral', size = 'md', className, children, ...props }, ref) => {
    const variantClass = styles[`badge-${variant}`];
    const sizeClass = styles[`badge-${size}`];
    return (_jsx("span", { ref: ref, className: `${styles.badge} ${variantClass} ${sizeClass} ${className || ''}`, ...props, children: children }));
});
Badge.displayName = 'Badge';
export const Input = forwardRef(({ error, className, ...props }, ref) => {
    return (_jsxs("div", { className: styles.inputWrapper, children: [_jsx("input", { ref: ref, className: `${styles.input} ${error ? styles['input-error'] : ''} ${className || ''}`, ...props }), error && _jsx("span", { className: styles.inputError, children: error })] }));
});
Input.displayName = 'Input';
export const Select = forwardRef(({ error, options, className, ...props }, ref) => {
    return (_jsxs("div", { className: styles.selectWrapper, children: [_jsx("select", { ref: ref, className: `${styles.select} ${error ? styles['select-error'] : ''} ${className || ''}`, ...props, children: options.map((option) => (_jsx("option", { value: option.value, children: option.label }, option.value))) }), error && _jsx("span", { className: styles.selectError, children: error })] }));
});
Select.displayName = 'Select';
export function Skeleton({ width = '100%', height = 20, count = 1, className, ...props }) {
    return (_jsx(_Fragment, { children: Array.from({ length: count }).map((_, i) => (_jsx("div", { className: `${styles.skeleton} ${className || ''}`, style: {
                width: typeof width === 'number' ? `${width}px` : width,
                height: typeof height === 'number' ? `${height}px` : height,
            }, ...props }, i))) }));
}
export function EmptyState({ title, description, action, className, ...props }) {
    return (_jsxs("div", { className: `${styles.emptyState} ${className || ''}`, ...props, children: [_jsx("div", { className: styles.emptyStateIcon, children: "\uD83D\uDCED" }), _jsx("h3", { className: styles.emptyStateTitle, children: title }), description && _jsx("p", { className: styles.emptyStateDescription, children: description }), action && _jsx("div", { className: styles.emptyStateAction, children: action })] }));
}
export function ErrorState({ error, action, className, ...props }) {
    return (_jsxs("div", { className: `${styles.errorState} ${className || ''}`, ...props, children: [_jsx("div", { className: styles.errorStateIcon, children: "\u26A0\uFE0F" }), _jsx("p", { className: styles.errorStateMessage, children: error }), action && _jsx("div", { className: styles.errorStateAction, children: action })] }));
}
export function PageHeader({ title, description, action, className, ...props }) {
    return (_jsxs("div", { className: `${styles.pageHeader} ${className || ''}`, ...props, children: [_jsxs("div", { className: styles.pageHeaderContent, children: [_jsx("h1", { className: styles.pageTitle, children: title }), description && (_jsx("p", { className: styles.pageDescription, children: description }))] }), action && _jsx("div", { className: styles.pageHeaderAction, children: action })] }));
}
//# sourceMappingURL=Common.js.map