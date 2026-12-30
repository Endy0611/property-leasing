export function formatMoney(v: unknown): string {
  if (v === null || v === undefined || v === "") return "";
  const n = Number(v);
  return Number.isFinite(n) ? new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" }).format(n) : String(v);
}

export function formatDate(v: unknown): string {
  if (!v) return "";
  const d = new Date(`${String(v).slice(0, 10)}T00:00:00Z`);
  return Number.isNaN(d.getTime())
    ? String(v)
    : d.toLocaleDateString("en-US", { year: "numeric", month: "short", day: "2-digit", timeZone: "UTC" });
}

export function formatMonth(v: unknown): string {
  if (!v) return "";
  const d = new Date(`${String(v).slice(0, 7)}-01T00:00:00Z`);
  return Number.isNaN(d.getTime()) ? String(v) : d.toLocaleDateString("en-US", { year: "numeric", month: "long", timeZone: "UTC" });
}

export function titleCase(v: string): string {
  return v.charAt(0) + v.slice(1).toLowerCase().replace(/_/g, " ");
}
