import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { UserCheck, ClipboardCheck, MessageSquareWarning, CalendarPlus } from 'lucide-react';
import axiosClient from '../../api/axiosClient';

export default function StaffDashboard() {
  const [stats, setStats] = useState({ pendingDocs: 0, confirmedPickups: 0, activeReturns: 0, openComplaints: 0 });

  useEffect(() => {
    Promise.all([
      axiosClient.get('/users/customers/pending'),
      axiosClient.get('/bookings'),
      axiosClient.get('/bookings/rentals?activeOnly=true'),
      axiosClient.get('/complaints'),
    ]).then(([pRes, bRes, rRes, cRes]) => {
      setStats({
        pendingDocs: pRes.data.length,
        confirmedPickups: bRes.data.filter((b) => b.status === 'CONFIRMED').length,
        activeReturns: rRes.data.length,
        openComplaints: cRes.data.filter((c) => c.status !== 'RESOLVED').length,
      });
    });
  }, []);

  const cards = [
    { label: 'Pending Verifications', value: stats.pendingDocs, icon: UserCheck, to: '/staff/verifications', color: 'text-amber-600 bg-amber-50' },
    { label: 'Awaiting Pickup Inspection', value: stats.confirmedPickups, icon: CalendarPlus, to: '/staff/inspections', color: 'text-blue-600 bg-blue-50' },
    { label: 'Active Rentals (Return Due)', value: stats.activeReturns, icon: ClipboardCheck, to: '/staff/inspections', color: 'text-indigo-600 bg-indigo-50' },
    { label: 'Open Complaints', value: stats.openComplaints, icon: MessageSquareWarning, to: '/staff/complaints', color: 'text-rose-600 bg-rose-50' },
  ];

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Branch Counter Dashboard</h2>
        <p className="text-sm text-slate-500">Manage customer verifications, vehicle handovers, return inspections, and support</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {cards.map((c) => {
          const Icon = c.icon;
          return (
            <Link key={c.label} to={c.to} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm hover:border-blue-400 transition">
              <div className={`w-10 h-10 rounded-lg ${c.color} flex items-center justify-center mb-3`}>
                <Icon className="w-5 h-5" />
              </div>
              <p className="text-2xl font-bold text-slate-900">{c.value}</p>
              <p className="text-xs font-medium text-slate-500 mt-0.5">{c.label}</p>
            </Link>
          );
        })}
      </div>
    </div>
  );
}
