import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import { Layout } from './components/Layout';
import { LoadingSpinner } from './components/UI';
import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { StudentProfilePage } from './pages/StudentProfilePage';
import { StudentsDirectoryPage } from './pages/StudentsDirectoryPage';
import { CompaniesPage } from './pages/CompaniesPage';
import { DrivesPage } from './pages/DrivesPage';
import { ApplicationsPage } from './pages/ApplicationsPage';
import { TestsAndInterviewsPage } from './pages/TestsAndInterviewsPage';
import { NotificationsPage } from './pages/NotificationsPage';
import { AdminPage } from './pages/AdminPage';
import type { Role } from './types';

function Protected({ children, roles }: { children: React.ReactNode; roles?: Role[] }) {
  const { user, loading } = useAuth();
  if (loading) return <LoadingSpinner label="Verifying session..." />;
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to="/dashboard" replace />;
  return <Layout>{children}</Layout>;
}

function AppRoutes() {
  const { user } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/dashboard" replace /> : <LoginPage />} />
      <Route path="/dashboard" element={<Protected><DashboardPage /></Protected>} />
      <Route path="/profile" element={<Protected roles={['STUDENT']}><StudentProfilePage /></Protected>} />
      <Route path="/students" element={<Protected roles={['ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER']}><StudentsDirectoryPage /></Protected>} />
      <Route path="/companies" element={<Protected><CompaniesPage /></Protected>} />
      <Route path="/drives" element={<Protected><DrivesPage /></Protected>} />
      <Route path="/applications" element={<Protected><ApplicationsPage /></Protected>} />
      <Route path="/assessments" element={<Protected><TestsAndInterviewsPage /></Protected>} />
      <Route path="/notifications" element={<Protected><NotificationsPage /></Protected>} />
      <Route path="/admin" element={<Protected roles={['ADMIN', 'PLACEMENT_OFFICER']}><AdminPage /></Protected>} />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}
