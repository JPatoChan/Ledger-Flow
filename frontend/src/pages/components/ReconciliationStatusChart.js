import { jsx as _jsx, jsxs as _jsxs } from "react/jsx-runtime";
/**
 * Reconciliation Status Chart component
 */
import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip } from 'recharts';
import styles from './ReconciliationStatusChart.module.css';
export function ReconciliationStatusChart({ data }) {
    const chartData = [
        { name: 'Matched', value: data.matched },
        { name: 'Unmatched', value: data.unmatched },
    ];
    const total = data.matched + data.unmatched;
    const matchRate = total > 0 ? ((data.matched / total) * 100).toFixed(1) : 0;
    return (_jsxs("div", { className: styles.container, children: [_jsx(ResponsiveContainer, { width: "100%", height: 250, children: _jsxs(PieChart, { children: [_jsxs(Pie, { data: chartData, cx: "50%", cy: "50%", innerRadius: 60, outerRadius: 90, fill: "var(--color-primary)", dataKey: "value", label: (entry) => `${entry.name}`, children: [_jsx(Cell, { fill: "var(--color-primary)" }), _jsx(Cell, { fill: "var(--color-warning)" })] }), _jsx(Tooltip, { formatter: (value) => `${value} records`, contentStyle: {
                                background: 'var(--color-surface)',
                                border: `1px solid var(--color-border)`,
                                borderRadius: 'var(--radius-sm)',
                            }, labelStyle: { color: 'var(--color-text-primary)' } })] }) }), _jsx("div", { className: styles.stats, children: _jsxs("div", { className: styles.stat, children: [_jsx("span", { className: styles.label, children: "Match Rate" }), _jsxs("span", { className: styles.value, children: [matchRate, "%"] })] }) })] }));
}
//# sourceMappingURL=ReconciliationStatusChart.js.map