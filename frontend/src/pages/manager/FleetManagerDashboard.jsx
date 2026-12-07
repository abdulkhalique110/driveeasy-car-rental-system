import React, { useState, useEffect } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from 'recharts';
import { Car, Activity, AlertTriangle, Banknote } from 'lucide-react';
import axiosClient, { formatPKR } from '../../api/axiosClient';

const PIE_COLORS = ['#10b981', '#3b82f6', '#6366f1', '#f97316', '#94a3b8'];

export default function FleetManagerDashboard() {
  const [data, setData] = useState(null);

  useEffect(() => {
    axiosClient.get('/reports/analytics').then((r) => setData(r.data));
  }, []);

  if (!data) {
    return <div className="p-8 text-sm text-slate-500">Loading fleet analytics...</div>;
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Fleet Logistics & Analytics Dashboard</h2>
        <p className="text-sm text-slate-500">Live branch revenue, fleet utilization, and maintenance alerts</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <Banknote className="w-5 h-5 text-emerald-600 mb-2" />
          <p className="text-xl font-bold text-slate-900">{formatPKR(data.totalRevenue)}</p>
          <p className="text-xs text-slate-500">Total Fleet Revenue</p>
        </div>
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <Car className="w-5 h-5 text-blue-600 mb-2" />
          <p className="text-xl font-bold text-slate-900">{data.totalVehicles}</p>
          <p className="text-xs text-slate-500">Registered Vehicles</p>
        </div>
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <Activity className="w-5 h-5 text-indigo-600 mb-2" />
          <p className="text-xl font-bold text-slate-900">{data.activeRentalsCount} Active ({data.lateRentalsCount} Late)</p>
          <p className="text-xs text-slate-500">Live Rentals</p>
        </div>
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <AlertTriangle className="w-5 h-5 text-orange-600 mb-2" />
          <p className="text-xl font-bold text-slate-900">{data.maintenanceAlertsCount}</p>
          <p className="text-xs text-slate-500">Pending / Overdue Maintenance</p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <h3 className="font-bold text-slate-900 text-sm mb-4">Revenue per Branch (PKR)</h3>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.revenueByBranch}>
                <XAxis dataKey="branchName" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 10 }} />
                <Tooltip />
                <Bar dataKey="revenue" fill="#2563eb" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <h3 className="font-bold text-slate-900 text-sm mb-4">Fleet Usage Breakdown</h3>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={data.fleetUsage} dataKey="count" nameKey="status" cx="50%" cy="50%" innerRadius={55} outerRadius={90} paddingAngle={3}>
                  {data.fleetUsage.map((_, idx) => (
                    <Cell key={idx} fill={PIE_COLORS[idx % PIE_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend wrapperStyle={{ fontSize: '11px' }} />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
        <h3 className="font-bold text-slate-900 text-sm mb-3">Most Rented Vehicles</h3>
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50">
              <tr>
                <th className="px-4 py-2">Vehicle</th>
                <th className="px-4 py-2">Reg No</th>
                <th className="px-4 py-2">Category</th>
                <th className="px-4 py-2">Rentals Count</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {data.topVehicles.map((v) => (
                <tr key={v.vehicleId}>
                  <td className="px-4 py-2.5 font-semibold">{v.name}</td>
                  <td className="px-4 py-2.5 text-slate-600">{v.registrationNo}</td>
                  <td className="px-4 py-2.5 text-xs">{v.category}</td>
                  <td className="px-4 py-2.5 font-bold text-blue-600">{v.rentalsCount}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
