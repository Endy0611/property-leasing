import { ArrowUpRight } from "lucide-react";
import Link from "next/link";
import { Badge } from "@/components/ui/controls";
import { formatDate, formatMoney, formatMonth } from "@/lib/format";
import type { ColumnDef, ResourceDef } from "@/lib/resources";
import type { RecordData } from "@/types/api";

export function renderCell(col: ColumnDef, record: RecordData) {
  const v = record[col.key];
  if (v === null || v === undefined || v === "") return <span className="text-slate-300">-</span>;
  switch (col.format) {
    case "date": return formatDate(v);
    case "month": return formatMonth(v);
    case "money": return <span className="font-medium tabular-nums">{formatMoney(v)}</span>;
    case "badge": return <Badge value={String(v)} />;
    case "list": return Array.isArray(v) ? <span className="flex gap-1.5">{v.map((x) => <Badge key={String(x)} value={String(x)} />)}</span> : String(v);
    case "yesno": return v === true ? <Badge value="ACTIVE" label="Yes" /> : <Badge value="EXPIRED" label="No" />;
    default: return String(v);
  }
}

export function ResourceTable({ def, rows, canOpen }: { def: ResourceDef; rows: RecordData[]; canOpen: boolean }) {
  return (
    <div className="animate-fade-up overflow-x-auto rounded-card border border-line bg-white shadow-card">
      <table className="min-w-full text-sm">
        <caption className="sr-only">{def.plural}</caption>
        <thead>
          <tr className="border-b border-line bg-brand-50/60 text-left text-xs font-semibold uppercase tracking-wider text-brand-800">
            {def.columns.map((c) => <th key={c.key} scope="col" className="whitespace-nowrap px-5 py-3.5">{c.label}</th>)}
            <th scope="col" className="px-5 py-3.5"><span className="sr-only">Actions</span></th>
          </tr>
        </thead>
        <tbody className="divide-y divide-line">
          {rows.map((r, i) => (
            <tr key={r.id} className="group animate-fade-up transition-colors hover:bg-brand-50/50" style={{ animationDelay: `${Math.min(i, 12) * 40}ms` }}>
              {def.columns.map((c, ci) => (
                <td key={c.key} className="whitespace-nowrap px-5 py-4 text-ink">
                  {ci === 0 && canOpen ? <Link href={`/${def.key}/${r.id}`} className="font-semibold text-brand-700 hover:text-brand-900 hover:underline">{renderCell(c, r)}</Link> : renderCell(c, r)}
                </td>
              ))}
              <td className="px-5 py-4 text-right">
                {canOpen && (
                  <Link href={`/${def.key}/${r.id}`} aria-label={`Open ${def.label(r)}`}
                    className="inline-flex items-center gap-1 rounded-lg px-2.5 py-1.5 text-xs font-medium text-ink-muted opacity-60 transition group-hover:bg-white group-hover:text-brand-700 group-hover:opacity-100 group-hover:shadow-sm">
                    Open <ArrowUpRight className="size-3.5" aria-hidden />
                  </Link>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
