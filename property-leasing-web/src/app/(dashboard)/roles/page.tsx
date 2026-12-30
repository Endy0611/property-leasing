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
      <nav aria-label="Roles" className="mb-4 flex flex-wrap gap-2">
        {roles.data.map((r) => (
          <Link key={r.id} href={`/roles?role=${r.id}`} aria-current={r.id === role?.id ? "page" : undefined}
            className={`rounded-md border px-3 py-1.5 text-sm ${r.id === role?.id ? "border-blue-700 bg-blue-50 font-medium text-blue-800" : "border-slate-300 bg-white hover:bg-slate-50"}`}>
            {r.name} <span className="text-slate-500">({r.userCount} {r.userCount === 1 ? "user" : "users"})</span>
          </Link>
        ))}
      </nav>
      {role && <RolePermissionsForm key={role.id} roleId={role.id} roleName={role.name} permissions={perms.data} granted={role.permissionIds} readOnly={!canEdit} />}
    </>
  );
}
