"use client";

import { Suspense, useMemo, useState } from "react";
import { useSearchParams } from "next/navigation";
import Link from "next/link";
import { GENRES } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import { Card } from "@/components/Rows";
import { SearchIcon, FireIcon } from "@/components/Icons";

function ExploreInner() {
  const params = useSearchParams();
  const initialGenre = params.get("g") ?? "الكل";
  const [genre, setGenre] = useState(initialGenre);
  const [sort, setSort] = useState<"views" | "new" | "rating">("views");
  const { series } = useContent();

  const genres = useMemo(
    () => Array.from(new Set([...GENRES, ...series.flatMap((s) => s.genres)])),
    [series],
  );

  const list = useMemo(() => {
    const base = genre === "الكل" ? series : series.filter((s) => s.genres.includes(genre));
    return [...base].sort((a, b) => {
      if (sort === "new") return b.year - a.year;
      if (sort === "rating") return b.rating - a.rating;
      return b.views - a.views;
    });
  }, [series, genre, sort]);

  return (
    <div className="pt-4">
      <div className="px-5">
        <h1 className="text-[26px] font-extrabold leading-tight">استكشف</h1>
        <p className="mt-1 text-[12px] text-dim">كل مسلسلات مشهد، مصنّفة حسب المزاج والسرعة.</p>

        <Link
          href="/search"
          className="mt-4 flex min-h-12 items-center gap-2.5 rounded-2xl bg-surface px-4 text-[13px] text-dim ring-1 ring-line"
        >
          <SearchIcon size={18} className="text-rose" />
          ابحث عن مسلسل، ممثل، أو نوع درامي...
        </Link>
      </div>

      <div className="no-scrollbar mt-4 flex gap-2 overflow-x-auto px-5">
        {["الكل", ...genres].map((g) => (
          <button
            key={g}
            type="button"
            onClick={() => setGenre(g)}
            className={`shrink-0 rounded-full px-4 py-1.5 text-[12px] font-bold transition ${
              genre === g
                ? "bg-gradient-to-l from-rose to-rose-soft text-[#2b0711] shadow-[0_0_14px_rgba(255,79,117,0.35)]"
                : "bg-surface-2/70 text-muted ring-1 ring-line hover:text-white"
            }`}
          >
            {g}
          </button>
        ))}
      </div>

      <div className="mt-5 flex flex-wrap items-center justify-between gap-2 px-5">
        <p className="flex items-center gap-1.5 text-[12px] text-dim">
          <FireIcon size={13} className="text-gold" />
          {list.length} مسلسل
        </p>
        <div className="flex gap-1 rounded-full bg-surface p-1 text-[11px] font-bold ring-1 ring-line">
          {(
            [
              ["views", "الأكثر مشاهدة"],
              ["new", "الأحدث"],
              ["rating", "الأعلى تقييمًا"],
            ] as const
          ).map(([key, label]) => (
            <button
              key={key}
              type="button"
              onClick={() => setSort(key)}
              className={`min-h-8 rounded-full px-3 transition ${
                sort === key ? "bg-rose/20 text-rose-light" : "text-dim"
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      <div className="mt-4 grid grid-cols-2 gap-3 px-5 pb-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5">
        {list.map((s) => (
          <Card key={s.id} series={s} width="w-full" />
        ))}
      </div>
    </div>
  );
}

export default function ExplorePage() {
  return (
    <Suspense fallback={<div className="h-40" />}>
      <ExploreInner />
    </Suspense>
  );
}
