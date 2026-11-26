import Link from "next/link";
import type { Series } from "@/lib/data";
import Poster from "./Poster";
import { ChevronIcon } from "./Icons";

export function SectionHead({
  title,
  subtitle,
  href,
  hrefLabel = "الكل",
}: {
  title: string;
  subtitle?: string;
  href?: string;
  hrefLabel?: string;
}) {
  return (
    <div className="mb-3 flex items-end justify-between gap-3 px-4">
      <div>
        <h2 className="text-lg font-extrabold">{title}</h2>
        {subtitle && <p className="mt-0.5 text-xs text-muted">{subtitle}</p>}
      </div>
      {href && (
        <Link
          href={href}
          className="flex shrink-0 items-center gap-0.5 text-xs font-bold text-muted hover:text-white"
        >
          {hrefLabel}
          <ChevronIcon size={14} dir="end" />
        </Link>
      )}
    </div>
  );
}

export function Card({
  series,
  width = "w-[38vw] max-w-[168px] min-w-[128px]",
  rank,
}: {
  series: Series;
  width?: string;
  rank?: number;
}) {
  return (
    <Link
      href={`/series/${series.id}`}
      className={`group shrink-0 snap-start ${width}`}
    >
      <Poster series={series} className="aspect-[3/4] w-full" showRank={rank} size="sm" />
      <p className="mt-1.5 truncate text-sm font-bold">{series.title}</p>
      <p className="truncate text-[11px] text-muted">
        {series.genres.join(" · ")} • {series.episodeCount} حلقة
      </p>
    </Link>
  );
}

export function SeriesRail({ series, rank }: { series: Series[]; rank?: boolean }) {
  return (
    <div className="no-scrollbar flex snap-x snap-mandatory gap-3 overflow-x-auto px-4 pb-1">
      {series.map((s, i) => (
        <Card key={s.id} series={s} rank={rank ? i + 1 : undefined} />
      ))}
    </div>
  );
}
