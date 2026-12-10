import { jsx as _jsx, jsxs as _jsxs } from "react/jsx-runtime";
/**
 * Top navigation bar component
 */
import { Menu } from 'lucide-react';
import styles from './TopBar.module.css';
export function TopBar({ onToggleSidebar }) {
    return (_jsxs("div", { className: styles.topBar, children: [_jsx("button", { className: styles.toggleButton, onClick: onToggleSidebar, "aria-label": "Toggle sidebar", children: _jsx(Menu, { size: 20 }) }), _jsx("div", { className: styles.spacer }), _jsx("div", { className: styles.userArea, children: _jsx("span", { className: styles.username, children: "Demo User" }) })] }));
}
//# sourceMappingURL=TopBar.js.map