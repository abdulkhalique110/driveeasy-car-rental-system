import React, { useState, useEffect } from 'react';
import { Wrench, CheckCircle2, Plus } from 'lucide-react';
import axiosClient, { formatDate, formatPKR, getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function MaintenancePage() {
  const [records, setRecords] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [form, setForm] = useState({
    vehicleId: '',
    type: 'Oil & Brake Service',
    dueDate: new Date().toISOString().split('T')[0],
    dueMileage: 25000,
    notes: '',
  });
  const [err, setErr] = useState('');

  const load = async () => {
    const [mRes, vRes] = await Promise.all([axiosClient.get('/maintenance'), axiosClient.get('/vehicles')]);
    setRecords(mRes.data);
    setVehicles(vRes.data);
    if (!form.vehicleId && vRes.data.length > 0) {
      setForm((f) => ({ ...f, vehicleId: String(vRes.data[0].vehicleId) }));
    }
  };

  useEffect(() => { load(); }, []);

  const schedule = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await axiosClient.post('/maintenance', { ...form, vehicleId: Number(form.vehicleId) });
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const complete = async (id) => {
    const costStr = window.prompt('Enter maintenance cost (PKR):', '4500');
    if (costStr === null) return;
    try {
      await axiosClient.post(`/maintenance/${id}/complete`, { cost: Number(costStr), notes: 'Completed and cleared for service' });
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const vehicleMap = Object.fromEntries(vehicles.map((v) => [v.vehicleId, v]));

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Preventative Maintenance & Overdue Blocking</h2>
        <p className="text-sm text-slate-500">Overdue maintenance automatically blocks vehicles from search and bookings</p>
      </div>

      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      <form onSubmit={schedule} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm grid grid-cols-1 sm:grid-cols-5 gap-3 items-end">
        <div>
          <label className="block text-xs font-semibold mb-1">Vehicle</label>
          <select value={form.vehicleId} onChange={(e) => setForm({ ...form, vehicleId: e.target.value })} className="w-full px-3 py-2 text-xs border rounded-lg">
            {vehicles.map((v) => <option key={v.vehicleId} value={v.vehicleId}>{v.make} {v.model} ({v.registrationNo})</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold mb-1">Service Type</label>
          <input required value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })} className="w-full px-3 py-2 text-xs border rounded-lg" />
        </div>
        <div>
          <label className="block text-xs font-semibold mb-1">Due Date</label>
          <input type="date" required value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} className="w-full px-3 py-2 text-xs border rounded-lg" />
        </div>
        <div>
          <label className="block text-xs font-semibold mb-1">Due Mileage (km)</label>
          <input type="number" value={form.dueMileage} onChange={(e) => setForm({ ...form, dueMileage: Number(e.target.value) })} className="w-full px-3 py-2 text-xs border rounded-lg" />
        </div>
        <button type="submit" className="py-2 bg-blue-600 text-white text-xs font-semibold rounded-lg flex items-center justify-center gap-1">
          <Plus className="w-4 h-4" /> Schedule
        </button>
      </form>

      <div className="space-y-3">
        {records.map((m) => {
          const v = vehicleMap[m.vehicleId];
          return (
            <div key={m.maintenanceId} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center justify-between gap-4">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <Wrench className="w-4 h-4 text-slate-500" />
                  <span className="font-bold text-slate-900">{v ? `${v.make} ${v.model} (${v.registrationNo})` : `Vehicle #${m.vehicleId}`}</span>
                  <StatusBadge status={m.status} />
                </div>
                <p className="text-xs text-slate-700 font-medium">{m.type} • Due: {formatDate(m.dueDate)} or {m.dueMileage} km</p>
                {m.notes && <p className="text-xs text-slate-500">{m.notes}</p>}
              </div>

              {m.status !== 'COMPLETED' ? (
                <button onClick={() => complete(m.maintenanceId)} className="px-3.5 py-2 bg-emerald-600 text-white text-xs font-semibold rounded-lg flex items-center gap-1.5 shrink-0">
                  <CheckCircle2 className="w-3.5 h-3.5" /> Mark Completed
                </button>
              ) : (
                <span className="text-xs font-semibold text-emerald-700">Cost: {formatPKR(m.cost)}</span>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
