"use client";

import { CheckCircle2, X } from "lucide-react";
import { AnimatePresence, motion } from "motion/react";
import { useEffect, useState } from "react";

/** Short success message that slides in, clears the ?notice= parameter and fades after a few seconds. */
export function NoticeToast({ message }: { message: string }) {
  const [visible, setVisible] = useState(true);
  useEffect(() => {
    const url = new URL(window.location.href);
    if (url.searchParams.has("notice")) {
      url.searchParams.delete("notice");
      window.history.replaceState(null, "", url.toString());
    }
    const t = setTimeout(() => setVisible(false), 4500);
    return () => clearTimeout(t);
  }, []);
  return (
    <AnimatePresence>
      {visible && (
        <motion.div role="status" initial={{ opacity: 0, y: -16, scale: 0.96 }} animate={{ opacity: 1, y: 0, scale: 1 }} exit={{ opacity: 0, x: 40 }}
          transition={{ type: "spring", stiffness: 380, damping: 28 }}
          className="fixed right-4 top-20 z-50 flex items-center gap-3 rounded-xl border border-emerald-200 bg-white px-4 py-3 text-sm font-medium text-emerald-800 shadow-pop sm:right-8">
          <CheckCircle2 className="size-5 text-emerald-500" aria-hidden />
          {message}
          <button type="button" onClick={() => setVisible(false)} aria-label="Dismiss" className="rounded-md p-1 text-slate-400 hover:bg-slate-100"><X className="size-4" /></button>
        </motion.div>
      )}
    </AnimatePresence>
  );
}
