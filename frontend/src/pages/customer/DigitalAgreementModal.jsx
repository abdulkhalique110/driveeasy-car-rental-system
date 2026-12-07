import React, { useState, useEffect } from 'react';
import { X, FileCheck2, Download, Send, CheckCircle2 } from 'lucide-react';
import axiosClient, { getErrorMessage } from '../../api/axiosClient';

export default function DigitalAgreementModal({ booking, onClose }) {
  const [agreement, setAgreement] = useState(null);
  const [otp, setOtp] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAgreement = async () => {
    try {
      const { data } = await axiosClient.get(`/payments/agreements/booking/${booking.bookingId}`);
      setAgreement(data);
    } catch {
      const { data } = await axiosClient.post(`/payments/agreements/booking/${booking.bookingId}/send-otp`);
      setAgreement(data);
    }
  };

  useEffect(() => {
    loadAgreement();
  }, [booking.bookingId]);

  const handleSendOtp = async () => {
    setErr('');
    setMsg('');
    try {
      const { data } = await axiosClient.post(`/payments/agreements/booking/${booking.bookingId}/send-otp`);
      setAgreement(data);
      setMsg(`New 6-digit OTP dispatched to your Notifications! (Demo OTP: ${data.otpCode})`);
    } catch (e) {
      setErr(getErrorMessage(e));
    }
  };

  const handleVerify = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      const { data } = await axiosClient.post(`/payments/agreements/booking/${booking.bookingId}/verify-otp`, { otp });
      setAgreement(data);
      setMsg('Agreement digitally signed successfully!');
    } catch (e) {
      setErr(getErrorMessage(e));
    }
  };

  const downloadPdf = async () => {
    const res = await axiosClient.get(`/payments/agreements/booking/${booking.bookingId}/pdf`, { responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data]));
    const a = document.createElement('a');
    a.href = url;
    a.download = `agreement-${booking.bookingNumber}.pdf`;
    a.click();
  };

  return (
    <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl max-w-lg w-full shadow-2xl overflow-hidden">
        <div className="px-6 py-4 bg-slate-900 text-white flex items-center justify-between">
          <div className="flex items-center gap-2">
            <FileCheck2 className="w-5 h-5 text-blue-400" />
            <h3 className="font-bold text-base">Digital Rental Agreement — #{booking.bookingNumber}</h3>
          </div>
          <button onClick={onClose} className="p-1 hover:bg-slate-800 rounded-lg"><X className="w-5 h-5" /></button>
        </div>

        <div className="p-6 space-y-4">
          {msg && <div className="p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs font-medium">{msg}</div>}
          {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs font-medium">{err}</div>}

          <div className="bg-slate-50 p-4 rounded-xl border border-slate-200 text-xs text-slate-700 whitespace-pre-line leading-relaxed max-h-44 overflow-y-auto">
            {agreement?.termsContent || 'Loading agreement terms...'}
          </div>

          {agreement?.signed ? (
            <div className="p-4 rounded-xl bg-emerald-50 border border-emerald-200 flex items-center justify-between">
              <div className="flex items-center gap-2 text-emerald-800 text-xs font-semibold">
                <CheckCircle2 className="w-5 h-5 text-emerald-600" />
                Digitally Signed via OTP
              </div>
              <button
                onClick={downloadPdf}
                className="px-3 py-2 bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
              >
                <Download className="w-3.5 h-3.5" /> Download PDF
              </button>
            </div>
          ) : (
            <form onSubmit={handleVerify} className="space-y-3">
              <div className="flex items-center justify-between text-xs">
                <span className="text-slate-600">
                  Demo OTP (also in Notification Bell): <strong className="text-blue-600">{agreement?.otpCode}</strong>
                </span>
                <button type="button" onClick={handleSendOtp} className="text-blue-600 font-semibold hover:underline flex items-center gap-1">
                  <Send className="w-3 h-3" /> Resend OTP
                </button>
              </div>
              <div className="flex gap-2">
                <input
                  type="text"
                  maxLength={6}
                  required
                  value={otp}
                  onChange={(e) => setOtp(e.target.value)}
                  placeholder="Enter 6-digit OTP"
                  className="flex-1 px-3 py-2 text-sm border rounded-lg tracking-widest font-mono"
                />
                <button type="submit" className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold rounded-lg">
                  Verify & Sign
                </button>
              </div>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}
