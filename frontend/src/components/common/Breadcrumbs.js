import { jsx as _jsx, jsxs as _jsxs } from "react/jsx-runtime";
/**
 * Breadcrumb navigation component
 */
import { useLocation, Link } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';
import styles from './Breadcrumbs.module.css';
const breadcrumbMap = {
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
    return (_jsxs("nav", { className: styles.breadcrumbs, "aria-label": "Breadcrumb", children: [_jsx(Link, { to: "/", className: styles.link, children: "Home" }), pathSegments.map((segment, index) => (_jsxs("div", { className: styles.separator, children: [_jsx(ChevronRight, { size: 16 }), index === pathSegments.length - 1 ? (_jsx("span", { className: styles.current, children: segment.label })) : (_jsx(Link, { to: segment.path, className: styles.link, children: segment.label }))] }, segment.path)))] }));
}
//# sourceMappingURL=Breadcrumbs.js.map