"use client";

import { Loader2, Save } from "lucide-react";
import Link from "next/link";
import { useActionState } from "react";
import { saveRecordAction } from "@/action/resource";
import { Alert, Button, buttonClass, inputClass } from "@/components/ui/controls";
import type { FieldDef, Option } from "@/lib/resources";
import type { ActionState } from "@/types/api";

interface Props {
  resource: string;
  id: string | null;
  fields: FieldDef[];
  /** Current values as strings (empty for create). */
  initial: Record<string, string>;
  /** Options per lookup field name. */
  lookups: Record<string, Option[]>;
  readOnly?: boolean;
}

const empty: ActionState = {};

export function ResourceForm({ resource, id, fields, initial, lookups, readOnly = false }: Props) {
  const [state, action, pending] = useActionState(saveRecordAction.bind(null, resource, id), empty);
  const values = { ...initial, ...(state.values ?? {}) };
  const errors = state.fieldErrors ?? {};

  return (
    <form action={action} noValidate className="max-w-3xl space-y-6 rounded-card border border-line bg-white p-5 shadow-card sm:p-6">
      {state.message && <Alert tone="error">{state.message}</Alert>}
      <div className="grid gap-5 sm:grid-cols-2">
        {fields.map((f, idx) => {
          const eid = `f-${f.name}`;
          const err = errors[f.name];
          const common = {
            id: eid,
            name: f.name,
            defaultValue: values[f.name] ?? "",
            disabled: readOnly || pending,
            required: f.required,
            "aria-invalid": err ? true : undefined,
            "aria-describedby": err ? `${eid}-err` : f.hint ? `${eid}-hint` : undefined,
            className: inputClass,
          } as const;
          const wide = f.type === "textarea" || f.name === "address" || f.name === "note";
          return (
            <div key={`${f.name}-${values[f.name] ?? ""}`} className={`animate-fade-up ${wide ? "sm:col-span-2" : ""}`} style={{ animationDelay: `${Math.min(idx, 10) * 40}ms` }}>
              <label htmlFor={eid} className="mb-1.5 block text-sm font-medium text-ink">
                {f.label}{f.required && <span className="text-accent-600" aria-hidden> *</span>}
              </label>
              {f.type === "textarea" ? (
                <textarea {...common} rows={3} maxLength={f.maxLength} />
              ) : f.type === "select" || f.type === "lookup" ? (
                <select {...common}>
                  <option value="">{f.required ? "Choose..." : "None"}</option>
                  {(f.type === "select" ? f.options ?? [] : lookups[f.name] ?? []).map((o) => (
                    <option key={o.value} value={o.value}>{o.label}</option>
                  ))}
                </select>
              ) : (
                <input {...common} type={f.type === "email" ? "email" : f.type} autoComplete={f.type === "password" ? "new-password" : undefined} maxLength={f.maxLength} min={f.min} step={f.step} />
              )}
              {err ? <p id={`${eid}-err`} className="mt-1.5 text-xs text-red-700">{err}</p> : f.hint ? <p id={`${eid}-hint`} className="mt-1.5 text-xs text-ink-muted">{f.hint}</p> : null}
            </div>
          );
        })}
      </div>
      {!readOnly && (
        <div className="flex flex-wrap gap-3 border-t border-line pt-5">
          <Button type="submit" disabled={pending}>{pending ? <><Loader2 className="animate-spin" aria-hidden /> Saving...</> : <><Save aria-hidden /> {id ? "Save changes" : "Create"}</>}</Button>
          <Link href={`/${resource}`} className={buttonClass("secondary")}>Cancel</Link>
        </div>
      )}
    </form>
  );
}
