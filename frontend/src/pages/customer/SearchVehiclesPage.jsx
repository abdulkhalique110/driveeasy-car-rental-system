import React, { useState, useEffect } from 'react';
import { Search, Fuel, Users, Settings2, ShieldAlert } from 'lucide-react';
import axiosClient, { formatPKR } from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';
import BookingWizardModal from './BookingWizardModal';

export default function SearchVehiclesPage() {
  const [vehicles, setVehicles] = useState([]);
  const [branches, setBranches] = useState([]);
  const [filters, setFilters] = useState({
    city: '',
    branchId: '',
    pickupDate: new Date().toISOString().split('T')[0],
    returnDate: new Date(Date.now() + 2 * 86400000).toISOString().split('T')[0],
    category: '',
    maxPrice: '',
    transmission: '',
  });
  const [selectedVehicle, setSelectedVehicle] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    axiosClient.get('/branches').then((r) => setBranches(r.data));
    runSearch();
  }, []);

  const runSearch = async (e) => {
    if (e) e.preventDefault();
    setLoading(true);
    try {
      const params = {};
      Object.entries(filters).forEach(([k, v]) => {
        if (v !== '' && v !== null) params[k] = v;
      });
      const { data } = await axiosClient.get('/vehicles/search', { params });
      setVehicles(data);
    } finally {
      setLoading(false);
    }
  };

  const branchMap = Object.fromEntries(branches.map((b) => [b.branchId, b]));

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Search & Book Vehicles</h2>
        <p className="text-sm text-slate-500">Real-time fleet availability across Lahore, Karachi & Islamabad</p>
      </div>

      <form onSubmit={runSearch} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">City</label>
          <select value={filters.city} onChange={(e) => setFilters({ ...filters, city: e.target.value, branchId: '' })} className="w-full px-3 py-2 text-sm border rounded-lg">
            <option value="">All Cities</option>
            <option value="Lahore">Lahore</option>
            <option value="Karachi">Karachi</option>
            <option value="Islamabad">Islamabad</option>
          </select>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Branch</label>
          <select value={filters.branchId} onChange={(e) => setFilters({ ...filters, branchId: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg">
            <option value="">All Branches</option>
            {branches
              .filter((b) => !filters.city || b.city === filters.city)
              .map((b) => (
                <option key={b.branchId} value={b.branchId}>{b.city} — {b.branchName}</option>
              ))}
          </select>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Pickup Date</label>
          <input type="date" value={filters.pickupDate} onChange={(e) => setFilters({ ...filters, pickupDate: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg" />
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Return Date</label>
          <input type="date" value={filters.returnDate} onChange={(e) => setFilters({ ...filters, returnDate: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg" />
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Category</label>
          <select value={filters.category} onChange={(e) => setFilters({ ...filters, category: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg">
            <option value="">All Categories</option>
            <option value="Economy">Economy</option>
            <option value="Sedan">Sedan</option>
            <option value="SUV">SUV</option>
            <option value="LuxuryCar">LuxuryCar (Chauffeur Only)</option>
            <option value="Van">Van</option>
          </select>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Transmission</label>
          <select value={filters.transmission} onChange={(e) => setFilters({ ...filters, transmission: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg">
            <option value="">Any</option>
            <option value="AUTOMATIC">Automatic</option>
            <option value="MANUAL">Manual</option>
          </select>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Max Daily Rate (PKR)</label>
          <input type="number" placeholder="e.g. 15000" value={filters.maxPrice} onChange={(e) => setFilters({ ...filters, maxPrice: e.target.value })} className="w-full px-3 py-2 text-sm border rounded-lg" />
        </div>

        <div className="flex items-end">
          <button type="submit" className="w-full py-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg text-sm flex items-center justify-center gap-2">
            <Search className="w-4 h-4" /> {loading ? 'Searching...' : 'Find Vehicles'}
          </button>
        </div>
      </form>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {vehicles.map((v) => {
          const branch = branchMap[v.branchId];
          const isLuxury = v.category === 'LuxuryCar';
          return (
            <div key={v.vehicleId} className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden flex flex-col">
              <div className="relative h-48 bg-slate-100">
                <img
                  src={v.imageUrl || 'https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=800&q=80'}
                  alt={`${v.make} ${v.model}`}
                  className="w-full h-full object-cover"
                />
                <div className="absolute top-3 left-3 flex gap-1.5">
                  <span className="px-2.5 py-1 rounded-md bg-slate-900/80 text-white text-xs font-semibold">
                    {v.category}
                  </span>
                  {isLuxury && (
                    <span className="px-2.5 py-1 rounded-md bg-amber-500 text-white text-xs font-semibold flex items-center gap-1">
                      <ShieldAlert className="w-3 h-3" /> Chauffeur Only
                    </span>
                  )}
                </div>
                <div className="absolute top-3 right-3">
                  <StatusBadge status={v.status} />
                </div>
              </div>

              <div className="p-5 flex-1 flex flex-col justify-between">
                <div>
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <h3 className="font-bold text-slate-900 text-base">{v.make} {v.model} ({v.year})</h3>
                      <p className="text-xs text-slate-500">{v.registrationNo} • {branch ? `${branch.city} (${branch.branchName})` : ''}</p>
                    </div>
                  </div>

                  <div className="grid grid-cols-3 gap-2 mt-4 text-xs text-slate-600 bg-slate-50 p-2.5 rounded-lg">
                    <span className="flex items-center gap-1"><Users className="w-3.5 h-3.5 text-slate-400" /> {v.seats} Seats</span>
                    <span className="flex items-center gap-1"><Settings2 className="w-3.5 h-3.5 text-slate-400" /> {v.transmission}</span>
                    <span className="flex items-center gap-1"><Fuel className="w-3.5 h-3.5 text-slate-400" /> {v.fuelType}</span>
                  </div>
                </div>

                <div className="mt-5 pt-4 border-t border-slate-100 flex items-center justify-between">
                  <div>
                    <p className="text-lg font-bold text-blue-600">{formatPKR(v.ratePerDay)}</p>
                    <p className="text-[11px] text-slate-400">per day</p>
                  </div>
                  <button
                    onClick={() => setSelectedVehicle(v)}
                    className="px-4 py-2 bg-slate-900 hover:bg-blue-600 text-white text-xs font-semibold rounded-lg transition"
                  >
                    Book Now
                  </button>
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {vehicles.length === 0 && !loading && (
        <div className="bg-white p-10 rounded-xl border border-slate-200 text-center text-slate-500 text-sm">
          No vehicles match your search filters or dates. Try adjusting the dates or category.
        </div>
      )}

      {selectedVehicle && (
        <BookingWizardModal
          vehicle={selectedVehicle}
          branches={branches}
          defaultPickupDate={filters.pickupDate}
          defaultReturnDate={filters.returnDate}
          onClose={() => setSelectedVehicle(null)}
          onBooked={() => {
            setSelectedVehicle(null);
            runSearch();
          }}
        />
      )}
    </div>
  );
}
