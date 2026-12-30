"use client";

import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { leaseStatusAction } from "@/action/resource";
import { Alert, Button } from "@/components/ui/controls";

/** Allowed moves, mirrored from the API: DRAFT -> ACTIVE/CANCELLED, ACTIVE -> EXPIRED/TERMINATED. */
const NEXT: Record<string, { to: string; label: string }[]> = {
  DRAFT: [{ to: "ACTIVE", label: "Activate" }, { to: "CANCELLED", label: "Cancel lease" }],
  ACTIVE: [{ to: "EXPIRED", label: "Mark expired" }, { to: "TERMINATED", label: "Terminate" }],
};

export function LeaseStatusActions({ id, status }: { id: number; status: string }) {
  const [message, setMessage] = useState<{ ok: boolean; text: string } | null>(null);
  const [pending, start] = useTransition();
  const router = useRouter();
  const moves = NEXT[status] ?? [];
  if (moves.length === 0) return <p className="text-sm text-ink-muted">This lease is {status.toLowerCase()} and cannot change status.</p>;
  return (
    <div className="space-y-3">
      {message && <Alert tone={message.ok ? "success" : "error"}>{message.text}</Alert>}
      <div className="flex flex-wrap gap-2">
        {moves.map((m) => (
          <Button key={m.to} variant={m.to === "ACTIVE" ? "primary" : m.to === "TERMINATED" || m.to === "CANCELLED" ? "danger" : "secondary"} disabled={pending}
            onClick={() => start(async () => {
              const res = await leaseStatusAction(id, m.to);
              setMessage({ ok: !!res.ok, text: res.message ?? "" });
              if (res.ok) router.refresh();
            })}>
            {m.label}
          </Button>
        ))}
      </div>
    </div>
  );
}
