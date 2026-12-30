import type { LucideIcon } from "lucide-react";
import { ArrowUpRight } from "lucide-react";
import Link from "next/link";
import { CountUp } from "@/components/ui/motion";
import { cn } from "@/lib/utils";

const TONES = {
  blue: {
    solid: "bg-gradient-to-br from-brand-600 via-brand-700 to-brand-900 text-white shadow-[0_12px_32px_-12px_rgb(30_64_175/0.7)] hover:shadow-[0_20px_44px_-12px_rgb(30_64_175/0.8)]",
    light: "border border-line bg-white text-ink shadow-card hover:border-brand-300 hover:shadow-pop",
    tile: "bg-brand-100 text-brand-700",
    bar: "from-brand-500 to-brand-700",
    glow: "from-brand-200/60",
  },
  orange: {
    solid: "bg-gradient-to-br from-accent-400 via-accent-500 to-accent-700 text-white shadow-[0_12px_32px_-12px_rgb(234_88_12/0.65)] hover:shadow-[0_20px_44px_-12px_rgb(234_88_12/0.75)]",
    light: "border border-line bg-white text-ink shadow-card hover:border-accent-300 hover:shadow-pop",
    tile: "bg-accent-100 text-accent-700",
    bar: "from-accent-400 to-accent-600",
    glow: "from-accent-200/60",
  },
} as const;

/** One headline number: gradient or white card, icon tile, counting value, progress bar and a link that slides in on hover. */
export function KpiCard({ label, value, format, note, Icon, tone = "blue", solid = false, progress, href, index = 0 }: {
  label: string;
  value: number;
  format?: "number" | "money" | "percent";
  note: string;
  Icon: LucideIcon;
  tone?: keyof typeof TONES;
  solid?: boolean;
  /** 0 to 100, drawn as a bar under the number. */
  progress?: number;
  href?: string;
  index?: number;
}) {
  const t = TONES[tone];
  const pct = progress === undefined ? undefined : Math.max(0, Math.min(100, progress));
  const body = (
    <>
      <div className={cn("pointer-events-none absolute -right-10 -top-10 size-40 rounded-full opacity-90 blur-sm transition-transform duration-700 group-hover:scale-150",
        solid ? "bg-white/15" : cn("bg-gradient-to-br to-transparent", t.glow))} aria-hidden />
      <div className={cn("pointer-events-none absolute -bottom-12 -left-6 size-32 rounded-full transition-transform duration-700 group-hover:scale-125", solid ? "bg-white/10" : "bg-brand-50/70")} aria-hidden />
      <div className="relative flex items-start justify-between">
        <span className={cn("flex size-11 items-center justify-center rounded-2xl transition-all duration-300 group-hover:-rotate-6 group-hover:scale-110", solid ? "bg-white/20 text-white ring-1 ring-white/30 backdrop-blur" : t.tile)}>
          <Icon className="size-5" aria-hidden />
        </span>
        {href && (
          <span className={cn("flex size-8 items-center justify-center rounded-full opacity-0 transition-all duration-300 group-hover:translate-x-0 group-hover:opacity-100 translate-x-2", solid ? "bg-white/20 text-white" : "bg-brand-50 text-brand-700")}>
            <ArrowUpRight className="size-4" aria-hidden />
          </span>
        )}
      </div>
      <p className={cn("relative mt-5 text-xs font-semibold uppercase tracking-wider", solid ? "text-white/80" : "text-ink-muted")}>{label}</p>
      <p className="relative mt-1 text-3xl font-bold tracking-tight sm:text-[2rem]"><CountUp value={value} format={format} /></p>
      {pct !== undefined && (
        <div className={cn("relative mt-4 h-1.5 overflow-hidden rounded-full", solid ? "bg-white/25" : "bg-brand-50")}>
          <div className={cn("h-full rounded-full origin-left animate-grow-x", solid ? "bg-white" : cn("bg-gradient-to-r", t.bar))} style={{ width: `${pct}%` }} />
        </div>
      )}
      <p className={cn("relative mt-2.5 text-xs", solid ? "text-white/80" : "text-ink-muted")}>{note}</p>
    </>
  );
  const cls = cn("group relative block animate-fade-up overflow-hidden rounded-card p-5 transition-all duration-300 hover:-translate-y-1.5 sm:p-6", solid ? t.solid : t.light);
  const style = { animationDelay: `${index * 80}ms` };
  return href
    ? <Link href={href} className={cls} style={style}>{body}</Link>
    : <div className={cls} style={style}>{body}</div>;
}
