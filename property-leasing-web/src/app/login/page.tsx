import { redirect } from "next/navigation";
import { LoginForm } from "@/components/features/auth/LoginForm";
import { getCurrentUser } from "@/service/auth";
import { Alert } from "@/components/ui/controls";

export default async function LoginPage({ searchParams }: { searchParams: Promise<{ expired?: string }> }) {
  const { expired } = await searchParams;
  if (await getCurrentUser()) redirect("/");
  return (
    <main className="flex flex-1 items-center justify-center p-6">
      <section className="w-full max-w-sm space-y-4 rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
        <div>
          <h1 className="text-xl font-semibold">Property Leasing</h1>
          <p className="mt-1 text-sm text-slate-600">Sign in to manage properties, leases and rent.</p>
        </div>
        {expired && <Alert tone="info">Your session ended. Please sign in again.</Alert>}
        <LoginForm />
      </section>
    </main>
  );
}
