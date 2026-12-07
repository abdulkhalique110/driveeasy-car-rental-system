import React, { useState, useEffect } from 'react';
import { FileText, Receipt, Star, XCircle, Download } from 'lucide-react';
import axiosClient, { formatDate, formatPKR, getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';
import DigitalAgreementModal from './DigitalAgreementModal';
import FeedbackComplaintModal from './FeedbackComplaintModal';

export default function MyBookingsPage() {
  const [bookings, setBookings] = useState([]);
  const [vehicles, setVehicles] = useState({});
  const [agreementBooking, setAgreementBooking] = useState(null);
  const [feedbackCtx, setFeedbackCtx] = useState(null);
  const [invoiceModal, setInvoiceModal] = useState(null);
  const [error, setError] = useState('');

  const loadData = async () => {
    const [bRes, vRes] = await Promise.all([
      axiosClient.get('/bookings/my'),
      axiosClient.get('/vehicles'),
    ]);
    setBookings(bRes.data);
    setVehicles(Object.fromEntries(vRes.data.map((v) => [v.vehicleId, v])));
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleCancel = async (bookingId) => {
    setError('');
    try {
      await axiosClient.post(`/bookings/${bookingId}/cancel`);
      loadData();
    } catch (e) {
      setError(getErrorMessage(e));
    }
  };

  const openInvoice = async (bookingId) => {
    setError('');
    try {
      const { data } = await axiosClient.get(`/payments/invoices/booking/${bookingId}`);
      setInvoiceModal(data);
    } catch (e) {
      setError(getErrorMessage(e));
    }
  };

  const openFeedback = async (booking) => {
    setError('');
    try {
      const { data: rental } = await axiosClient.get(`/bookings/${booking.bookingId}/rental`);
      setFeedbackCtx({ booking, rental });
    } catch (e) {
      setError(getErrorMessage(e));
    }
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
        <h2 className="text-2xl font-bold text-slate-900">My Bookings & Invoices</h2>
        <p className="text-sm text-slate-500">Sign digital agreements via OTP, view final invoices, or submit reviews</p>
      </div>

      {error && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{error}</div>}

      <div className="space-y-4">
        {bookings.map((b) => {
          const v = vehicles[b.vehicleId];
          return (
            <div key={b.bookingId} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-4">
              <div className="space-y-1">
                <div className="flex items-center gap-2.5">
                  <span className="font-bold text-slate-900">#{b.bookingNumber}</span>
                  <StatusBadge status={b.status} />
                  <span className="text-xs px-2 py-0.5 rounded bg-slate-100 text-slate-600 font-medium">
                    {b.withDriver ? 'Chauffeur-Driven' : 'Self-Drive'}
                  </span>
                </div>
                <p className="text-sm font-semibold text-slate-700">
                  {v ? `${v.make} ${v.model} (${v.registrationNo})` : `Vehicle #${b.vehicleId}`}
                </p>
                <p className="text-xs text-slate-500">
                  {formatDate(b.pickupDate)} → {formatDate(b.returnDate)} • Rent: <strong>{formatPKR(b.rentalCost)}</strong> • Deposit: <strong>{formatPKR(b.securityDeposit)}</strong>
                </p>
              </div>

              <div className="flex flex-wrap gap-2">
                {b.status !== 'CANCELLED' && (
                  <button
                    onClick={() => setAgreementBooking(b)}
                    className="px-3 py-2 rounded-lg border border-slate-200 hover:bg-slate-50 text-xs font-semibold text-slate-700 flex items-center gap-1.5"
                  >
                    <FileText className="w-3.5 h-3.5 text-blue-600" /> Digital Agreement
                  </button>
                )}
                {b.status === 'CONFIRMED' && (
                  <button
                    onClick={() => handleCancel(b.bookingId)}
                    className="px-3 py-2 rounded-lg border border-rose-200 hover:bg-rose-50 text-xs font-semibold text-rose-700 flex items-center gap-1.5"
                  >
                    <XCircle className="w-3.5 h-3.5" /> Cancel & Refund
                  </button>
                )}
                {b.status === 'COMPLETED' && (
                  <>
                    <button
                      onClick={() => openInvoice(b.bookingId)}
                      className="px-3 py-2 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold flex items-center gap-1.5"
                    >
                      <Receipt className="w-3.5 h-3.5" /> Final Invoice
                    </button>
                    <button
                      onClick={() => openFeedback(b)}
                      className="px-3 py-2 rounded-lg bg-amber-500 hover:bg-amber-600 text-white text-xs font-semibold flex items-center gap-1.5"
                    >
                      <Star className="w-3.5 h-3.5" /> Feedback / Complaint
                    </button>
                  </>
                )}
              </div>
            </div>
          );
        })}

        {bookings.length === 0 && (
          <div className="bg-white p-10 rounded-xl border border-slate-200 text-center text-slate-500 text-sm">
            You have no bookings yet.
          </div>
        )}
      </div>

      {agreementBooking && <DigitalAgreementModal booking={agreementBooking} onClose={() => setAgreementBooking(null)} />}
      {feedbackCtx && <FeedbackComplaintModal booking={feedbackCtx.booking} rental={feedbackCtx.rental} onClose={() => setFeedbackCtx(null)} />}

      {invoiceModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full shadow-2xl p-6 space-y-4">
            <div className="flex items-center justify-between border-b pb-3">
              <h3 className="font-bold text-lg">Invoice #{invoiceModal.invoiceId}</h3>
              <button onClick={() => setInvoiceModal(null)} className="text-xs text-slate-500 hover:text-slate-900">Close</button>
            </div>
            <div className="space-y-2 text-xs">
              {invoiceModal.charges?.map((c) => (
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
              <div className="flex justify-between"><span>Total Post-Rental Surcharges</span><strong>{formatPKR(invoiceModal.totalChargesAmount)}</strong></div>
              <div className="flex justify-between"><span>Security Deposit Applied</span><strong>{formatPKR(invoiceModal.securityDepositApplied)}</strong></div>
              <div className="flex justify-between pt-2 border-t text-sm font-bold">
                <span>{invoiceModal.netPayable < 0 ? 'Refund Owed to Customer' : 'Additional Balance Due'}</span>
                <span className={invoiceModal.netPayable < 0 ? 'text-emerald-600' : 'text-rose-600'}>
                  {formatPKR(Math.abs(invoiceModal.netPayable))}
                </span>
              </div>
            </div>
            <button
              onClick={() => downloadInvoicePdf(invoiceModal.invoiceId)}
              className="w-full py-2.5 bg-slate-900 hover:bg-slate-800 text-white text-xs font-semibold rounded-lg flex items-center justify-center gap-2"
            >
              <Download className="w-4 h-4" /> Download Invoice PDF
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
