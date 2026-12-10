/**
 * Transaction Volume Chart component
 */
export interface TransactionVolumeData {
    date: string;
    internalCount?: number;
    externalCount?: number;
    count?: number;
    totalAmount?: string;
}
export interface TransactionVolumeChartProps {
    data: TransactionVolumeData[];
}
export declare function TransactionVolumeChart({ data }: TransactionVolumeChartProps): import("react").JSX.Element;
//# sourceMappingURL=TransactionVolumeChart.d.ts.map