import { jsx as _jsx, jsxs as _jsxs } from "react/jsx-runtime";
/**
 * Root application layout component
 * Provides navigation, top bar, and main content area
 */
import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { Sidebar } from './Sidebar';
import { TopBar } from './TopBar';
import { Breadcrumbs } from './Breadcrumbs';
import styles from './Layout.module.css';
export function Layout() {
    const [sidebarOpen, setSidebarOpen] = useState(true);
    return (_jsxs("div", { className: styles.layout, children: [_jsx(Sidebar, { isOpen: sidebarOpen, onToggle: () => setSidebarOpen(!sidebarOpen) }), _jsxs("div", { className: styles.mainArea, children: [_jsx(TopBar, { onToggleSidebar: () => setSidebarOpen(!sidebarOpen) }), _jsxs("main", { className: styles.main, children: [_jsx(Breadcrumbs, {}), _jsx(Outlet, {})] })] })] }));
}
//# sourceMappingURL=Layout.js.map