import React, { useState, useEffect } from 'react';
import { ClipboardCheck, Download, ArrowRightLeft } from 'lucide-react';
import axiosClient, { formatDate, formatPKR, getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function InspectionWorkflowPage() {
  const [bookings, setBookings] = useState([]);
  const [rentals, setRentals] = useState([]);
  const [vehicles, setVehicles] = useState({});
  const [pickupTarget, setPickupTarget] = useState(null);
  const [returnTarget, setReturnTarget] = useState(null);
  const [invoiceResult, setInvoiceResult] = useState(null);

  const [pickupForm, setPickupForm] = useState({ odometer: 18900, fuelLevel: 100 });
  const [returnForm, setReturnForm] = useState({
    odometer: 24350,
    fuelLevel: 70,
    damageNotes: '',
    repairCostEstimate: 0,
    tollPlazasPassed: 2,
    tollReceiptTotal: 450,
    actualReturnTime: '',
  });
  const [err, setErr] = useState('');

  const load = async () => {
    const [bRes, rRes, vRes] = await Promise.all([
      axiosClient.get('/bookings'),
      axiosClient.get('/bookings/rentals?activeOnly=true'),
      axiosClient.get('/vehicles'),
    ]);
    setBookings(bRes.data.filter((b) => b.status === 'CONFIRMED'));
    setRentals(rRes.data);
    setVehicles(Object.fromEntries(vRes.data.map((v) => [v.vehicleId, v])));
  };

  useEffect(() => {
    load();
  }, []);

  const submitPickup = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await axiosClient.post(`/bookings/${pickupTarget.bookingId}/pickup`, pickupForm);
      setPickupTarget(null);
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const submitReturn = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      const { data } = await axiosClient.post(`/bookings/rentals/${returnTarget.rentalId}/return`, returnForm);
      setReturnTarget(null);
      setInvoiceResult(data);
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const downloadInvoicePdf = async (invoiceId) => {
    const res = await axiosClient.get(`/payments/invoices/${invoiceId}/pdf`, { responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data]));
    const a = document.createElement('a');
    a.href = url;
    a.download = `invoice-${invoiceId}.pdf`;
    a.click();
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Pickup & Return Inspection Workflow</h2>
        <p className="text-sm text-slate-500">Hand over confirmed vehicles or settle active rentals with polymorphic surcharge billing</p>
      </div>

      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Pickup Queue */}
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
          <h3 className="font-bold text-slate-900 flex items-center gap-2">
            <ClipboardCheck className="w-4 h-4 text-blue-600" /> Confirmed Bookings (Ready for Pickup)
          </h3>
          {bookings.length === 0 ? (
            <p className="text-xs text-slate-400">No confirmed bookings awaiting pickup.</p>
          ) : (
            bookings.map((b) => {
              const v = vehicles[b.vehicleId];
              return (
                <div key={b.bookingId} className="p-4 rounded-lg border border-slate-200 flex items-center justify-between gap-3">
                  <div>
                    <p className="font-bold text-sm text-slate-900">#{b.bookingNumber}</p>
                    <p className="text-xs text-slate-600">{v ? `${v.make} ${v.model} (${v.registrationNo})` : `Vehicle #${b.vehicleId}`}</p>
                    <p className="text-[11px] text-slate-400">{formatDate(b.pickupDate)} → {formatDate(b.returnDate)}</p>
                  </div>
                  <button
                    onClick={() => {
                      setPickupTarget(b);
                      setPickupForm({ odometer: v?.mileage || 10000, fuelLevel: 100 });
                    }}
                    className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold rounded-lg"
                  >
                    Start Pickup
                  </button>
                </div>
              );
            })
          )}
        </div>

        {/* Return Queue */}
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
          <h3 className="font-bold text-slate-900 flex items-center gap-2">
            <ArrowRightLeft className="w-4 h-4 text-indigo-600" /> Active Rentals (Ready for Return)
          </h3>
          {rentals.length === 0 ? (
            <p className="text-xs text-slate-400">No active rentals currently out.</p>
          ) : (
            rentals.map((r) => (
              <div key={r.rentalId} className="p-4 rounded-lg border border-slate-200 flex items-center justify-between gap-3">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-bold text-sm text-slate-900">Rental #{r.rentalId}</span>
                    <StatusBadge status={r.status} />
                  </div>
                  <p className="text-xs text-slate-600 mt-0.5">
                    Pickup Odometer: <strong>{r.pickupOdometer} km</strong> • Fuel: <strong>{r.pickupFuelLevel}%</strong>
                  </p>
                </div>
                <button
                  onClick={() => {
                    setReturnTarget(r);
                    setReturnForm({
                      ...returnForm,
                      odometer: r.pickupOdometer + 450,
                      fuelLevel: 70,
                    });
                  }}
                  className="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-lg"
                >
                  Return Inspection
                </button>
              </div>
            ))
          )}
        </div>
      </div>

      {/* Pickup Modal */}
      {pickupTarget && (
        <div className="fixed inset-0 bg-slate-900/60 z-50 flex items-center justify-center p-4">
          <form onSubmit={submitPickup} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-4">
            <h3 className="font-bold text-base">Pickup Inspection — #{pickupTarget.bookingNumber}</h3>
            <div>
              <label className="block text-xs font-semibold mb-1">Odometer Reading (km)</label>
              <input type="number" required value={pickupForm.odometer} onChange={(e) => setPickupForm({ ...pickupForm, odometer: Number(e.target.value) })} className="w-full px-3 py-2 text-sm border rounded-lg" />
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1">Fuel Level (%)</label>
              <input type="number" min="0" max="100" required value={pickupForm.fuelLevel} onChange={(e) => setPickupForm({ ...pickupForm, fuelLevel: Number(e.target.value) })} className="w-full px-3 py-2 text-sm border rounded-lg" />
            </div>
            <div className="flex gap-2 justify-end pt-2">
              <button type="button" onClick={() => setPickupTarget(null)} className="px-4 py-2 text-xs border rounded-lg">Cancel</button>
              <button type="submit" className="px-4 py-2 text-xs bg-blue-600 text-white font-semibold rounded-lg">Complete Handover</button>
            </div>
          </form>
        </div>
      )}

      {/* Return Modal */}
      {returnTarget && (
        <div className="fixed inset-0 bg-slate-900/60 z-50 flex items-center justify-center p-4">
          <form onSubmit={submitReturn} className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 max-h-[90vh] overflow-y-auto">
            <h3 className="font-bold text-base">Return Inspection — Rental #{returnTarget.rentalId}</h3>
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-semibold mb-1">Return Odometer (km)</label>
                <input type="number" required value={returnForm.odometer} onChange={(e) => setReturnForm({ ...returnForm, odometer: Number(e.target.value) })} className="w-full px-3 py-2 text-sm border rounded-lg" />
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Return Fuel Level (%)</label>
                <input type="number" min="0" max="100" required value={returnForm.fuelLevel} onChange={(e) => setReturnForm({ ...returnForm, fuelLevel: Number(e.target.value) })} className="w-full px-3 py-2 text-sm border rounded-lg" />
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Toll Plazas Passed</label>
                <input type="number" min="0" value={returnForm.tollPlazasPassed} onChange={(e) => setReturnForm({ ...returnForm, tollPlazasPassed: Number(e.target.value) })} className="w-full px-3 py-2 text-sm border rounded-lg" />
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Toll Receipt Total (PKR)</label>
                <input type="number" min="0" value={returnForm.tollReceiptTotal} onChange={(e) => setReturnForm({ ...returnForm, tollReceiptTotal: Number(e.target.value) })} className="w-full px-3 py-2 text-sm border rounded-lg" />
              </div>
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1">Damage Notes (Leave blank if none)</label>
              <input value={returnForm.damageNotes} onChange={(e) => setReturnForm({ ...returnForm, damageNotes: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="e.g. Rear bumper scratch" />
            </div>
            <div>
              <label className="block text-xs font-semibold mb-1">Repair Cost Estimate (PKR)</label>
              <input type="number" min="0" value={returnForm.repairCostEstimate} onChange={(e) => setReturnForm({ ...returnForm, repairCostEstimate: Number(e.target.value) })} className="w-full px-3 py-2 text-sm border rounded-lg" />
            </div>
            <div className="flex gap-2 justify-end pt-2">
              <button type="button" onClick={() => setReturnTarget(null)} className="px-4 py-2 text-xs border rounded-lg">Cancel</button>
              <button type="submit" className="px-4 py-2 text-xs bg-indigo-600 text-white font-semibold rounded-lg">Settle & Generate Invoice</button>
            </div>
          </form>
        </div>
      )}

      {/* Polymorphic Invoice Settlement Result Modal */}
      {invoiceResult && (
        <div className="fixed inset-0 bg-slate-900/60 z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between border-b pb-3">
              <h3 className="font-bold text-lg text-slate-900">Final Settlement Invoice #{invoiceResult.invoiceId}</h3>
              <button onClick={() => setInvoiceResult(null)} className="text-xs text-slate-500">Close</button>
            </div>
            <div className="space-y-2 text-xs max-h-60 overflow-y-auto">
              {invoiceResult.charges?.map((c) => (
                <div key={c.chargeId} className="flex justify-between py-1.5 border-b border-slate-100">
                  <div>
                    <p className="font-semibold text-slate-800">{c.chargeType}</p>
                    <p className="text-slate-500">{c.description}</p>
                  </div>
                  <span className="font-semibold">{formatPKR(c.calculatedAmount)}</span>
                </div>
              ))}
            </div>
            <div className="bg-slate-50 p-4 rounded-xl space-y-1.5 text-xs">
              <div className="flex justify-between"><span>Total Surcharges</span><strong>{formatPKR(invoiceResult.totalChargesAmount)}</strong></div>
              <div className="flex justify-between"><span>Security Deposit Applied</span><strong>{formatPKR(invoiceResult.securityDepositApplied)}</strong></div>
              <div className="flex justify-between pt-2 border-t text-sm font-bold">
                <span>{invoiceResult.netPayable < 0 ? 'Refund Owed to Customer' : 'Additional Balance Due'}</span>
                <span className={invoiceResult.netPayable < 0 ? 'text-emerald-600' : 'text-rose-600'}>
                  {formatPKR(Math.abs(invoiceResult.netPayable))}
                </span>
              </div>
            </div>
            <button
              onClick={() => downloadInvoicePdf(invoiceResult.invoiceId)}
              className="w-full py-2.5 bg-slate-900 text-white text-xs font-semibold rounded-lg flex items-center justify-center gap-2"
            >
              <Download className="w-4 h-4" /> Download Invoice PDF
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
