"use client";

import Link from "next/link";
import { useState } from "react";
import { episodesOf } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import { useStore } from "@/lib/store";
import { Card } from "@/components/Rows";
import { moodStyle } from "@/components/Poster";
import { BookmarkIcon, ChevronIcon, CoinIcon, PlayIcon, SparkIcon } from "@/components/Icons";

const TABS = [
  { key: "continue", label: "تابع المشاهدة" },
  { key: "saved", label: "المحفوظة" },
  { key: "unlocked", label: "الحلقات المفتوحة" },
] as const;

export default function LibraryPage() {
  const { history, favorites, unlocked, hydrated, coins, isVip, vipUntil } = useStore();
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
    <div className="px-4 pt-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-black">مكتبتي</h1>
        <Link
          href="/recharge"
          className="flex items-center gap-1.5 rounded-full border border-white/10 bg-white/5 px-3 py-1.5 text-[11px] font-bold text-gold"
        >
          <CoinIcon size={14} />
          {hydrated ? coins.toLocaleString("en-US") : "—"}
        </Link>
      </div>

      <div className="mt-4 flex gap-1 rounded-xl border border-white/8 bg-white/5 p-1 text-[11px] font-bold">
        {TABS.map((t) => (
          <button
            key={t.key}
            type="button"
            onClick={() => setTab(t.key)}
            className={`flex-1 rounded-lg px-2 py-2 transition ${
              tab === t.key ? "bg-white/15 text-white" : "text-muted"
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === "continue" && (
        <div className="mt-4 space-y-2 pb-6">
          {!hydrated || history.length === 0 ? (
            <Empty
              title="لم تبدأ أي مسلسل بعد"
              text="افتح أول حلقة وستعود هنا لتكمل من حيث توقفت."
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
                  className="flex items-center gap-3 overflow-hidden rounded-2xl border border-white/8 p-3"
                  style={moodStyle(series.mood)}
                >
                  <span className="grid h-12 w-12 shrink-0 place-items-center rounded-full bg-black/35 text-white backdrop-blur">
                    <PlayIcon size={18} />
                  </span>
                  <span className="min-w-0 flex-1">
                    <span className="block truncate text-sm font-extrabold">{series.title}</span>
                    <span className="block truncate text-[11px] text-white/70">
                      {ep.title} • {pct >= 97 ? "انتهت" : `توقفت عند ${pct}%`}
                    </span>
                    <span className="mt-1.5 block h-1 overflow-hidden rounded-full bg-white/20">
                      <span className="block h-full rounded-full bg-rose" style={{ width: `${Math.max(3, pct)}%` }} />
                    </span>
                  </span>
                  <ChevronIcon size={16} dir="end" className="text-white/60" />
                </Link>
              );
            })
          )}
        </div>
      )}

      {tab === "saved" && (
        <div className="mt-4 pb-6">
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
        <div className="mt-4 pb-6">
          {isVip && (
            <div className="mb-3 flex items-center gap-2 rounded-xl border border-gold/20 bg-gold/8 px-3 py-2 text-[11px] font-bold text-gold">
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
                  className="flex items-center gap-2 rounded-xl border border-white/8 bg-surface p-2.5"
                >
                  <span className="grid h-9 w-9 place-items-center rounded-lg bg-white/8 text-[11px] font-extrabold">
                    {item.ep}
                  </span>
                  <span className="min-w-0">
                    <span className="block truncate text-xs font-bold">{item.series.title}</span>
                    <span className="block truncate text-[10px] text-muted">
                      فُتحت بعملات أو إعلان
                    </span>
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
    <div className="mt-8 rounded-2xl border border-dashed border-white/10 bg-surface/60 px-5 py-10 text-center">
      <span className="mx-auto grid h-12 w-12 place-items-center rounded-full bg-white/6 text-muted">
        <BookmarkIcon size={20} />
      </span>
      <p className="mt-3 text-sm font-extrabold">{title}</p>
      <p className="mx-auto mt-1 max-w-xs text-xs leading-relaxed text-muted">{text}</p>
      <Link
        href="/explore"
        className="mt-4 inline-flex items-center gap-1.5 rounded-xl bg-white px-4 py-2 text-xs font-extrabold text-black"
      >
        استكشف المسلسلات
        <ChevronIcon size={13} dir="end" />
      </Link>
    </div>
  );
}
