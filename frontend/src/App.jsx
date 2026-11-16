import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ProtectedRoute } from './components/ProtectedRoute';
import { Layout } from './components/Layout';
import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { MastersPage } from './pages/MastersPage';
import { ProcurementPage } from './pages/ProcurementPage';
import { SalesPage } from './pages/SalesPage';
import { InventoryProductionPage } from './pages/InventoryProductionPage';
import { AccountingPage } from './pages/AccountingPage';
import { ReportsPage } from './pages/ReportsPage';
import { AdminAuditPage } from './pages/AdminAuditPage';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/*" element={
            <ProtectedRoute><Layout><Routes>
              <Route path="/" element={<DashboardPage />} />
              <Route path="/masters" element={<ProtectedRoute requiredPermissions={['MAS']}><MastersPage /></ProtectedRoute>} />
              <Route path="/procurement" element={<ProtectedRoute requiredPermissions={['PO', 'GRN', 'QC', 'PI']}><ProcurementPage /></ProtectedRoute>} />
              <Route path="/sales" element={<ProtectedRoute requiredPermissions={['SO', 'DC', 'SI']}><SalesPage /></ProtectedRoute>} />
              <Route path="/inventory" element={<InventoryProductionPage />} />
              <Route path="/accounting" element={<ProtectedRoute requiredPermissions={['VCH', 'GL']}><AccountingPage /></ProtectedRoute>} />
              <Route path="/reports" element={<ProtectedRoute requiredPermissions={['RPT']}><ReportsPage /></ProtectedRoute>} />
              <Route path="/admin" element={<ProtectedRoute requiredPermissions={['ADM']}><AdminAuditPage /></ProtectedRoute>} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes></Layout></ProtectedRoute>
          } />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
