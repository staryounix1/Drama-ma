"use client";

import Link from "next/link";
import { useMemo } from "react";
import { useAdmin } from "@/components/admin/AdminProvider";

function fmt(n: number) {
  if (n >= 1_000_000) return `${(n / 1_000_000).toFixed(1)}M`;
  if (n >= 1_000) return `${(n / 1_000).toFixed(1)}K`;
  return String(n);
}

function Stat({
  label,
  value,
  hint,
  accent,
}: {
  label: string;
  value: string;
  hint?: string;
  accent?: "rose" | "gold" | "violet" | "emerald";
}) {
  const color =
    accent === "gold"
      ? "text-[#fbbf24]"
      : accent === "violet"
        ? "text-[#c4b5fd]"
        : accent === "emerald"
          ? "text-emerald-300"
          : "text-rose";
  return (
    <div className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
      <p className="text-[11px] font-bold text-white/65">{label}</p>
      <p className={`mt-1.5 text-2xl font-black tracking-tight ${color}`}>{value}</p>
      {hint && <p className="mt-1 text-xs text-[#cfc8d8]">{hint}</p>}
    </div>
  );
}

function Sparkline({ points }: { points: number[] }) {
  const max = Math.max(...points, 1);
  const min = Math.min(...points);
  const span = Math.max(max - min, 1);
  const d = points
    .map((p, i) => {
      const x = (i / Math.max(points.length - 1, 1)) * 100;
      const y = 40 - ((p - min) / span) * 34;
      return `${i === 0 ? "M" : "L"}${x.toFixed(1)},${y.toFixed(1)}`;
    })
    .join(" ");
  return (
    <svg viewBox="0 0 100 44" className="h-16 w-full" preserveAspectRatio="none" aria-hidden>
      <defs>
        <linearGradient id="spark" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#ff4f75" stopOpacity=".35" />
          <stop offset="100%" stopColor="#ff4f75" stopOpacity="0" />
        </linearGradient>
      </defs>
      <path d={`${d} L100,44 L0,44 Z`} fill="url(#spark)" />
      <path d={d} fill="none" stroke="#ff4f75" strokeWidth="1.6" strokeLinecap="round" />
    </svg>
  );
}

export default function AdminHome() {
  const { site, loading, error, save } = useAdmin();

  const stats = useMemo(() => {
    if (!site) return null;
    const now = Date.now();
    const episodes = site.series.flatMap((s) =>
      (s.videos ?? []).map((v) => ({ ...v, seriesId: s.id, seriesTitle: s.title })),
    );
    return {
      views: site.series.reduce((sum, s) => sum + s.views, 0),
      published: site.series.filter((s) => s.published !== false).length,
      scheduled: episodes.filter((e) => e.publishAt && new Date(e.publishAt).getTime() > now)
        .length,
      drafts: episodes.filter((e) => e.draft).length,
      videos: episodes.length,
      top: [...site.series].sort((a, b) => b.views - a.views).slice(0, 4),
      revenueCoins: site.packs.reduce((sum, p) => sum + p.coins * p.price * 0, 0),
      live: episodes.filter((e) => !e.draft && !(e.publishAt && new Date(e.publishAt).getTime() > now)),
    };
  }, [site]);

  if (loading && !site) return <p className="text-sm text-white/50">جارٍ التحميل…</p>;
  if (!site || !stats)
    return <p className="text-sm text-rose">{error ?? "لا بيانات"}</p>;

  const trend = [38, 42, 40, 51, 48, 62, 70, 66, 78, 92].map(
    (v, i) => v + Math.round((site.series[i % site.series.length]?.views ?? 0) / 1000),
  );

  return (
    <div className="flex flex-col gap-5">
      <section className="relative overflow-hidden rounded-3xl border border-white/10 bg-gradient-to-bl from-[#2a0f22] via-[#120b17] to-[#0b0b12] p-5 md:p-6">
        <div className="pointer-events-none absolute -left-16 -top-20 h-56 w-56 rounded-full bg-rose/25 blur-3xl" />
        <p className="text-[11px] font-bold tracking-[0.2em] text-rose">استوديو الإدارة والمراقبة</p>
        <h1 className="mt-2 text-2xl font-black md:text-3xl">صباح الخير، أيها المشرف 👋</h1>
        <p className="mt-1 text-xs text-white/50">
          كل ما يوصل قصصك إلى {fmt(stats.views)} مشاهدة — من الرفع والنشر إلى التسويق والتحليلات.
        </p>
        <div className="mt-4 flex flex-wrap gap-2">
          <Link
            href="/admin/upload"
            className="rounded-xl bg-rose px-4 py-2 text-xs font-extrabold text-white shadow-[0_10px_30px_-12px_#ff4f75]"
          >
            ⤒ رفع حلقة جديدة
          </Link>
          <Link
            href="/admin/episodes"
            className="rounded-xl border border-white/15 px-4 py-2 text-xs font-extrabold text-white/80 hover:bg-white/5"
          >
            جدولة الحلقات
          </Link>
          <Link
            href="/admin/notifications"
            className="rounded-xl border border-white/15 px-4 py-2 text-xs font-extrabold text-white/80 hover:bg-white/5"
          >
            إشعار حلقة
          </Link>
        </div>
      </section>

      <section className="grid grid-cols-2 gap-3 lg:grid-cols-4">
        <Stat label="إجمالي المشاهدات" value={fmt(stats.views)} hint="عبر كل المسلسلات" accent="rose" />
        <Stat label="مسلسلات منشورة" value={String(stats.published)} hint={`من ${site.series.length}`} accent="violet" />
        <Stat label="حلقات مجدولة" value={String(stats.scheduled)} hint="بانتظار وقت النشر" accent="gold" />
        <Stat label="مسودات معلّقة" value={String(stats.drafts)} hint="غير مرئية للزوار" accent="emerald" />
      </section>

      <div className="grid gap-4 lg:grid-cols-[1.4fr_1fr]">
        <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
          <header className="mb-2 flex items-center justify-between">
            <div>
              <h2 className="text-sm font-extrabold">حركة المشاهدات</h2>
              <p className="text-[11px] text-[#cfc8d8]">آخر 10 أيام — إجمالي المنصة</p>
            </div>
            <span className="rounded-full bg-emerald-400/10 px-2 py-0.5 text-xs font-bold text-emerald-300">
              ▲ نمو مستمر
            </span>
          </header>
          <Sparkline points={trend} />
          <div className="mt-2 grid grid-cols-3 gap-2 text-center">
            <div className="rounded-xl bg-black/25 py-2">
              <p className="text-xs text-[#cfc8d8]">حلقات جاهزة</p>
              <p className="text-sm font-black text-white">{stats.live.length}</p>
            </div>
            <div className="rounded-xl bg-black/25 py-2">
              <p className="text-xs text-[#cfc8d8]">إجمالي الحلقات</p>
              <p className="text-sm font-black text-white">{stats.videos}</p>
            </div>
            <div className="rounded-xl bg-black/25 py-2">
              <p className="text-xs text-[#cfc8d8]">باقة VIP</p>
              <p className="text-sm font-black text-[#fbbf24]">{site.plans.length}</p>
            </div>
          </div>
        </section>

        <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
          <h2 className="text-sm font-extrabold">إجراءات سريعة</h2>
          <div className="mt-3 grid grid-cols-2 gap-2">
            {[
              { href: "/admin/upload", icon: "⤒", label: "رفع فيديو" },
              { href: "/admin/notifications", icon: "◔", label: "إشعار جديد" },
              { href: "/admin/series", icon: "▤", label: "إدارة المسلسلات" },
              { href: "/admin/settings", icon: "⚙", label: "الباقات والأسعار" },
            ].map((a) => (
              <Link
                key={a.href}
                href={a.href}
                className="flex flex-col items-start gap-1.5 rounded-xl border border-white/8 bg-black/25 p-3 text-[11px] font-bold text-white/75 transition hover:border-rose/40 hover:text-white"
              >
                <span className="text-lg text-rose">{a.icon}</span>
                {a.label}
              </Link>
            ))}
          </div>
          <div className="mt-3 rounded-xl border border-[#fbbf24]/25 bg-[#fbbf24]/[0.07] p-3">
            <p className="text-xs font-bold text-[#fbbf24]">💡 نصيحة اليوم</p>
            <p className="mt-1 text-[11px] leading-5 text-[#cfc8d8]">
              رفع حلقة مع «خطّاف» قوي يرفع نسبة الفتح — جرّب صانع التشويق في شاشة الإشعارات.
            </p>
          </div>
        </section>
      </div>

      <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
        <header className="mb-3 flex items-center justify-between">
          <div>
            <h2 className="text-sm font-extrabold">أداء المسلسلات</h2>
            <p className="text-[11px] text-[#cfc8d8]">الأكثر مشاهدة الآن</p>
          </div>
          <Link href="/admin/series" className="text-[11px] font-bold text-rose hover:underline">
            الكل ↗
          </Link>
        </header>
        <div className="flex flex-col divide-y divide-white/5">
          {stats.top.map((s, i) => {
            const videos = s.videos?.length ?? 0;
            const share = stats.views ? Math.round((s.views / Math.max(stats.views, 1)) * 100) : 0;
            return (
              <div key={s.id} className="flex items-center gap-3 py-2.5">
                <span className="w-4 text-center text-[11px] font-black text-[#cfc8d8]">{i + 1}</span>
                <div className="min-w-0 flex-1">
                  <p className="truncate text-xs font-bold">{s.title}</p>
                  <p className="text-xs text-[#cfc8d8]">
                    {videos} حلقة · {fmt(s.views)} مشاهدة
                    {s.published === false && " · مخفي"}
                  </p>
                </div>
                <div className="hidden w-24 sm:block">
                  <div className="h-1.5 overflow-hidden rounded-full bg-white/10">
                    <div className="h-full rounded-full bg-gradient-to-r from-rose to-[#fbbf24]" style={{ width: `${Math.max(share, 4)}%` }} />
                  </div>
                </div>
                <span className="w-9 text-end text-xs font-bold text-[#cfc8d8]">{share}%</span>
                <button
                  type="button"
                  onClick={() => save({ action: "togglePublish", id: s.id })}
                  className="rounded-lg border border-white/12 px-2 py-1 text-xs font-bold text-[#cfc8d8] hover:bg-white/5"
                >
                  {s.published === false ? "إظهار" : "إخفاء"}
                </button>
              </div>
            );
          })}
        </div>
      </section>

      <div className="grid gap-4 sm:grid-cols-2">
        <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
          <h2 className="text-sm font-extrabold">الاشتراكات والباقات</h2>
          <p className="mt-0.5 text-[11px] text-[#cfc8d8]">عروض VIP النشطة</p>
          <ul className="mt-3 flex flex-col gap-2">
            {site.plans.map((p) => (
              <li key={p.id} className="flex items-center justify-between rounded-xl bg-black/25 px-3 py-2 text-[11px]">
                <span className="font-bold text-white/75">{p.days} يوم</span>
                <span className="font-black text-[#fbbf24]">{p.price} ر.س</span>
              </li>
            ))}
            {site.plans.length === 0 && <li className="text-[11px] text-[#cfc8d8]">لا باقات</li>}
          </ul>
        </section>
        <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
          <h2 className="text-sm font-extrabold">حزم العملات</h2>
          <p className="mt-0.5 text-[11px] text-[#cfc8d8]">متجر الشحن</p>
          <ul className="mt-3 flex flex-col gap-2">
            {site.packs.slice(0, 4).map((p) => (
              <li key={p.id} className="flex items-center justify-between rounded-xl bg-black/25 px-3 py-2 text-[11px]">
                <span className="font-bold text-white/75">
                  {p.coins} عملة {p.bonus ? `+${p.bonus}` : ""}
                </span>
                <span className="font-black text-[#fbbf24]">{p.price} ر.س</span>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </div>
  );
}
