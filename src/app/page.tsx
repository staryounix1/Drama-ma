"use client";

import Link from "next/link";
import { GENRES, formatViews } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import { moodStyle } from "@/components/Poster";
import { SectionHead, SeriesRail, Card } from "@/components/Rows";
import ContinueRail from "@/components/ContinueRail";
import { FavButton } from "@/components/Actions";
import { PlayIcon, StarIcon, SparkIcon, FireIcon, CoinIcon } from "@/components/Icons";

export default function HomePage() {
  const { series, seriesByGenre, settings } = useContent();
  const featured = series.find((s) => s.id === settings.featuredId) ?? series[0];
  const trending = [...series].sort((a, b) => b.views - a.views).slice(0, 8);
  const airing = series.filter((s) => s.status === "يُعرض");
  const fresh = [...series].sort((a, b) => b.year - a.year).slice(0, 8);

  if (!featured) {
    return (
      <div className="mx-auto max-w-md px-4 py-24 text-center">
        <p className="text-lg font-bold">لا يوجد محتوى منشور بعد</p>
        <p className="mt-2 text-sm text-white/60">
          أضف مسلسلًا من لوحة التحكم ليظهر هنا.
        </p>
        <Link href="/admin" className="mt-6 inline-block rounded-xl bg-rose px-4 py-2 font-bold">
          لوحة التحكم
        </Link>
      </div>
    );
  }

  return (
    <div className="pb-6">
      <section className="relative overflow-hidden">
        <div className="relative mx-0 h-[68vh] min-h-[420px] max-h-[560px] overflow-hidden md:mx-4 md:mt-4 md:rounded-3xl" style={moodStyle(featured.mood)}>
          <div
            className="absolute inset-0 opacity-50"
            style={{
              background:
                "repeating-linear-gradient(120deg, rgba(255,255,255,.07) 0 1px, transparent 1px 34px)",
            }}
          />
          <div className="absolute inset-0 bg-gradient-to-t from-ink via-ink/45 to-transparent" />

          <div className="absolute inset-x-0 top-0 flex items-center justify-between p-4">
            <span className="flex items-center gap-1 rounded-full bg-black/40 px-2.5 py-1 text-[11px] font-bold text-white backdrop-blur">
              <FireIcon size={13} className="text-rose" />
              الأكثر مشاهدة هذا الأسبوع
            </span>
            <Link
              href={`/series/${featured.id}`}
              className="rounded-full bg-black/40 px-2.5 py-1 text-[11px] font-bold text-white/80 backdrop-blur"
            >
              التفاصيل
            </Link>
          </div>

          <div className="absolute inset-x-0 bottom-0 p-5 md:p-8">
            <div className="mb-2 flex flex-wrap items-center gap-2 text-[11px]">
              {featured.genres.map((g) => (
                <span key={g} className="rounded-md bg-white/12 px-2 py-0.5 font-bold text-white/85">
                  {g}
                </span>
              ))}
              <span className="flex items-center gap-1 font-bold text-gold">
                <StarIcon size={12} /> {featured.rating.toFixed(1)}
              </span>
            </div>

            <h1 className="max-w-xl text-4xl leading-tight font-black md:text-5xl">
              {featured.title}
            </h1>
            <p className="mt-2 max-w-lg text-sm leading-relaxed text-white/80 md:text-base">
              {featured.tagline}
            </p>
            <p className="mt-2 text-[11px] text-white/55">
              {featured.episodeCount} حلقة • {featured.status} • {formatViews(featured.views)} مشاهدة • حلقة بدقيقة
            </p>

            <div className="mt-4 flex flex-wrap items-center gap-2">
              <Link
                href={`/watch/${featured.id}/1`}
                className="flex items-center gap-2 rounded-xl bg-white px-5 py-3 text-sm font-extrabold text-black shadow-lg shadow-black/30"
              >
                <PlayIcon size={16} />
                ابدأ المشاهدة
              </Link>
              <FavButton id={featured.id} />
              <Link
                href="/recharge"
                className="flex items-center gap-1.5 rounded-xl border border-white/12 bg-white/8 px-3.5 py-2.5 text-xs font-bold text-white"
              >
                <CoinIcon size={16} />
                500 عملة مجانًا
              </Link>
            </div>
          </div>
        </div>
      </section>

      <div className="mt-5 space-y-8">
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

        {["رومانسي", "انتقام", "غموض", "خيال"].map((g) => (
          <section key={g}>
            <SectionHead title={g} subtitle={`أفضل ما في ${g}`} href={`/explore?g=${encodeURIComponent(g)}`} />
            <SeriesRail series={seriesByGenre(g)} />
          </section>
        ))}

        <section className="px-4">
          <div className="rounded-2xl border border-white/8 bg-gradient-to-l from-violet/20 via-surface to-surface p-5">
            <div className="flex items-center gap-2 text-xs font-bold text-violet">
              <SparkIcon size={15} />
              مقترح لك
            </div>
            <h2 className="mt-2 text-2xl font-black leading-snug">
              ابدأ بـ 5 حلقات مجانية
              <br />
              ثم افتح الباقي بالعملات
            </h2>
            <p className="mt-2 text-xs leading-relaxed text-muted">
              كل مسلسل يفتح لك أول خمس حلقات بلا مقابل. بعدها تفتح الحلقة بعملات، أو تشاهد
              إعلانًا قصيرًا لتفتح حلقة واحدة، أو تفعّل VIP وتبقى كل الحلقات مفتوحة.
            </p>
            <Link
              href="/recharge"
              className="mt-4 inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-l from-rose to-violet px-4 py-2.5 text-xs font-extrabold text-white"
            >
              <CoinIcon size={16} />
              عرض الباقات
            </Link>
          </div>
        </section>

        <section>
          <SectionHead title="أُضيف حديثًا" subtitle="أحدث المسلسلات على مشهد" href="/explore" />
          <div className="grid grid-cols-2 gap-3 px-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5">
            {fresh.slice(0, 5).map((s) => (
              <Card key={s.id} series={s} width="w-full" />
            ))}
          </div>
        </section>

        <section className="px-4">
          <div className="rounded-2xl border border-white/6 bg-surface/70 p-4">
            <h3 className="text-sm font-extrabold">تصفّح حسب النوع</h3>
            <div className="mt-3 flex flex-wrap gap-2">
              {GENRES.map((g) => (
                <Link
                  key={g}
                  href={`/search?q=${encodeURIComponent(g)}`}
                  className="rounded-full border border-white/10 bg-white/5 px-3 py-1.5 text-xs font-bold text-muted hover:text-white"
                >
                  {g}
                </Link>
              ))}
            </div>
          </div>
        </section>

        <footer className="px-4 pb-2 text-center text-[11px] leading-relaxed text-muted/70">
          مشهد — منصة دراما قصيرة عمودية. كل المسلسلات والأسماء هنا محتوى أصلي مكتوب لهذا المشروع،
          ومقاطع الفيديو يمكن استبدالها بروابط مباشرة من لوحة التحكم.
        </footer>
      </div>
    </div>
  );
}
