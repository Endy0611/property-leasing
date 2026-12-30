import "server-only";
import { apiFetch } from "@/lib/api";
import type { ApiResult } from "@/types/api";

export interface RoleInfo {
  id: number;
  name: string;
  permissionIds: number[];
  permissions: string[];
  userCount: number;
}

export interface PermissionInfo {
  id: number;
  code: string;
  resource: string;
  action: string;
}

export const listRoles = (): Promise<ApiResult<RoleInfo[]>> => apiFetch<RoleInfo[]>("/roles");
export const listPermissions = (): Promise<ApiResult<PermissionInfo[]>> => apiFetch<PermissionInfo[]>("/permissions");
export const setRolePermissions = (id: number, permissionIds: number[]): Promise<ApiResult<RoleInfo>> =>
  apiFetch<RoleInfo>(`/roles/${id}/permissions`, { method: "PUT", body: { permissionIds } });
