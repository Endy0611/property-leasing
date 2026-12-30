import { cva, type VariantProps } from "class-variance-authority";
import { AlertCircle, CheckCircle2, Info, Inbox } from "lucide-react";
import type { ButtonHTMLAttributes, HTMLAttributes, ReactNode } from "react";
import { titleCase } from "@/lib/format";
import { cn } from "@/lib/utils";

/** Text input, select and textarea share this look. */
export const inputClass =
  "w-full rounded-xl border border-line bg-white px-3.5 py-2.5 text-sm text-ink shadow-sm transition placeholder:text-slate-400 hover:border-brand-300 focus:border-brand-500 focus:outline-none focus:ring-4 focus:ring-brand-100 disabled:cursor-not-allowed disabled:bg-slate-50 disabled:text-ink-muted aria-[invalid=true]:border-red-500 aria-[invalid=true]:ring-red-100";

const buttonVariants = cva(
  "inline-flex items-center justify-center gap-2 whitespace-nowrap rounded-xl text-sm font-medium transition-all duration-200 hover:-translate-y-0.5 active:translate-y-0 active:scale-[0.97] disabled:pointer-events-none disabled:opacity-60 [&_svg]:size-4 [&_svg]:shrink-0",
  {
    variants: {
      variant: {
        primary: "bg-brand-700 text-white shadow-sm hover:bg-brand-800 hover:shadow-pop",
        accent: "bg-accent-500 text-white shadow-sm hover:bg-accent-600 hover:shadow-pop",
        secondary: "border border-line bg-white text-ink hover:border-brand-300 hover:bg-brand-50 hover:text-brand-800",
        ghost: "text-ink-muted hover:bg-brand-50 hover:text-brand-800",
        danger: "bg-red-600 text-white shadow-sm hover:bg-red-700",
      },
      size: { default: "h-10 px-4", sm: "h-8 px-3 text-xs", icon: "size-10" },
    },
    defaultVariants: { variant: "primary", size: "default" },
  },
);

type ButtonVariants = VariantProps<typeof buttonVariants>;

export function buttonClass(variant: NonNullable<ButtonVariants["variant"]> = "primary", size: NonNullable<ButtonVariants["size"]> = "default") {
  return buttonVariants({ variant, size });
}

export function Button({ variant, size, className, ...props }: ButtonHTMLAttributes<HTMLButtonElement> & ButtonVariants) {
  return <button {...props} className={cn(buttonVariants({ variant, size }), className)} />;
}

const tones: Record<string, string> = {
  AVAILABLE: "bg-emerald-50 text-emerald-700 ring-emerald-200",
  LEASED: "bg-brand-50 text-brand-700 ring-brand-200",
  MAINTENANCE: "bg-accent-50 text-accent-700 ring-accent-200",
  DRAFT: "bg-slate-100 text-slate-700 ring-slate-200",
  ACTIVE: "bg-emerald-50 text-emerald-700 ring-emerald-200",
  EXPIRED: "bg-slate-100 text-slate-600 ring-slate-200",
  TERMINATED: "bg-red-50 text-red-700 ring-red-200",
  CANCELLED: "bg-red-50 text-red-700 ring-red-200",
  ADMIN: "bg-accent-50 text-accent-700 ring-accent-200",
  MANAGER: "bg-brand-50 text-brand-700 ring-brand-200",
};

const dots: Record<string, string> = {
  AVAILABLE: "bg-emerald-500", ACTIVE: "bg-emerald-500", LEASED: "bg-brand-500", MAINTENANCE: "bg-accent-500",
  TERMINATED: "bg-red-500", CANCELLED: "bg-red-500", EXPIRED: "bg-slate-400", DRAFT: "bg-slate-400",
};

export function Badge({ value, label }: { value: string; label?: string }) {
  return (
    <span className={cn("inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ring-inset", tones[value] ?? "bg-slate-50 text-slate-700 ring-slate-200")}>
      {dots[value] && <span className={cn("size-1.5 rounded-full", dots[value])} aria-hidden />}
      {label ?? titleCase(value)}
    </span>
  );
}

export function Alert({ tone = "error", children }: { tone?: "error" | "success" | "info"; children: ReactNode }) {
  const style = {
    error: { cls: "border-red-200 bg-red-50 text-red-800", Icon: AlertCircle },
    success: { cls: "border-emerald-200 bg-emerald-50 text-emerald-800", Icon: CheckCircle2 },
    info: { cls: "border-brand-200 bg-brand-50 text-brand-800", Icon: Info },
  }[tone];
  return (
    <div role={tone === "error" ? "alert" : "status"} className={cn("flex animate-pop items-start gap-3 rounded-xl border px-4 py-3 text-sm", style.cls)}>
      <style.Icon className="mt-0.5 size-4 shrink-0" aria-hidden />
      <div>{children}</div>
    </div>
  );
}

export function EmptyState({ title, children }: { title: string; children?: ReactNode }) {
  return (
    <div className="animate-fade-up rounded-card border border-dashed border-brand-200 bg-white p-12 text-center shadow-card">
      <div className="mx-auto flex size-14 items-center justify-center rounded-2xl bg-brand-50 text-brand-600">
        <Inbox className="size-7" aria-hidden />
      </div>
      <p className="mt-4 text-base font-semibold text-ink">{title}</p>
      {children && <div className="mt-2 text-sm text-ink-muted">{children}</div>}
    </div>
  );
}

/** White surface used by every block on a page. */
export function Card({ className, ...props }: HTMLAttributes<HTMLDivElement>) {
  return <div {...props} className={cn("rounded-card border border-line bg-white p-5 shadow-card transition-all duration-300 hover:border-brand-200 hover:shadow-pop sm:p-6", className)} />;
}

export function CardTitle({ title, hint, action }: { title: string; hint?: string; action?: ReactNode }) {
  return (
    <div className="mb-5 flex items-start justify-between gap-3">
      <div>
        <h2 className="text-base font-semibold text-ink">{title}</h2>
        {hint && <p className="mt-0.5 text-xs text-ink-muted">{hint}</p>}
      </div>
      {action}
    </div>
  );
}

export function Skeleton({ className }: { className?: string }) {
  return <div className={cn("animate-shimmer rounded-xl bg-[linear-gradient(110deg,var(--color-brand-50)_30%,#fff_50%,var(--color-brand-50)_70%)] bg-[length:200%_100%]", className)} />;
}
