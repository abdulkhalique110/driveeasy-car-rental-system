import React, { useState, useEffect } from 'react';
import { Plus, ArrowRightLeft, Ban } from 'lucide-react';
import axiosClient, { formatPKR, getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function FleetInventoryPage() {
  const [vehicles, setVehicles] = useState([]);
  const [branches, setBranches] = useState([]);
  const [showAdd, setShowAdd] = useState(false);
  const [form, setForm] = useState({
    category: 'Sedan',
    registrationNo: '',
    make: '',
    model: '',
    year: 2024,
    seats: 5,
    fuelType: 'Petrol',
    transmission: 'AUTOMATIC',
    mileage: 5000,
    ratePerDay: 8000,
    branchId: '',
    imageUrl: 'https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=800&q=80',
  });
  const [err, setErr] = useState('');

  const load = async () => {
    const [vRes, bRes] = await Promise.all([axiosClient.get('/vehicles'), axiosClient.get('/branches')]);
    setVehicles(vRes.data);
    setBranches(bRes.data);
    if (!form.branchId && bRes.data.length > 0) {
      setForm((f) => ({ ...f, branchId: String(bRes.data[0].branchId) }));
    }
  };

  useEffect(() => { load(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await axiosClient.post('/vehicles', form);
      setShowAdd(false);
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const transfer = async (vehicleId) => {
    const target = window.prompt('Enter target Branch ID (1-8):', '1');
    if (!target) return;
    try {
      await axiosClient.post(`/vehicles/${vehicleId}/transfer`, { branchId: Number(target) });
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const deactivate = async (vehicleId) => {
    try {
      await axiosClient.post(`/vehicles/${vehicleId}/deactivate`);
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const branchMap = Object.fromEntries(branches.map((b) => [b.branchId, `${b.city} — ${b.branchName}`]));

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Fleet Inventory Management</h2>
          <p className="text-sm text-slate-500">Add, transfer between branches, or deactivate vehicles</p>
        </div>
        <button onClick={() => setShowAdd(!showAdd)} className="px-4 py-2 bg-blue-600 text-white text-xs font-semibold rounded-lg flex items-center gap-1.5">
          <Plus className="w-4 h-4" /> Add Vehicle
        </button>
      </div>

      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      {showAdd && (
        <form onSubmit={handleCreate} className="bg-white p-6 rounded-xl border border-slate-200 shadow-sm grid grid-cols-1 sm:grid-cols-3 gap-4">
          <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} className="px-3 py-2 text-sm border rounded-lg">
            <option value="Economy">Economy</option>
            <option value="Sedan">Sedan</option>
            <option value="SUV">SUV</option>
            <option value="LuxuryCar">LuxuryCar</option>
            <option value="Van">Van</option>
          </select>
          <input required placeholder="Reg No (e.g. LEA-25-999)" value={form.registrationNo} onChange={(e) => setForm({ ...form, registrationNo: e.target.value })} className="px-3 py-2 text-sm border rounded-lg" />
          <input required placeholder="Make (e.g. Toyota)" value={form.make} onChange={(e) => setForm({ ...form, make: e.target.value })} className="px-3 py-2 text-sm border rounded-lg" />
          <input required placeholder="Model (e.g. Corolla)" value={form.model} onChange={(e) => setForm({ ...form, model: e.target.value })} className="px-3 py-2 text-sm border rounded-lg" />
          <input required type="number" placeholder="Rate/Day (PKR)" value={form.ratePerDay} onChange={(e) => setForm({ ...form, ratePerDay: Number(e.target.value) })} className="px-3 py-2 text-sm border rounded-lg" />
          <select value={form.branchId} onChange={(e) => setForm({ ...form, branchId: e.target.value })} className="px-3 py-2 text-sm border rounded-lg">
            {branches.map((b) => <option key={b.branchId} value={b.branchId}>{b.city} — {b.branchName}</option>)}
          </select>
          <div className="sm:col-span-3 flex gap-2">
            <button type="submit" className="px-4 py-2 bg-slate-900 text-white text-xs font-semibold rounded-lg">Save Vehicle</button>
            <button type="button" onClick={() => setShowAdd(false)} className="px-4 py-2 border text-xs rounded-lg">Cancel</button>
          </div>
        </form>
      )}

      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-x-auto">
        <table className="w-full text-sm text-left">
          <thead className="text-xs text-slate-500 uppercase bg-slate-50">
            <tr>
              <th className="px-4 py-3">Vehicle</th>
              <th className="px-4 py-3">Category</th>
              <th className="px-4 py-3">Branch</th>
              <th className="px-4 py-3">Rate/Day</th>
              <th className="px-4 py-3">Mileage</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {vehicles.map((v) => (
              <tr key={v.vehicleId}>
                <td className="px-4 py-3">
                  <p className="font-bold text-slate-900">{v.make} {v.model}</p>
                  <p className="text-xs text-slate-400">{v.registrationNo}</p>
                </td>
                <td className="px-4 py-3 text-xs font-medium">{v.category}</td>
                <td className="px-4 py-3 text-xs text-slate-600">{branchMap[v.branchId] || v.branchId}</td>
                <td className="px-4 py-3 font-semibold">{formatPKR(v.ratePerDay)}</td>
                <td className="px-4 py-3 text-xs">{v.mileage?.toLocaleString()} km</td>
                <td className="px-4 py-3"><StatusBadge status={v.status} /></td>
                <td className="px-4 py-3">
                  <div className="flex gap-2">
                    <button onClick={() => transfer(v.vehicleId)} className="p-1.5 rounded border hover:bg-slate-50 text-slate-600" title="Transfer Branch">
                      <ArrowRightLeft className="w-3.5 h-3.5" />
                    </button>
                    {v.status !== 'DEACTIVATED' && (
                      <button onClick={() => deactivate(v.vehicleId)} className="p-1.5 rounded border border-rose-200 hover:bg-rose-50 text-rose-600" title="Deactivate">
                        <Ban className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
