import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Car } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { getErrorMessage } from '../../api/axiosClient';

export default function RegisterPage() {
  const [form, setForm] = useState({
    username: '',
    password: '',
    fullName: '',
    email: '',
    phone: '',
    cnic: '',
    licenseNo: '',
    licenseExpiry: '2028-12-31',
    dateOfBirth: '2000-01-15',
    address: '',
    cnicFrontUrl: 'https://placehold.co/400x240/e2e8f0/1e293b?text=CNIC+Front',
    cnicBackUrl: 'https://placehold.co/400x240/e2e8f0/1e293b?text=CNIC+Back',
    licenseImageUrl: 'https://placehold.co/400x240/dbeafe/1e40af?text=Driving+License',
  });
  const [error, setError] = useState('');
  const { register, loading } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await register(form);
      navigate('/customer');
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  return (
    <div className="min-h-screen bg-slate-900 flex items-center justify-center p-4 py-10">
      <div className="max-w-2xl w-full bg-white rounded-2xl shadow-2xl overflow-hidden">
        <div className="bg-slate-900 px-8 py-5 text-white flex items-center justify-between border-b border-slate-800">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-blue-600 flex items-center justify-center">
              <Car className="w-5 h-5" />
            </div>
            <div>
              <h1 className="text-lg font-bold">Customer Registration</h1>
              <p className="text-xs text-slate-400">Register & submit CNIC / License for verification</p>
            </div>
          </div>
          <Link to="/login" className="text-xs text-blue-400 hover:underline">
            Back to Login
          </Link>
        </div>

        <form onSubmit={handleSubmit} className="p-8 grid grid-cols-1 sm:grid-cols-2 gap-4">
          {error && (
            <div className="sm:col-span-2 p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs font-medium">
              {error}
            </div>
          )}

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Full Name *</label>
            <input name="fullName" required value={form.fullName} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="e.g. Ayesha Siddiqui" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Username *</label>
            <input name="username" required value={form.username} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="ayesha_s" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Password *</label>
            <input name="password" type="password" required value={form.password} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Phone *</label>
            <input name="phone" required value={form.phone} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="0300-1234567" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Email *</label>
            <input name="email" type="email" required value={form.email} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="ayesha@example.com" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">CNIC *</label>
            <input name="cnic" required value={form.cnic} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="35202-1234567-1" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Date of Birth * (21+ for Self-Drive)</label>
            <input name="dateOfBirth" type="date" required value={form.dateOfBirth} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Driving License No *</label>
            <input name="licenseNo" required value={form.licenseNo} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="DL-LHR-99012" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">License Expiry *</label>
            <input name="licenseExpiry" type="date" required value={form.licenseExpiry} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Address</label>
            <input name="address" value={form.address} onChange={handleChange} className="w-full px-3 py-2 text-sm border rounded-lg" placeholder="Gulberg III, Lahore" />
          </div>

          <div className="sm:col-span-2 pt-2">
            <button
              type="submit"
              disabled={loading}
              className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg text-sm transition"
            >
              {loading ? 'Creating Account...' : 'Register & Submit for Verification'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
