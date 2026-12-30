"use client";

import { RotateCcw, TriangleAlert } from "lucide-react";
import { Button } from "@/components/ui/controls";

export default function DashboardError({ reset }: { error: Error; reset: () => void }) {
  return (
    <div role="alert" className="mx-auto mt-12 max-w-md animate-fade-up rounded-card border border-line bg-white p-10 text-center shadow-card">
      <span className="mx-auto flex size-14 items-center justify-center rounded-2xl bg-accent-50 text-accent-600"><TriangleAlert className="size-7" aria-hidden /></span>
      <h2 className="mt-4 text-base font-semibold text-ink">Something went wrong</h2>
      <p className="mt-1 text-sm text-ink-muted">Something went wrong while loading this page.</p>
      <Button variant="secondary" onClick={reset} className="mt-6"><RotateCcw aria-hidden /> Try again</Button>
    </div>
  );
}
