import { notFound } from "next/navigation";
import { ArrowLeft } from "lucide-react";
import { Alert, Badge, Card, CardTitle, buttonClass } from "@/components/ui/controls";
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
      <PageHeader title={`${def.singular}: ${def.label(record)}`} subtitle={`Record #${record.id}`}
        actions={<><Link href={`/${def.key}`} className={buttonClass("secondary")}><ArrowLeft aria-hidden /> Back to list</Link></>} />
      <div className="space-y-6">
        {def.extra && (
          <dl className="grid max-w-3xl gap-4 sm:grid-cols-3">
            {def.extra.map((c, i) => (
              <div key={c.key} className="animate-fade-up rounded-card border border-line bg-white p-5 shadow-card transition hover:-translate-y-0.5 hover:shadow-pop" style={{ animationDelay: `${i * 80}ms` }}>
                <dt className="text-xs font-medium uppercase tracking-wider text-ink-muted">{c.label}</dt>
                <dd className="mt-2 text-lg font-semibold text-ink">{renderCell(c, record)}</dd>
              </div>
            ))}
          </dl>
        )}
        {def.key === "leases" && canUpdate && (
          <Card className="max-w-3xl" aria-labelledby="status-h">
            <CardTitle title="Lease status" hint="Move the lease through its life cycle" action={<Badge value={String(record.status)} />} />
            <LeaseStatusActions id={record.id} status={String(record.status)} />
          </Card>
        )}
        <ResourceForm resource={def.key} id={id} fields={def.fields} initial={initial} lookups={lookups} readOnly={!canUpdate} />
        {canDelete && (
          <Card className="max-w-3xl border-red-100">
            <CardTitle title="Danger zone" hint="Deleting removes this record for good." />
            <DeleteButton resource={def.key} id={record.id} label={def.singular} />
          </Card>
        )}
      </div>
    </>
  );
}
