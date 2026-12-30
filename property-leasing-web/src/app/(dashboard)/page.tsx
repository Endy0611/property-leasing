import Link from "next/link";
import { PageHeader } from "@/components/shared/PageHeader";
import { NAV, RESOURCES } from "@/lib/resources";
import { listRecords } from "@/service/resource";
import { can, getCurrentUser } from "@/service/auth";

export default async function DashboardPage() {
  const user = await getCurrentUser();
  const cards = await Promise.all(
    NAV.filter((k) => can(user, `${RESOURCES[k].permission}:READ`)).map(async (k) => {
      const def = RESOURCES[k];
      const res = await listRecords(def, { size: 1 });
      return { def, count: res.ok ? res.data.totalElements : null };
    }),
  );
  return (
    <>
      <PageHeader title={`Welcome, ${user?.fullName ?? ""}`} subtitle="A summary of the records you can see." />
      <ul className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {cards.map(({ def, count }) => (
          <li key={def.key}>
            <Link href={`/${def.key}`} className="block rounded-lg border border-slate-200 bg-white p-5 shadow-sm transition hover:border-blue-400">
              <p className="text-sm text-slate-600">{def.plural}</p>
              <p className="mt-1 text-3xl font-semibold">{count ?? "?"}</p>
            </Link>
          </li>
        ))}
      </ul>
    </>
  );
}
