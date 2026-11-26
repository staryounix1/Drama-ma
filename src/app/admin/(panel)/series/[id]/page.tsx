import { notFound } from "next/navigation";
import { readSite } from "@/lib/server/content";
import SeriesEditor from "./SeriesEditor";

export const dynamic = "force-dynamic";

export default async function SeriesEditorPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  const isNew = id === "new";
  const site = await readSite();
  const series = site.series.find((s) => s.id === id) ?? null;

  if (!isNew && !series) notFound();

  return <SeriesEditor initial={series} isNew={isNew} />;
}
