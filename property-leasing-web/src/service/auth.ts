import "server-only";
import { cache } from "react";
import { apiFetch } from "@/lib/api";
import type { ApiResult, CurrentUser, LoginResponse } from "@/types/api";

export function login(email: string, password: string): Promise<ApiResult<LoginResponse>> {
  return apiFetch<LoginResponse>("/auth/login", { method: "POST", body: { email, password }, anonymous: true });
}

/** The signed-in user, or null. One call per request. Does not redirect, so /login can use it. */
export const getCurrentUser = cache(async (): Promise<CurrentUser | null> => {
  const res = await apiFetch<CurrentUser>("/auth/me", { soft: true });
  return res.ok ? res.data : null;
});

export function can(user: CurrentUser | null, permission: string): boolean {
  return !!user && user.permissions.includes(permission);
}
