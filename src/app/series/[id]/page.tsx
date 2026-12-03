"use client";

import Link from "next/link";
import { notFound, useParams, useRouter } from "next/navigation";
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
  SparkIcon,
  CheckIcon,
} from "@/components/Icons";

export default function SeriesPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const { getSeries, series: allSeries, ready, error, refresh, plans } = useContent();
  const series = getSeries(params.id);
  const { isUnlocked, isVip, lastWatched, hydrated, coins } = useStore();

  if (!series) {
    if (!ready) {
      return (
        <div className="pb-8" aria-busy="true" aria-label="جارٍ تحميل المسلسل">
          <div className="mx-0 h-[48vh] min-h-[320px] animate-pulse rounded-b-card bg-surface-2/60 md:mx-4 md:mt-4 md:rounded-card" />
          <div className="space-y-3 px-5 pt-4">
            <div className="h-12 animate-pulse rounded-full bg-surface-2" />
            <div className="h-10 animate-pulse rounded-2xl bg-surface-2/70" />
            <div className="h-4 w-24 animate-pulse rounded-full bg-surface-2" />
            <div className="h-20 animate-pulse rounded-2xl bg-surface-2/60" />
          </div>
        </div>
      );
    }
    if (error) {
      return (
        <div className="mx-auto flex max-w-md flex-col items-center px-6 py-28 text-center">
          <h1 className="text-2xl font-extrabold text-heading">تعذّر تحميل المسلسل</h1>
          <p className="mt-2 text-sm leading-relaxed text-muted">
            لم نصل إلى بيانات المسلسل الآن. أعد المحاولة أو ارجع إلى الرئيسية.
          </p>
          <div className="mt-6 flex flex-wrap justify-center gap-2">
            <button
              type="button"
              onClick={refresh}
              className="min-h-12 rounded-full bg-rose px-6 text-sm font-extrabold text-white"
            >
              إعادة المحاولة
            </button>
            <Link
              href="/"
              className="flex min-h-12 items-center rounded-full bg-surface px-5 text-sm font-bold text-heading ring-1 ring-line"
            >
              الرئيسية
            </Link>
          </div>
        </div>
      );
    }
    notFound();
  }

  const episodes = episodesOf(series);
  const resume = hydrated ? lastWatched(series.id) : undefined;
  const startEp = resume ? resume.ep : 1;
  const vipPlan = plans.find((p) => p.best) ?? plans[0];
  const similar = allSeries.filter(
    (s) => s.id !== series.id && s.genres.some((g) => series.genres.includes(g)),
  ).slice(0, 8);

  return (
    <div className="pb-8">
      <div className="relative">
        <div
          className="relative h-[44vh] min-h-[320px] overflow-hidden rounded-b-card md:mx-4 md:mt-4 md:h-[46vh] md:rounded-card"
          style={moodStyle(series.mood)}
        >
          {series.poster ? (
            <img
              src={series.poster}
              alt={series.title}
              className="absolute inset-0 h-full w-full object-cover"
            />
          ) : null}
          <div
            className="absolute inset-0 opacity-40"
            style={{
              background:
                "repeating-linear-gradient(120deg, rgba(255,255,255,.07) 0 1px, transparent 1px 30px)",
            }}
          />
          <div className="absolute inset-0 bg-gradient-to-t from-ink via-ink/35 to-ink/10" />
          <button
            type="button"
            onClick={() => router.back()}
            className="absolute top-4 right-4 grid h-10 w-10 place-items-center rounded-full bg-black/45 text-white ring-1 ring-line backdrop-blur"
            aria-label="رجوع"
          >
            <BackIcon size={18} />
          </button>
          <span className="absolute top-4 left-4 flex items-center gap-1 rounded-full bg-black/45 px-2.5 py-1.5 text-[12px] font-bold text-gold ring-1 ring-line backdrop-blur">
            <StarIcon size={12} />
            {series.rating.toFixed(1)}
          </span>
          <div className="absolute inset-x-0 bottom-0 p-5 md:p-8">
            <div className="mb-2 flex flex-wrap items-center gap-1.5 text-[11px]">
              {series.genres.map((g) => (
                <span
                  key={g}
                  className="rounded-full bg-rose/15 px-2.5 py-1 font-bold text-rose-light ring-1 ring-rose/25"
                >
                  {g}
                </span>
              ))}
            </div>
            <h1 className="text-[34px] leading-tight font-extrabold text-heading md:text-5xl">
              {series.title}
            </h1>
            <p className="mt-1.5 max-w-lg text-[13px] leading-relaxed text-fg/75">
              {series.tagline}
            </p>
            <p className="mt-2 text-[11px] text-dim">
              {series.year} {"\u2022"} {series.status} {"\u2022"} {series.episodeCount} حلقة{" "}
              {"\u2022"} {formatViews(series.views)} مشاهدة
            </p>
          </div>
          {resume && (
            <div
              className="absolute inset-x-0 bottom-0 h-[3px] bg-white/12"
              role="progressbar"
              aria-label="تقدّم حلقة المسلسل"
              aria-valuemin={0}
              aria-valuemax={100}
              aria-valuenow={Math.round(resume.progress * 100)}
            >
              <div
                className="h-full bg-gradient-to-l from-gold to-rose"
                style={{ width: `${Math.max(Math.round(resume.progress * 100), 3)}%` }}
              />
            </div>
          )}
        </div>
      </div>

      <div className="px-5">
        <div className="mt-4 flex flex-wrap items-center gap-2">
          <Link
            href={`/watch/${series.id}/${startEp}`}
            className="flex min-h-12 flex-1 items-center justify-center gap-2 rounded-full bg-gradient-to-l from-rose to-rose-soft px-5 text-[14px] font-extrabold text-white shadow-[0_8px_24px_rgba(255,79,117,0.4)] sm:flex-none"
          >
            <PlayIcon size={16} />
            {resume ? `تابع من الحلقة ${resume.ep}` : "ابدأ من الحلقة 1"}
          </Link>
          <FavButton id={series.id} />
          <ShareButton title={series.title} />
        </div>

        <div className="mt-3 flex items-center gap-2 rounded-2xl bg-surface px-3 py-2.5 text-[11px] text-muted ring-1 ring-line">
          <CoinIcon size={15} className="text-gold" />
          رصيدك{" "}
          <span className="font-bold text-gold tabular-nums">{coins.toLocaleString("en-US")}</span>{" "}
          عملة
          {isVip && (
            <span className="ms-auto rounded-full bg-gold/15 px-2 py-0.5 font-bold text-gold">VIP</span>
          )}
        </div>

        <section className="mt-5">
          <h2 className="text-[14px] font-bold text-heading">القصة</h2>
          <p className="mt-1.5 max-w-2xl text-[13px] leading-relaxed text-muted">
            {series.synopsis}
          </p>
        </section>

        <section className="mt-4 flex flex-wrap gap-2">
          {series.tags.map((t) => (
            <Link
              key={t}
              href={`/search?q=${encodeURIComponent(t)}`}
              className="max-w-full truncate rounded-full bg-surface-2 px-3 py-1.5 text-[11px] leading-none font-semibold text-muted ring-1 ring-line"
            >
              #{t}
            </Link>
          ))}
        </section>

        <section className="mt-5">
          <h2 className="text-[14px] font-bold">طاقم العمل</h2>
          <div className="mt-2 flex flex-wrap gap-2">
            {series.cast.map((c) => (
              <span
                key={c}
                className="flex shrink-0 items-center gap-2 whitespace-nowrap rounded-full bg-surface py-1 ps-1 pe-3 text-[12px] leading-none font-semibold ring-1 ring-line"
              >
                <span className="grid h-6 w-6 shrink-0 place-items-center rounded-full bg-[#3a2430] text-[11px] font-bold text-white">
                  {c.slice(0, 1)}
                </span>
                <span className="text-white">{c}</span>
              </span>
            ))}
          </div>
        </section>

        <section
          aria-labelledby="vip-card-title"
          className="relative mt-6 overflow-hidden rounded-card bg-gradient-to-br from-[#3a2a12] via-surface to-surface p-5 ring-1 ring-gold/30"
        >
          <div className="pointer-events-none absolute -top-12 -left-10 h-36 w-36 rounded-full bg-gold/20 blur-2xl" />
          <div className="relative flex items-center justify-between">
            <span className="flex items-center gap-1.5 rounded-full bg-gold/15 px-2.5 py-1 text-[10px] font-extrabold tracking-[0.12em] text-gold ring-1 ring-gold/30">
              <SparkIcon size={12} />
              VIP
            </span>
            {isVip && (
              <span className="text-[10px] font-bold text-gold/90">عضويتك مُفعّلة</span>
            )}
          </div>
          <h2
            id="vip-card-title"
            className="relative mt-2.5 text-[19px] font-extrabold leading-snug text-heading"
          >
            {isVip
              ? `${series.episodeCount} حلقة مفتوحة لك بلا أقفال`
              : `احسم ${series.episodeCount} حلقة ببطاقة واحدة`}
          </h2>
          <p className="relative mt-1.5 text-[12px] leading-relaxed text-muted">
            {isVip
              ? "عضويتك سارية: لا أقفال ولا إعلانات بين الحلقات، وتحميل الحلقة التالية يكمل في الخلفية."
              : vipPlan
                ? `${vipPlan.price}$ لـ${vipPlan.days} يومًا: كل الحلقات مفتوحة، بلا إعلانات، مع تحميل مسبق للحلقة التالية قبل انقطاع الشبكة.`
                : "كل الحلقات مفتوحة، بلا إعلانات، مع تحميل مسبق للحلقة التالية."}
          </p>
          <Link
            href="/recharge"
            className="relative mt-4 inline-flex min-h-11 items-center gap-2 rounded-full bg-gold px-5 text-[12px] font-extrabold text-[#241505]"
          >
            {isVip ? "إدارة الاشتراك" : vipPlan ? `فعّل VIP · ${vipPlan.price}$` : "فعّل VIP"}
            <ChevronIcon size={13} dir="end" />
          </Link>
        </section>

        <section className="mt-6">
          <div className="mb-2 flex items-center justify-between">
            <h2 className="text-[14px] font-bold text-heading">الحلقات ({series.episodeCount})</h2>
            <span className="text-[11px] text-dim">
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
                  className={`relative flex aspect-square flex-col items-center justify-center rounded-xl text-sm font-bold transition ${
                    open
                      ? "bg-surface ring-1 ring-line hover:ring-rose/40"
                      : "bg-surface/50 text-muted ring-1 ring-line/60"
                  } ${resume?.ep === ep.n ? "!bg-rose/15 !ring-rose/60 text-rose-light" : ""}`}
                  title={ep.title}
                >
                  <span className="tabular-nums">{ep.n}</span>
                  <span className="mt-0.5 text-[9px] font-medium opacity-60">
                    {formatDuration(ep.duration)}
                  </span>
                  {!open && <LockIcon size={11} className="absolute top-1 left-1 text-gold/80" />}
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

      <div className="px-5">
        <Link
          href={`/watch/${series.id}/${startEp}`}
          className="mt-6 flex min-h-12 items-center justify-center gap-2 rounded-full bg-surface text-[13px] font-bold text-muted ring-1 ring-line"
        >
          الانتقال إلى المشغّل
          <ChevronIcon size={14} dir="end" />
        </Link>
      </div>
    </div>
  );
}
