"use client";

import { useActionState } from "react";
import { loginAction } from "@/action/auth";
import { Alert, Button, inputClass } from "@/components/ui/controls";
import type { ActionState } from "@/types/api";

const empty: ActionState = {};

export function LoginForm() {
  const [state, action, pending] = useActionState(loginAction, empty);
  const errors = state.fieldErrors ?? {};
  return (
    <form action={action} noValidate className="space-y-4">
      {state.message && <Alert tone="error">{state.message}</Alert>}
      <div>
        <label htmlFor="email" className="mb-1 block text-sm font-medium">Email</label>
        <input id="email" name="email" type="email" autoComplete="username" defaultValue={state.values?.email ?? ""} disabled={pending}
          aria-invalid={errors.email ? true : undefined} aria-describedby={errors.email ? "email-err" : undefined} className={inputClass} />
        {errors.email && <p id="email-err" className="mt-1 text-xs text-red-700">{errors.email}</p>}
      </div>
      <div>
        <label htmlFor="password" className="mb-1 block text-sm font-medium">Password</label>
        <input id="password" name="password" type="password" autoComplete="current-password" disabled={pending}
          aria-invalid={errors.password ? true : undefined} aria-describedby={errors.password ? "password-err" : undefined} className={inputClass} />
        {errors.password && <p id="password-err" className="mt-1 text-xs text-red-700">{errors.password}</p>}
      </div>
      <Button type="submit" disabled={pending} className="w-full">{pending ? "Signing in..." : "Sign in"}</Button>
    </form>
  );
}
