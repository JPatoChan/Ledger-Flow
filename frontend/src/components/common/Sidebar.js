import { jsx as _jsx, jsxs as _jsxs, Fragment as _Fragment } from "react/jsx-runtime";
/**
 * Sidebar navigation component
 */
import { Link, useLocation } from 'react-router-dom';
import { Home, TrendingUp, Upload, RefreshCw, AlertCircle, FileText, Settings, X, } from 'lucide-react';
import styles from './Sidebar.module.css';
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
export function Sidebar({ isOpen, onToggle }) {
    const location = useLocation();
    return (_jsxs(_Fragment, { children: [isOpen && (_jsx("div", { className: styles.overlay, onClick: onToggle })), _jsxs("aside", { className: `${styles.sidebar} ${isOpen ? styles.open : styles.closed}`, children: [_jsxs("div", { className: styles.header, children: [_jsxs("div", { className: styles.logo, children: [_jsx("div", { className: styles.monogram, children: "LF" }), _jsx("span", { className: styles.title, children: "Ledger-Flow" })] }), _jsx("button", { className: styles.closeButton, onClick: onToggle, "aria-label": "Close sidebar", children: _jsx(X, { size: 20 }) })] }), _jsx("nav", { className: styles.nav, children: _jsx("ul", { className: styles.navList, children: navigationItems.map((item) => {
                                const Icon = item.icon;
                                const isActive = location.pathname === item.path;
                                return (_jsx("li", { children: _jsxs(Link, { to: item.path, className: `${styles.navItem} ${isActive ? styles.active : ''}`, onClick: () => {
                                            // Close sidebar on mobile after navigation
                                            if (window.innerWidth < 768) {
                                                onToggle();
                                            }
                                        }, children: [_jsx(Icon, { size: 20 }), _jsx("span", { children: item.label })] }) }, item.path));
                            }) }) }), _jsx("div", { className: styles.footer, children: _jsxs("div", { className: styles.demoIndicator, children: [_jsx("span", { className: styles.badge, children: "DEMO" }), _jsx("span", { className: styles.text, children: "Synthetic data" })] }) })] })] }));
}
//# sourceMappingURL=Sidebar.js.map