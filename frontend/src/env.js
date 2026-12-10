export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
export const isProduction = import.meta.env.PROD;
export const isDevelopment = import.meta.env.DEV;
export function getEnvVariable(key, defaultValue = '') {
    const value = import.meta.env?.[key] ?? defaultValue;
    return value || defaultValue;
}
//# sourceMappingURL=env.js.map