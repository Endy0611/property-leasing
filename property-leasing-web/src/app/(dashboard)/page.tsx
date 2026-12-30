import { ArrowRight, Building2, CalendarClock, FileSignature, Home, Percent, Plus, Wallet } from "lucide-react";
import Link from "next/link";
import { KpiCard } from "@/components/features/dashboard/KpiCard";
import { RentChart, StatusDonut } from "@/components/features/dashboard/Charts";
import { PageHeader } from "@/components/shared/PageHeader";
import { Card, CardTitle, buttonClass } from "@/components/ui/controls";
import { formatDate, formatMoney, formatMonth } from "@/lib/format";
import { RESOURCES } from "@/lib/resources";
import { can, getCurrentUser } from "@/service/auth";
import { listRecords } from "@/service/resource";
import type { RecordData } from "@/types/api";

const DAY = 86_400_000;
const nowMs = () => Date.now();
const STATUS_COLORS: Record<string, string> = { ACTIVE: "#1d4ed8", DRAFT: "#93c5fd", EXPIRED: "#cbd5e1", TERMINATED: "#f97316", CANCELLED: "#fdba74" };

async function load(user: Awaited<ReturnType<typeof getCurrentUser>>, key: "properties" | "leases" | "payments" | "tenants", sort?: string) {
  const def = RESOURCES[key];
  if (!can(user, `${def.permission}:READ`)) return null;
  const res = await listRecords(def, { size: key === "tenants" ? 1 : 100, sort });
  return res.ok ? { rows: res.data.content as RecordData[], total: res.data.totalElements } : null;
}

export default async function DashboardPage() {
  const user = await getCurrentUser();
  const [properties, leases, payments, tenants] = await Promise.all([
    load(user, "properties"),
    load(user, "leases"),
    load(user, "payments", "paymentDate,desc"),
    load(user, "tenants"),
  ]);

  const today = nowMs();
  const hour = new Date().getHours();
  const greeting = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";

  const leased = properties?.rows.filter((p) => p.effectiveStatus === "LEASED").length ?? 0;
  const available = properties?.rows.filter((p) => p.effectiveStatus === "AVAILABLE").length ?? 0;
  const occupancy = properties && properties.rows.length > 0 ? (leased / properties.rows.length) * 100 : 0;
  const activeLeases = leases?.rows.filter((l) => l.status === "ACTIVE") ?? [];
  const ending = [...activeLeases].sort((a, b) => String(a.endDate).localeCompare(String(b.endDate)));
  const endingSoon = ending.filter((l) => (new Date(String(l.endDate)).getTime() - today) / DAY <= 90).length;
  const collected = payments?.rows.reduce((sum, p) => sum + Number(p.amount ?? 0), 0) ?? 0;

  const byMonth = new Map<string, number>();
  for (const p of payments?.rows ?? []) {
    const m = String(p.periodMonth ?? "").slice(0, 7);
    if (m) byMonth.set(m, (byMonth.get(m) ?? 0) + Number(p.amount ?? 0));
  }
  const series = [...byMonth.entries()].sort(([a], [b]) => a.localeCompare(b)).slice(-6)
    .map(([m, total]) => ({ label: new Date(`${m}-01T00:00:00Z`).toLocaleDateString("en-US", { month: "short", timeZone: "UTC" }), total }));

  const statusCount = new Map<string, number>();
  for (const l of leases?.rows ?? []) statusCount.set(String(l.status), (statusCount.get(String(l.status)) ?? 0) + 1);
  const slices = [...statusCount.entries()].map(([name, value]) => ({ name: name.charAt(0) + name.slice(1).toLowerCase(), value, color: STATUS_COLORS[name] ?? "#94a3b8" }));

  const kpis = [
    properties && { label: "Properties", value: properties.total, note: `${available} available now`, Icon: Home, tone: "blue" as const, solid: true, progress: properties.rows.length ? (available / properties.rows.length) * 100 : 0, href: "/properties" },
    properties && { label: "Occupancy", value: occupancy, format: "percent" as const, note: `${leased} of ${properties.rows.length} properties leased`, Icon: Percent, tone: "orange" as const, progress: occupancy, href: "/properties" },
    leases && { label: "Active leases", value: activeLeases.length, note: `${endingSoon} ending within 90 days`, Icon: FileSignature, tone: "blue" as const, progress: leases.rows.length ? (activeLeases.length / leases.rows.length) * 100 : 0, href: "/leases" },
    payments && { label: "Rent collected", value: collected, format: "money" as const, note: `${payments.total} ${payments.total === 1 ? "payment" : "payments"} recorded`, Icon: Wallet, tone: "orange" as const, solid: true, href: "/payments" },
  ].filter((k): k is NonNullable<typeof k> => !!k);

  const canLease = can(user, "LEASE:CREATE");
  const canPay = can(user, "PAYMENT:CREATE");

  return (
    <div className="space-y-6">
      <PageHeader
        title={`${greeting}, ${user?.fullName.split(" ")[0] ?? ""}`}
        subtitle={`Here is how your portfolio looks today, ${new Date().toLocaleDateString("en-US", { weekday: "long", month: "long", day: "numeric" })}.`}
        actions={<>
          {canPay && <Link href="/payments/new" className={buttonClass("secondary")}><Wallet aria-hidden /> Record payment</Link>}
          {canLease && <Link href="/leases/new" className={buttonClass("accent")}><Plus aria-hidden /> New lease</Link>}
        </>}
      />

      {kpis.length > 0 && (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {kpis.map((k, i) => <KpiCard key={k.label} {...k} index={i} />)}
        </div>
      )}

      {(payments || leases) && (
        <div className="grid gap-6 lg:grid-cols-3">
          {payments && (
            <Card className="animate-fade-up lg:col-span-2" style={{ animationDelay: "300ms" }}>
              <CardTitle title="Rent collected by month" hint="Payments grouped by the month they are paid for" />
              {series.length > 0 ? <RentChart data={series} /> : <p className="py-16 text-center text-sm text-ink-muted">No payments recorded yet.</p>}
            </Card>
          )}
          {leases && (
            <Card className="animate-fade-up" style={{ animationDelay: "380ms" }}>
              <CardTitle title="Leases by status" hint="All leases you can see" />
              {slices.length > 0 ? <StatusDonut data={slices} /> : <p className="py-16 text-center text-sm text-ink-muted">No leases yet.</p>}
            </Card>
          )}
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-2">
        {payments && (
          <Card className="animate-fade-up" style={{ animationDelay: "440ms" }}>
            <CardTitle title="Recent payments" action={<Link href="/payments" className="flex items-center gap-1 text-xs font-medium text-brand-700 hover:underline">View all <ArrowRight className="size-3.5" aria-hidden /></Link>} />
            {payments.rows.length === 0 ? <p className="py-8 text-center text-sm text-ink-muted">No payments yet.</p> : (
              <ul className="divide-y divide-line">
                {payments.rows.slice(0, 5).map((p) => (
                  <li key={p.id}>
                    <Link href={`/payments/${p.id}`} className="-mx-3 flex items-center justify-between gap-3 rounded-xl px-3 py-3 transition hover:bg-brand-50">
                      <span className="flex min-w-0 items-center gap-3">
                        <span className="flex size-9 shrink-0 items-center justify-center rounded-full bg-accent-50 text-accent-600"><Wallet className="size-4" aria-hidden /></span>
                        <span className="min-w-0">
                          <span className="block truncate text-sm font-medium text-ink">{String(p.tenantName ?? p.leaseNo)}</span>
                          <span className="block truncate text-xs text-ink-muted">{String(p.paymentNo)} - {formatMonth(p.periodMonth)}</span>
                        </span>
                      </span>
                      <span className="shrink-0 text-right">
                        <span className="block text-sm font-semibold text-ink">{formatMoney(p.amount)}</span>
                        <span className="block text-xs text-ink-muted">{formatDate(p.paymentDate)}</span>
                      </span>
                    </Link>
                  </li>
                ))}
              </ul>
            )}
          </Card>
        )}
        {leases && (
          <Card className="animate-fade-up" style={{ animationDelay: "500ms" }}>
            <CardTitle title="Leases ending next" action={<Link href="/leases" className="flex items-center gap-1 text-xs font-medium text-brand-700 hover:underline">View all <ArrowRight className="size-3.5" aria-hidden /></Link>} />
            {ending.length === 0 ? <p className="py-8 text-center text-sm text-ink-muted">No active leases.</p> : (
              <ul className="divide-y divide-line">
                {ending.slice(0, 5).map((l) => {
                  const days = Math.round((new Date(String(l.endDate)).getTime() - today) / DAY);
                  return (
                    <li key={l.id}>
                      <Link href={`/leases/${l.id}`} className="-mx-3 flex items-center justify-between gap-3 rounded-xl px-3 py-3 transition hover:bg-brand-50">
                        <span className="flex min-w-0 items-center gap-3">
                          <span className="flex size-9 shrink-0 items-center justify-center rounded-full bg-brand-50 text-brand-700"><CalendarClock className="size-4" aria-hidden /></span>
                          <span className="min-w-0">
                            <span className="block truncate text-sm font-medium text-ink">{String(l.propertyTitle)}</span>
                            <span className="block truncate text-xs text-ink-muted">{String(l.tenantName)} - {String(l.leaseNo)}</span>
                          </span>
                        </span>
                        <span className="shrink-0 text-right">
                          <span className="block text-sm font-medium text-ink">{formatDate(l.endDate)}</span>
                          <span className={`block text-xs ${days < 0 ? "text-red-600" : days <= 90 ? "text-accent-600" : "text-ink-muted"}`}>
                            {days < 0 ? `${-days} days past end` : days === 0 ? "Ends today" : `in ${days} days`}
                          </span>
                        </span>
                      </Link>
                    </li>
                  );
                })}
              </ul>
            )}
          </Card>
        )}
      </div>

      {tenants && (
        <Card className="flex animate-fade-up flex-wrap items-center justify-between gap-4 bg-gradient-to-r from-brand-700 to-brand-900 text-white" style={{ animationDelay: "560ms" }}>
          <div className="flex items-center gap-4">
            <span className="flex size-12 items-center justify-center rounded-2xl bg-white/10 ring-1 ring-white/20"><Building2 className="size-6 text-accent-300" aria-hidden /></span>
            <div>
              <p className="text-base font-semibold">{tenants.total} {tenants.total === 1 ? "tenant" : "tenants"} in your portfolio</p>
              <p className="text-sm text-brand-100/80">Keep contact details up to date so leases and payments stay accurate.</p>
            </div>
          </div>
          <Link href="/tenants" className={buttonClass("accent")}>Open tenants <ArrowRight aria-hidden /></Link>
        </Card>
      )}
    </div>
  );
}
