"use client";

import { useActionState } from "react";
import { saveRolePermissionsAction } from "@/action/roles";
import { Alert, Button } from "@/components/ui/controls";
import type { PermissionInfo } from "@/service/roles";
import type { ActionState } from "@/types/api";

interface Props {
  roleId: number;
  roleName: string;
  permissions: PermissionInfo[];
  granted: number[];
  readOnly: boolean;
}

const empty: ActionState = {};

export function RolePermissionsForm({ roleId, roleName, permissions, granted, readOnly }: Props) {
  const [state, action, pending] = useActionState(saveRolePermissionsAction.bind(null, roleId), empty);
  const actions = [...new Set(permissions.map((p) => p.action))];
  const resources = [...new Set(permissions.map((p) => p.resource))];
  const byKey = new Map(permissions.map((p) => [`${p.resource}:${p.action}`, p]));
  const grantedSet = new Set(granted);

  return (
    <form action={action} className="space-y-4">
      {state.message && <Alert tone={state.ok ? "success" : "error"}>{state.message}</Alert>}
      <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
        <table className="min-w-full divide-y divide-slate-200 text-sm">
          <caption className="sr-only">Permissions of the {roleName} role</caption>
          <thead className="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-600">
            <tr>
              <th scope="col" className="px-4 py-3 font-medium">Resource</th>
              {actions.map((a) => <th key={a} scope="col" className="px-4 py-3 text-center font-medium">{a}</th>)}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {resources.map((r) => (
              <tr key={r}>
                <th scope="row" className="px-4 py-2 text-left font-medium">{r}</th>
                {actions.map((a) => {
                  const p = byKey.get(`${r}:${a}`);
                  return (
                    <td key={a} className="px-4 py-2 text-center">
                      {p ? (
                        <input type="checkbox" name="permissionIds" value={p.id} defaultChecked={grantedSet.has(p.id)}
                          disabled={readOnly || pending} aria-label={`${roleName} ${p.code}`} />
                      ) : <span className="text-slate-300" aria-hidden>-</span>}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {readOnly ? (
        <p className="text-sm text-slate-600">The permissions of this role cannot be changed.</p>
      ) : (
        <Button type="submit" disabled={pending}>{pending ? "Saving..." : "Save permissions"}</Button>
      )}
    </form>
  );
}
