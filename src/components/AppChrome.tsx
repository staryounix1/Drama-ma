"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useStore } from "@/lib/store";
import { useContent } from "@/lib/content-client";
import AnnouncementBar from "./AnnouncementBar";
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
      <span className="grid h-9 w-9 place-items-center rounded-xl bg-gradient-to-br from-rose via-rose-soft to-violet shadow-[0_0_16px_rgba(255,79,117,0.35)]">
        <SparkIcon size={18} className="text-white" />
      </span>
      {!compact && (
        <span className="text-[17px] font-extrabold leading-tight tracking-tight">
          {settings.brandName}
          <span className="ms-1 align-top text-[10px] font-bold text-rose-light">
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
      <AnnouncementBar />
      <header className="sticky top-0 z-40 glass-strong shadow-[0_4px_24px_rgba(6,6,10,0.65)]">
        <div className="mx-auto flex h-16 max-w-6xl items-center gap-2.5 px-5">
          <Logo />

          <nav className="ms-4 hidden items-center gap-1 md:flex">
            {TABS.slice(0, 4).map((tab) => {
              const active = isActive(pathname, tab.href);
              return (
                <Link
                  key={tab.href}
                  href={tab.href}
                  className={`rounded-full px-3.5 py-2 text-[13px] transition ${
                    active
                      ? "bg-gradient-to-l from-rose to-rose-soft font-bold text-white shadow-[0_0_14px_rgba(255,79,117,0.35)]"
                      : "text-muted hover:text-white"
                  }`}
                >
                  {tab.label}
                </Link>
              );
            })}
          </nav>

          <div className="ms-auto flex items-center gap-2">
            <Link
              href="/recharge"
              className="flex items-center gap-1.5 rounded-full bg-surface-2/90 px-2.5 py-1 text-gold shadow-[0_0_14px_rgba(251,191,36,0.18)] backdrop-blur"
            >
              <CoinIcon size={16} />
              <span className="text-[12px] font-bold tabular-nums tracking-wide">
                {coins.toLocaleString("en-US")}
              </span>
              <span className="text-[10px] font-medium text-dim">عملة</span>
            </Link>
            <Link
              href="/recharge"
              className="hidden items-center gap-1 rounded-full bg-gradient-to-l from-violet to-rose px-2.5 py-1 text-[11px] font-bold text-white shadow-[0_0_14px_rgba(255,79,117,0.35)] sm:flex"
            >
              <SparkIcon size={13} />
              {isVip ? "VIP مُفعّل" : "VIP"}
            </Link>
            <Link
              href="/me"
              aria-label="حسابي"
              className="grid h-8 w-8 place-items-center rounded-full bg-gradient-to-tr from-rose via-rose-soft to-violet p-[2px]"
            >
              <span className="grid h-full w-full place-items-center rounded-full bg-surface text-rose-light">
                <UserIcon size={16} />
              </span>
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto w-full max-w-6xl pb-28 md:pb-12">{children}</main>

      <nav className="pointer-events-none fixed inset-x-0 bottom-3 z-40 flex justify-center px-5 md:hidden">
        <div className="pointer-events-auto w-full max-w-md rounded-full glass-strong pb-safe shadow-[0_8px_32px_rgba(58,13,40,0.45)] ring-1 ring-line">
          <div className="flex h-16 items-center justify-around px-1">
            {TABS.map((tab) => {
              const Icon = tab.icon;
              const active = isActive(pathname, tab.href);
              return (
                <Link
                  key={tab.href}
                  href={tab.href}
                  aria-current={active ? "page" : undefined}
                  className={`flex min-h-11 min-w-14 flex-col items-center justify-center gap-0.5 text-[11px] transition-colors ${
                    active ? "text-rose" : "text-dim hover:text-muted"
                  }`}
                >
                  <Icon size={22} className={active ? "text-rose" : ""} />
                  <span className={active ? "font-bold" : "font-semibold"}>{tab.label}</span>
                </Link>
              );
            })}
          </div>
        </div>
      </nav>
    </div>
  );
}
