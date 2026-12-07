import React, { useState, useEffect } from 'react';
import { Check, X, Ban, ShieldCheck } from 'lucide-react';
import axiosClient, { formatDate, getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function VerificationQueuePage() {
  const [customers, setCustomers] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = async () => {
    const { data } = await axiosClient.get('/users/customers');
    setCustomers(data);
  };

  useEffect(() => {
    load();
  }, []);

  const approve = async (id) => {
    setErr('');
    try {
      await axiosClient.post(`/users/customers/${id}/approve`);
      setMsg('Customer approved.');
      load();
    } catch (e) { setErr(getErrorMessage(e)); }
  };

  const reject = async (id) => {
    const reason = window.prompt('Enter rejection reason:', 'Unclear CNIC scan');
    if (reason === null) return;
    try {
      await axiosClient.post(`/users/customers/${id}/reject`, { reason });
      setMsg('Customer rejected.');
      load();
    } catch (e) { setErr(getErrorMessage(e)); }
  };

  const toggleBlacklist = async (c) => {
    const next = !c.blacklisted;
    const reason = next ? window.prompt('Enter blacklist reason:', 'Policy violation') : '';
    if (next && reason === null) return;
    try {
      await axiosClient.post(`/users/customers/${c.userId}/blacklist`, { blacklisted: next, reason });
      setMsg(next ? 'Customer blacklisted.' : 'Customer removed from blacklist.');
      load();
    } catch (e) { setErr(getErrorMessage(e)); }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Customer Verification & Blacklist Queue</h2>
        <p className="text-sm text-slate-500">Review CNIC & Driving License documents and enforce account compliance</p>
      </div>

      {msg && <div className="p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs">{msg}</div>}
      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      <div className="space-y-4">
        {customers.map((c) => (
          <div key={c.userId} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm flex flex-col lg:flex-row lg:items-center justify-between gap-4">
            <div className="space-y-1.5">
              <div className="flex items-center gap-2.5">
                <span className="font-bold text-slate-900">{c.fullName}</span>
                <span className="text-xs text-slate-400">(@{c.username})</span>
                <StatusBadge status={c.verificationStatus} />
                {c.blacklisted && <span className="px-2 py-0.5 rounded-full bg-red-600 text-white text-[10px] font-bold">BLACKLISTED</span>}
              </div>
              <p className="text-xs text-slate-600">
                CNIC: <strong>{c.cnic}</strong> • License: <strong>{c.licenseNo}</strong> (Exp: {formatDate(c.licenseExpiry)}) • DOB: {formatDate(c.dateOfBirth)}
              </p>
              <div className="flex gap-2 pt-1">
                {c.cnicFrontUrl && <a href={c.cnicFrontUrl} target="_blank" rel="noreferrer" className="text-[11px] text-blue-600 hover:underline">View CNIC Front</a>}
                {c.licenseImageUrl && <a href={c.licenseImageUrl} target="_blank" rel="noreferrer" className="text-[11px] text-blue-600 hover:underline">View License</a>}
              </div>
            </div>

            <div className="flex flex-wrap gap-2">
              {c.verificationStatus !== 'APPROVED' && (
                <button onClick={() => approve(c.userId)} className="px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-lg flex items-center gap-1">
                  <Check className="w-3.5 h-3.5" /> Approve
                </button>
              )}
              {c.verificationStatus === 'PENDING' && (
                <button onClick={() => reject(c.userId)} className="px-3 py-1.5 bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold rounded-lg flex items-center gap-1">
                  <X className="w-3.5 h-3.5" /> Reject
                </button>
              )}
              <button
                onClick={() => toggleBlacklist(c)}
                className={`px-3 py-1.5 text-xs font-semibold rounded-lg border flex items-center gap-1 ${
                  c.blacklisted ? 'border-emerald-300 text-emerald-700 hover:bg-emerald-50' : 'border-red-300 text-red-700 hover:bg-red-50'
                }`}
              >
                {c.blacklisted ? <><ShieldCheck className="w-3.5 h-3.5" /> Unblacklist</> : <><Ban className="w-3.5 h-3.5" /> Blacklist</>}
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
