import Link from "next/link";
import type { Series } from "@/lib/data";
import Poster from "./Poster";
import { ChevronIcon } from "./Icons";

export function SectionHead({
  title,
  subtitle,
  href,
  hrefLabel = "عرض الكل",
}: {
  title: string;
  subtitle?: string;
  href?: string;
  hrefLabel?: string;
}) {
  return (
    <div className="mb-3 flex items-center justify-between gap-3 px-5">
      <div className="min-w-0">
        <h2 className="flex items-center gap-2 text-[19px] font-bold leading-tight">
          <span className="h-4 w-1 rounded-full bg-gradient-to-b from-rose to-violet" />
          {title}
        </h2>
        {subtitle && <p className="mt-0.5 ps-3 text-[12px] text-dim">{subtitle}</p>}
      </div>
      {href && (
        <Link
          href={href}
          className="flex min-h-9 shrink-0 items-center gap-0.5 text-[12px] font-semibold text-muted transition hover:text-rose-light"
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
  width = "w-[34vw] max-w-[152px] min-w-[118px]",
  rank,
}: {
  series: Series;
  width?: string;
  rank?: number;
}) {
  return (
    <Link href={`/series/${series.id}`} className={`group shrink-0 snap-start ${width}`}>
      <Poster series={series} className="aspect-[3/4] w-full" showRank={rank} />
      <p className="mt-1.5 truncate text-[13px] font-bold text-heading">{series.title}</p>
      <p className="truncate text-[11px] text-muted">
        {series.genres[0]} {"\u2022"} {series.episodeCount} حلقة
      </p>
    </Link>
  );
}

export function SeriesRail({ series, rank }: { series: Series[]; rank?: boolean }) {
  return (
    <div className="no-scrollbar flex snap-x snap-mandatory gap-3 overflow-x-auto px-5 pb-1">
      {series.map((s, i) => (
        <Card key={s.id} series={s} rank={rank ? i + 1 : undefined} />
      ))}
    </div>
  );
}
