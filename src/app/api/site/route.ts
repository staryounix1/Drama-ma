import { NextResponse } from "next/server";
import { readDraft, readSite } from "@/lib/server/content";
import { isAnnouncementLive, visibleSeries } from "@/lib/site";
import { isEpisodeLive } from "@/lib/data";
import { isAdmin } from "@/lib/server/auth";

export const dynamic = "force-dynamic";

export async function GET(request: Request) {
  const wantDraft = new URL(request.url).searchParams.get("draft") === "1";
  const previewDraft = wantDraft && (await isAdmin());
  const data = previewDraft ? ((await readDraft()) ?? (await readSite())) : await readSite();
  const series = visibleSeries(data)
    .slice()
    .sort((a, b) => (a.order ?? 0) - (b.order ?? 0))
    .map((s) => ({
      ...s,
      videos: (s.videos ?? []).filter((v) => isEpisodeLive(v)),
    }));

  return NextResponse.json(
    {
      series,
      settings: data.settings,
      packs: data.settings.rechargeEnabled ? data.packs : [],
      plans: data.settings.vipEnabled ? data.plans : [],
      announcement: isAnnouncementLive(data.announcement) ? data.announcement : null,
      updatedAt: data.updatedAt,
    },
    { headers: { "Cache-Control": "no-store" } },
  );
}
