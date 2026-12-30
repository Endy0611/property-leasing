import Link from "next/link";
import { Badge } from "@/components/ui/controls";
import { formatDate, formatMoney, formatMonth } from "@/lib/format";
import type { ColumnDef, ResourceDef } from "@/lib/resources";
import type { RecordData } from "@/types/api";

export function renderCell(col: ColumnDef, record: RecordData) {
  const v = record[col.key];
  if (v === null || v === undefined || v === "") return <span className="text-slate-400">-</span>;
  switch (col.format) {
    case "date": return formatDate(v);
    case "month": return formatMonth(v);
    case "money": return formatMoney(v);
    case "badge": return <Badge value={String(v)} />;
    case "list": return Array.isArray(v) ? v.map((x) => <Badge key={String(x)} value={String(x)} />) : String(v);
    case "yesno": return v === true ? "Yes" : "No";
    default: return String(v);
  }
}

export function ResourceTable({ def, rows, canOpen }: { def: ResourceDef; rows: RecordData[]; canOpen: boolean }) {
  return (
    <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
      <table className="min-w-full divide-y divide-slate-200 text-sm">
        <caption className="sr-only">{def.plural}</caption>
        <thead className="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-600">
          <tr>
            {def.columns.map((c) => <th key={c.key} scope="col" className="px-4 py-3 font-medium">{c.label}</th>)}
            <th scope="col" className="px-4 py-3"><span className="sr-only">Actions</span></th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {rows.map((r) => (
            <tr key={r.id} className="hover:bg-slate-50">
              {def.columns.map((c, i) => (
                <td key={c.key} className="whitespace-nowrap px-4 py-3">
                  {i === 0 && canOpen ? <Link href={`/${def.key}/${r.id}`} className="font-medium text-blue-700 hover:underline">{renderCell(c, r)}</Link> : renderCell(c, r)}
                </td>
              ))}
              <td className="px-4 py-3 text-right">
                {canOpen && <Link href={`/${def.key}/${r.id}`} className="text-blue-700 hover:underline">Open</Link>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
