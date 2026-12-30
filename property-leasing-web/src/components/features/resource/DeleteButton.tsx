"use client";

import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { deleteRecordAction } from "@/action/resource";
import { Alert, Button } from "@/components/ui/controls";

/** Two-step delete. A 409 from the API (record still referenced) is shown as the message. */
export function DeleteButton({ resource, id, label }: { resource: string; id: number; label: string }) {
  const [confirming, setConfirming] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [pending, start] = useTransition();
  const router = useRouter();

  function run() {
    start(async () => {
      const res = await deleteRecordAction(resource, id);
      if (res.ok) router.push(`/${resource}?notice=deleted`);
      else {
        setMessage(res.message ?? "Delete failed");
        setConfirming(false);
      }
    });
  }

  return (
    <div className="space-y-3">
      {message && <Alert tone="error">{message}</Alert>}
      {confirming ? (
        <div className="flex flex-wrap items-center gap-3 rounded-md border border-red-200 bg-red-50 p-3 text-sm">
          <span>Delete this {label.toLowerCase()}? This cannot be undone.</span>
          <Button variant="danger" onClick={run} disabled={pending}>{pending ? "Deleting..." : "Yes, delete"}</Button>
          <Button variant="secondary" onClick={() => setConfirming(false)} disabled={pending}>Keep it</Button>
        </div>
      ) : (
        <Button variant="secondary" onClick={() => { setMessage(null); setConfirming(true); }} className="text-red-700">Delete {label.toLowerCase()}</Button>
      )}
    </div>
  );
}
