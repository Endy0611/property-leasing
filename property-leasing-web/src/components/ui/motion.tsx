"use client";

import { animate, MotionConfig, useInView, useReducedMotion } from "motion/react";
import { useEffect, useRef, type ReactNode } from "react";

/** Respect the visitor's reduced-motion setting for every motion component. */
export function MotionProvider({ children }: { children: ReactNode }) {
  return <MotionConfig reducedMotion="user">{children}</MotionConfig>;
}

/** Counts up to a number once it scrolls into view. */
export function CountUp({ value, format = "number" }: { value: number; format?: "number" | "money" | "percent" }) {
  const ref = useRef<HTMLSpanElement>(null);
  const inView = useInView(ref, { once: true });
  const reduce = useReducedMotion();
  useEffect(() => {
    if (!inView || !ref.current) return;
    const el = ref.current;
    const fmt = (n: number) =>
      format === "money"
        ? new Intl.NumberFormat("en-US", { style: "currency", currency: "USD", maximumFractionDigits: 0 }).format(n)
        : format === "percent" ? `${Math.round(n)}%` : Math.round(n).toLocaleString("en-US");
    if (reduce) { el.textContent = fmt(value); return; }
    const controls = animate(0, value, { duration: 1.2, ease: "easeOut", onUpdate: (n) => { el.textContent = fmt(n); } });
    return () => controls.stop();
  }, [inView, value, format, reduce]);
  return <span ref={ref}>0</span>;
}
