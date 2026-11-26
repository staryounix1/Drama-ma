"use client";

import Link from "next/link";
import { episodesOf } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import { useStore } from "@/lib/store";
import { moodStyle } from "./Poster";
import { PlayIcon } from "./Icons";

export default function ContinueRail() {
  const { history, hydrated } = useStore();
  const { getSeries } = useContent();
  if (!hydrated || history.length === 0) return null;

  const items = history
    .map((h) => ({ h, series: getSeries(h.id) }))
    .filter((x) => x.series)
    .slice(0, 8);

  if (items.length === 0) return null;

  return (
    <div className="no-scrollbar flex gap-3 overflow-x-auto px-4 pb-1">
      {items.map(({ h, series }) => {
        if (!series) return null;
        const eps = episodesOf(series);
        const ep = eps.find((e) => e.n === h.ep) ?? eps[0];
        const pct = Math.max(2, Math.min(100, h.progress * 100));
        return (
          <Link
            key={series.id}
            href={`/watch/${series.id}/${h.ep}`}
            className="relative w-[74vw] max-w-[300px] shrink-0 snap-start overflow-hidden rounded-2xl ring-1 ring-white/10"
            style={moodStyle(series.mood)}
          >
            <div className="absolute inset-0 bg-gradient-to-l from-black/20 to-black/70" />
            <div className="relative flex items-center gap-3 p-3">
              <span className="grid h-11 w-11 shrink-0 place-items-center rounded-full bg-white/15 text-white backdrop-blur">
                <PlayIcon size={18} />
              </span>
              <div className="min-w-0 flex-1">
                <p className="truncate text-sm font-extrabold">{series.title}</p>
                <p className="truncate text-[11px] text-white/75">
                  {ep.title} • {Math.round(pct)}% مشاهدة
                </p>
                <div className="mt-1.5 h-1 w-full overflow-hidden rounded-full bg-white/20">
                  <div
                    className="h-full rounded-full bg-rose"
                    style={{ width: `${pct}%` }}
                  />
                </div>
              </div>
            </div>
          </Link>
        );
      })}
    </div>
  );
}
