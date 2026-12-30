import Link from "next/link";
import { Alert } from "@/components/ui/controls";
import { PageHeader } from "@/components/shared/PageHeader";
import { RolePermissionsForm } from "@/components/features/roles/RolePermissionsForm";
import { can, getCurrentUser } from "@/service/auth";
import { listPermissions, listRoles } from "@/service/roles";

export default async function RolesPage({ searchParams }: { searchParams: Promise<Record<string, string | string[] | undefined>> }) {
  const user = await getCurrentUser();
  if (!can(user, "ROLE:READ")) return <Alert tone="error">You do not have permission to view roles.</Alert>;
  const [roles, perms] = await Promise.all([listRoles(), listPermissions()]);
  if (!roles.ok) return <Alert tone="error">{roles.message}</Alert>;
  if (!perms.ok) return <Alert tone="error">{perms.status === 403 ? "You do not have permission to view permissions." : perms.message}</Alert>;

  const sp = await searchParams;
  const wanted = Number(Array.isArray(sp.role) ? sp.role[0] : sp.role);
  const role = roles.data.find((r) => r.id === wanted) ?? roles.data[0];
  const canEdit = can(user, "ROLE:UPDATE") && role?.name !== "ADMIN";

  return (
    <>
      <PageHeader title="Roles and permissions" subtitle="The four roles are fixed. Choose a role to see or change what it may do." />
      <nav aria-label="Roles" className="mb-5 flex flex-wrap gap-3">
        {roles.data.map((r) => (
          <Link key={r.id} href={`/roles?role=${r.id}`} aria-current={r.id === role?.id ? "page" : undefined}
            className={`rounded-xl border px-4 py-2.5 text-sm transition-all duration-200 hover:-translate-y-0.5 ${r.id === role?.id ? "border-brand-700 bg-brand-700 font-medium text-white shadow-pop" : "border-line bg-white text-ink hover:border-brand-300 hover:bg-brand-50"}`}>
            {r.name} <span className={r.id === role?.id ? "text-brand-100" : "text-ink-muted"}>({r.userCount} {r.userCount === 1 ? "user" : "users"})</span>
          </Link>
        ))}
      </nav>
      {role && <RolePermissionsForm key={role.id} roleId={role.id} roleName={role.name} permissions={perms.data} granted={role.permissionIds} readOnly={!canEdit} />}
    </>
  );
}
