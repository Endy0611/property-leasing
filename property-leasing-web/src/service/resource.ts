import "server-only";
import { apiFetch } from "@/lib/api";
import type { ApiResult, PageResponse, RecordData } from "@/types/api";
import type { ResourceDef } from "@/lib/resources";

export interface ListParams {
  q?: string;
  page?: number;
  size?: number;
  sort?: string;
}

export function listRecords(def: ResourceDef, params: ListParams): Promise<ApiResult<PageResponse<RecordData>>> {
  return apiFetch<PageResponse<RecordData>>(`/${def.key}`, { query: { ...params } });
}

export function getRecord(def: ResourceDef, id: string | number): Promise<ApiResult<RecordData>> {
  return apiFetch<RecordData>(`/${def.key}/${encodeURIComponent(String(id))}`);
}

export function createRecord(def: ResourceDef, body: Record<string, unknown>): Promise<ApiResult<RecordData>> {
  return apiFetch<RecordData>(`/${def.key}`, { method: "POST", body });
}

export function updateRecord(def: ResourceDef, id: string | number, body: Record<string, unknown>): Promise<ApiResult<RecordData>> {
  return apiFetch<RecordData>(`/${def.key}/${encodeURIComponent(String(id))}`, { method: "PUT", body });
}

export function deleteRecord(def: ResourceDef, id: string | number): Promise<ApiResult<null>> {
  return apiFetch<null>(`/${def.key}/${encodeURIComponent(String(id))}`, { method: "DELETE" });
}

/** Dropdown options for a lookup field. The API caps a page at 100 records. */
export async function lookupOptions(def: ResourceDef): Promise<{ value: string; label: string }[]> {
  const res = await apiFetch<PageResponse<RecordData> | RecordData[]>(`/${def.key}`, { query: { size: 100 } });
  if (!res.ok) return [];
  const rows = Array.isArray(res.data) ? res.data : res.data.content;
  return rows.map((r) => ({ value: String(r.id), label: def.label(r) }));
}

export function changeLeaseStatus(id: string | number, status: string): Promise<ApiResult<RecordData>> {
  return apiFetch<RecordData>(`/leases/${encodeURIComponent(String(id))}/status`, { method: "POST", body: { status } });
}
