import { NextResponse } from "next/server";
import { readSite, updateSite } from "@/lib/server/content";
import { isAdmin } from "@/lib/server/auth";
import type { CoinPack, VipPlan, SiteSettings } from "@/lib/site";
import type { Series } from "@/lib/data";

export const dynamic = "force-dynamic";

type Action =
  | { action: "saveSeries"; series: Series }
  | { action: "deleteSeries"; id: string }
  | { action: "togglePublish"; id: string }
  | { action: "moveSeries"; id: string; direction: "up" | "down" }
  | { action: "saveSettings"; settings: Partial<SiteSettings> }
  | { action: "saveCommerce"; packs?: CoinPack[]; plans?: VipPlan[] }
  | { action: "resetContent" };

function num(value: unknown, fallback: number): number {
  const n = Number(value);
  return Number.isFinite(n) ? n : fallback;
}

function safeUrl(value: unknown): string {
  const raw = String(value ?? "").trim();
  if (!raw) return "";
  if (raw.startsWith("/")) return raw;
  try {
    const url = new URL(raw);
    return url.protocol === "http:" || url.protocol === "https:" ? raw : "";
  } catch {
    return "";
  }
}

function cleanSeries(raw: Series): Series {
  const id =
    (raw.id || raw.title || "series")
      .toLowerCase()
      .replace(/[^a-z0-9\u0600-\u06FF]+/g, "-")
      .replace(/^-+|-+$/g, "") || "series";
  const videos = (Array.isArray(raw.videos) ? raw.videos : [])
    .map((video) => {
      const n = Math.round(num(video?.n, 0));
      const src = safeUrl(video?.src);
      const duration = Math.round(num(video?.duration, 0));
      return {
        n,
        src,
        ...(video?.title?.trim() ? { title: video.title.trim() } : {}),
        ...(duration > 0 ? { duration } : {}),
      };
    })
    .filter((video) => video.n >= 1 && video.src);

  return {
    ...raw,
    id,
    title: (raw.title ?? "").trim() || "مسلسل بلا عنوان",
    tagline: (raw.tagline ?? "").trim(),
    synopsis: (raw.synopsis ?? "").trim(),
    genres: Array.isArray(raw.genres) ? raw.genres.filter(Boolean) : [],
    tags: Array.isArray(raw.tags) ? raw.tags.filter(Boolean) : [],
    cast: Array.isArray(raw.cast) ? raw.cast.filter(Boolean) : [],
    episodeCount: Math.max(1, Math.round(num(raw.episodeCount, 1))),
    freeEpisodes: Math.max(0, Math.round(num(raw.freeEpisodes, 5))),
    unlockCost: Math.max(0, Math.round(num(raw.unlockCost, 50))),
    rating: num(raw.rating, 0),
    views: Math.max(0, Math.round(num(raw.views, 0))),
    published: raw.published !== false,
    videos,
    ...(safeUrl(raw.defaultVideo) ? { defaultVideo: safeUrl(raw.defaultVideo) } : {}),
  };
}

export async function GET() {
  if (!(await isAdmin())) {
    return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  }
  return NextResponse.json(await readSite(), { headers: { "Cache-Control": "no-store" } });
}

export async function PUT(request: Request) {
  if (!(await isAdmin())) {
    return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  }

  let body: Action;
  try {
    body = (await request.json()) as Action;
  } catch {
    return NextResponse.json({ error: "طلب غير صالح" }, { status: 400 });
  }

  try {
    const data = await updateSite((draft) => {
      switch (body.action) {
        case "saveSeries": {
          const clean = cleanSeries(body.series);
          const index = draft.series.findIndex((s) => s.id === clean.id);
          if (index >= 0) draft.series[index] = clean;
          else draft.series.unshift({ ...clean, order: clean.order ?? draft.series.length });
          break;
        }
        case "deleteSeries":
          draft.series = draft.series.filter((s) => s.id !== body.id);
          if (draft.settings.featuredId === body.id) {
            draft.settings.featuredId = draft.series[0]?.id ?? null;
          }
          break;
        case "togglePublish": {
          const target = draft.series.find((s) => s.id === body.id);
          if (target) target.published = target.published === false;
          break;
        }
        case "moveSeries": {
          const ordered = draft.series
            .slice()
            .sort((a, b) => (a.order ?? 0) - (b.order ?? 0));
          const index = ordered.findIndex((s) => s.id === body.id);
          const swapWith = body.direction === "up" ? index - 1 : index + 1;
          if (index >= 0 && swapWith >= 0 && swapWith < ordered.length) {
            [ordered[index], ordered[swapWith]] = [ordered[swapWith], ordered[index]];
          }
          ordered.forEach((s, i) => {
            s.order = i;
          });
          draft.series = ordered;
          break;
        }
        case "saveSettings":
          draft.settings = { ...draft.settings, ...body.settings };
          break;
        case "saveCommerce":
          if (Array.isArray(body.packs)) draft.packs = body.packs;
          if (Array.isArray(body.plans)) draft.plans = body.plans;
          break;
        case "resetContent":
          break;
        default:
          throw new Error("إجراء غير معروف");
      }
    });
    return NextResponse.json({ ok: true, site: data });
  } catch (error) {
    const message = error instanceof Error ? error.message : "فشل الحفظ";
    return NextResponse.json({ error: message }, { status: 400 });
  }
}
