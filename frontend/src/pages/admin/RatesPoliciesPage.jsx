import React from 'react';
import { ShieldCheck } from 'lucide-react';

const POLICIES = [
  { title: 'Security Deposit', value: 'PKR 15,000', desc: 'Collected upfront at booking confirmation; reconciled against polymorphic surcharges at return.' },
  { title: 'Self-Drive Age Gate', value: '21+ Years', desc: 'Customers under 21 are strictly blocked from Self-Drive and restricted to Chauffeur-Driven bookings.' },
  { title: 'LuxuryCar LSP Rule', value: 'Chauffeur-Only', desc: 'LuxuryCar implements ChauffeurDriven only (does not implement SelfDrivable).' },
  { title: 'Late Return Fee', value: 'PKR 500 / hour', desc: 'Applies after a 30-minute grace period past agreed return time.' },
  { title: 'Fuel Deficit Rate', value: 'PKR 280 / litre', desc: 'Calculated from pickup vs. return fuel percentage on a 50L standard tank.' },
  { title: 'Extra Mileage Rate', value: 'PKR 25 / km', desc: 'Applies beyond the 200 km/day allowance.' },
  { title: 'Inter-Branch Return Fee', value: 'PKR 3,500 flat', desc: 'Applied automatically when returnBranchId != pickupBranchId.' },
  { title: 'Chauffeur Allowance', value: 'PKR 2,500 / day', desc: 'Applied to all chauffeur-driven bookings.' },
];

export default function RatesPoliciesPage() {
  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Rates & Business Policies</h2>
        <p className="text-sm text-slate-500">Active DriveEasy Rentals PKR tariffs, SOLID guards, and surcharge rules</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        {POLICIES.map((p) => (
          <div key={p.title} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-2">
            <div className="flex items-center gap-2 text-blue-600">
              <ShieldCheck className="w-4 h-4" />
              <span className="text-xs font-semibold uppercase tracking-wide">{p.title}</span>
            </div>
            <p className="text-xl font-bold text-slate-900">{p.value}</p>
            <p className="text-xs text-slate-500 leading-relaxed">{p.desc}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
