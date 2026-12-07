import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { ShieldCheck, AlertTriangle, Car, CalendarCheck, Upload } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import axiosClient, { formatDate, formatPKR, getErrorMessage } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function CustomerDashboard() {
  const { user, refreshMe } = useAuth();
  const [bookings, setBookings] = useState([]);
  const [cnic, setCnic] = useState(user?.cnic || '');
  const [licenseNo, setLicenseNo] = useState(user?.licenseNo || '');
  const [cnicFrontFile, setCnicFrontFile] = useState(null);
  const [licenseFile, setLicenseFile] = useState(null);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    axiosClient.get('/bookings/my').then((r) => setBookings(r.data)).catch(() => {});
  }, []);

  const age = user?.dateOfBirth
    ? Math.floor((Date.now() - new Date(user.dateOfBirth).getTime()) / (365.25 * 24 * 60 * 60 * 1000))
    : 0;

  const handleDocUpload = async (e) => {
    e.preventDefault();
    setMsg('');
    setErr('');
    try {
      const fd = new FormData();
      if (cnic) fd.append('cnic', cnic);
      if (licenseNo) fd.append('licenseNo', licenseNo);
      if (cnicFrontFile) fd.append('cnicFront', cnicFrontFile);
      else fd.append('cnicFrontPreset', 'https://placehold.co/400x240/e2e8f0/1e293b?text=CNIC+Uploaded');
      if (licenseFile) fd.append('licenseImage', licenseFile);
      else fd.append('licensePreset', 'https://placehold.co/400x240/dbeafe/1e40af?text=License+Uploaded');

      await axiosClient.post('/users/customers/documents', fd, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      await refreshMe();
      setMsg('Documents submitted! Status is now PENDING review by Branch Staff.');
    } catch (error) {
      setErr(getErrorMessage(error));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Welcome, {user?.fullName}</h2>
          <p className="text-sm text-slate-500">Manage your rentals, documents, and digital agreements</p>
        </div>
        <Link
          to="/customer/search"
          className="px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold rounded-lg flex items-center gap-2 shadow-sm"
        >
          <Car className="w-4 h-4" /> Browse & Book Vehicles
        </Link>
      </div>

      {user?.blacklisted && (
        <div className="p-4 rounded-xl bg-red-50 border border-red-200 flex items-start gap-3 text-red-800">
          <AlertTriangle className="w-5 h-5 shrink-0 mt-0.5" />
          <div>
            <p className="font-bold text-sm">Account Blacklisted</p>
            <p className="text-xs mt-0.5">{user.blacklistReason || 'You are currently blocked from making new bookings.'}</p>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-500 uppercase">Verification</span>
            <StatusBadge status={user?.verificationStatus} />
          </div>
          <p className="text-sm font-semibold text-slate-800 mt-3">CNIC: {user?.cnic || 'Not set'}</p>
          <p className="text-xs text-slate-500 mt-1">License: {user?.licenseNo || 'Not set'} (Exp: {formatDate(user?.licenseExpiry)})</p>
        </div>

        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-500 uppercase">Self-Drive Eligibility</span>
            <ShieldCheck className={`w-5 h-5 ${age >= 21 ? 'text-emerald-600' : 'text-amber-500'}`} />
          </div>
          <p className="text-lg font-bold text-slate-900 mt-2">
            {age >= 21 ? 'Eligible (Age 21+)' : `Chauffeur-Only (Age ${age})`}
          </p>
          <p className="text-xs text-slate-500 mt-1">
            {age >= 21 ? 'You can book both Self-Drive & Chauffeur-Driven cars.' : 'Under-21 customers may book Chauffeur-Driven vehicles only.'}
          </p>
        </div>

        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-500 uppercase">Total Bookings</span>
            <CalendarCheck className="w-5 h-5 text-blue-600" />
          </div>
          <p className="text-2xl font-bold text-slate-900 mt-2">{bookings.length}</p>
          <Link to="/customer/bookings" className="text-xs text-blue-600 font-semibold hover:underline mt-1 inline-block">
            View booking history →
          </Link>
        </div>
      </div>

      {/* Document Upload Section */}
      <div className="bg-white p-6 rounded-xl border border-slate-200 shadow-sm">
        <h3 className="text-base font-bold text-slate-900 mb-1 flex items-center gap-2">
          <Upload className="w-4 h-4 text-blue-600" /> Identity & Driving License Documents
        </h3>
        <p className="text-xs text-slate-500 mb-4">
          Upload CNIC and Driving License images (or submit with preset demo scans) for Branch Staff verification.
        </p>

        {msg && <div className="mb-3 p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs">{msg}</div>}
        {err && <div className="mb-3 p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

        <form onSubmit={handleDocUpload} className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 items-end">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">CNIC Number</label>
            <input value={cnic} onChange={(e) => setCnic(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">License Number</label>
            <input value={licenseNo} onChange={(e) => setLicenseNo(e.target.value)} className="w-full px-3 py-2 text-sm border rounded-lg" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">CNIC Front (Optional File)</label>
            <input type="file" accept="image/*" onChange={(e) => setCnicFrontFile(e.target.files[0])} className="w-full text-xs" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">License Image (Optional File)</label>
            <input type="file" accept="image/*" onChange={(e) => setLicenseFile(e.target.files[0])} className="w-full text-xs" />
          </div>
          <div className="sm:col-span-2 lg:col-span-4">
            <button type="submit" className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white text-xs font-semibold rounded-lg">
              Submit Documents for Review
            </button>
          </div>
        </form>
      </div>

      {bookings.length > 0 && (
        <div className="bg-white p-6 rounded-xl border border-slate-200 shadow-sm">
          <h3 className="text-base font-bold text-slate-900 mb-3">Recent Bookings</h3>
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="text-xs text-slate-500 uppercase bg-slate-50">
                <tr>
                  <th className="px-4 py-2.5">Booking #</th>
                  <th className="px-4 py-2.5">Dates</th>
                  <th className="px-4 py-2.5">Mode</th>
                  <th className="px-4 py-2.5">Rental Cost</th>
                  <th className="px-4 py-2.5">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {bookings.slice(0, 5).map((b) => (
                  <tr key={b.bookingId}>
                    <td className="px-4 py-3 font-semibold text-slate-900">{b.bookingNumber}</td>
                    <td className="px-4 py-3 text-slate-600">{formatDate(b.pickupDate)} → {formatDate(b.returnDate)}</td>
                    <td className="px-4 py-3 text-xs">{b.withDriver ? 'Chauffeur' : 'Self-Drive'}</td>
                    <td className="px-4 py-3 font-medium">{formatPKR(b.rentalCost)}</td>
                    <td className="px-4 py-3"><StatusBadge status={b.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
