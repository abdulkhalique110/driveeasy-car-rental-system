import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Car, Lock, User, Sparkles } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { getErrorMessage } from '../../api/axiosClient';

const DEMO_USERS = [
  { label: 'Sara (Customer 26yo)', username: 'customer_sara', role: 'CUSTOMER' },
  { label: 'Bilal (Customer 19yo)', username: 'customer_bilal', role: 'CUSTOMER' },
  { label: 'Usman (Branch Staff)', username: 'staff_lhr', role: 'BRANCH_STAFF' },
  { label: 'Ali (Driver)', username: 'driver_ali', role: 'DRIVER' },
  { label: 'Tariq (Fleet Manager)', username: 'manager', role: 'FLEET_MANAGER' },
  { label: 'Abdul Khalique (Admin)', username: 'admin', role: 'ADMIN' },
];

const HOME_BY_ROLE = {
  CUSTOMER: '/customer',
  BRANCH_STAFF: '/staff',
  DRIVER: '/driver',
  FLEET_MANAGER: '/manager',
  ADMIN: '/admin',
};

export default function LoginPage() {
  const [username, setUsername] = useState('customer_sara');
  const [password, setPassword] = useState('Pass@123');
  const [error, setError] = useState('');
  const { login, loading } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const user = await login(username, password);
      navigate(HOME_BY_ROLE[user.role] || '/customer');
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-slate-900 flex items-center justify-center p-4">
      <div className="max-w-md w-full bg-white rounded-2xl shadow-2xl overflow-hidden border border-slate-200">
        <div className="bg-slate-900 px-8 py-6 text-white flex items-center gap-3">
          <div className="w-11 h-11 rounded-xl bg-blue-600 flex items-center justify-center shadow-lg">
            <Car className="w-6 h-6" />
          </div>
          <div>
            <h1 className="text-xl font-bold">DriveEasy Rentals</h1>
            <p className="text-xs text-slate-400">Car Rental & Fleet Management System</p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="p-8 space-y-5">
          {error && (
            <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs font-medium">
              {error}
            </div>
          )}

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1.5">Username</label>
            <div className="relative">
              <User className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
              <input
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                className="w-full pl-9 pr-3 py-2.5 text-sm border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none"
                placeholder="Enter username"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1.5">Password</label>
            <div className="relative">
              <Lock className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                className="w-full pl-9 pr-3 py-2.5 text-sm border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none"
                placeholder="Enter password"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg text-sm transition disabled:opacity-60"
          >
            {loading ? 'Signing in...' : 'Sign In'}
          </button>

          <div className="pt-2 border-t border-slate-100">
            <p className="text-[11px] font-semibold text-slate-500 uppercase tracking-wider mb-2 flex items-center gap-1">
              <Sparkles className="w-3.5 h-3.5 text-blue-600" /> Quick Demo Accounts (Pass@123)
            </p>
            <div className="grid grid-cols-2 gap-1.5">
              {DEMO_USERS.map((d) => (
                <button
                  key={d.username}
                  type="button"
                  onClick={() => {
                    setUsername(d.username);
                    setPassword('Pass@123');
                  }}
                  className="text-left px-2.5 py-1.5 rounded-md border border-slate-200 hover:border-blue-400 hover:bg-blue-50 text-[11px] font-medium text-slate-700 transition"
                >
                  {d.label}
                </button>
              ))}
            </div>
          </div>

          <p className="text-center text-xs text-slate-500">
            New customer?{' '}
            <Link to="/register" className="text-blue-600 font-semibold hover:underline">
              Create an account
            </Link>
          </p>
        </form>
      </div>
    </div>
  );
}
