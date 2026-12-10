/**
 * Shared TanStack Query client instance
 */
import { QueryClient } from '@tanstack/react-query';
export const queryClient = new QueryClient({
    defaultOptions: {
        queries: {
            staleTime: 5 * 60 * 1000, // 5 minutes
            gcTime: 10 * 60 * 1000, // 10 minutes
            retry: 1,
            retryDelay: 1000,
        },
        mutations: {
            retry: 0, // Don't retry mutations by default
        },
    },
});
//# sourceMappingURL=queryClient.js.map