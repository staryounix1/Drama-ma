"use client";

import Link from "next/link";
import { notFound, useParams, useRouter } from "next/navigation";
import { useState } from "react";
import { episodesOf, formatDuration, formatViews } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import { useStore } from "@/lib/store";
import { moodStyle } from "@/components/Poster";
import { SeriesRail, SectionHead } from "@/components/Rows";
import { FavButton, ShareButton } from "@/components/Actions";
import {
  BackIcon,
  ChevronIcon,
  CoinIcon,
  LockIcon,
  PlayIcon,
  StarIcon,
  CheckIcon,
} from "@/components/Icons";

export default function SeriesPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const { getSeries, series: allSeries, ready } = useContent();
  const series = getSeries(params.id);
  const { isUnlocked, isVip, lastWatched, hydrated, coins } = useStore();
  const [expanded, setExpanded] = useState(false);

  if (!series) {
    if (!ready) {
      return <div className="px-4 py-24 text-center text-sm text-muted">جارٍ التحميل…</div>;
    }
    notFound();
  }

  const episodes = episodesOf(series);
  const resume = hydrated ? lastWatched(series.id) : undefined;
  const startEp = resume ? resume.ep : 1;
  const similar = allSeries.filter(
    (s) => s.id !== series.id && s.genres.some((g) => series.genres.includes(g)),
  ).slice(0, 8);

  return (
    <div className="pb-8">
      <div className="relative">
        <div className="relative h-[46vh] min-h-[300px] overflow-hidden md:mx-4 md:mt-4 md:rounded-3xl" style={moodStyle(series.mood)}>
          <div
            className="absolute inset-0 opacity-40"
            style={{
              background:
                "repeating-linear-gradient(120deg, rgba(255,255,255,.07) 0 1px, transparent 1px 30px)",
            }}
          />
          <div className="absolute inset-0 bg-gradient-to-t from-ink via-ink/30 to-black/20" />
          <button
            type="button"
            onClick={() => router.back()}
            className="absolute top-4 right-4 grid h-9 w-9 place-items-center rounded-full bg-black/45 text-white backdrop-blur"
            aria-label="رجوع"
          >
            <BackIcon size={18} />
          </button>
          <div className="absolute inset-x-0 bottom-0 p-5">
            <div className="mb-2 flex flex-wrap items-center gap-2 text-[11px]">
              {series.genres.map((g) => (
                <span key={g} className="rounded-md bg-white/12 px-2 py-0.5 font-bold text-white/85">
                  {g}
                </span>
              ))}
              <span className="flex items-center gap-1 font-bold text-gold">
                <StarIcon size={12} /> {series.rating.toFixed(1)}
              </span>
            </div>
            <h1 className="text-3xl leading-tight font-black md:text-4xl">{series.title}</h1>
            <p className="mt-1.5 text-sm text-white/75">{series.tagline}</p>
            <p className="mt-2 text-[11px] text-white/50">
              {series.year} • {series.status} • {series.episodeCount} حلقة •{" "}
              {formatViews(series.views)} مشاهدة
            </p>
          </div>
        </div>
      </div>

      <div className="px-4">
        <div className="mt-4 flex flex-wrap items-center gap-2">
          <Link
            href={`/watch/${series.id}/${startEp}`}
            className="flex flex-1 items-center justify-center gap-2 rounded-xl bg-white px-5 py-3 text-sm font-extrabold text-black sm:flex-none"
          >
            <PlayIcon size={16} />
            {resume ? `تابع من الحلقة ${resume.ep}` : "ابدأ من الحلقة 1"}
          </Link>
          <FavButton id={series.id} />
          <ShareButton title={series.title} />
        </div>

        <div className="mt-3 flex items-center gap-2 rounded-xl border border-white/8 bg-surface px-3 py-2 text-[11px] text-muted">
          <CoinIcon size={15} />
          رصيدك <span className="font-bold text-gold tabular-nums">{coins.toLocaleString("en-US")}</span> عملة
          {isVip && <span className="ms-auto rounded-md bg-gold/15 px-2 py-0.5 font-bold text-gold">VIP</span>}
        </div>

        <section className="mt-5">
          <h2 className="text-sm font-extrabold">القصة</h2>
          <p className={`mt-1.5 text-sm leading-relaxed text-muted ${expanded ? "" : "line-clamp-3"}`}>
            {series.synopsis}
          </p>
          <button
            type="button"
            onClick={() => setExpanded((v) => !v)}
            className="mt-1 text-xs font-bold text-rose"
          >
            {expanded ? "أقل" : "المزيد"}
          </button>
        </section>

        <section className="mt-4 flex flex-wrap gap-2">
          {series.tags.map((t) => (
            <Link
              key={t}
              href={`/search?q=${encodeURIComponent(t)}`}
              className="rounded-full border border-white/10 bg-white/5 px-3 py-1 text-[11px] font-bold text-muted"
            >
              #{t}
            </Link>
          ))}
        </section>

        <section className="mt-5">
          <h2 className="text-sm font-extrabold">طاقم العمل</h2>
          <div className="mt-2 flex flex-wrap gap-2">
            {series.cast.map((c) => (
              <span
                key={c}
                className="flex items-center gap-2 rounded-full border border-white/8 bg-surface py-1 ps-1 pe-3 text-xs font-bold text-white/85"
              >
                <span className="grid h-6 w-6 place-items-center rounded-full bg-gradient-to-br from-[#b3123a] to-[#5b2ecc] text-[11px] font-bold text-white">
                  {c.slice(0, 1)}
                </span>
                {c}
              </span>
            ))}
          </div>
        </section>

        <section className="mt-6">
          <div className="mb-2 flex items-center justify-between">
            <h2 className="text-sm font-extrabold">الحلقات ({series.episodeCount})</h2>
            <span className="text-[11px] text-muted">
              أول {series.freeEpisodes} حلقات مجانية
            </span>
          </div>
          <div className="grid grid-cols-5 gap-2 sm:grid-cols-8 md:grid-cols-10">
            {episodes.map((ep) => {
              const open = isVip || isUnlocked(series.id, ep.n, series.freeEpisodes);
              return (
                <Link
                  key={ep.n}
                  href={`/watch/${series.id}/${ep.n}`}
                  className={`relative flex aspect-square flex-col items-center justify-center rounded-xl border text-sm font-extrabold transition ${
                    open
                      ? "border-white/10 bg-surface hover:border-white/25"
                      : "border-white/6 bg-surface/50 text-muted"
                  } ${resume?.ep === ep.n ? "border-rose/70 bg-rose/10" : ""}`}
                  title={ep.title}
                >
                  {ep.n}
                  <span className="mt-0.5 text-[9px] font-medium opacity-60">
                    {formatDuration(ep.duration)}
                  </span>
                  {!open && (
                    <LockIcon
                      size={11}
                      className="absolute top-1 left-1 text-gold/80"
                    />
                  )}
                  {resume?.ep === ep.n && (
                    <CheckIcon size={10} className="absolute top-1 left-1 text-rose" />
                  )}
                </Link>
              );
            })}
          </div>
        </section>
      </div>

      {similar.length > 0 && (
        <section className="mt-8">
          <SectionHead title="يشبه هذا المسلسل" />
          <SeriesRail series={similar} />
        </section>
      )}

      <div className="px-4">
        <Link
          href={`/watch/${series.id}/${startEp}`}
          className="mt-6 flex items-center justify-center gap-2 rounded-xl border border-white/10 bg-surface py-3 text-sm font-bold text-muted"
        >
          الانتقال إلى المشغّل
          <ChevronIcon size={14} dir="end" />
        </Link>
      </div>
    </div>
  );
}
