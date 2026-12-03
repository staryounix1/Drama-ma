import { NextResponse } from "next/server";
import {
  discardDraft,
  draftChanges,
  hasDraft,
  publishDraft,
  readWorkingCopy,
  updateDraft,
} from "@/lib/server/content";
import { isAdmin } from "@/lib/server/auth";
import type { Announcement, CoinPack, MessageTemplate, SiteSettings, VipPlan } from "@/lib/site";
import type { EpisodeVideo, Series } from "@/lib/data";

export const dynamic = "force-dynamic";

type Action =
  | { action: "saveSeries"; series: Series }
  | { action: "deleteSeries"; id: string }
  | { action: "togglePublish"; id: string }
  | { action: "moveSeries"; id: string; direction: "up" | "down" }
  | { action: "saveSettings"; settings: Partial<SiteSettings> }
  | { action: "saveCommerce"; packs?: CoinPack[]; plans?: VipPlan[] }
  | { action: "saveEpisode"; seriesId: string; episode: EpisodeVideo }
  | { action: "deleteEpisode"; seriesId: string; n: number }
  | { action: "publishEpisode"; seriesId: string; n: number }
  | { action: "saveAnnouncement"; announcement: Announcement }
  | { action: "launchAnnouncement" }
  | { action: "stopAnnouncement" }
  | { action: "saveTemplate"; template: MessageTemplate }
  | { action: "publish" }
  | { action: "discard" }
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

function cleanEpisode(raw: EpisodeVideo): EpisodeVideo | null {
  const n = Math.round(num(raw?.n, 0));
  const src = safeUrl(raw?.src);
  if (!(n >= 1) || !src) return null;
  const duration = Math.round(num(raw?.duration, 0));
  const publishAt = raw?.publishAt ? new Date(raw.publishAt) : null;
  return {
    n,
    src,
    ...(raw?.title?.trim() ? { title: raw.title.trim() } : {}),
    ...(raw?.hook?.trim() ? { hook: raw.hook.trim() } : {}),
    ...(safeUrl(raw?.poster) ? { poster: safeUrl(raw.poster) } : {}),
    ...(duration > 0 ? { duration } : {}),
    ...(num(raw?.height, 0) > 0 ? { height: Math.round(num(raw?.height, 0)) } : {}),
    ...(publishAt && !Number.isNaN(publishAt.getTime())
      ? { publishAt: publishAt.toISOString() }
      : {}),
    ...(raw?.vipAccess ? { vipAccess: true } : {}),
    ...(raw?.draft ? { draft: true } : {}),
    ...(num(raw?.hookAt, -1) >= 0 ? { hookAt: Math.round(num(raw.hookAt, 0)) } : {}),
    ...(raw?.autoNext === false ? { autoNext: false } : {}),
    ...(Array.isArray(raw?.subtitles)
      ? {
          subtitles: raw.subtitles
            .map((cue) => ({
              start: Math.max(0, num(cue?.start, 0)),
              end: Math.max(0, num(cue?.end, 0)),
              text: typeof cue?.text === "string" ? cue.text.trim() : "",
            }))
            .filter((cue) => cue.text.length > 0 && cue.end > cue.start)
            .slice(0, 2000),
        }
      : {}),
  };
}

function cleanSeries(raw: Series): Series {
  const id =
    (raw.id || raw.title || "series")
      .toLowerCase()
      .replace(/[^a-z0-9\u0600-\u06FF]+/g, "-")
      .replace(/^-+|-+$/g, "") || "series";
  const videos = (Array.isArray(raw.videos) ? raw.videos : [])
    .map(cleanEpisode)
    .filter((video): video is EpisodeVideo => video !== null);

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
    poster: safeUrl(raw.poster) || undefined,
  };
}

export async function GET() {
  if (!(await isAdmin())) {
    return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  }
  const [site, draft, changes] = await Promise.all([
    readWorkingCopy(),
    hasDraft(),
    draftChanges(),
  ]);
  return NextResponse.json(
    { site, draft, changes },
    { headers: { "Cache-Control": "no-store" } },
  );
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
    if (body.action === "publish") {
      const site = await publishDraft();
      return NextResponse.json({ ok: true, site, draft: false, changes: 0 });
    }
    if (body.action === "discard") {
      const site = await discardDraft();
      return NextResponse.json({ ok: true, site, draft: false, changes: 0 });
    }

    const data = await updateDraft((draft) => {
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
        case "saveEpisode": {
          const target = draft.series.find((s) => s.id === body.seriesId);
          if (!target) throw new Error("المسلسل غير موجود");
          const clean = cleanEpisode(body.episode);
          if (!clean) throw new Error("رابط الفيديو مطلوب ورقم الحلقة صحيح");
          const videos = (target.videos ?? []).filter((v) => v.n !== clean.n);
          target.videos = [...videos, clean].sort((a, b) => a.n - b.n);
          if (clean.n > target.episodeCount) target.episodeCount = clean.n;
          break;
        }
        case "deleteEpisode": {
          const target = draft.series.find((s) => s.id === body.seriesId);
          if (target) target.videos = (target.videos ?? []).filter((v) => v.n !== body.n);
          break;
        }
        case "publishEpisode": {
          const target = draft.series.find((s) => s.id === body.seriesId);
          const video = target?.videos?.find((v) => v.n === body.n);
          if (video) {
            delete video.draft;
            delete video.publishAt;
          }
          break;
        }
        case "saveAnnouncement":
          draft.announcement = {
            ...body.announcement,
            createdAt: new Date().toISOString(),
          };
          break;
        case "launchAnnouncement":
          if (draft.announcement) {
            draft.announcement.active = true;
            draft.announcement.publishAt = new Date().toISOString();
          }
          break;
        case "stopAnnouncement":
          if (draft.announcement) draft.announcement.active = false;
          break;
        case "saveTemplate": {
          const list = draft.templates ?? [];
          const i = list.findIndex((t) => t.id === body.template.id);
          if (i >= 0) list[i] = body.template;
          else list.push(body.template);
          draft.templates = list;
          break;
        }
        case "resetContent":
          break;
        default:
          throw new Error("إجراء غير معروف");
      }
    });
    return NextResponse.json({ ok: true, site: data, draft: true });
  } catch (error) {
    const message = error instanceof Error ? error.message : "فشل الحفظ";
    return NextResponse.json({ error: message }, { status: 400 });
  }
}
