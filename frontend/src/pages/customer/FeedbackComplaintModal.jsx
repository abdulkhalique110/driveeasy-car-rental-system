import React, { useState } from 'react';
import { X, Star, MessageSquareWarning } from 'lucide-react';
import axiosClient, { getErrorMessage } from '../../api/axiosClient';

export default function FeedbackComplaintModal({ booking, rental, onClose }) {
  const [tab, setTab] = useState('feedback');
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [subject, setSubject] = useState('');
  const [description, setDescription] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const submitFeedback = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await axiosClient.post('/feedback', { rentalId: rental.rentalId, rating, comment });
      setMsg('Thank you! Your rating and review have been saved.');
    } catch (error) {
      setErr(getErrorMessage(error));
    }
  };

  const submitComplaint = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await axiosClient.post('/complaints', {
        rentalId: rental?.rentalId || null,
        subject,
        description,
      });
      setMsg('Your complaint has been logged. Our branch team will review it shortly.');
      setSubject('');
      setDescription('');
    } catch (error) {
      setErr(getErrorMessage(error));
    }
  };

  return (
    <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl max-w-md w-full shadow-2xl overflow-hidden">
        <div className="px-6 py-4 bg-slate-900 text-white flex items-center justify-between">
          <h3 className="font-bold text-base">Feedback & Support — #{booking.bookingNumber}</h3>
          <button onClick={onClose} className="p-1 hover:bg-slate-800 rounded-lg"><X className="w-5 h-5" /></button>
        </div>

        <div className="flex border-b border-slate-200 text-xs font-semibold">
          <button
            onClick={() => { setTab('feedback'); setMsg(''); setErr(''); }}
            className={`flex-1 py-3 flex items-center justify-center gap-1.5 ${tab === 'feedback' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-slate-500'}`}
          >
            <Star className="w-4 h-4" /> Rate Rental
          </button>
          <button
            onClick={() => { setTab('complaint'); setMsg(''); setErr(''); }}
            className={`flex-1 py-3 flex items-center justify-center gap-1.5 ${tab === 'complaint' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-slate-500'}`}
          >
            <MessageSquareWarning className="w-4 h-4" /> File Complaint
          </button>
        </div>

        <div className="p-6">
          {msg && <div className="mb-3 p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs">{msg}</div>}
          {err && <div className="mb-3 p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

          {tab === 'feedback' ? (
            <form onSubmit={submitFeedback} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-2">Rating (1–5 Stars)</label>
                <div className="flex gap-2">
                  {[1, 2, 3, 4, 5].map((n) => (
                    <button
                      key={n}
                      type="button"
                      onClick={() => setRating(n)}
                      className={`p-2 rounded-lg border ${rating >= n ? 'bg-amber-50 border-amber-400 text-amber-500' : 'border-slate-200 text-slate-300'}`}
                    >
                      <Star className="w-5 h-5 fill-current" />
                    </button>
                  ))}
                </div>
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Review Comment</label>
                <textarea rows={3} required value={comment} onChange={(e) => setComment(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="Share your experience..." />
              </div>
              <button type="submit" className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold rounded-lg">
                Submit Review
              </button>
            </form>
          ) : (
            <form onSubmit={submitComplaint} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Subject</label>
                <input required value={subject} onChange={(e) => setSubject(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="e.g. Billing discrepancy or AC issue" />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Description</label>
                <textarea rows={3} required value={description} onChange={(e) => setDescription(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="Describe the issue in detail..." />
              </div>
              <button type="submit" className="w-full py-2.5 bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold rounded-lg">
                Submit Complaint
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}
