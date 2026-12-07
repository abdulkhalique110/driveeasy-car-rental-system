import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar from './components/Navbar';
import Sidebar from './components/Sidebar';
import ProtectedRoute from './components/ProtectedRoute';

import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';

import CustomerDashboard from './pages/customer/CustomerDashboard';
import SearchVehiclesPage from './pages/customer/SearchVehiclesPage';
import MyBookingsPage from './pages/customer/MyBookingsPage';

import StaffDashboard from './pages/staff/StaffDashboard';
import VerificationQueuePage from './pages/staff/VerificationQueuePage';
import WalkInBookingPage from './pages/staff/WalkInBookingPage';
import InspectionWorkflowPage from './pages/staff/InspectionWorkflowPage';
import ComplaintsResolutionPage from './pages/staff/ComplaintsResolutionPage';

import DriverDashboard from './pages/driver/DriverDashboard';

import FleetManagerDashboard from './pages/manager/FleetManagerDashboard';
import FleetInventoryPage from './pages/manager/FleetInventoryPage';
import DriverAssignmentPage from './pages/manager/DriverAssignmentPage';
import MaintenancePage from './pages/manager/MaintenancePage';
import GpsTrackingPage from './pages/manager/GpsTrackingPage';

import AdminDashboard from './pages/admin/AdminDashboard';
import BranchesUsersPage from './pages/admin/BranchesUsersPage';
import RatesPoliciesPage from './pages/admin/RatesPoliciesPage';
import ReportsExportPage from './pages/admin/ReportsExportPage';

function AppLayout({ children }) {
  return (
    <div className="min-h-screen flex flex-col bg-slate-50">
      <Navbar />
      <div className="flex flex-1">
        <Sidebar />
        <main className="flex-1 p-6 max-w-7xl mx-auto w-full">{children}</main>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          {/* Customer Routes */}
          <Route path="/customer" element={<ProtectedRoute allowedRoles={['CUSTOMER']}><AppLayout><CustomerDashboard /></AppLayout></ProtectedRoute>} />
          <Route path="/customer/search" element={<ProtectedRoute allowedRoles={['CUSTOMER']}><AppLayout><SearchVehiclesPage /></AppLayout></ProtectedRoute>} />
          <Route path="/customer/bookings" element={<ProtectedRoute allowedRoles={['CUSTOMER']}><AppLayout><MyBookingsPage /></AppLayout></ProtectedRoute>} />

          {/* Branch Staff Routes */}
          <Route path="/staff" element={<ProtectedRoute allowedRoles={['BRANCH_STAFF']}><AppLayout><StaffDashboard /></AppLayout></ProtectedRoute>} />
          <Route path="/staff/verifications" element={<ProtectedRoute allowedRoles={['BRANCH_STAFF', 'ADMIN']}><AppLayout><VerificationQueuePage /></AppLayout></ProtectedRoute>} />
          <Route path="/staff/walk-in" element={<ProtectedRoute allowedRoles={['BRANCH_STAFF', 'ADMIN']}><AppLayout><WalkInBookingPage /></AppLayout></ProtectedRoute>} />
          <Route path="/staff/inspections" element={<ProtectedRoute allowedRoles={['BRANCH_STAFF', 'ADMIN']}><AppLayout><InspectionWorkflowPage /></AppLayout></ProtectedRoute>} />
          <Route path="/staff/complaints" element={<ProtectedRoute allowedRoles={['BRANCH_STAFF', 'ADMIN']}><AppLayout><ComplaintsResolutionPage /></AppLayout></ProtectedRoute>} />

          {/* Driver Routes */}
          <Route path="/driver" element={<ProtectedRoute allowedRoles={['DRIVER']}><AppLayout><DriverDashboard /></AppLayout></ProtectedRoute>} />

          {/* Fleet Manager Routes */}
          <Route path="/manager" element={<ProtectedRoute allowedRoles={['FLEET_MANAGER']}><AppLayout><FleetManagerDashboard /></AppLayout></ProtectedRoute>} />
          <Route path="/manager/inventory" element={<ProtectedRoute allowedRoles={['FLEET_MANAGER', 'ADMIN']}><AppLayout><FleetInventoryPage /></AppLayout></ProtectedRoute>} />
          <Route path="/manager/drivers" element={<ProtectedRoute allowedRoles={['FLEET_MANAGER', 'ADMIN']}><AppLayout><DriverAssignmentPage /></AppLayout></ProtectedRoute>} />
          <Route path="/manager/maintenance" element={<ProtectedRoute allowedRoles={['FLEET_MANAGER', 'ADMIN']}><AppLayout><MaintenancePage /></AppLayout></ProtectedRoute>} />
          <Route path="/manager/gps" element={<ProtectedRoute allowedRoles={['FLEET_MANAGER', 'ADMIN']}><AppLayout><GpsTrackingPage /></AppLayout></ProtectedRoute>} />

          {/* Admin Routes */}
          <Route path="/admin" element={<ProtectedRoute allowedRoles={['ADMIN']}><AppLayout><AdminDashboard /></AppLayout></ProtectedRoute>} />
          <Route path="/admin/branches-users" element={<ProtectedRoute allowedRoles={['ADMIN']}><AppLayout><BranchesUsersPage /></AppLayout></ProtectedRoute>} />
          <Route path="/admin/rates-policies" element={<ProtectedRoute allowedRoles={['ADMIN']}><AppLayout><RatesPoliciesPage /></AppLayout></ProtectedRoute>} />
          <Route path="/admin/reports" element={<ProtectedRoute allowedRoles={['ADMIN', 'FLEET_MANAGER']}><AppLayout><ReportsExportPage /></AppLayout></ProtectedRoute>} />

          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
