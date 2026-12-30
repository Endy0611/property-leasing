import type { LucideIcon } from "lucide-react";
import { CountUp } from "@/components/ui/motion";
import { cn } from "@/lib/utils";

const TONES = {
  blue: { icon: "bg-brand-50 text-brand-700", glow: "from-brand-100/70" },
  orange: { icon: "bg-accent-50 text-accent-600", glow: "from-accent-100/70" },
} as const;

/** One headline number: icon, label, counting value and a short note. */
export function KpiCard({ label, value, format, note, Icon, tone = "blue", index = 0 }: {
  label: string;
  value: number;
  format?: "number" | "money" | "percent";
  note: string;
  Icon: LucideIcon;
  tone?: keyof typeof TONES;
  index?: number;
}) {
  const t = TONES[tone];
  return (
    <div className="group relative animate-fade-up overflow-hidden rounded-card border border-line bg-white p-5 shadow-card transition duration-300 hover:-translate-y-1 hover:shadow-pop sm:p-6"
      style={{ animationDelay: `${index * 80}ms` }}>
      <div className={cn("pointer-events-none absolute -right-8 -top-8 size-32 rounded-full bg-gradient-to-br to-transparent opacity-80 transition-transform duration-500 group-hover:scale-125", t.glow)} aria-hidden />
      <div className="relative flex items-start justify-between">
        <p className="text-sm font-medium text-ink-muted">{label}</p>
        <span className={cn("flex size-10 items-center justify-center rounded-xl transition-transform duration-300 group-hover:rotate-6 group-hover:scale-110", t.icon)}>
          <Icon className="size-5" aria-hidden />
        </span>
      </div>
      <p className="relative mt-3 text-3xl font-semibold tracking-tight text-ink"><CountUp value={value} format={format} /></p>
      <p className="relative mt-1 text-xs text-ink-muted">{note}</p>
    </div>
  );
}
