/**
 * Common UI components
 */
import { HTMLAttributes } from 'react';
export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
    variant?: 'primary' | 'secondary' | 'danger' | 'ghost';
    size?: 'sm' | 'md' | 'lg';
    isLoading?: boolean;
}
export declare const Button: import("react").ForwardRefExoticComponent<ButtonProps & import("react").RefAttributes<HTMLButtonElement>>;
export interface CardProps extends HTMLAttributes<HTMLDivElement> {
    variant?: 'default' | 'elevated';
}
export declare const Card: import("react").ForwardRefExoticComponent<CardProps & import("react").RefAttributes<HTMLDivElement>>;
export interface BadgeProps extends HTMLAttributes<HTMLSpanElement> {
    variant?: 'success' | 'warning' | 'error' | 'info' | 'neutral';
    size?: 'sm' | 'md';
}
export declare const Badge: import("react").ForwardRefExoticComponent<BadgeProps & import("react").RefAttributes<HTMLSpanElement>>;
export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
    error?: string;
}
export declare const Input: import("react").ForwardRefExoticComponent<InputProps & import("react").RefAttributes<HTMLInputElement>>;
export interface SelectProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
    error?: string;
    options: Array<{
        value: string;
        label: string;
    }>;
}
export declare const Select: import("react").ForwardRefExoticComponent<SelectProps & import("react").RefAttributes<HTMLSelectElement>>;
export interface SkeletonProps extends HTMLAttributes<HTMLDivElement> {
    width?: string | number;
    height?: string | number;
    count?: number;
}
export declare function Skeleton({ width, height, count, className, ...props }: SkeletonProps): import("react").JSX.Element;
export interface EmptyStateProps extends HTMLAttributes<HTMLDivElement> {
    title: string;
    description?: string;
    action?: React.ReactNode;
}
export declare function EmptyState({ title, description, action, className, ...props }: EmptyStateProps): import("react").JSX.Element;
export interface ErrorStateProps extends HTMLAttributes<HTMLDivElement> {
    error: string;
    action?: React.ReactNode;
}
export declare function ErrorState({ error, action, className, ...props }: ErrorStateProps): import("react").JSX.Element;
export interface PageHeaderProps extends HTMLAttributes<HTMLDivElement> {
    title: string;
    description?: string;
    action?: React.ReactNode;
}
export declare function PageHeader({ title, description, action, className, ...props }: PageHeaderProps): import("react").JSX.Element;
//# sourceMappingURL=Common.d.ts.map