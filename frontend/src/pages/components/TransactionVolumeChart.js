import { jsx as _jsx, Fragment as _Fragment, jsxs as _jsxs } from "react/jsx-runtime";
/**
 * Transaction Volume Chart component
 */
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, } from 'recharts';
import styles from './TransactionVolumeChart.module.css';
export function TransactionVolumeChart({ data }) {
    if (!data || data.length === 0) {
        return _jsx("div", { className: styles.empty, children: "No data available" });
    }
    // Format data for chart
    const chartData = data.map((item) => ({
        ...item,
        date: new Date(item.date).toLocaleDateString('en-US', {
            month: 'short',
            day: 'numeric',
        }),
    }));
    return (_jsx(ResponsiveContainer, { width: "100%", height: 300, children: _jsxs(BarChart, { data: chartData, margin: { top: 20, right: 30, left: 0, bottom: 20 }, children: [_jsx(CartesianGrid, { strokeDasharray: "3 3", stroke: "var(--color-border)" }), _jsx(XAxis, { dataKey: "date", stroke: "var(--color-text-secondary)", style: { fontSize: '12px' } }), _jsx(YAxis, { stroke: "var(--color-text-secondary)", style: { fontSize: '12px' } }), _jsx(Tooltip, { contentStyle: {
                        background: 'var(--color-surface)',
                        border: `1px solid var(--color-border)`,
                        borderRadius: 'var(--radius-sm)',
                    }, labelStyle: { color: 'var(--color-text-primary)' }, formatter: (value) => {
                        const num = Number(value);
                        return isNaN(num) ? value : num.toLocaleString();
                    } }), data[0]?.internalCount !== undefined && data[0]?.externalCount !== undefined ? (_jsxs(_Fragment, { children: [_jsx(Legend, {}), _jsx(Bar, { dataKey: "internalCount", fill: "var(--color-primary)", name: "Internal" }), _jsx(Bar, { dataKey: "externalCount", fill: "var(--color-graphite)", name: "External" })] })) : (_jsx(Bar, { dataKey: "count", fill: "var(--color-primary)", name: "Transactions" }))] }) }));
}
//# sourceMappingURL=TransactionVolumeChart.js.map