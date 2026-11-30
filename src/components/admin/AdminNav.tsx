"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

export const ADMIN_LINKS = [
  { href: "/admin", label: "نظرة عامة", icon: "▦" },
  { href: "/admin/upload", label: "رفع حلقة", icon: "⤒" },
  { href: "/admin/episodes", label: "الحلقات", icon: "◫" },
  { href: "/admin/notifications", label: "الإشعارات", icon: "◔" },
  { href: "/admin/series", label: "المسلسلات", icon: "▤" },
  { href: "/admin/settings", label: "الإعدادات", icon: "⚙" },
];

function isActive(pathname: string, href: string) {
  return href === "/admin" ? pathname === "/admin" : pathname.startsWith(href);
}

export function AdminSidebar() {
  const pathname = usePathname();
  return (
    <aside className="sticky top-0 hidden h-dvh w-60 shrink-0 flex-col gap-1 border-e border-white/8 bg-[#06060a]/80 p-4 backdrop-blur-xl md:flex">
      <Link href="/admin" className="mb-5 flex items-center gap-2.5 px-1">
        <span className="grid h-10 w-10 place-items-center rounded-2xl bg-gradient-to-br from-rose to-[#7a2a52] text-sm font-black text-white shadow-[0_8px_24px_-8px_#ff4f75]">
          ◆
        </span>
        <span className="text-base font-extrabold leading-tight">
          استوديو الإدارة
          <span className="block text-xs font-bold tracking-widest text-rose-light">مشهد دراما</span>
        </span>
      </Link>
      <nav className="flex flex-col gap-1">
        {ADMIN_LINKS.map((link) => {
          const active = isActive(pathname, link.href);
          return (
            <Link
              key={link.href}
              href={link.href}
              className={`flex items-center gap-2.5 rounded-xl px-3 py-2.5 text-sm font-bold transition ${
                active
                  ? "bg-rose/15 text-white shadow-[inset_0_0_0_1px_rgba(255,79,117,.35)]"
                  : "text-white/60 hover:bg-white/5 hover:text-white"
              }`}
            >
              <span aria-hidden className={active ? "text-rose" : "text-white/40"}>
                {link.icon}
              </span>
              {link.label}
            </Link>
          );
        })}
      </nav>
    </aside>
  );
}

export function AdminDock() {
  const pathname = usePathname();
  const items = ADMIN_LINKS.slice(0, 5);
  return (
    <nav className="fixed inset-x-3 bottom-3 z-40 flex justify-between gap-1 rounded-2xl border border-white/10 bg-[#0b0b12]/90 p-1.5 shadow-[0_20px_50px_-20px_#000] backdrop-blur-xl md:hidden">
      {items.map((link) => {
        const active = isActive(pathname, link.href);
        return (
          <Link
            key={link.href}
            href={link.href}
            className={`flex flex-1 flex-col items-center gap-0.5 rounded-xl px-1 py-1.5 text-xs font-bold transition ${
              active ? "bg-[#d92c53] text-white shadow-[0_8px_20px_-10px_#ff4f75]" : "text-[#f4f1f8]"
            }`}
          >
            <span aria-hidden className="text-base leading-none">
              {link.icon}
            </span>
            {link.label}
          </Link>
        );
      })}
    </nav>
  );
}

export default AdminSidebar;
