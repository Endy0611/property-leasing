"use client";

import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";

export interface MonthPoint { label: string; total: number }
export interface StatusSlice { name: string; value: number; color: string }

const money = (n: number) => new Intl.NumberFormat("en-US", { style: "currency", currency: "USD", maximumFractionDigits: 0 }).format(n);

export function RentChart({ data }: { data: MonthPoint[] }) {
  return (
    <div className="h-64 w-full" role="img" aria-label="Rent collected per month">
      <ResponsiveContainer width="100%" height="100%">
        <BarChart data={data} margin={{ top: 8, right: 8, left: -8, bottom: 0 }}>
          <defs>
            <linearGradient id="rentBar" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#3b82f6" />
              <stop offset="100%" stopColor="#1d4ed8" />
            </linearGradient>
          </defs>
          <CartesianGrid vertical={false} stroke="#e2e8f0" strokeDasharray="4 4" />
          <XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fontSize: 12, fill: "#64748b" }} />
          <YAxis tickLine={false} axisLine={false} tick={{ fontSize: 12, fill: "#64748b" }} tickFormatter={(v: number) => (v >= 1000 ? `${v / 1000}k` : String(v))} />
          <Tooltip cursor={{ fill: "#eff6ff" }} formatter={(v) => [money(Number(v)), "Collected"]}
            contentStyle={{ borderRadius: 12, border: "1px solid #e2e8f0", boxShadow: "0 12px 32px -8px rgb(30 64 175 / 0.25)", fontSize: 12 }} />
          <Bar dataKey="total" fill="url(#rentBar)" radius={[8, 8, 0, 0]} maxBarSize={44} animationDuration={900} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

export function StatusDonut({ data }: { data: StatusSlice[] }) {
  const total = data.reduce((a, d) => a + d.value, 0);
  return (
    <div>
      <div className="relative mx-auto h-48 w-48" role="img" aria-label="Leases by status">
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie data={data} dataKey="value" nameKey="name" innerRadius={58} outerRadius={84} paddingAngle={3} cornerRadius={6} stroke="none" animationDuration={900}>
              {data.map((d) => <Cell key={d.name} fill={d.color} />)}
            </Pie>
            <Tooltip contentStyle={{ borderRadius: 12, border: "1px solid #e2e8f0", fontSize: 12 }} />
          </PieChart>
        </ResponsiveContainer>
        <div className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
          <span className="text-2xl font-semibold text-ink">{total}</span>
          <span className="text-xs text-ink-muted">leases</span>
        </div>
      </div>
      <ul className="mt-4 grid grid-cols-2 gap-x-4 gap-y-2 text-xs">
        {data.map((d) => (
          <li key={d.name} className="flex items-center justify-between gap-2">
            <span className="flex items-center gap-2 text-ink-muted"><span className="size-2.5 rounded-full" style={{ background: d.color }} aria-hidden />{d.name}</span>
            <span className="font-medium text-ink">{d.value}</span>
          </li>
        ))}
      </ul>
    </div>
  );
}
