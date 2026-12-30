import { redirect } from "next/navigation";
import { logoutAction } from "@/action/auth";
import { Sidebar, type NavItem } from "@/components/shared/Sidebar";
import { NAV, RESOURCES } from "@/lib/resources";
import { can, getCurrentUser } from "@/service/auth";

export default async function DashboardLayout({ children }: { children: React.ReactNode }) {
  const user = await getCurrentUser();
  if (!user) redirect("/login?expired=1");

  const items: NavItem[] = [{ href: "/", label: "Dashboard" }];
  for (const key of NAV) {
    const def = RESOURCES[key];
    if (can(user, `${def.permission}:READ`)) items.push({ href: `/${key}`, label: def.plural });
  }
  if (can(user, "USER:READ")) items.push({ href: "/users", label: "Users" });
  if (can(user, "ROLE:READ")) items.push({ href: "/roles", label: "Roles and permissions" });

  return (
    <div className="flex flex-1 flex-col md:block">
      <Sidebar items={items} userName={user.fullName} roles={user.roles} logout={logoutAction} />
      <main className="flex-1 p-4 sm:p-6 md:ml-60">{children}</main>
    </div>
  );
}
