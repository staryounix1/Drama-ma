"use client";

import Link from "next/link";
import { useState } from "react";
import { episodesOf } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import { useStore } from "@/lib/store";
import { Card } from "@/components/Rows";
import Poster from "@/components/Poster";
import {
  BookmarkIcon,
  ChevronIcon,
  PlayIcon,
  SparkIcon,
} from "@/components/Icons";

const TABS = [
  { key: "continue", label: "تابع المشاهدة" },
  { key: "saved", label: "المحفوظة" },
  { key: "unlocked", label: "الحلقات المفتوحة" },
] as const;

export default function LibraryPage() {
  const { history, favorites, unlocked, hydrated, isVip, vipUntil } = useStore();
  const { getSeries } = useContent();
  const [tab, setTab] = useState<(typeof TABS)[number]["key"]>("continue");

  const saved = favorites.map((id) => getSeries(id)).filter((s) => !!s);
  const unlockedItems = unlocked
    .map((key) => {
      const [id, ep] = key.split(":");
      const series = getSeries(id);
      if (!series) return null;
      return { series, ep: Number(ep) };
    })
    .filter((x): x is { series: NonNullable<ReturnType<typeof getSeries>>; ep: number } => !!x);

  return (
    <div className="pt-4">
      <div className="px-5">
        <div className="relative overflow-hidden rounded-3xl bg-gradient-to-l from-violet via-surface to-surface p-5 ring-1 ring-line">
          <div className="absolute -left-10 -top-10 h-32 w-32 rounded-full bg-rose/25 blur-3xl" />
          <span className="flex w-fit items-center gap-1 rounded-full bg-rose/15 px-2.5 py-1 text-[10px] font-bold text-rose-light ring-1 ring-rose/25">
            <SparkIcon size={11} />
            عضويتك المميزة
          </span>
          <h1 className="mt-2.5 text-[24px] font-extrabold leading-tight">مكتبتي الدرامية</h1>
          <p className="mt-1 text-[12px] leading-relaxed text-muted">
            لحظاتك الرومانسية والمشوقة محفوظة هنا.. واصلي رحلتك حيث توقفتِ
          </p>
          <div className="mt-4 grid grid-cols-2 gap-2">
            <div className="rounded-2xl bg-surface/80 p-3 ring-1 ring-line">
              <p className="text-[11px] text-dim">مسلسلاتك المتابعة</p>
              <p className="mt-0.5 text-[18px] font-extrabold">
                {hydrated ? history.length : 0}
                <span className="ms-1 text-[11px] font-medium text-dim">مسلسل</span>
              </p>
            </div>
            <div className="rounded-2xl bg-surface/80 p-3 ring-1 ring-line">
              <p className="text-[11px] text-dim">حلقاتك المحفوظة</p>
              <p className="mt-0.5 text-[18px] font-extrabold">
                {hydrated ? unlockedItems.length : 0}
                <span className="ms-1 text-[11px] font-medium text-dim">حلقة</span>
              </p>
            </div>
          </div>
        </div>
      </div>

      <div className="no-scrollbar mt-4 flex gap-2 overflow-x-auto px-5">
        {TABS.map((t) => {
          const count =
            t.key === "continue" ? history.length : t.key === "saved" ? saved.length : unlockedItems.length;
          return (
            <button
              key={t.key}
              type="button"
              onClick={() => setTab(t.key)}
              className={`flex min-h-9 shrink-0 items-center gap-1.5 rounded-full px-4 text-[12px] font-bold transition ${
                tab === t.key
                  ? "bg-gradient-to-l from-rose to-rose-soft text-white shadow-[0_0_14px_rgba(255,79,117,0.35)]"
                  : "bg-surface-2/70 text-muted ring-1 ring-line"
              }`}
            >
              {t.label}
              <span
                className={`rounded-full px-1.5 text-[10px] tabular-nums ${
                  tab === t.key ? "bg-black/20 text-white" : "bg-white/8 text-dim"
                }`}
              >
                {count}
              </span>
            </button>
          );
        })}
      </div>

      {tab === "continue" && (
        <div className="mt-4 space-y-2.5 px-5 pb-6">
          {!hydrated || history.length === 0 ? (
            <Empty
              title="لم تبدأ أي مسلسل بعد"
              text="افتح أول حلقة وستعودين هنا لتكمل من حيث توقفتِ."
            />
          ) : (
            history.map((h) => {
              const series = getSeries(h.id);
              if (!series) return null;
              const eps = episodesOf(series);
              const ep = eps.find((e) => e.n === h.ep) ?? eps[0];
              const pct = Math.round(h.progress * 100);
              return (
                <Link
                  key={h.id}
                  href={`/watch/${series.id}/${h.ep}`}
                  className="flex items-center gap-3 rounded-2xl bg-surface p-2.5 ring-1 ring-line"
                >
                  <div className="w-[68px] shrink-0">
                    <Poster series={series} className="aspect-[3/4] w-full" />
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-[14px] font-bold">{series.title}</p>
                    <p className="truncate text-[11px] text-dim">
                      {ep.title} {"\u2022"} {pct >= 97 ? "مكتمل" : `توقفت عند ${pct}%`}
                    </p>
                    <div className="mt-2 h-1 overflow-hidden rounded-full bg-white/12">
                      <div
                        className="h-full rounded-full bg-gradient-to-l from-gold to-rose"
                        style={{ width: `${Math.max(4, pct)}%` }}
                      />
                    </div>
                    <span className="mt-2 inline-flex items-center gap-1 rounded-full bg-rose/15 px-2.5 py-1 text-[10px] font-bold text-rose-light">
                      <PlayIcon size={10} />
                      متابعة التشغيل
                    </span>
                  </div>
                  <ChevronIcon size={15} dir="end" className="text-dim" />
                </Link>
              );
            })
          )}
        </div>
      )}

      {tab === "saved" && (
        <div className="mt-4 px-5 pb-6">
          {!hydrated || saved.length === 0 ? (
            <Empty title="قائمتك فارغة" text="اضغط على القلب في المشغّل أو «أضف لقائمتي» في صفحة المسلسل." />
          ) : (
            <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 md:grid-cols-4">
              {saved.map((s) => (
                <Card key={s!.id} series={s!} width="w-full" />
              ))}
            </div>
          )}
        </div>
      )}

      {tab === "unlocked" && (
        <div className="mt-4 px-5 pb-6">
          {isVip && (
            <div className="mb-3 flex items-center gap-2 rounded-2xl bg-gold/10 px-3 py-2 text-[11px] font-bold text-gold ring-1 ring-gold/20">
              <SparkIcon size={14} />
              VIP مُفعّل حتى {new Date(vipUntil).toLocaleDateString("ar-EG")} — كل الحلقات مفتوحة
            </div>
          )}
          {!hydrated || unlockedItems.length === 0 ? (
            <Empty title="لا حلقات مفتوحة بعد" text="كل حلقة تفتحها بالعملات أو بالإعلان تظهر هنا." />
          ) : (
            <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
              {unlockedItems.reverse().map((item) => (
                <Link
                  key={`${item.series.id}:${item.ep}`}
                  href={`/watch/${item.series.id}/${item.ep}`}
                  className="flex items-center gap-2 rounded-2xl bg-surface p-2.5 ring-1 ring-line"
                >
                  <span className="grid h-9 w-9 place-items-center rounded-lg bg-rose/15 text-[11px] font-extrabold text-rose-light">
                    {item.ep}
                  </span>
                  <span className="min-w-0">
                    <span className="block truncate text-[12px] font-bold">{item.series.title}</span>
                    <span className="block truncate text-[10px] text-dim">فُتحت بعملات أو إعلان</span>
                  </span>
                </Link>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}

function Empty({ title, text }: { title: string; text: string }) {
  return (
    <div className="mt-8 rounded-3xl border border-dashed border-line bg-surface/60 px-5 py-10 text-center">
      <span className="mx-auto grid h-12 w-12 place-items-center rounded-full bg-surface-2 text-dim">
        <BookmarkIcon size={20} />
      </span>
      <p className="mt-3 text-[14px] font-bold">{title}</p>
      <p className="mx-auto mt-1 max-w-xs text-[12px] leading-relaxed text-muted">{text}</p>
      <Link
        href="/explore"
        className="mt-4 inline-flex min-h-10 items-center gap-1.5 rounded-full bg-gradient-to-l from-rose to-rose-soft px-4 text-[12px] font-extrabold text-white"
      >
        استكشف المسلسلات
        <ChevronIcon size={13} dir="end" />
      </Link>
    </div>
  );
}
