"use client";

import { Eye, EyeOff, Loader2, LockKeyhole, Mail } from "lucide-react";
import { useActionState, useState } from "react";
import { loginAction } from "@/action/auth";
import { Alert, Button, inputClass } from "@/components/ui/controls";
import type { ActionState } from "@/types/api";

const empty: ActionState = {};

export function LoginForm() {
  const [state, action, pending] = useActionState(loginAction, empty);
  const [show, setShow] = useState(false);
  const errors = state.fieldErrors ?? {};
  return (
    <form action={action} noValidate className="space-y-5">
      {state.message && <Alert tone="error">{state.message}</Alert>}
      <div>
        <label htmlFor="email" className="mb-1.5 block text-sm font-medium text-ink">Email</label>
        <div className="relative">
          <Mail className="pointer-events-none absolute left-3.5 top-1/2 size-4 -translate-y-1/2 text-slate-400" aria-hidden />
          <input id="email" name="email" type="email" autoComplete="username" placeholder="you@company.com" defaultValue={state.values?.email ?? ""} disabled={pending}
            aria-invalid={errors.email ? true : undefined} aria-describedby={errors.email ? "email-err" : undefined} className={`${inputClass} pl-10`} />
        </div>
        {errors.email && <p id="email-err" className="mt-1.5 text-xs text-red-700">{errors.email}</p>}
      </div>
      <div>
        <label htmlFor="password" className="mb-1.5 block text-sm font-medium text-ink">Password</label>
        <div className="relative">
          <LockKeyhole className="pointer-events-none absolute left-3.5 top-1/2 size-4 -translate-y-1/2 text-slate-400" aria-hidden />
          <input id="password" name="password" type={show ? "text" : "password"} autoComplete="current-password" placeholder="Your password" disabled={pending}
            aria-invalid={errors.password ? true : undefined} aria-describedby={errors.password ? "password-err" : undefined} className={`${inputClass} px-10`} />
          <button type="button" onClick={() => setShow((s) => !s)} aria-label={show ? "Hide password" : "Show password"} aria-pressed={show}
            className="absolute right-2 top-1/2 -translate-y-1/2 rounded-lg p-1.5 text-slate-400 transition hover:bg-brand-50 hover:text-brand-700">
            {show ? <EyeOff className="size-4" /> : <Eye className="size-4" />}
          </button>
        </div>
        {errors.password && <p id="password-err" className="mt-1.5 text-xs text-red-700">{errors.password}</p>}
      </div>
      <Button type="submit" disabled={pending} className="h-11 w-full">
        {pending ? <><Loader2 className="animate-spin" aria-hidden /> Signing in...</> : "Sign in"}
      </Button>
    </form>
  );
}
