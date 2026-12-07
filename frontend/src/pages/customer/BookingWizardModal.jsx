import React, { useState } from 'react';
import { X, AlertCircle, CheckCircle2 } from 'lucide-react';
import axiosClient, { formatPKR, getErrorMessage } from '../../api/axiosClient';
import { useAuth } from '../../context/AuthContext';

export default function BookingWizardModal({ vehicle, branches, defaultPickupDate, defaultReturnDate, onClose, onBooked }) {
  const { user } = useAuth();
  const isLuxury = vehicle.category === 'LuxuryCar';

  const age = user?.dateOfBirth
    ? Math.floor((Date.now() - new Date(user.dateOfBirth).getTime()) / (365.25 * 24 * 60 * 60 * 1000))
    : 25;
  const isUnder21 = user?.role === 'CUSTOMER' && age < 21;

  const [pickupDate, setPickupDate] = useState(defaultPickupDate);
  const [returnDate, setReturnDate] = useState(defaultReturnDate);
  const [returnBranchId, setReturnBranchId] = useState(String(vehicle.branchId));
  const [withDriver, setWithDriver] = useState(isLuxury || isUnder21);
  const [paymentMethod, setPaymentMethod] = useState('CREDIT_CARD');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const days = Math.max(1, Math.ceil((new Date(returnDate) - new Date(pickupDate)) / 86400000) || 1);
  const isInterBranch = String(vehicle.branchId) !== String(returnBranchId);

  let estimatedRent = vehicle.ratePerDay * days;
  if (vehicle.category === 'Economy' && days >= 7) estimatedRent *= 0.9;
  if (vehicle.category === 'Sedan') estimatedRent += 1500;
  if (vehicle.category === 'SUV') estimatedRent += 2500;
  if (vehicle.category === 'Van') estimatedRent += 3000;
  if (vehicle.category === 'LuxuryCar') estimatedRent = vehicle.ratePerDay * 1.5 * days + 5000 * days + 2000 * days;
  if (withDriver) estimatedRent += 2500 * days;

  const securityDeposit = 15000;
  const totalUpfront = estimatedRent + securityDeposit;

  const handleConfirm = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await axiosClient.post('/bookings', {
        vehicleId: vehicle.vehicleId,
        pickupDate,
        returnDate,
        pickupBranchId: vehicle.branchId,
        returnBranchId: Number(returnBranchId),
        withDriver,
        paymentMethod,
      });
      onBooked();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl max-w-lg w-full shadow-2xl overflow-hidden">
        <div className="px-6 py-4 bg-slate-900 text-white flex items-center justify-between">
          <div>
            <h3 className="font-bold text-base">Book {vehicle.make} {vehicle.model}</h3>
            <p className="text-xs text-slate-400">{vehicle.category} • {vehicle.registrationNo}</p>
          </div>
          <button onClick={onClose} className="p-1 hover:bg-slate-800 rounded-lg"><X className="w-5 h-5" /></button>
        </div>

        <form onSubmit={handleConfirm} className="p-6 space-y-4 max-h-[82vh] overflow-y-auto">
          {error && (
            <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs flex items-start gap-2">
              <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
              <span>{error}</span>
            </div>
          )}

          {isLuxury && (
            <div className="p-3 rounded-lg bg-amber-50 border border-amber-200 text-amber-800 text-xs">
              <strong>LSP Policy:</strong> LuxuryCar vehicles are strictly Chauffeur-Driven only (Self-Drive is disabled).
            </div>
          )}

          {isUnder21 && !isLuxury && (
            <div className="p-3 rounded-lg bg-amber-50 border border-amber-200 text-amber-800 text-xs">
              <strong>Age Gate Policy:</strong> Customers under 21 (your age: {age}) are restricted to Chauffeur-Driven bookings.
            </div>
          )}

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Pickup Date</label>
              <input type="date" required value={pickupDate} onChange={(e) => setPickupDate(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Return Date</label>
              <input type="date" required value={returnDate} onChange={(e) => setReturnDate(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg" />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Return Branch</label>
            <select value={returnBranchId} onChange={(e) => setReturnBranchId(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg">
              {branches.map((b) => (
                <option key={b.branchId} value={b.branchId}>{b.city} — {b.branchName}</option>
              ))}
            </select>
            {isInterBranch && (
              <p className="text-[11px] text-amber-700 mt-1">
                Inter-branch drop-off selected: +PKR 3,500 relocation fee will apply at final settlement.
              </p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1.5">Driving Mode</label>
            <div className="grid grid-cols-2 gap-3">
              <button
                type="button"
                disabled={isLuxury}
                onClick={() => setWithDriver(false)}
                className={`p-3 rounded-lg border text-left text-xs font-semibold transition ${
                  !withDriver ? 'border-blue-600 bg-blue-50 text-blue-800' : 'border-slate-200 text-slate-600'
                } ${isLuxury ? 'opacity-40 cursor-not-allowed' : ''}`}
              >
                Self-Drive
                <span className="block font-normal text-[11px] text-slate-500 mt-0.5">Standard daily rate</span>
              </button>
              <button
                type="button"
                onClick={() => setWithDriver(true)}
                className={`p-3 rounded-lg border text-left text-xs font-semibold transition ${
                  withDriver ? 'border-blue-600 bg-blue-50 text-blue-800' : 'border-slate-200 text-slate-600'
                }`}
              >
                Chauffeur-Driven
                <span className="block font-normal text-[11px] text-slate-500 mt-0.5">+PKR 2,500/day</span>
              </button>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Payment Method</label>
            <select value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg">
              <option value="CREDIT_CARD">Credit Card</option>
              <option value="DEBIT_CARD">Debit Card</option>
              <option value="BANK_TRANSFER">Bank Transfer</option>
              <option value="CASH">Pay Cash at Branch</option>
            </select>
          </div>

          <div className="bg-slate-50 p-4 rounded-xl border border-slate-200 space-y-1.5 text-xs">
            <div className="flex justify-between">
              <span className="text-slate-600">Estimated Rental ({days} day{days > 1 ? 's' : ''})</span>
              <span className="font-semibold">{formatPKR(estimatedRent)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-600">Refundable Security Deposit</span>
              <span className="font-semibold">{formatPKR(securityDeposit)}</span>
            </div>
            <div className="flex justify-between pt-2 border-t border-slate-200 text-sm font-bold text-slate-900">
              <span>Total Upfront Payment</span>
              <span className="text-blue-600">{formatPKR(totalUpfront)}</span>
            </div>
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg text-sm flex items-center justify-center gap-2"
          >
            <CheckCircle2 className="w-4 h-4" /> {submitting ? 'Confirming Booking...' : 'Confirm & Pay Deposit'}
          </button>
        </form>
      </div>
    </div>
  );
}
