"use server";

import { redirect } from "next/navigation";
import { revalidatePath } from "next/cache";
import { getResource, type FieldDef } from "@/lib/resources";
import { changeLeaseStatus, createRecord, deleteRecord, updateRecord } from "@/service/resource";
import type { ActionState } from "@/types/api";

/** Builds the JSON body from the form using the resource definition. Unknown form fields are ignored. */
function buildBody(fields: FieldDef[], formData: FormData) {
  const body: Record<string, unknown> = {};
  const values: Record<string, string> = {};
  const fieldErrors: Record<string, string> = {};
  for (const f of fields) {
    const raw = String(formData.get(f.name) ?? "").trim();
    values[f.name] = raw;
    if (raw === "") {
      if (f.required) fieldErrors[f.name] = `${f.label} is required`;
      body[f.name] = null;
      continue;
    }
    if (f.maxLength && raw.length > f.maxLength) {
      fieldErrors[f.name] = `${f.label} must be at most ${f.maxLength} characters`;
    }
    if (f.cast === "boolean") {
      body[f.name] = raw === "true";
    } else if (f.cast === "idList") {
      body[f.name] = [Number(raw)];
    } else if (f.type === "number") {
      const n = Number(raw);
      if (!Number.isFinite(n)) fieldErrors[f.name] = `${f.label} must be a number`;
      else if (f.min !== undefined && n < f.min) fieldErrors[f.name] = `${f.label} must be at least ${f.min}`;
      body[f.name] = n;
    } else if (f.type === "lookup") {
      body[f.name] = Number(raw);
    } else if (f.type === "month") {
      body[f.name] = /^\d{4}-\d{2}$/.test(raw) ? `${raw}-01` : raw;
    } else if (f.type === "email" && !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(raw)) {
      fieldErrors[f.name] = "Enter a valid email";
      body[f.name] = raw;
    } else {
      body[f.name] = raw;
    }
  }
  return { body, values, fieldErrors };
}

export async function saveRecordAction(resource: string, id: string | null, _prev: ActionState, formData: FormData): Promise<ActionState> {
  const def = getResource(resource);
  if (!def) return { message: "Unknown resource" };
  const { body, values, fieldErrors } = buildBody(def.fields, formData);
  if (Object.keys(fieldErrors).length > 0) return { fieldErrors, values, message: "Fix the highlighted fields" };

  const res = id ? await updateRecord(def, id, body) : await createRecord(def, body);
  if (!res.ok) {
    return { message: res.message, fieldErrors: res.fieldErrors, values };
  }
  revalidatePath(`/${def.key}`);
  redirect(`/${def.key}?notice=${id ? "updated" : "created"}`);
}

export async function deleteRecordAction(resource: string, id: number): Promise<ActionState> {
  const def = getResource(resource);
  if (!def) return { message: "Unknown resource" };
  const res = await deleteRecord(def, id);
  if (!res.ok) return { message: res.message };
  revalidatePath(`/${def.key}`);
  return { ok: true, message: `${def.singular} deleted` };
}

export async function leaseStatusAction(id: number, status: string): Promise<ActionState> {
  const res = await changeLeaseStatus(id, status);
  if (!res.ok) return { message: res.message };
  revalidatePath("/leases");
  revalidatePath(`/leases/${id}`);
  revalidatePath("/properties");
  return { ok: true, message: `Lease is now ${status}` };
}
