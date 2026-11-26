"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useStore } from "@/lib/store";
import { useContent } from "@/lib/content-client";
import {
  BookmarkIcon,
  CoinIcon,
  CompassIcon,
  HomeIcon,
  SearchIcon,
  SparkIcon,
  UserIcon,
} from "./Icons";

const TABS = [
  { href: "/", label: "الرئيسية", icon: HomeIcon },
  { href: "/explore", label: "استكشف", icon: CompassIcon },
  { href: "/search", label: "بحث", icon: SearchIcon },
  { href: "/library", label: "مكتبتي", icon: BookmarkIcon },
  { href: "/me", label: "حسابي", icon: UserIcon },
];

function isActive(pathname: string, href: string) {
  if (href === "/") return pathname === "/";
  return pathname === href || pathname.startsWith(`${href}/`);
}

export function Logo({ compact = false }: { compact?: boolean }) {
  const { settings } = useContent();
  return (
    <Link href="/" className="flex items-center gap-2">
      <span className="grid h-8 w-8 place-items-center rounded-xl bg-gradient-to-br from-rose to-violet shadow-lg shadow-rose/25">
        <SparkIcon size={17} className="text-white" />
      </span>
      {!compact && (
        <span className="text-lg font-extrabold tracking-tight">
          {settings.brandName}
          <span className="ms-1 text-[10px] font-bold align-top text-rose">
            {settings.brandBadge}
          </span>
        </span>
      )}
    </Link>
  );
}

export default function AppChrome({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const { coins, isVip } = useStore();
  const { settings } = useContent();
  const immersive = pathname.startsWith("/watch") || pathname.startsWith("/admin");

  if (immersive) return <>{children}</>;

  if (settings.maintenance) {
    return (
      <div className="grid min-h-dvh place-items-center px-6 text-center">
        <div>
          <p className="text-4xl">🛠</p>
          <h1 className="mt-4 text-xl font-black">{settings.brandName} تحت الصيانة</h1>
          <p className="mt-2 text-sm text-muted">نعود قريبًا بعد تحديثات سريعة.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-dvh">
      {settings.announcement && (
        <div className="bg-rose/15 px-4 py-2 text-center text-[11px] font-bold text-rose">
          {settings.announcement}
        </div>
      )}
      <header className="sticky top-0 z-40 border-b border-white/5 glass">
        <div className="mx-auto flex h-14 max-w-6xl items-center gap-3 px-4">
          <Logo />

          <nav className="ms-6 hidden items-center gap-1 md:flex">
            {TABS.slice(0, 4).map((tab) => (
              <Link
                key={tab.href}
                href={tab.href}
                className={`rounded-lg px-3 py-2 text-sm transition ${
                  isActive(pathname, tab.href)
                    ? "bg-white/10 font-bold text-white"
                    : "text-muted hover:text-white"
                }`}
              >
                {tab.label}
              </Link>
            ))}
          </nav>

          <div className="ms-auto flex items-center gap-2">
            <Link
              href="/recharge"
              className="flex items-center gap-1.5 rounded-full border border-white/10 bg-white/5 px-3 py-1.5 text-xs font-bold text-gold"
            >
              <CoinIcon size={16} />
              <span className="tabular-nums">{coins.toLocaleString("en-US")}</span>
            </Link>
            <Link
              href="/me"
              className="hidden items-center gap-1.5 rounded-full bg-gradient-to-l from-gold/90 to-amber-400 px-3 py-1.5 text-xs font-extrabold text-black sm:flex"
            >
              {isVip ? "VIP مُفعّل" : "جرّب VIP"}
            </Link>
            <Link
              href="/me"
              className="grid h-9 w-9 place-items-center rounded-full border border-white/10 bg-surface-2 text-muted"
              aria-label="حسابي"
            >
              <UserIcon size={18} />
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto w-full max-w-6xl pb-24 md:pb-10">{children}</main>

      <nav className="fixed inset-x-0 bottom-0 z-40 border-t border-white/8 glass pb-[env(safe-area-inset-bottom)] md:hidden">
        <div className="flex items-stretch justify-around px-1">
          {TABS.map((tab) => {
            const Icon = tab.icon;
            const active = isActive(pathname, tab.href);
            return (
              <Link
                key={tab.href}
                href={tab.href}
                className={`flex flex-1 flex-col items-center gap-1 py-2.5 text-[10px] transition ${
                  active ? "text-white" : "text-muted"
                }`}
              >
                <Icon size={22} className={active ? "text-rose" : ""} />
                <span className={active ? "font-bold" : ""}>{tab.label}</span>
              </Link>
            );
          })}
        </div>
      </nav>
    </div>
  );
}
