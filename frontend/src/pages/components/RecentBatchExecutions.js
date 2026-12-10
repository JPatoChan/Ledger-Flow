import { jsx as _jsx, jsxs as _jsxs } from "react/jsx-runtime";
/**
 * Recent Batch Executions table component
 */
import { useBatchStats } from '@/api/hooks';
import { Badge, EmptyState } from '@/components/common/Common';
import styles from './RecentBatchExecutions.module.css';
export function RecentBatchExecutions() {
    const { data: stats, isPending, isError } = useBatchStats();
    if (isPending) {
        return _jsx("div", { className: styles.loading, children: "Loading batch statistics..." });
    }
    if (isError) {
        return _jsx("div", { className: styles.error, children: "Failed to load batch statistics" });
    }
    if (!stats) {
        return (_jsx(EmptyState, { title: "No batch executions", description: "Batch jobs have not been executed yet." }));
    }
    const typedStats = stats;
    return (_jsx("div", { className: styles.table, children: _jsxs("div", { className: styles.row, children: [_jsxs("div", { className: styles.cell, children: [_jsx("span", { className: styles.label, children: "Internal Transactions" }), _jsx("span", { className: styles.value, children: typedStats.internalTransactions })] }), _jsxs("div", { className: styles.cell, children: [_jsx("span", { className: styles.label, children: "External Transactions" }), _jsx("span", { className: styles.value, children: typedStats.externalTransactions })] }), _jsxs("div", { className: styles.cell, children: [_jsx("span", { className: styles.label, children: "Rejected Records" }), _jsx("span", { className: styles.value, children: typedStats.rejectedRecords })] }), _jsxs("div", { className: styles.cell, children: [_jsx("span", { className: styles.label, children: "Internal Processed" }), _jsx("span", { className: styles.value, children: typedStats.internalProcessed })] }), _jsxs("div", { className: styles.cell, children: [_jsx("span", { className: styles.label, children: "External Processed" }), _jsx("span", { className: styles.value, children: typedStats.externalProcessed })] }), _jsxs("div", { className: styles.cell, children: [_jsx("span", { className: styles.label, children: "Internal Rejected" }), _jsx(Badge, { variant: "warning", size: "sm", children: typedStats.internalRejected })] }), _jsxs("div", { className: styles.cell, children: [_jsx("span", { className: styles.label, children: "External Rejected" }), _jsx(Badge, { variant: "warning", size: "sm", children: typedStats.externalRejected })] })] }) }));
}
//# sourceMappingURL=RecentBatchExecutions.js.map