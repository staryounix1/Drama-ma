"use client";

import Link from "next/link";
import { GENRES, episodesOf, formatViews } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import { useStore } from "@/lib/store";
import { moodStyle } from "@/components/Poster";
import { SectionHead, SeriesRail, Card } from "@/components/Rows";
import ContinueRail from "@/components/ContinueRail";
import { FavButton } from "@/components/Actions";
import { PlayIcon, StarIcon, SparkIcon, CoinIcon } from "@/components/Icons";

function HomeSkeleton() {
  return (
    <div className="pb-8" aria-busy="true" aria-label="جارٍ تحميل المحتوى">
      <div className="mx-0 mt-0 h-[calc(100dvh-5rem)] min-h-[560px] max-h-[820px] animate-pulse rounded-b-card bg-surface-2/60 md:mx-4 md:mt-4 md:rounded-card" />
      <div className="mt-6 space-y-7 px-5">
        {[0, 1].map((row) => (
          <div key={row}>
            <div className="h-4 w-36 animate-pulse rounded-full bg-surface-2" />
            <div className="mt-3 flex gap-3 overflow-hidden">
              {[0, 1, 2].map((i) => (
                <div
                  key={i}
                  className="h-40 w-[124px] shrink-0 animate-pulse rounded-card bg-surface-2/70"
                />
              ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default function HomePage() {
  const { series, seriesByGenre, settings, ready, error, refresh } = useContent();
  const { history, hydrated } = useStore();
  const featured = series.find((s) => s.id === settings.featuredId) ?? series[0];
  const trending = [...series].sort((a, b) => b.views - a.views).slice(0, 8);
  const airing = series.filter((s) => s.status === "يُعرض");
  const fresh = [...series].sort((a, b) => b.year - a.year).slice(0, 8);

  if (error) {
    return (
      <div className="mx-auto flex max-w-md flex-col items-center px-6 py-28 text-center">
        <span className="grid h-14 w-14 place-items-center rounded-full bg-rose/15 text-2xl font-black text-rose ring-1 ring-rose/30">
          !
        </span>
        <h1 className="mt-5 text-2xl font-extrabold text-heading">تعذّر تحميل المحتوى</h1>
        <p className="mt-2 text-sm leading-relaxed text-muted">
          لم نصل إلى كتالوج مشهد الآن. تحقق من اتصالك ثم أعد المحاولة.
        </p>
        <button
          type="button"
          onClick={refresh}
          className="mt-6 min-h-12 rounded-full bg-rose px-6 text-sm font-extrabold text-white"
        >
          إعادة المحاولة
        </button>
      </div>
    );
  }

  if (!ready) return <HomeSkeleton />;

  if (!featured) {
    return (
      <div className="mx-auto max-w-md px-4 py-24 text-center">
        <p className="text-lg font-bold text-heading">لا يوجد محتوى منشور بعد</p>
        <p className="mt-2 text-sm leading-relaxed text-muted">
          أضف مسلسلًا من لوحة التحكم ليظهر هنا.
        </p>
        <Link
          href="/admin"
          className="mt-6 inline-flex min-h-12 items-center rounded-full bg-rose px-5 text-sm font-bold text-white"
        >
          لوحة التحكم
        </Link>
      </div>
    );
  }

  const last = hydrated ? history.find((h) => h.id === featured.id) : undefined;
  const resumeEp = last ? episodesOf(featured).find((e) => e.n === last.ep) : undefined;
  const resumePct = last
    ? Math.min(100, Math.max(0, Math.round(last.progress * 100)))
    : 0;
  const resumeEpNo = last?.ep ?? 1;
  const ctaLabel = last ? `أكمل الحلقة ${last.ep}` : "ابدأ الحلقة 1";
  const nextLabel = last && last.ep < featured.episodeCount ? last.ep + 1 : 1;

  return (
    <div className="pb-6">
      <section className="relative overflow-hidden">
        <div
          className="relative mx-0 h-[calc(100dvh-5rem)] min-h-[560px] max-h-[820px] overflow-hidden rounded-b-card md:mx-4 md:mt-4 md:rounded-card"
          style={moodStyle(featured.mood)}
        >
          <div
            className="absolute inset-0 opacity-35"
            style={{
              background:
                "repeating-linear-gradient(120deg, rgba(255,255,255,.06) 0 1px, transparent 1px 34px)",
            }}
          />
          <div className="absolute inset-0 bg-gradient-to-t from-ink via-ink/55 to-ink/10" />
          <div className="absolute inset-0 bg-gradient-to-l from-violet/40 via-transparent to-ink/30" />

          <div className="absolute inset-x-0 top-0 flex items-center justify-between p-5">
            <span className="flex items-center gap-2 rounded-full bg-black/45 px-3.5 py-1.5 text-[11px] font-bold text-heading ring-1 ring-line backdrop-blur">
              <span className="h-1.5 w-1.5 rounded-full bg-rose shadow-[0_0_8px_#ff4f75]" />
              مشهد دراما · أندرويد
            </span>
            <span className="flex items-center gap-1 rounded-full bg-black/45 px-2.5 py-1.5 text-[12px] font-bold text-gold ring-1 ring-line backdrop-blur">
              <StarIcon size={12} />
              {featured.rating.toFixed(1)}
            </span>
          </div>

          <div className="absolute inset-x-0 bottom-0 px-5 pb-24 md:px-9 md:pb-12">
            <p className="text-[10px] font-bold tracking-[0.28em] text-rose-light">
              دراما قصيرة عمودية
            </p>
            <h1 className="mt-2 max-w-2xl text-[38px] font-extrabold leading-[1.12] tracking-tight text-heading md:text-[62px]">
              حلقتك القادمة على بُعد لمسة
            </h1>
            <p className="mt-3 max-w-lg text-[13px] leading-relaxed text-fg/75 md:text-[15px]">
              {last
                ? `تابع «${featured.title}» من الحلقة ${last.ep} حيث توقفت، ونحمّل الحلقة ${nextLabel} في الخلفية قبل أن تنقطع الشبكة.`
                : `«${featured.title}»: ${featured.episodeCount} حلقة قصيرة تبدأ من الحلقة الأولى، ونحمّل الحلقة التالية في الخلفية قبل أن تنقطع الشبكة.`}
            </p>

            {last ? (
              <div className="mt-4 max-w-lg">
                <div className="flex items-center justify-between gap-3 text-[11px] font-semibold text-muted">
                  <span className="truncate">
                    {featured.title} · {resumeEp?.title ?? `الحلقة ${last.ep}`}
                  </span>
                  <span className="shrink-0 tabular-nums text-rose-light">{resumePct}%</span>
                </div>
                <div className="mt-2 h-1 overflow-hidden rounded-full bg-white/15">
                  <div
                    className="h-full rounded-full bg-gradient-to-l from-gold to-rose"
                    style={{ width: `${Math.max(resumePct, 3)}%` }}
                  />
                </div>
              </div>
            ) : (
              <div className="mt-4 flex flex-wrap items-center gap-2 text-[11px]">
                {featured.genres.slice(0, 2).map((g) => (
                  <span
                    key={g}
                    className="rounded-full bg-rose/15 px-2.5 py-1 font-bold text-rose-light ring-1 ring-rose/25"
                  >
                    {g}
                  </span>
                ))}
                <span className="rounded-full bg-white/8 px-2.5 py-1 font-medium text-muted">
                  {featured.freeEpisodes} حلقات مجانية
                </span>
              </div>
            )}

            <div className="mt-5 flex flex-wrap items-center gap-2.5">
              <Link
                href={`/watch/${featured.id}/${resumeEpNo}`}
                className="flex min-h-12 items-center gap-2 rounded-full bg-gradient-to-l from-rose to-rose-soft px-6 text-[14px] font-extrabold text-white shadow-[0_8px_28px_rgba(255,79,117,0.45)]"
              >
                <PlayIcon size={16} />
                {ctaLabel}
              </Link>
              <Link
                href={`/series/${featured.id}`}
                className="flex min-h-12 items-center rounded-full bg-white/8 px-5 text-[13px] font-bold text-heading ring-1 ring-line backdrop-blur transition hover:bg-white/12"
              >
                تفاصيل المسلسل
              </Link>
              <FavButton id={featured.id} />
            </div>

            <p className="mt-4 text-[11px] text-dim">
              {featured.episodeCount} حلقة · {featured.status} ·{" "}
              {formatViews(featured.views)} مشاهدة
            </p>
          </div>

          {last && (
            <div
              className="absolute inset-x-0 bottom-0 h-[3px] bg-white/12"
              role="progressbar"
              aria-label="تقدّم حلقة المسلسل"
              aria-valuemin={0}
              aria-valuemax={100}
              aria-valuenow={resumePct}
            >
              <div
                className="h-full bg-gradient-to-l from-gold to-rose"
                style={{ width: `${Math.max(resumePct, 3)}%` }}
              />
            </div>
          )}
        </div>
      </section>

      <div className="no-scrollbar mt-4 flex gap-2 overflow-x-auto px-5 pb-1">
        <Link
          href="/explore"
          className="shrink-0 rounded-full bg-rose px-4 py-1.5 text-[12px] font-extrabold text-[#2b0711] shadow-[0_0_16px_rgba(255,79,117,0.35)]"
        >
          الكل
        </Link>
        {GENRES.slice(0, 7).map((g) => (
          <Link
            key={g}
            href={`/explore?g=${encodeURIComponent(g)}`}
            className="shrink-0 rounded-full bg-surface-2/70 px-4 py-1.5 text-[12px] font-semibold text-muted ring-1 ring-line transition hover:text-heading"
          >
            {g}
          </Link>
        ))}
      </div>

      <div className="mt-6 space-y-8">
        <div>
          <SectionHead title="تابع المشاهدة" subtitle="من حيث توقفت تمامًا" href="/library" />
          <ContinueRail />
        </div>

        <section>
          <SectionHead title="يُعرض الآن" subtitle="حلقات جديدة كل أسبوع" href="/explore" />
          <SeriesRail series={airing} />
        </section>

        <section>
          <SectionHead title="الأكثر مشاهدة اليوم" subtitle="ترتيب يتحدث كل ساعة" href="/explore" />
          <SeriesRail series={trending} rank />
        </section>

        <section className="px-5">
          <div className="relative overflow-hidden rounded-card bg-gradient-to-l from-violet via-surface to-surface p-5 ring-1 ring-line">
            <div className="absolute -left-8 -top-8 h-28 w-28 rounded-full bg-rose/25 blur-2xl" />
            <div className="flex items-center gap-1.5 text-[11px] font-bold text-rose-light">
              <SparkIcon size={14} />
              عضوية مشهد الملكية
            </div>
            <h2 className="mt-2 text-[22px] font-extrabold leading-snug text-heading">
              شاهد بلا حدود أو فواصل
            </h2>
            <p className="mt-1.5 text-[12px] leading-relaxed text-muted">
              5 حلقات مجانية لكل مسلسل، ثم افتح الحلقات بالعملات أو تفعّل VIP لتبقى كل الحلقات
              مفتوحة.
            </p>
            <Link
              href="/recharge"
              className="mt-4 inline-flex min-h-11 items-center gap-1.5 rounded-full bg-gradient-to-l from-rose to-rose-soft px-5 text-[12px] font-extrabold text-white"
            >
              <CoinIcon size={15} />
              عرض الباقات
            </Link>
          </div>
        </section>

        {["رومانسي", "انتقام", "غموض"].map((g) => (
          <section key={g}>
            <SectionHead
              title={g}
              subtitle={`أفضل ما في ${g}`}
              href={`/explore?g=${encodeURIComponent(g)}`}
            />
            <SeriesRail series={seriesByGenre(g)} />
          </section>
        ))}

        <section>
          <SectionHead title="أُضيف حديثًا" subtitle="أحدث المسلسلات على مشهد" href="/explore" />
          <div className="grid grid-cols-2 gap-3 px-5 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5">
            {fresh.slice(0, 5).map((s) => (
              <Card key={s.id} series={s} width="w-full" />
            ))}
          </div>
        </section>

        <section className="px-5">
          <div className="rounded-card bg-surface/70 p-4 ring-1 ring-line">
            <h3 className="text-[14px] font-bold text-heading">تصفّح حسب النوع</h3>
            <div className="mt-3 flex flex-wrap gap-2">
              {GENRES.map((g) => (
                <Link
                  key={g}
                  href={`/search?q=${encodeURIComponent(g)}`}
                  className="rounded-full bg-surface-2 px-3 py-1.5 text-[12px] font-semibold text-muted ring-1 ring-line hover:text-heading"
                >
                  {g}
                </Link>
              ))}
            </div>
          </div>
        </section>

        <footer className="px-5 pb-2 text-center text-[11px] leading-relaxed text-dim">
          مشهد — منصة دراما قصيرة عمودية. كل المسلسلات والأسماء هنا محتوى أصلي مكتوب لهذا
          المشروع، ومقاطع الفيديو يمكن استبدالها بروابط مباشرة من لوحة التحكم.
        </footer>
      </div>
    </div>
  );
}
