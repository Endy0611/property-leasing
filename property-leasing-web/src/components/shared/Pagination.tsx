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
  return (
    <nav aria-label="Pagination" className="mt-4 flex items-center justify-between text-sm text-slate-600">
      <span>
        {totalElements} {totalElements === 1 ? "record" : "records"} - page {totalPages === 0 ? 0 : page + 1} of {totalPages}
      </span>
      <div className="flex gap-2">
        {page > 0 ? <Link className={buttonClass("secondary")} href={href(page - 1)}>Previous</Link> : <span className={`${buttonClass("secondary")} opacity-50`} aria-disabled>Previous</span>}
        {page + 1 < totalPages ? <Link className={buttonClass("secondary")} href={href(page + 1)}>Next</Link> : <span className={`${buttonClass("secondary")} opacity-50`} aria-disabled>Next</span>}
      </div>
    </nav>
  );
}
