"use client";

import * as DropdownMenu from "@radix-ui/react-dropdown-menu";
import * as Tooltip from "@radix-ui/react-tooltip";
import {
  Building2, ChevronRight, ChevronsLeft, FileSignature, Home, Landmark, LayoutDashboard, LogOut, Menu,
  ShieldCheck, Tags, UserCog, UserRound, Users, Wallet, X, type LucideIcon,
} from "lucide-react";
import { AnimatePresence, motion } from "motion/react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState, type ReactNode } from "react";
import { cn } from "@/lib/utils";

export interface NavItem {
  href: string;
  label: string;
}

const ICONS: Record<string, LucideIcon> = {
  "/": LayoutDashboard,
  "/properties": Home,
  "/leases": FileSignature,
  "/payments": Wallet,
  "/tenants": Users,
  "/owners": Landmark,
  "/agents": UserRound,
  "/property-types": Tags,
  "/users": UserCog,
  "/roles": ShieldCheck,
};

const GROUPS: { title: string; hrefs: string[] }[] = [
  { title: "Overview", hrefs: ["/"] },
  { title: "Leasing", hrefs: ["/properties", "/leases", "/payments"] },
  { title: "People", hrefs: ["/tenants", "/owners", "/agents"] },
  { title: "Setup", hrefs: ["/property-types"] },
  { title: "Administration", hrefs: ["/users", "/roles"] },
];

const isActive = (pathname: string, href: string) => (href === "/" ? pathname === "/" : pathname === href || pathname.startsWith(`${href}/`));
const initials = (name: string) => name.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0]?.toUpperCase()).join("") || "U";

function Brand({ collapsed }: { collapsed: boolean }) {
  return (
    <Link href="/" className="flex items-center gap-3 px-5 py-5">
      <span className="relative flex size-10 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-brand-400 to-brand-600 text-white shadow-lg shadow-brand-950/40">
        <Building2 className="size-5" aria-hidden />
        <span className="absolute -right-0.5 -top-0.5 size-3 rounded-full border-2 border-brand-900 bg-accent-500" aria-hidden />
      </span>
      {!collapsed && (
        <span className="leading-tight">
          <span className="block text-base font-semibold text-white">Leasing</span>
          <span className="block text-xs text-brand-200">Property management</span>
        </span>
      )}
    </Link>
  );
}

function NavLinks({ items, collapsed, pathname, onNavigate }: { items: NavItem[]; collapsed: boolean; pathname: string; onNavigate?: () => void }) {
  const byHref = new Map(items.map((i) => [i.href, i]));
  return (
    <nav aria-label="Main" className="flex-1 space-y-6 overflow-y-auto px-3 py-2">
      {GROUPS.map((g) => {
        const group = g.hrefs.map((h) => byHref.get(h)).filter((i): i is NavItem => !!i);
        if (group.length === 0) return null;
        return (
          <div key={g.title}>
            {!collapsed && <p className="mb-2 px-3 text-xs font-medium uppercase tracking-wider text-brand-300/70">{g.title}</p>}
            <ul className="space-y-1">
              {group.map((item) => {
                const active = isActive(pathname, item.href);
                const Icon = ICONS[item.href] ?? Home;
                const link = (
                  <Link href={item.href} onClick={onNavigate} aria-current={active ? "page" : undefined}
                    className={cn(
                      "group relative flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-colors duration-200",
                      collapsed && "justify-center",
                      active ? "text-white" : "text-brand-100/80 hover:bg-white/5 hover:text-white",
                    )}>
                    {active && (
                      <motion.span layoutId={collapsed ? "nav-pill-c" : "nav-pill"} className="absolute inset-0 rounded-xl bg-white/10 ring-1 ring-white/10"
                        transition={{ type: "spring", stiffness: 380, damping: 32 }}>
                        <span className="absolute left-0 top-1/2 h-5 w-1 -translate-y-1/2 rounded-r-full bg-accent-500" />
                      </motion.span>
                    )}
                    <Icon className={cn("relative size-5 shrink-0 transition-transform duration-200 group-hover:scale-110", active && "text-accent-400")} aria-hidden />
                    {!collapsed && <span className="relative truncate">{item.label}</span>}
                  </Link>
                );
                return (
                  <li key={item.href}>
                    {collapsed ? (
                      <Tooltip.Root>
                        <Tooltip.Trigger asChild>{link}</Tooltip.Trigger>
                        <Tooltip.Portal>
                          <Tooltip.Content side="right" sideOffset={10} className="z-50 animate-pop rounded-lg bg-brand-950 px-3 py-1.5 text-xs font-medium text-white shadow-pop">
                            {item.label}
                          </Tooltip.Content>
                        </Tooltip.Portal>
                      </Tooltip.Root>
                    ) : link}
                  </li>
                );
              })}
            </ul>
          </div>
        );
      })}
    </nav>
  );
}

function crumbs(pathname: string, items: NavItem[]): { label: string; href?: string }[] {
  const parts = pathname.split("/").filter(Boolean);
  const out: { label: string; href?: string }[] = [{ label: "Dashboard", href: "/" }];
  let path = "";
  parts.forEach((p, i) => {
    path += `/${p}`;
    const label = items.find((it) => it.href === path)?.label ?? (p === "new" ? "New" : /^\d+$/.test(p) ? `Record #${p}` : p);
    out.push({ label, href: i < parts.length - 1 ? path : undefined });
  });
  return pathname === "/" ? [{ label: "Dashboard" }] : out;
}

function UserMenu({ userName, roles, logout }: { userName: string; roles: string[]; logout: () => Promise<void> }) {
  return (
    <DropdownMenu.Root>
      <DropdownMenu.Trigger asChild>
        <button type="button" aria-label="Account menu" className="flex items-center gap-3 rounded-xl p-1.5 pr-3 transition hover:bg-brand-50">
          <span className="flex size-9 items-center justify-center rounded-full bg-gradient-to-br from-accent-400 to-accent-600 text-sm font-semibold text-white shadow-sm">{initials(userName)}</span>
          <span className="hidden text-left leading-tight sm:block">
            <span className="block text-sm font-medium text-ink">{userName}</span>
            <span className="block text-xs text-ink-muted">{roles.join(", ")}</span>
          </span>
        </button>
      </DropdownMenu.Trigger>
      <DropdownMenu.Portal>
        <DropdownMenu.Content align="end" sideOffset={8} className="z-50 w-60 animate-pop rounded-xl border border-line bg-white p-1.5 shadow-pop">
          <div className="px-3 py-2">
            <p className="truncate text-sm font-semibold text-ink">{userName}</p>
            <p className="truncate text-xs text-ink-muted">{roles.join(", ")}</p>
          </div>
          <DropdownMenu.Separator className="my-1 h-px bg-line" />
          <form action={logout}>
            <DropdownMenu.Item asChild>
              <button type="submit" className="flex w-full cursor-pointer items-center gap-2 rounded-lg px-3 py-2 text-sm text-red-700 outline-none transition data-[highlighted]:bg-red-50">
                <LogOut className="size-4" aria-hidden /> Sign out
              </button>
            </DropdownMenu.Item>
          </form>
        </DropdownMenu.Content>
      </DropdownMenu.Portal>
    </DropdownMenu.Root>
  );
}

/** Sidebar, top bar and page area. The server already removed the nav entries the user may not open. */
export function AppShell({ items, userName, roles, logout, children }: { items: NavItem[]; userName: string; roles: string[]; logout: () => Promise<void>; children: ReactNode }) {
  const pathname = usePathname();
  const [collapsed, setCollapsed] = useState(false);
  const [open, setOpen] = useState(false);
  const trail = crumbs(pathname, items);

  return (
    <Tooltip.Provider delayDuration={100}>
      <motion.aside
        initial={false}
        animate={{ width: collapsed ? 84 : 272 }}
        transition={{ type: "spring", stiffness: 300, damping: 32 }}
        className="fixed inset-y-0 left-0 z-30 hidden flex-col overflow-hidden bg-gradient-to-b from-brand-900 via-brand-900 to-brand-950 lg:flex"
      >
        <Brand collapsed={collapsed} />
        <NavLinks items={items} collapsed={collapsed} pathname={pathname} />
        <div className="border-t border-white/10 p-3">
          <button type="button" onClick={() => setCollapsed((c) => !c)} aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
            className={cn("flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm text-brand-100/80 transition hover:bg-white/5 hover:text-white", collapsed && "justify-center")}>
            <ChevronsLeft className={cn("size-5 transition-transform duration-300", collapsed && "rotate-180")} aria-hidden />
            {!collapsed && "Collapse"}
          </button>
        </div>
      </motion.aside>

      <AnimatePresence>
        {open && (
          <>
            <motion.div key="overlay" initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }} onClick={() => setOpen(false)} className="fixed inset-0 z-40 bg-brand-950/50 backdrop-blur-sm lg:hidden" />
            <motion.aside key="drawer" initial={{ x: "-100%" }} animate={{ x: 0 }} exit={{ x: "-100%" }} transition={{ type: "spring", stiffness: 320, damping: 34 }}
              className="fixed inset-y-0 left-0 z-50 flex w-72 flex-col bg-gradient-to-b from-brand-900 to-brand-950 lg:hidden">
              <div className="flex items-center justify-between pr-4">
                <Brand collapsed={false} />
                <button type="button" onClick={() => setOpen(false)} aria-label="Close menu" className="rounded-lg p-2 text-brand-100 hover:bg-white/10"><X className="size-5" /></button>
              </div>
              <NavLinks items={items} collapsed={false} pathname={pathname} onNavigate={() => setOpen(false)} />
            </motion.aside>
          </>
        )}
      </AnimatePresence>

      <div className={cn("flex min-h-screen flex-col transition-[padding] duration-300", collapsed ? "lg:pl-[84px]" : "lg:pl-[272px]")}>
        <header className="sticky top-0 z-20 flex h-16 items-center justify-between gap-4 border-b border-line bg-white/80 px-4 backdrop-blur-md sm:px-6 lg:px-8">
          <div className="flex min-w-0 items-center gap-3">
            <button type="button" onClick={() => setOpen(true)} aria-label="Open menu" aria-expanded={open} className="rounded-xl p-2 text-ink-muted transition hover:bg-brand-50 hover:text-brand-800 lg:hidden">
              <Menu className="size-5" />
            </button>
            <nav aria-label="Breadcrumb" className="min-w-0">
              <ol className="flex items-center gap-1.5 text-sm">
                {trail.map((c, i) => (
                  <li key={`${c.label}-${i}`} className={cn("flex items-center gap-1.5", i < trail.length - 1 && "hidden sm:flex")}>
                    {i > 0 && <ChevronRight className="size-3.5 text-slate-300" aria-hidden />}
                    {c.href ? <Link href={c.href} className="text-ink-muted transition hover:text-brand-700">{c.label}</Link>
                      : <span aria-current="page" className="truncate font-medium text-ink">{c.label}</span>}
                  </li>
                ))}
              </ol>
            </nav>
          </div>
          <UserMenu userName={userName} roles={roles} logout={logout} />
        </header>
        <main className="flex-1 px-4 py-6 sm:px-6 lg:px-8 lg:py-8">{children}</main>
      </div>
    </Tooltip.Provider>
  );
}
