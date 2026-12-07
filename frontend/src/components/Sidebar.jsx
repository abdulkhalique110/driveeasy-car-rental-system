import React from 'react';
import { NavLink } from 'react-router-dom';
import {
  LayoutDashboard, Search, CalendarCheck, UserCheck, ClipboardCheck,
  MessageSquareWarning, Car, Users, Wrench, MapPin, Building2, ShieldCheck, BarChart3, Navigation
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const MENU_BY_ROLE = {
  CUSTOMER: [
    { to: '/customer', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/customer/search', label: 'Search & Book', icon: Search },
    { to: '/customer/bookings', label: 'My Bookings', icon: CalendarCheck },
  ],
  BRANCH_STAFF: [
    { to: '/staff', label: 'Counter Dashboard', icon: LayoutDashboard, end: true },
    { to: '/staff/verifications', label: 'Verification Queue', icon: UserCheck },
    { to: '/staff/walk-in', label: 'Walk-In Booking', icon: CalendarCheck },
    { to: '/staff/inspections', label: 'Pickup & Return', icon: ClipboardCheck },
    { to: '/staff/complaints', label: 'Complaints', icon: MessageSquareWarning },
  ],
  DRIVER: [
    { to: '/driver', label: 'My Assigned Trips', icon: Navigation, end: true },
  ],
  FLEET_MANAGER: [
    { to: '/manager', label: 'Fleet Analytics', icon: LayoutDashboard, end: true },
    { to: '/manager/inventory', label: 'Fleet Inventory', icon: Car },
    { to: '/manager/drivers', label: 'Driver Dispatch', icon: Users },
    { to: '/manager/maintenance', label: 'Maintenance', icon: Wrench },
    { to: '/manager/gps', label: 'GPS Tracking', icon: MapPin },
  ],
  ADMIN: [
    { to: '/admin', label: 'Admin Overview', icon: LayoutDashboard, end: true },
    { to: '/admin/branches-users', label: 'Branches & Users', icon: Building2 },
    { to: '/admin/rates-policies', label: 'Rates & Policies', icon: ShieldCheck },
    { to: '/admin/reports', label: 'Reports & Export', icon: BarChart3 },
    { to: '/manager/inventory', label: 'Fleet Inventory', icon: Car },
    { to: '/staff/verifications', label: 'Verifications', icon: UserCheck },
    { to: '/staff/complaints', label: 'Complaints', icon: MessageSquareWarning },
  ],
};

export default function Sidebar() {
  const { user } = useAuth();
  if (!user) return null;

  const items = MENU_BY_ROLE[user.role] || [];

  return (
    <aside className="w-64 bg-slate-900 text-slate-300 min-h-[calc(100vh-4rem)] p-4 hidden md:flex flex-col gap-1 shrink-0">
      <p className="px-3 py-2 text-[11px] font-semibold uppercase tracking-wider text-slate-500">
        {user.role?.replaceAll('_', ' ')} Portal
      </p>
      {items.map((item) => {
        const Icon = item.icon;
        return (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.end}
            className={({ isActive }) =>
              `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition ${
                isActive
                  ? 'bg-blue-600 text-white shadow-sm'
                  : 'text-slate-300 hover:bg-slate-800 hover:text-white'
              }`
            }
          >
            <Icon className="w-4 h-4 shrink-0" />
            {item.label}
          </NavLink>
        );
      })}
    </aside>
  );
}
