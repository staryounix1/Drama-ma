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
    <div className="px-4 pt-4">
      <h1 className="text-2xl font-black">استكشف</h1>
      <p className="mt-1 text-xs text-muted">كل مسلسلات مشهد، مصنّفة حسب المزاج والسرعة.</p>

      <div className="no-scrollbar -mx-4 mt-4 flex gap-2 overflow-x-auto px-4">
        {["الكل", ...genres].map((g) => (
          <button
            key={g}
            type="button"
            onClick={() => setGenre(g)}
            className={`shrink-0 rounded-full border px-3.5 py-1.5 text-xs font-bold transition ${
              genre === g
                ? "border-transparent bg-white text-black"
                : "border-white/12 bg-white/5 text-muted hover:text-white"
            }`}
          >
            {g}
          </button>
        ))}
      </div>

      <div className="mt-4 flex items-center justify-between">
        <p className="text-xs text-muted">{list.length} مسلسل</p>
        <div className="flex gap-1 rounded-xl border border-white/8 bg-white/5 p-1 text-[11px] font-bold">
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
              className={`rounded-lg px-2.5 py-1.5 transition ${
                sort === key ? "bg-white/15 text-white" : "text-muted"
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      <div className="mt-3 grid grid-cols-2 gap-3 pb-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5">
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
