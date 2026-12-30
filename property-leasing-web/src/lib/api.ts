import "server-only";
import { redirect } from "next/navigation";
import type { ApiResult, ApiEnvelope } from "@/types/api";
import { getToken } from "@/lib/session";

const BASE = (process.env.API_BASE_URL ?? "http://localhost:8081/api/v1").replace(/\/$/, "");

type Query = Record<string, string | number | undefined | null>;

interface Options {
  method?: "GET" | "POST" | "PUT" | "DELETE";
  body?: unknown;
  query?: Query;
  /** Login only: no token, and a 401 is a normal answer, not an expired session. */
  anonymous?: boolean;
  /** Return the 401 to the caller instead of redirecting to /login. */
  soft?: boolean;
}

function qs(query?: Query): string {
  if (!query) return "";
  const p = new URLSearchParams();
  for (const [k, v] of Object.entries(query)) {
    if (v !== undefined && v !== null && String(v).trim() !== "") p.set(k, String(v));
  }
  const s = p.toString();
  return s ? `?${s}` : "";
}

/** Calls the API from the server with the session token. Never throws for HTTP errors. */
export async function apiFetch<T>(path: string, opts: Options = {}): Promise<ApiResult<T>> {
  const headers: Record<string, string> = { Accept: "application/json" };
  if (!opts.anonymous) {
    const token = await getToken();
    if (!token) {
      if (opts.soft) return { ok: false, status: 401, message: "Not signed in", fieldErrors: {} };
      redirect("/login");
    }
    headers.Authorization = `Bearer ${token}`;
  }
  if (opts.body !== undefined) headers["Content-Type"] = "application/json";

  let res: Response;
  try {
    res = await fetch(`${BASE}${path}${qs(opts.query)}`, {
      method: opts.method ?? "GET",
      headers,
      body: opts.body !== undefined ? JSON.stringify(opts.body) : undefined,
      cache: "no-store",
    });
  } catch {
    return { ok: false, status: 503, message: "The server is not reachable. Try again in a moment.", fieldErrors: {} };
  }

  let json: (Partial<ApiEnvelope<T>> & { message?: string; fieldErrors?: { field: string; message: string }[] }) | null = null;
  try {
    json = await res.json();
  } catch {
    json = null;
  }

  if (res.ok) {
    return { ok: true, data: (json?.data ?? null) as T, message: json?.message };
  }
  if (res.status === 401 && !opts.anonymous && !opts.soft) {
    redirect("/login?expired=1");
  }
  const fieldErrors: Record<string, string> = {};
  for (const fe of json?.fieldErrors ?? []) fieldErrors[fe.field] = fe.message;
  return { ok: false, status: res.status, message: json?.message ?? `Request failed (${res.status})`, fieldErrors };
}
