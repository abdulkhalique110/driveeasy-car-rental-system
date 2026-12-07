import React, { useState, useEffect } from 'react';
import axiosClient, { getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function ComplaintsResolutionPage() {
  const [complaints, setComplaints] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = async () => {
    const { data } = await axiosClient.get('/complaints');
    setComplaints(data);
  };

  useEffect(() => {
    load();
  }, []);

  const updateStatus = async (c, status) => {
    setErr('');
    const notes = window.prompt(`Resolution notes for "${c.subject}":`, c.resolutionNotes || 'Investigated and resolved.');
    if (notes === null) return;
    try {
      await axiosClient.patch(`/complaints/${c.complaintId}`, { status, resolutionNotes: notes });
      setMsg('Complaint updated.');
      load();
    } catch (e) { setErr(getErrorMessage(e)); }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Customer Complaints Resolution</h2>
        <p className="text-sm text-slate-500">Track, investigate, and resolve customer service complaints</p>
      </div>

      {msg && <div className="p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs">{msg}</div>}
      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      <div className="space-y-3">
        {complaints.map((c) => (
          <div key={c.complaintId} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-4">
            <div className="space-y-1">
              <div className="flex items-center gap-2">
                <span className="font-bold text-slate-900">{c.subject}</span>
                <StatusBadge status={c.status} />
              </div>
              <p className="text-xs text-slate-600">{c.description}</p>
              {c.resolutionNotes && (
                <p className="text-xs text-emerald-700 bg-emerald-50 px-2.5 py-1 rounded inline-block mt-1">
                  Resolution: {c.resolutionNotes}
                </p>
              )}
            </div>
            <div className="flex gap-2 shrink-0">
              {c.status === 'OPEN' && (
                <button onClick={() => updateStatus(c, 'IN_PROGRESS')} className="px-3 py-1.5 bg-amber-500 text-white text-xs font-semibold rounded-lg">
                  Mark In Progress
                </button>
              )}
              {c.status !== 'RESOLVED' && (
                <button onClick={() => updateStatus(c, 'RESOLVED')} className="px-3 py-1.5 bg-emerald-600 text-white text-xs font-semibold rounded-lg">
                  Resolve
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
