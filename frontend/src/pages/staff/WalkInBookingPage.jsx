import React, { useState, useEffect } from 'react';
import { CalendarPlus } from 'lucide-react';
import axiosClient, { getErrorMessage, formatPKR } from '../../api/axiosClient';

export default function WalkInBookingPage() {
  const [customers, setCustomers] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [branches, setBranches] = useState([]);
  const [form, setForm] = useState({
    customerId: '',
    vehicleId: '',
    pickupDate: new Date().toISOString().split('T')[0],
    returnDate: new Date(Date.now() + 2 * 86400000).toISOString().split('T')[0],
    returnBranchId: '',
    withDriver: false,
    paymentMethod: 'CASH',
  });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    Promise.all([
      axiosClient.get('/users/customers'),
      axiosClient.get('/vehicles/search'),
      axiosClient.get('/branches'),
    ]).then(([c, v, b]) => {
      setCustomers(c.data);
      setVehicles(v.data);
      setBranches(b.data);
    });
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMsg('');
    setErr('');
    try {
      const selectedV = vehicles.find((v) => String(v.vehicleId) === String(form.vehicleId));
      const { data } = await axiosClient.post('/bookings', {
        ...form,
        customerId: Number(form.customerId),
        vehicleId: Number(form.vehicleId),
        pickupBranchId: selectedV?.branchId,
        returnBranchId: form.returnBranchId ? Number(form.returnBranchId) : selectedV?.branchId,
      });
      setMsg(`Walk-in booking #${data.bookingNumber} confirmed!`);
    } catch (error) {
      setErr(getErrorMessage(error));
    }
  };

  return (
    <div className="max-w-2xl space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Walk-In Counter Booking</h2>
        <p className="text-sm text-slate-500">Create a booking for an in-person customer at the branch desk</p>
      </div>

      {msg && <div className="p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs font-medium">{msg}</div>}
      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs font-medium">{err}</div>}

      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-xl border border-slate-200 shadow-sm space-y-4">
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Select Customer</label>
          <select required value={form.customerId} onChange={(e) => setForm({ ...form, customerId: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg">
            <option value="">-- Choose Customer --</option>
            {customers.map((c) => (
              <option key={c.userId} value={c.userId}>
                {c.fullName} (@{c.username}) — {c.verificationStatus}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Select Available Vehicle</label>
          <select required value={form.vehicleId} onChange={(e) => setForm({ ...form, vehicleId: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg">
            <option value="">-- Choose Vehicle --</option>
            {vehicles.map((v) => (
              <option key={v.vehicleId} value={v.vehicleId}>
                {v.make} {v.model} ({v.category} • {v.registrationNo}) — {formatPKR(v.ratePerDay)}/day
              </option>
            ))}
          </select>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Pickup Date</label>
            <input type="date" required value={form.pickupDate} onChange={(e) => setForm({ ...form, pickupDate: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Return Date</label>
            <input type="date" required value={form.returnDate} onChange={(e) => setForm({ ...form, returnDate: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg" />
          </div>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Return Branch</label>
            <select value={form.returnBranchId} onChange={(e) => setForm({ ...form, returnBranchId: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg">
              <option value="">Same as Pickup Branch</option>
              {branches.map((b) => (
                <option key={b.branchId} value={b.branchId}>{b.city} — {b.branchName}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Payment Method</label>
            <select value={form.paymentMethod} onChange={(e) => setForm({ ...form, paymentMethod: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg">
              <option value="CASH">Cash</option>
              <option value="CREDIT_CARD">Credit Card</option>
              <option value="DEBIT_CARD">Debit Card</option>
              <option value="BANK_TRANSFER">Bank Transfer</option>
            </select>
          </div>
        </div>

        <label className="flex items-center gap-2 text-sm font-medium text-slate-700">
          <input type="checkbox" checked={form.withDriver} onChange={(e) => setForm({ ...form, withDriver: e.target.checked })} className="rounded" />
          Include Chauffeur (+PKR 2,500/day)
        </label>

        <button type="submit" className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold rounded-lg flex items-center justify-center gap-2">
          <CalendarPlus className="w-4 h-4" /> Confirm Walk-In Booking
        </button>
      </form>
    </div>
  );
}
