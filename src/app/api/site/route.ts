import { NextResponse } from "next/server";
import { readSite } from "@/lib/server/content";
import { visibleSeries } from "@/lib/site";

export const dynamic = "force-dynamic";

export async function GET() {
  const data = await readSite();
  const series = visibleSeries(data)
    .slice()
    .sort((a, b) => (a.order ?? 0) - (b.order ?? 0));

  return NextResponse.json(
    {
      series,
      settings: data.settings,
      packs: data.settings.rechargeEnabled ? data.packs : [],
      plans: data.settings.vipEnabled ? data.plans : [],
      updatedAt: data.updatedAt,
    },
    { headers: { "Cache-Control": "no-store" } },
  );
}
