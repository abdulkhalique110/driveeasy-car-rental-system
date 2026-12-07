import React, { useState, useEffect } from 'react';
import { UserPlus } from 'lucide-react';
import axiosClient, { formatDate, getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function DriverAssignmentPage() {
  const [bookings, setBookings] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [selectedDriver, setSelectedDriver] = useState({});
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = async () => {
    const [bRes, dRes, aRes] = await Promise.all([
      axiosClient.get('/bookings/chauffeur'),
      axiosClient.get('/users/drivers'),
      axiosClient.get('/bookings/assignments'),
    ]);
    setBookings(bRes.data);
    setDrivers(dRes.data);
    setAssignments(aRes.data);
  };

  useEffect(() => { load(); }, []);

  const assign = async (bookingId) => {
    setErr('');
    setMsg('');
    const driverId = selectedDriver[bookingId];
    if (!driverId) return setErr('Please select an available driver first.');
    try {
      await axiosClient.post(`/bookings/${bookingId}/assign-driver`, { driverId: Number(driverId) });
      setMsg('Driver assigned and notifications sent!');
      load();
    } catch (e) { setErr(getErrorMessage(e)); }
  };

  const assignmentByBooking = Object.fromEntries(assignments.map((a) => [a.bookingId, a]));
  const driverMap = Object.fromEntries(drivers.map((d) => [d.userId, d]));

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Chauffeur Dispatch & Assignments</h2>
        <p className="text-sm text-slate-500">Assign available drivers to chauffeur-driven bookings</p>
      </div>

      {msg && <div className="p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs">{msg}</div>}
      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      <div className="space-y-4">
        {bookings.map((b) => {
          const existing = assignmentByBooking[b.bookingId];
          const assignedDriver = existing ? driverMap[existing.driverId] : null;
          return (
            <div key={b.bookingId} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-4">
              <div>
                <div className="flex items-center gap-2">
                  <span className="font-bold text-slate-900">#{b.bookingNumber}</span>
                  <StatusBadge status={b.status} />
                </div>
                <p className="text-xs text-slate-500 mt-1">{formatDate(b.pickupDate)} → {formatDate(b.returnDate)}</p>
              </div>

              {existing ? (
                <div className="flex items-center gap-3 text-xs">
                  <span className="text-slate-600">
                    Assigned to: <strong>{assignedDriver?.fullName || `Driver #${existing.driverId}`}</strong>
                  </span>
                  <StatusBadge status={existing.status} />
                </div>
              ) : (
                <div className="flex items-center gap-2">
                  <select
                    value={selectedDriver[b.bookingId] || ''}
                    onChange={(e) => setSelectedDriver({ ...selectedDriver, [b.bookingId]: e.target.value })}
                    className="px-3 py-2 text-xs border rounded-lg"
                  >
                    <option value="">-- Select Available Driver --</option>
                    {drivers.filter((d) => d.availability === 'AVAILABLE').map((d) => (
                      <option key={d.userId} value={d.userId}>{d.fullName} ({d.phone})</option>
                    ))}
                  </select>
                  <button
                    onClick={() => assign(b.bookingId)}
                    className="px-3.5 py-2 bg-blue-600 text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
                  >
                    <UserPlus className="w-3.5 h-3.5" /> Assign
                  </button>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
