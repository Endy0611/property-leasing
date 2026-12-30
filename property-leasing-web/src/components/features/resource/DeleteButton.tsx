"use client";

import * as Dialog from "@radix-ui/react-dialog";
import { Loader2, Trash2, TriangleAlert } from "lucide-react";
import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { deleteRecordAction } from "@/action/resource";
import { Alert, Button } from "@/components/ui/controls";

/** Delete with a confirm dialog. A 409 from the API (record still referenced) is shown as the message. */
export function DeleteButton({ resource, id, label }: { resource: string; id: number; label: string }) {
  const [open, setOpen] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [pending, start] = useTransition();
  const router = useRouter();

  function run() {
    start(async () => {
      const res = await deleteRecordAction(resource, id);
      if (res.ok) router.push(`/${resource}?notice=deleted`);
      else {
        setMessage(res.message ?? "Delete failed");
        setOpen(false);
      }
    });
  }

  return (
    <div className="space-y-3">
      {message && <Alert tone="error">{message}</Alert>}
      <Dialog.Root open={open} onOpenChange={setOpen}>
        <Dialog.Trigger asChild>
          <Button variant="secondary" onClick={() => setMessage(null)} className="border-red-200 text-red-700 hover:border-red-300 hover:bg-red-50 hover:text-red-800">
            <Trash2 aria-hidden /> Delete {label.toLowerCase()}
          </Button>
        </Dialog.Trigger>
        <Dialog.Portal>
          <Dialog.Overlay className="fixed inset-0 z-50 animate-fade-in bg-slate-900/40 backdrop-blur-sm" />
          <Dialog.Content className="fixed left-1/2 top-1/2 z-50 w-[calc(100%-2rem)] max-w-md -translate-x-1/2 -translate-y-1/2 animate-pop rounded-card bg-white p-6 shadow-pop">
            <div className="flex gap-4">
              <span className="flex size-11 shrink-0 items-center justify-center rounded-full bg-red-50 text-red-600"><TriangleAlert className="size-5" aria-hidden /></span>
              <div>
                <Dialog.Title className="text-base font-semibold text-ink">Delete this {label.toLowerCase()}?</Dialog.Title>
                <Dialog.Description className="mt-1.5 text-sm text-ink-muted">This cannot be undone. A record that other records still use cannot be deleted.</Dialog.Description>
              </div>
            </div>
            <div className="mt-6 flex justify-end gap-3">
              <Dialog.Close asChild><Button variant="secondary" disabled={pending}>Keep it</Button></Dialog.Close>
              <Button variant="danger" onClick={run} disabled={pending}>{pending ? <><Loader2 className="animate-spin" aria-hidden /> Deleting...</> : "Yes, delete"}</Button>
            </div>
          </Dialog.Content>
        </Dialog.Portal>
      </Dialog.Root>
    </div>
  );
}
