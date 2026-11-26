"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useState } from "react";

const LINKS = [
  { href: "/admin", label: "نظرة عامة", icon: "▦" },
  { href: "/admin/series", label: "المسلسلات", icon: "◫" },
  { href: "/admin/settings", label: "الإعدادات والباقات", icon: "⚙" },
];

export default function AdminNav() {
  const pathname = usePathname();
  const router = useRouter();
  const [busy, setBusy] = useState(false);

  const logout = async () => {
    setBusy(true);
    await fetch("/api/admin/logout", { method: "POST" });
    router.replace("/admin/login");
    router.refresh();
  };

  return (
    <aside className="flex shrink-0 flex-col gap-2 border-white/8 bg-[#0d0d14] p-4 md:h-dvh md:w-60 md:border-e">
      <Link href="/admin" className="mb-4 flex items-center gap-2">
        <span className="grid h-9 w-9 place-items-center rounded-xl bg-gradient-to-br from-rose to-violet text-white">
          ◆
        </span>
        <span className="text-base font-extrabold">
          لوحة التحكم
          <span className="block text-[10px] font-bold text-rose">مشهد</span>
        </span>
      </Link>

      <nav className="flex flex-row gap-1 overflow-x-auto md:flex-col">
        {LINKS.map((link) => {
          const active =
            link.href === "/admin" ? pathname === "/admin" : pathname.startsWith(link.href);
          return (
            <Link
              key={link.href}
              href={link.href}
              className={`flex shrink-0 items-center gap-2 rounded-xl px-3 py-2 text-sm font-bold transition ${
                active ? "bg-rose text-white" : "text-white/70 hover:bg-white/5 hover:text-white"
              }`}
            >
              <span aria-hidden>{link.icon}</span>
              {link.label}
            </Link>
          );
        })}
      </nav>

      <div className="mt-auto hidden flex-col gap-2 border-t border-white/8 pt-3 md:flex">
        <Link
          href="/"
          target="_blank"
          className="rounded-xl px-3 py-2 text-sm font-bold text-white/70 hover:bg-white/5 hover:text-white"
        >
          ↗ عرض الموقع
        </Link>
        <button
          type="button"
          onClick={logout}
          disabled={busy}
          className="rounded-xl px-3 py-2 text-start text-sm font-bold text-rose hover:bg-rose/10 disabled:opacity-50"
        >
          تسجيل الخروج
        </button>
      </div>
    </aside>
  );
}
