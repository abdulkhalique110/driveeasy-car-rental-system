import React, { useState, useEffect } from 'react';
import { Building2, Users, Plus } from 'lucide-react';
import axiosClient, { getErrorMessage } from '../../api/axiosClient';

export default function BranchesUsersPage() {
  const [branches, setBranches] = useState([]);
  const [users, setUsers] = useState([]);
  const [branchForm, setBranchForm] = useState({ branchName: '', city: 'Lahore', address: '', phone: '' });
  const [userForm, setUserForm] = useState({ username: '', fullName: '', role: 'BRANCH_STAFF', email: '', phone: '', branchId: '1' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const load = async () => {
    const [bRes, uRes] = await Promise.all([axiosClient.get('/branches'), axiosClient.get('/users')]);
    setBranches(bRes.data);
    setUsers(uRes.data);
  };

  useEffect(() => { load(); }, []);

  const addBranch = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await axiosClient.post('/branches', branchForm);
      setBranchForm({ branchName: '', city: 'Lahore', address: '', phone: '' });
      setMsg('Branch created.');
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  const addUser = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await axiosClient.post('/users', userForm);
      setUserForm({ username: '', fullName: '', role: 'BRANCH_STAFF', email: '', phone: '', branchId: '1' });
      setMsg('Staff/User created with default password Pass@123.');
      load();
    } catch (error) { setErr(getErrorMessage(error)); }
  };

  return (
    <div className="space-y-8">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Branches & System Users</h2>
        <p className="text-sm text-slate-500">Manage DriveEasy rental hubs and staff/driver accounts</p>
      </div>

      {msg && <div className="p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs">{msg}</div>}
      {err && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-xs">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
          <h3 className="font-bold text-slate-900 flex items-center gap-2"><Building2 className="w-4 h-4 text-blue-600" /> Branches ({branches.length})</h3>
          <form onSubmit={addBranch} className="grid grid-cols-2 gap-2">
            <input required placeholder="Branch Name" value={branchForm.branchName} onChange={(e) => setBranchForm({ ...branchForm, branchName: e.target.value })} className="px-3 py-2 text-xs border rounded-lg" />
            <input required placeholder="City" value={branchForm.city} onChange={(e) => setBranchForm({ ...branchForm, city: e.target.value })} className="px-3 py-2 text-xs border rounded-lg" />
            <input placeholder="Address" value={branchForm.address} onChange={(e) => setBranchForm({ ...branchForm, address: e.target.value })} className="px-3 py-2 text-xs border rounded-lg" />
            <button type="submit" className="px-3 py-2 bg-blue-600 text-white text-xs font-semibold rounded-lg flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add Branch</button>
          </form>
          <div className="divide-y divide-slate-100 max-h-72 overflow-y-auto text-xs">
            {branches.map((b) => (
              <div key={b.branchId} className="py-2.5 flex justify-between">
                <div>
                  <p className="font-bold text-slate-800">{b.city} — {b.branchName}</p>
                  <p className="text-slate-500">{b.address}</p>
                </div>
                <span className="text-slate-400">{b.phone}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
          <h3 className="font-bold text-slate-900 flex items-center gap-2"><Users className="w-4 h-4 text-indigo-600" /> Users ({users.length})</h3>
          <form onSubmit={addUser} className="grid grid-cols-2 gap-2">
            <input required placeholder="Username" value={userForm.username} onChange={(e) => setUserForm({ ...userForm, username: e.target.value })} className="px-3 py-2 text-xs border rounded-lg" />
            <input required placeholder="Full Name" value={userForm.fullName} onChange={(e) => setUserForm({ ...userForm, fullName: e.target.value })} className="px-3 py-2 text-xs border rounded-lg" />
            <select value={userForm.role} onChange={(e) => setUserForm({ ...userForm, role: e.target.value })} className="px-3 py-2 text-xs border rounded-lg">
              <option value="BRANCH_STAFF">BRANCH_STAFF</option>
              <option value="DRIVER">DRIVER</option>
              <option value="FLEET_MANAGER">FLEET_MANAGER</option>
              <option value="ADMIN">ADMIN</option>
            </select>
            <button type="submit" className="px-3 py-2 bg-indigo-600 text-white text-xs font-semibold rounded-lg flex items-center justify-center gap-1"><Plus className="w-3.5 h-3.5" /> Add Staff/User</button>
          </form>
          <div className="divide-y divide-slate-100 max-h-72 overflow-y-auto text-xs">
            {users.map((u) => (
              <div key={u.userId} className="py-2.5 flex justify-between items-center">
                <div>
                  <p className="font-bold text-slate-800">{u.fullName || u.username} <span className="font-normal text-slate-400">(@{u.username})</span></p>
                  <p className="text-slate-500">{u.email}</p>
                </div>
                <span className="px-2 py-0.5 rounded bg-slate-100 font-semibold text-slate-700">{u.role}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
