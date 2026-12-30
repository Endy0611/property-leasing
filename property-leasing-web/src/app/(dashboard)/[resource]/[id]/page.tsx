import { notFound } from "next/navigation";
import { Alert, buttonClass } from "@/components/ui/controls";
import { PageHeader } from "@/components/shared/PageHeader";
import { DeleteButton } from "@/components/features/resource/DeleteButton";
import { LeaseStatusActions } from "@/components/features/resource/LeaseStatusActions";
import { ResourceForm } from "@/components/features/resource/ResourceForm";
import { renderCell } from "@/components/features/resource/ResourceTable";
import { getResource } from "@/lib/resources";
import { can, getCurrentUser } from "@/service/auth";
import { loadLookups } from "@/service/lookups";
import { getRecord } from "@/service/resource";
import Link from "next/link";

export default async function RecordPage({ params }: { params: Promise<{ resource: string; id: string }> }) {
  const { resource, id } = await params;
  const def = getResource(resource);
  if (!def || !/^\d+$/.test(id)) notFound();
  const user = await getCurrentUser();
  if (!can(user, `${def.permission}:READ`)) return <Alert tone="error">You do not have permission to view this.</Alert>;

  const res = await getRecord(def, id);
  if (!res.ok) {
    if (res.status === 404) notFound();
    return <Alert tone="error">{res.status === 403 ? "You do not have permission to view this record." : res.message}</Alert>;
  }
  const record = res.data;
  const canUpdate = can(user, `${def.permission}:UPDATE`);
  const canDelete = can(user, `${def.permission}:DELETE`);
  const lookups = await loadLookups(def);
  const initial: Record<string, string> = {};
  for (const f of def.fields) {
    const v = record[f.name];
    initial[f.name] = v === null || v === undefined ? "" : f.type === "month" ? String(v).slice(0, 7) : String(v);
  }

  return (
    <>
      <PageHeader title={`${def.singular}: ${def.label(record)}`} actions={<Link href={`/${def.key}`} className={buttonClass("secondary")}>Back to list</Link>} />
      <div className="space-y-6">
        {def.extra && (
          <dl className="grid max-w-2xl gap-4 rounded-lg border border-slate-200 bg-white p-5 sm:grid-cols-3">
            {def.extra.map((c) => (
              <div key={c.key}>
                <dt className="text-xs uppercase tracking-wide text-slate-500">{c.label}</dt>
                <dd className="mt-1 text-sm font-medium">{renderCell(c, record)}</dd>
              </div>
            ))}
          </dl>
        )}
        {def.key === "leases" && canUpdate && (
          <section aria-labelledby="status-h" className="max-w-2xl space-y-2">
            <h2 id="status-h" className="text-sm font-semibold">Lease status</h2>
            <LeaseStatusActions id={record.id} status={String(record.status)} />
          </section>
        )}
        <ResourceForm resource={def.key} id={id} fields={def.fields} initial={initial} lookups={lookups} readOnly={!canUpdate} />
        {canDelete && <DeleteButton resource={def.key} id={record.id} label={def.singular} />}
      </div>
    </>
  );
}
