import type { LucideIcon } from "lucide-react";
import { ArrowUpRight } from "lucide-react";
import Link from "next/link";
import { CountUp } from "@/components/ui/motion";
import { cn } from "@/lib/utils";

const TONES = {
  blue: { tile: "bg-blue-50 text-blue-600", bar: "bg-blue-500" },
  green: { tile: "bg-emerald-50 text-emerald-600", bar: "bg-emerald-500" },
  violet: { tile: "bg-violet-50 text-violet-600", bar: "bg-violet-500" },
  orange: { tile: "bg-orange-50 text-orange-600", bar: "bg-orange-500" },
} as const;

/** One headline number on a flat white card: soft icon tile, counting value, thin progress line, link arrow on hover. */
export function KpiCard({ label, value, format, note, Icon, tone = "blue", progress, href, index = 0 }: {
  label: string;
  value: number;
  format?: "number" | "money" | "percent";
  note: string;
  Icon: LucideIcon;
  tone?: keyof typeof TONES;
  /** 0 to 100, drawn as a thin line under the number. */
  progress?: number;
  href?: string;
  index?: number;
}) {
  const t = TONES[tone];
  const pct = progress === undefined ? undefined : Math.max(0, Math.min(100, progress));
  const body = (
    <>
      <div className="flex items-center justify-between">
        <p className="text-sm font-medium text-ink-muted">{label}</p>
        <span className={cn("flex size-9 items-center justify-center rounded-lg", t.tile)}>
          <Icon className="size-[18px]" aria-hidden />
        </span>
      </div>
      <p className="mt-3 text-3xl font-semibold tracking-tight text-ink"><CountUp value={value} format={format} /></p>
      {pct !== undefined && (
        <div className="mt-4 h-1 overflow-hidden rounded-full bg-slate-100">
          <div className={cn("h-full origin-left animate-grow-x rounded-full", t.bar)} style={{ width: `${pct}%` }} />
        </div>
      )}
      <div className={cn("flex items-center justify-between gap-2 text-xs text-ink-muted", pct === undefined ? "mt-3" : "mt-3")}>
        <span>{note}</span>
        {href && <ArrowUpRight className="size-4 shrink-0 -translate-x-1 text-slate-400 opacity-0 transition-all duration-200 group-hover:translate-x-0 group-hover:opacity-100" aria-hidden />}
      </div>
    </>
  );
  const cls = "group block animate-fade-up rounded-card border border-line bg-white p-5 shadow-card transition-all duration-200 hover:-translate-y-0.5 hover:border-slate-300 hover:shadow-pop";
  const style = { animationDelay: `${index * 70}ms` };
  return href ? <Link href={href} className={cls} style={style}>{body}</Link> : <div className={cls} style={style}>{body}</div>;
}
