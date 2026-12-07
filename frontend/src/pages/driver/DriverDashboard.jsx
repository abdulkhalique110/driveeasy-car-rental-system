import React, { useState, useEffect } from 'react';
import { Navigation, CheckCircle2, Play } from 'lucide-react';
import axiosClient, { getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';
import { useAuth } from '../../context/AuthContext';

export default function DriverDashboard() {
  const { user, refreshMe } = useAuth();
  const [trips, setTrips] = useState([]);
  const [err, setErr] = useState('');

  const load = async () => {
    const { data } = await axiosClient.get('/bookings/driver/my-trips');
    setTrips(data);
  };

  useEffect(() => {
    load();
  }, []);

  const updateStatus = async (assignmentId, status) => {
    setErr('');
    try {
      await axiosClient.patch(`/bookings/driver/trips/${assignmentId}/status`, { status });
      await load();
      await refreshMe();
    } catch (e) { setErr(getErrorMessage(e)); }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Chauffeur Trip Portal</h2>
          <p className="text-sm text-slate-500">Welcome, {user?.fullName} • License: {user?.licenseNo}</p>
        </div>
        <div className="flex items-center gap-3 bg-white px-4 py-2 rounded-xl border border-slate-200">
          <span className="text-xs text-slate-500">Availability:</span>
          <StatusBadge status={user?.availability} />
          <span className="text-xs text-slate-500 pl-2 border-l">Completed Trips: <strong>{user?.tripCount || 0}</strong></span>
        </div>
      </div>

      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      <div className="space-y-4">
        {trips.map((t) => (
          <div key={t.assignmentId} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div className="space-y-1">
              <div className="flex items-center gap-2">
                <Navigation className="w-4 h-4 text-blue-600" />
                <span className="font-bold text-slate-900">Assignment #{t.assignmentId} (Booking #{t.bookingId})</span>
                <StatusBadge status={t.status} />
              </div>
              <p className="text-xs text-slate-500">Assigned at: {new Date(t.assignedAt).toLocaleString()}</p>
            </div>

            <div className="flex gap-2">
              {t.status === 'ASSIGNED' && (
                <button
                  onClick={() => updateStatus(t.assignmentId, 'EN_ROUTE')}
                  className="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
                >
                  <Play className="w-3.5 h-3.5" /> Start Trip (En Route)
                </button>
              )}
              {t.status !== 'COMPLETED' && (
                <button
                  onClick={() => updateStatus(t.assignmentId, 'COMPLETED')}
                  className="px-3.5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
                >
                  <CheckCircle2 className="w-3.5 h-3.5" /> Mark Completed
                </button>
              )}
            </div>
          </div>
        ))}
        {trips.length === 0 && (
          <div className="bg-white p-10 rounded-xl border border-slate-200 text-center text-slate-500 text-sm">
            No trips assigned to you yet.
          </div>
        )}
      </div>
    </div>
  );
}
