import { Building2, ChartNoAxesCombined, FileCheck2, ShieldCheck } from "lucide-react";
import { redirect } from "next/navigation";
import { LoginForm } from "@/components/features/auth/LoginForm";
import { Alert } from "@/components/ui/controls";
import { getCurrentUser } from "@/service/auth";

const POINTS = [
  { Icon: FileCheck2, title: "Leases without overlaps", text: "One active lease per property, checked for you." },
  { Icon: ChartNoAxesCombined, title: "Rent at a glance", text: "Payments, deposits and expiring leases in one view." },
  { Icon: ShieldCheck, title: "Access by role", text: "Admins, managers, agents and viewers see what they should." },
];

export default async function LoginPage({ searchParams }: { searchParams: Promise<{ expired?: string }> }) {
  const { expired } = await searchParams;
  if (await getCurrentUser()) redirect("/");
  return (
    <main className="grid min-h-screen flex-1 lg:grid-cols-2">
      <section className="relative hidden overflow-hidden bg-slate-950 p-12 text-white lg:flex lg:flex-col lg:justify-between">
        <div className="absolute inset-x-0 top-0 h-px bg-gradient-to-r from-transparent via-brand-400/60 to-transparent" aria-hidden />
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_1px_1px,rgb(255_255_255/0.06)_1px,transparent_0)] [background-size:24px_24px]" aria-hidden />
        <div className="relative flex animate-fade-in items-center gap-3">
          <span className="relative flex size-10 items-center justify-center rounded-lg bg-brand-600">
            <Building2 className="size-6" aria-hidden />
          </span>
          <span className="text-lg font-semibold">Leasing</span>
        </div>
        <div className="relative max-w-md">
          <h2 className="animate-fade-up text-4xl font-semibold leading-tight tracking-tight text-white">Manage every property, lease and rent payment in one place.</h2>
          <ul className="mt-10 space-y-6">
            {POINTS.map(({ Icon, title, text }, i) => (
              <li key={title} className="flex animate-fade-up gap-4" style={{ animationDelay: `${200 + i * 150}ms` }}>
                <span className="flex size-9 shrink-0 items-center justify-center rounded-lg bg-white/5 ring-1 ring-white/10"><Icon className="size-[18px] text-brand-300" aria-hidden /></span>
                <div>
                  <p className="font-medium">{title}</p>
                  <p className="text-sm text-slate-400">{text}</p>
                </div>
              </li>
            ))}
          </ul>
        </div>
        <p className="relative text-xs text-slate-500">Property Leasing Management</p>
      </section>

      <section className="flex items-center justify-center bg-white p-6 sm:p-12">
        <div className="w-full max-w-sm animate-fade-up space-y-8">
          <div>
            <span className="mb-6 flex size-12 items-center justify-center rounded-xl bg-brand-600 text-white lg:hidden"><Building2 className="size-6" aria-hidden /></span>
            <h1 className="text-3xl font-semibold tracking-tight text-ink">Welcome back</h1>
            <p className="mt-2 text-sm text-ink-muted">Sign in to manage properties, leases and rent.</p>
          </div>
          {expired && <Alert tone="info">Your session ended. Please sign in again.</Alert>}
          <LoginForm />
        </div>
      </section>
    </main>
  );
}
