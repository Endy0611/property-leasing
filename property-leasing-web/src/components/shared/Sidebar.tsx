"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState } from "react";

export interface NavItem {
  href: string;
  label: string;
}

/** Navigation. The server already removed the entries the user may not open (PermissionGate in the layout). */
export function Sidebar({ items, userName, roles, logout }: { items: NavItem[]; userName: string; roles: string[]; logout: () => Promise<void> }) {
  const pathname = usePathname();
  const [open, setOpen] = useState(false);
  return (
    <>
      <header className="flex items-center justify-between border-b border-slate-200 bg-white px-4 py-3 md:hidden">
        <span className="font-semibold">Property Leasing</span>
        <button type="button" onClick={() => setOpen((o) => !o)} aria-expanded={open} aria-controls="main-nav" className="rounded-md border border-slate-300 px-3 py-1.5 text-sm">
          Menu
        </button>
      </header>
      <aside id="main-nav" className={`${open ? "block" : "hidden"} border-b border-slate-200 bg-white md:fixed md:inset-y-0 md:left-0 md:block md:w-60 md:border-b-0 md:border-r`}>
        <div className="hidden px-5 py-5 text-lg font-semibold md:block">Property Leasing</div>
        <nav aria-label="Main" className="flex flex-col gap-1 px-3 py-2">
          {items.map((item) => {
            const active = item.href === "/" ? pathname === "/" : pathname === item.href || pathname.startsWith(`${item.href}/`);
            return (
              <Link key={item.href} href={item.href} onClick={() => setOpen(false)} aria-current={active ? "page" : undefined}
                className={`rounded-md px-3 py-2 text-sm font-medium ${active ? "bg-blue-50 text-blue-800" : "text-slate-700 hover:bg-slate-100"}`}>
                {item.label}
              </Link>
            );
          })}
        </nav>
        <div className="border-t border-slate-200 px-5 py-4 text-sm md:absolute md:inset-x-0 md:bottom-0 md:bg-white">
          <p className="truncate font-medium">{userName}</p>
          <p className="truncate text-xs text-slate-500">{roles.join(", ")}</p>
          <form action={logout} className="mt-3">
            <button type="submit" className="w-full rounded-md border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50">Sign out</button>
          </form>
        </div>
      </aside>
    </>
  );
}
