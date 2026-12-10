/**
 * Root application component with routing and query client provider
 */

import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { QueryClientProvider } from '@tanstack/react-query';
import { queryClient } from '@/api/queryClient';
import { Layout } from '@/components/common/Layout';
import { OverviewPage } from '@/pages/OverviewPage';
import { ReportingPage } from '@/pages/ReportingPage';
import '@/styles/global.css';

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route element={<Layout />}>
            <Route path="/" element={<OverviewPage />} />
            {/* Additional routes will be added here in Phase 2+ */}
            {/* <Route path="/transactions" element={<TransactionsPage />} /> */}
            {/* <Route path="/ingestion" element={<IngestionPage />} /> */}
            {/* <Route path="/reconciliation" element={<ReconciliationPage />} /> */}
            {/* <Route path="/batch" element={<BatchPage />} /> */}
            {/* <Route path="/anomalies" element={<AnomaliesPage />} /> */}
            <Route path="/reporting" element={<ReportingPage />} />
            {/* <Route path="/settings" element={<SettingsPage />} /> */}
          </Route>
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  );
}

export default App;
