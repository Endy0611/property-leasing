import { redirect } from "next/navigation";
import { logoutAction } from "@/action/auth";
import { AppShell, type NavItem } from "@/components/shared/AppShell";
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
    <AppShell items={items} userName={user.fullName} roles={user.roles} logout={logoutAction}>
      {children}
    </AppShell>
  );
}
