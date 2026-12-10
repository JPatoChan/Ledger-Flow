/**
 * KPI Card component for displaying key metrics
 */
import { LucideIcon } from 'lucide-react';
export interface KPICardProps {
    label: string;
    value: string | number;
    icon?: LucideIcon;
    variant?: 'default' | 'warning' | 'error' | 'success';
    trend?: {
        value: number;
        label: string;
    };
}
export declare function KPICard({ label, value, icon: Icon, variant, trend, }: KPICardProps): import("react").JSX.Element;
//# sourceMappingURL=KPICard.d.ts.map