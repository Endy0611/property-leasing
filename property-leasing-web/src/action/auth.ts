"use server";

import { redirect } from "next/navigation";
import { z } from "zod";
import { login } from "@/service/auth";
import { clearToken, setToken } from "@/lib/session";
import type { ActionState } from "@/types/api";

const schema = z.object({
  email: z.string().trim().min(1, "Email is required").email("Enter a valid email"),
  password: z.string().min(1, "Password is required"),
});

export async function loginAction(_prev: ActionState, formData: FormData): Promise<ActionState> {
  const email = String(formData.get("email") ?? "");
  const parsed = schema.safeParse({ email, password: String(formData.get("password") ?? "") });
  if (!parsed.success) {
    const fieldErrors: Record<string, string> = {};
    for (const issue of parsed.error.issues) fieldErrors[String(issue.path[0])] = issue.message;
    return { fieldErrors, values: { email } };
  }
  const res = await login(parsed.data.email, parsed.data.password);
  if (!res.ok) {
    const message = res.status === 401 ? "Wrong email or password" : res.message;
    return { message, values: { email } };
  }
  await setToken(res.data.accessToken, res.data.expiresInSeconds);
  redirect("/");
}

export async function logoutAction(): Promise<void> {
  await clearToken();
  redirect("/login");
}
