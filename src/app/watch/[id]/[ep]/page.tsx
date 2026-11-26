"use client";

import { notFound, useParams } from "next/navigation";
import { episodesOf } from "@/lib/data";
import { useContent } from "@/lib/content-client";
import Player from "@/components/Player";

export default function WatchPage() {
  const params = useParams<{ id: string; ep: string }>();
  const { getSeries, ready, settings } = useContent();
  const series = getSeries(params.id);

  if (!series) {
    if (!ready) {
      return <div className="grid h-dvh place-items-center text-sm text-white/60">جارٍ التحميل…</div>;
    }
    notFound();
  }

  const episodes = episodesOf(series);
  const ep = episodes.find((e) => e.n === Number(params.ep));
  if (!ep) notFound();

  return <Player series={series} ep={ep} episodes={episodes} adSeconds={settings.adSeconds} />;
}
