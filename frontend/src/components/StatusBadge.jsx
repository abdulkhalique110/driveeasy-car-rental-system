import React from 'react';

const STATUS_STYLES = {
  AVAILABLE: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  APPROVED: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  COMPLETED: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  RESOLVED: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  CLOSED: 'bg-slate-100 text-slate-700 border-slate-200',
  CONFIRMED: 'bg-blue-100 text-blue-800 border-blue-200',
  BOOKED: 'bg-blue-100 text-blue-800 border-blue-200',
  ASSIGNED: 'bg-blue-100 text-blue-800 border-blue-200',
  ACTIVE: 'bg-indigo-100 text-indigo-800 border-indigo-200',
  RENTED: 'bg-indigo-100 text-indigo-800 border-indigo-200',
  EN_ROUTE: 'bg-indigo-100 text-indigo-800 border-indigo-200',
  IN_PROGRESS: 'bg-amber-100 text-amber-800 border-amber-200',
  PENDING: 'bg-amber-100 text-amber-800 border-amber-200',
  SCHEDULED: 'bg-amber-100 text-amber-800 border-amber-200',
  UNDER_MAINTENANCE: 'bg-orange-100 text-orange-800 border-orange-200',
  OVERDUE: 'bg-red-100 text-red-800 border-red-200',
  REJECTED: 'bg-red-100 text-red-800 border-red-200',
  CANCELLED: 'bg-rose-100 text-rose-800 border-rose-200',
  DEACTIVATED: 'bg-slate-200 text-slate-600 border-slate-300',
  OPEN: 'bg-rose-100 text-rose-800 border-rose-200',
  ON_TRIP: 'bg-indigo-100 text-indigo-800 border-indigo-200',
};

export default function StatusBadge({ status }) {
  const style = STATUS_STYLES[status] || 'bg-slate-100 text-slate-700 border-slate-200';
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border ${style}`}>
      {String(status || 'UNKNOWN').replaceAll('_', ' ')}
    </span>
  );
}
