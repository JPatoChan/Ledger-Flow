import { jsx as _jsx } from "react/jsx-runtime";
/**
 * Root application component with routing and query client provider
 */
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { QueryClientProvider } from '@tanstack/react-query';
import { queryClient } from '@/api/queryClient';
import { Layout } from '@/components/common/Layout';
import { OverviewPage } from '@/pages/OverviewPage';
import '@/styles/global.css';
function App() {
    return (_jsx(QueryClientProvider, { client: queryClient, children: _jsx(BrowserRouter, { children: _jsx(Routes, { children: _jsx(Route, { element: _jsx(Layout, {}), children: _jsx(Route, { path: "/", element: _jsx(OverviewPage, {}) }) }) }) }) }));
}
export default App;
//# sourceMappingURL=App.js.map