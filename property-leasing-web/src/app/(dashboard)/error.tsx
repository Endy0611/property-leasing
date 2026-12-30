"use client";

import { Alert, Button } from "@/components/ui/controls";

export default function DashboardError({ reset }: { error: Error; reset: () => void }) {
  return (
    <div className="space-y-4">
      <Alert tone="error">Something went wrong while loading this page.</Alert>
      <Button variant="secondary" onClick={reset}>Try again</Button>
    </div>
  );
}
