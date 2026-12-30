import Link from "next/link";
import { notFound } from "next/navigation";
import { Alert, EmptyState, buttonClass } from "@/components/ui/controls";
import { PageHeader } from "@/components/shared/PageHeader";
import { Pagination } from "@/components/shared/Pagination";
import { ResourceTable } from "@/components/features/resource/ResourceTable";
import { getResource } from "@/lib/resources";
import { can, getCurrentUser } from "@/service/auth";
import { listRecords } from "@/service/resource";

type SP = Record<string, string | string[] | undefined>;
const one = (v: string | string[] | undefined) => (Array.isArray(v) ? v[0] : v);
const NOTICES: Record<string, string> = { created: "Created.", updated: "Saved.", deleted: "Deleted." };

export default async function ResourceListPage({ params, searchParams }: { params: Promise<{ resource: string }>; searchParams: Promise<SP> }) {
  const { resource } = await params;
  const def = getResource(resource);
  if (!def) notFound();
  const sp = await searchParams;
  const q = one(sp.q) ?? "";
  const sort = one(sp.sort) ?? "";
  const page = Math.max(Number(one(sp.page) ?? 0) || 0, 0);
  const notice = NOTICES[one(sp.notice) ?? ""];

  const user = await getCurrentUser();
  if (!can(user, `${def.permission}:READ`)) {
    return <Alert tone="error">You do not have permission to view {def.plural.toLowerCase()}.</Alert>;
  }
  const res = await listRecords(def, { q, page, sort, size: 10 });
  const canCreate = can(user, `${def.permission}:CREATE`);

  return (
    <>
      <PageHeader title={def.plural} actions={canCreate ? <Link href={`/${def.key}/new`} className={buttonClass()}>New {def.singular.toLowerCase()}</Link> : null} />
      {notice && <div className="mb-4"><Alert tone="success">{notice}</Alert></div>}
      <form method="get" role="search" className="mb-4 flex flex-wrap gap-2">
        <label htmlFor="q" className="sr-only">Search</label>
        <input id="q" name="q" type="search" defaultValue={q} placeholder={def.searchHint} className="min-w-0 flex-1 rounded-md border border-slate-300 bg-white px-3 py-2 text-sm" />
        <label htmlFor="sort" className="sr-only">Sort by</label>
        <select id="sort" name="sort" defaultValue={sort} className="rounded-md border border-slate-300 bg-white px-3 py-2 text-sm">
          <option value="">Default order</option>
          {def.sorts.flatMap((s) => [
            <option key={s.value} value={s.value}>{s.label} (A-Z)</option>,
            <option key={`${s.value}-d`} value={`${s.value},desc`}>{s.label} (Z-A)</option>,
          ])}
        </select>
        <button type="submit" className={buttonClass("secondary")}>Search</button>
      </form>
      {!res.ok ? (
        <Alert tone="error">{res.status === 403 ? "You do not have permission to view this list." : res.message}</Alert>
      ) : res.data.content.length === 0 ? (
        <EmptyState title={q ? `No ${def.plural.toLowerCase()} match "${q}"` : `No ${def.plural.toLowerCase()} yet`}>
          {canCreate && !q && <Link href={`/${def.key}/new`} className="text-blue-700 hover:underline">Create the first {def.singular.toLowerCase()}</Link>}
        </EmptyState>
      ) : (
        <>
          <ResourceTable def={def} rows={res.data.content} canOpen />
          <Pagination basePath={`/${def.key}`} params={{ q, sort }} page={res.data.page} totalPages={res.data.totalPages} totalElements={res.data.totalElements} />
        </>
      )}
    </>
  );
}
