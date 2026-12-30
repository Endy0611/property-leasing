import { ChevronLeft, ChevronRight } from "lucide-react";
import Link from "next/link";
import { buttonClass } from "@/components/ui/controls";

/** Previous/next links that keep the other query parameters. */
export function Pagination({ basePath, params, page, totalPages, totalElements }: {
  basePath: string;
  params: Record<string, string | undefined>;
  page: number;
  totalPages: number;
  totalElements: number;
}) {
  const href = (p: number) => {
    const sp = new URLSearchParams();
    for (const [k, v] of Object.entries(params)) if (v) sp.set(k, v);
    sp.set("page", String(p));
    return `${basePath}?${sp.toString()}`;
  };
  const disabled = `${buttonClass("secondary", "sm")} opacity-50`;
  return (
    <nav aria-label="Pagination" className="mt-5 flex flex-wrap items-center justify-between gap-3 text-sm text-ink-muted">
      <span>
        {totalElements} {totalElements === 1 ? "record" : "records"} - page {totalPages === 0 ? 0 : page + 1} of {totalPages}
      </span>
      <div className="flex gap-2">
        {page > 0 ? <Link className={buttonClass("secondary", "sm")} href={href(page - 1)}><ChevronLeft aria-hidden /> Previous</Link> : <span className={disabled} aria-disabled><ChevronLeft aria-hidden /> Previous</span>}
        {page + 1 < totalPages ? <Link className={buttonClass("secondary", "sm")} href={href(page + 1)}>Next <ChevronRight aria-hidden /></Link> : <span className={disabled} aria-disabled>Next <ChevronRight aria-hidden /></span>}
      </div>
    </nav>
  );
}
