import { jsx as _jsx, jsxs as _jsxs } from "react/jsx-runtime";
import styles from './KPICard.module.css';
export function KPICard({ label, value, icon: Icon, variant = 'default', trend, }) {
    return (_jsxs("div", { className: `${styles.card} ${styles[`card-${variant}`]}`, children: [_jsxs("div", { className: styles.header, children: [_jsx("span", { className: styles.label, children: label }), Icon && _jsx(Icon, { size: 20, className: styles.icon })] }), _jsx("div", { className: styles.value, children: value }), trend && (_jsxs("div", { className: styles.trend, children: [_jsxs("span", { className: styles.trendValue, children: [trend.value > 0 ? '↑' : '↓', " ", Math.abs(trend.value), "%"] }), _jsx("span", { className: styles.trendLabel, children: trend.label })] }))] }));
}
//# sourceMappingURL=KPICard.js.map