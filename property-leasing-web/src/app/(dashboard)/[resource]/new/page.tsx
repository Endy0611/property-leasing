import { notFound } from "next/navigation";
import { Alert } from "@/components/ui/controls";
import { PageHeader } from "@/components/shared/PageHeader";
import { ResourceForm } from "@/components/features/resource/ResourceForm";
import { getResource } from "@/lib/resources";
import { can, getCurrentUser } from "@/service/auth";
import { loadLookups } from "@/service/lookups";

export default async function NewRecordPage({ params }: { params: Promise<{ resource: string }> }) {
  const { resource } = await params;
  const def = getResource(resource);
  if (!def) notFound();
  const user = await getCurrentUser();
  if (!can(user, `${def.permission}:CREATE`)) return <Alert tone="error">You do not have permission to create {def.plural.toLowerCase()}.</Alert>;
  const lookups = await loadLookups(def);
  const initial: Record<string, string> = {};
  if (def.key === "leases" && user?.agentId) initial.agentId = String(user.agentId);
  if (def.key === "properties") initial.status = "AVAILABLE";
  if (def.key === "properties") { initial.bedrooms = "0"; initial.bathrooms = "0"; }
  if (def.key === "users") initial.enabled = "true";
  return (
    <>
      <PageHeader title={`New ${def.singular.toLowerCase()}`} subtitle="Fill in the fields below. Fields marked * are required." />
      <ResourceForm resource={def.key} id={null} fields={def.fields} initial={initial} lookups={lookups} />
    </>
  );
}
