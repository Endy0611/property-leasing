"use client";

import { Loader2, Save } from "lucide-react";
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
      <div className="overflow-x-auto rounded-card border border-line bg-white shadow-card">
        <table className="min-w-full text-sm">
          <caption className="sr-only">Permissions of the {roleName} role</caption>
          <thead>
            <tr className="border-b border-line bg-brand-50/60 text-left text-xs font-semibold uppercase tracking-wider text-brand-800">
              <th scope="col" className="px-5 py-3.5">Resource</th>
              {actions.map((a) => <th key={a} scope="col" className="px-4 py-3.5 text-center">{a}</th>)}
            </tr>
          </thead>
          <tbody className="divide-y divide-line">
            {resources.map((r) => (
              <tr key={r} className="transition-colors hover:bg-brand-50/50">
                <th scope="row" className="px-5 py-3 text-left font-medium text-ink">{r}</th>
                {actions.map((a) => {
                  const p = byKey.get(`${r}:${a}`);
                  return (
                    <td key={a} className="px-4 py-3 text-center">
                      {p ? (
                        <input type="checkbox" className="size-4 cursor-pointer rounded accent-brand-700 disabled:cursor-not-allowed" name="permissionIds" value={p.id} defaultChecked={grantedSet.has(p.id)}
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
        <p className="text-sm text-ink-muted">The permissions of this role cannot be changed.</p>
      ) : (
        <Button type="submit" disabled={pending}>{pending ? <><Loader2 className="animate-spin" aria-hidden /> Saving...</> : <><Save aria-hidden /> Save permissions</>}</Button>
      )}
    </form>
  );
}
