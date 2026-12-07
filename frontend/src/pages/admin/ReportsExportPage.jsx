import React, { useState } from 'react';
import { FileSpreadsheet, FileText } from 'lucide-react';
import axiosClient from '../../api/axiosClient';

const REPORT_TYPES = [
  { key: 'REVENUE', title: 'Branch Revenue Report', desc: 'All confirmed, active, and completed bookings with PKR totals.' },
  { key: 'FLEET_UTILIZATION', title: 'Fleet Utilization Report', desc: 'Complete vehicle inventory, status breakdown, mileage, and daily rates.' },
  { key: 'MAINTENANCE', title: 'Maintenance & Alerts Report', desc: 'Scheduled, overdue, and completed maintenance records and costs.' },
  { key: 'LATE_DAMAGES', title: 'Late Returns & Damages Settlement', desc: 'Post-rental polymorphic surcharges, deposits applied, and net balances.' },
];

export default function ReportsExportPage() {
  const [downloading, setDownloading] = useState('');

  const download = async (type, format) => {
    setDownloading(`${type}-${format}`);
    try {
      const ext = format === 'pdf' ? 'pdf' : 'xlsx';
      const res = await axiosClient.get(`/reports/export/${format}?reportType=${type}`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = `driveeasy-${type.toLowerCase()}.${ext}`;
      a.click();
    } finally {
      setDownloading('');
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Exportable Reports (PDF & Excel)</h2>
        <p className="text-sm text-slate-500">Download management reports directly from live PostgreSQL records</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {REPORT_TYPES.map((r) => (
          <div key={r.key} className="bg-white p-6 rounded-xl border border-slate-200 shadow-sm flex flex-col justify-between gap-4">
            <div>
              <h3 className="font-bold text-slate-900">{r.title}</h3>
              <p className="text-xs text-slate-500 mt-1">{r.desc}</p>
            </div>
            <div className="flex gap-3">
              <button
                onClick={() => download(r.key, 'pdf')}
                disabled={downloading === `${r.key}-pdf`}
                className="flex-1 py-2 bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold rounded-lg flex items-center justify-center gap-1.5"
              >
                <FileText className="w-4 h-4" /> Export PDF
              </button>
              <button
                onClick={() => download(r.key, 'excel')}
                disabled={downloading === `${r.key}-excel`}
                className="flex-1 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-lg flex items-center justify-center gap-1.5"
              >
                <FileSpreadsheet className="w-4 h-4" /> Export Excel (.xlsx)
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
