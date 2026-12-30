"use server";

import { revalidatePath } from "next/cache";
import { setRolePermissions } from "@/service/roles";
import type { ActionState } from "@/types/api";

export async function saveRolePermissionsAction(roleId: number, _prev: ActionState, formData: FormData): Promise<ActionState> {
  const ids = formData.getAll("permissionIds").map((v) => Number(v)).filter((n) => Number.isInteger(n) && n > 0);
  const res = await setRolePermissions(roleId, ids);
  if (!res.ok) return { message: res.message };
  revalidatePath("/roles");
  return { ok: true, message: "Permissions saved. Users get them the next time they sign in." };
}
