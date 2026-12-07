import React, { useState, useEffect } from 'react';
import { MapPin, RefreshCw } from 'lucide-react';
import axiosClient from '../../api/axiosClient';
import StatusBadge from '../../components/StatusBadge';

export default function GpsTrackingPage() {
  const [devices, setDevices] = useState([]);
  const [vehicles, setVehicles] = useState({});

  const load = async () => {
    const [gRes, vRes] = await Promise.all([axiosClient.get('/vehicles/gps'), axiosClient.get('/vehicles')]);
    setDevices(gRes.data);
    setVehicles(Object.fromEntries(vRes.data.map((v) => [v.vehicleId, v])));
  };

  useEffect(() => { load(); }, []);

  const simulatePing = async (device) => {
    const lat = +(device.lastLatitude + (Math.random() - 0.5) * 0.02).toFixed(4);
    const lng = +(device.lastLongitude + (Math.random() - 0.5) * 0.02).toFixed(4);
    const speedKmH = Math.round(Math.random() * 85);
    await axiosClient.post(`/vehicles/${device.vehicleId}/gps`, { latitude: lat, longitude: lng, speedKmH });
    load();
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Live Fleet GPS Telemetry</h2>
          <p className="text-sm text-slate-500">Real-time coordinates and speed monitoring across Lahore, Karachi & Islamabad</p>
        </div>
        <button onClick={load} className="px-3.5 py-2 border rounded-lg text-xs font-semibold flex items-center gap-1.5 bg-white hover:bg-slate-50">
          <RefreshCw className="w-3.5 h-3.5" /> Refresh
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {devices.map((d) => {
          const v = vehicles[d.vehicleId];
          return (
            <div key={d.deviceId} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-3">
              <div className="flex items-start justify-between">
                <div>
                  <p className="font-bold text-slate-900 text-sm">{v ? `${v.make} ${v.model}` : `Vehicle #${d.vehicleId}`}</p>
                  <p className="text-xs text-slate-400">{v?.registrationNo}</p>
                </div>
                {v && <StatusBadge status={v.status} />}
              </div>
              <div className="bg-slate-50 p-3 rounded-lg text-xs space-y-1 font-mono text-slate-700">
                <p className="flex items-center gap-1.5"><MapPin className="w-3.5 h-3.5 text-blue-600" /> Lat: {d.lastLatitude}, Lng: {d.lastLongitude}</p>
                <p>Speed: <strong>{d.speedKmH} km/h</strong></p>
              </div>
              <button onClick={() => simulatePing(d)} className="w-full py-1.5 border border-slate-200 hover:bg-slate-50 rounded-lg text-xs font-semibold text-slate-700">
                Simulate GPS Ping
              </button>
            </div>
          );
        })}
      </div>
    </div>
  );
}
