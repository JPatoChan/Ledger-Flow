export const API_BASE_URL = (import.meta as any).env.VITE_API_URL || 'http://localhost:8080';

export const isProduction = (import.meta as any).env.PROD;
export const isDevelopment = (import.meta as any).env.DEV;

export function getEnvVariable(key: string, defaultValue = ''): string {
  const value = (import.meta as any).env?.[key] ?? defaultValue;
  return value || defaultValue;
}
