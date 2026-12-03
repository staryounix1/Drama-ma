"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import type { EpisodeVideo, Series } from "@/lib/data";
import { GENRES } from "@/lib/data";
import { useAdmin } from "@/components/admin/AdminProvider";
import { Btn, Card, Field, TextArea, TextInput, Toggle } from "@/components/admin/ui";

type Draft = {
  id: string;
  title: string;
  tagline: string;
  synopsis: string;
  genres: string;
  mood: string;
  episodeCount: string;
  freeEpisodes: string;
  unlockCost: string;
  rating: string;
  views: string;
  year: string;
  status: string;
  cast: string;
  tags: string;
  specials: string;
  poster: string;
  defaultVideo: string;
  videoLines: string;
  hot: boolean;
  isNew: boolean;
  published: boolean;
};

const EMPTY: Draft = {
  id: "",
  title: "",
  tagline: "",
  synopsis: "",
  genres: "",
  mood: "3",
  episodeCount: "20",
  freeEpisodes: "5",
  unlockCost: "50",
  rating: "8.5",
  views: "0",
  year: String(new Date().getFullYear()),
  status: "يُعرض",
  cast: "",
  tags: "",
  specials: "",
  poster: "",
  defaultVideo: "",
  videoLines: "",
  hot: false,
  isNew: true,
  published: true,
};

function toDraft(s: Series): Draft {
  return {
    id: s.id,
    title: s.title,
    tagline: s.tagline,
    synopsis: s.synopsis,
    genres: s.genres.join(", "),
    mood: String(s.mood),
    episodeCount: String(s.episodeCount),
    freeEpisodes: String(s.freeEpisodes),
    unlockCost: String(s.unlockCost),
    rating: String(s.rating),
    views: String(s.views),
    year: String(s.year),
    status: s.status,
    cast: s.cast.join(", "),
    tags: s.tags.join(", "),
    specials: Object.entries(s.specialEpisodes ?? {})
      .map(([n, t]) => `${n}: ${t}`)
      .join("\n"),
    poster: s.poster ?? "",
    defaultVideo: s.defaultVideo ?? "",
    videoLines: (s.videos ?? []).map((v) => `${v.n}: ${v.src}`).join("\n"),
    hot: !!s.hot,
    isNew: !!s.isNew,
    published: s.published !== false,
  };
}

function parseVideos(lines: string) {
  const videos: { n: number; src: string }[] = [];
  for (const line of lines.split("\n")) {
    const trimmed = line.trim();
    if (!trimmed) continue;
    const sep = trimmed.indexOf(":");
    if (sep < 1) continue;
    const n = Number(trimmed.slice(0, sep).trim());
    const src = trimmed.slice(sep + 1).trim().split(/\s+/)[0];
    if (Number.isFinite(n) && src) videos.push({ n: Math.round(n), src });
  }
  return videos;
}

function fromDraft(d: Draft, base: Series | null): Series {
  const specialEpisodes: Record<number, string> = {};
  d.specials
    .split("\n")
    .map((line) => line.trim())
    .filter(Boolean)
    .forEach((line) => {
      const [n, ...rest] = line.split(":");
      const key = Number(n.trim());
      if (Number.isFinite(key) && rest.length) specialEpisodes[key] = rest.join(":").trim();
    });

  const previous = new Map((base?.videos ?? []).map((v) => [v.n, v]));
  const videos = d.videoLines.trim()
    ? parseVideos(d.videoLines).map((parsed) => {
        const old = previous.get(parsed.n);
        if (!old) return parsed;
        if (old.src === parsed.src) return { ...old, ...parsed };
        const rest: EpisodeVideo = { ...old };
        delete rest.duration;
        return { ...rest, ...parsed };
      })
    : [];

  return {
    id: d.id.trim(),
    title: d.title,
    tagline: d.tagline,
    synopsis: d.synopsis,
    genres: d.genres.split(",").map((g) => g.trim()).filter(Boolean),
    mood: Number(d.mood) as Series["mood"],
    episodeCount: Math.max(1, Math.round(Number(d.episodeCount) || 1)),
    freeEpisodes: Math.max(0, Math.round(Number(d.freeEpisodes) || 0)),
    unlockCost: Math.max(0, Math.round(Number(d.unlockCost) || 0)),
    rating: Number(d.rating) || 0,
    views: Math.max(0, Math.round(Number(d.views) || 0)),
    year: Number(d.year) || new Date().getFullYear(),
    status: d.status === "مكتمل" ? "مكتمل" : "يُعرض",
    cast: d.cast.split(",").map((c) => c.trim()).filter(Boolean),
    tags: d.tags.split(",").map((t) => t.trim()).filter(Boolean),
    specialEpisodes,
    ...(base && base.order !== undefined ? { order: base.order } : {}),
    ...(d.poster.trim() ? { poster: d.poster.trim() } : {}),
    ...(d.defaultVideo.trim() ? { defaultVideo: d.defaultVideo.trim() } : {}),
    videos,
    hot: d.hot,
    isNew: d.isNew,
    published: d.published,
  };
}

export default function SeriesEditor({
  initial,
  isNew,
}: {
  initial: Series | null;
  isNew: boolean;
}) {
  const router = useRouter();
  const { site, save, error } = useAdmin();
  const [draft, setDraft] = useState<Draft>(() => (initial ? toDraft(initial) : EMPTY));
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  if (!isNew && !initial) {
    return (
      <div className="mx-auto max-w-3xl space-y-3">
        <p className="text-sm text-rose">هذا المسلسل غير موجود.</p>
        <Link href="/admin/series" className="text-xs font-bold text-rose">
          العودة للقائمة
        </Link>
      </div>
    );
  }

  const knownSeries = site?.series ?? (initial ? [initial] : []);

  const set = <K extends keyof Draft>(key: K, value: Draft[K]) =>
    setDraft((d) => ({ ...d, [key]: value }));

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);
    const series = fromDraft(draft, isNew ? null : initial);
    if (!series.title.trim()) {
      setMessage("العنوان مطلوب");
      return;
    }
    if (!isNew && initial && draft.id.trim() !== initial.id) {
      setMessage("لا يمكن تغيير المعرّف بعد إنشاء المسلسل");
      return;
    }
    if (isNew && series.id && knownSeries.some((s) => s.id === series.id)) {
      setMessage("المعرّف مستخدم مسبقًا");
      return;
    }
    setSaving(true);
    const ok = await save({ action: "saveSeries", series });
    setSaving(false);
    if (ok) {
      router.push("/admin/series");
      router.refresh();
    }
  };

  return (
    <form onSubmit={submit} className="mx-auto max-w-3xl space-y-4 pb-16">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <Link href="/admin/series" className="text-[11px] font-bold text-white/40">
            ← المسلسلات
          </Link>
          <h1 className="text-xl font-black">{isNew ? "مسلسل جديد" : "تعديل المسلسل"}</h1>
        </div>
        <div className="flex gap-2">
          <Link
            href="/admin/series"
            className="rounded-xl border border-white/25 bg-white/5 px-4 py-2 text-xs font-extrabold text-white hover:bg-white/10"
          >
            إلغاء
          </Link>
          <Btn type="submit" disabled={saving}>
            {saving ? "جارٍ الحفظ…" : "حفظ"}
          </Btn>
        </div>
      </header>

      {(message || error) && (
        <p className="rounded-xl bg-rose/10 p-3 text-xs font-bold text-rose">{message ?? error}</p>
      )}

      <Card title="البيانات الأساسية">
        <div className="grid gap-3 sm:grid-cols-2">
          <Field label="العنوان">
            <TextInput value={draft.title} onChange={(e) => set("title", e.target.value)} required />
          </Field>
          <Field
            label="المعرّف (URL)"
            hint={isNew ? "اتركه فارغًا ليُشتق من العنوان" : "لا يمكن تغييره بعد الإنشاء"}
          >
            <TextInput
              value={draft.id}
              onChange={(e) => set("id", e.target.value)}
              placeholder="my-series"
              readOnly={!isNew}
            />
          </Field>
          <Field label="الجملة التعريفية" className="sm:col-span-2">
            <TextInput value={draft.tagline} onChange={(e) => set("tagline", e.target.value)} />
          </Field>
          <Field label="الملخص" className="sm:col-span-2">
            <TextArea value={draft.synopsis} onChange={(e) => set("synopsis", e.target.value)} />
          </Field>
          <Field
            label="صورة الغلاف"
            hint="رابط https لصورة عمودية 9:16"
            className="sm:col-span-2"
          >
            <div className="flex gap-3">
              <div className="h-32 w-20 shrink-0 overflow-hidden rounded-xl border border-white/10 bg-white/5">
                {draft.poster.trim() ? (
                  <img
                    src={draft.poster.trim()}
                    alt="غلاف المسلسل"
                    className="h-full w-full object-cover"
                  />
                ) : (
                  <span className="flex h-full items-center justify-center text-[10px] font-bold text-white/30">
                    لا صورة
                  </span>
                )}
              </div>
              <TextInput
                dir="ltr"
                value={draft.poster}
                onChange={(e) => set("poster", e.target.value)}
                placeholder="https://…"
                className="flex-1 self-start"
              />
            </div>
          </Field>
          <Field label="الأنواع (مفصولة بفواصل)" hint={GENRES.join(" • ")}>
            <TextInput value={draft.genres} onChange={(e) => set("genres", e.target.value)} />
          </Field>
          <Field label="طابع الغلاف (1-6)">
            <TextInput
              type="number"
              min={1}
              max={6}
              value={draft.mood}
              onChange={(e) => set("mood", e.target.value)}
            />
          </Field>
          <Field label="الممثلون (مفصولون بفواصل)">
            <TextInput value={draft.cast} onChange={(e) => set("cast", e.target.value)} />
          </Field>
          <Field label="الوسوم (مفصولة بفواصل)">
            <TextInput value={draft.tags} onChange={(e) => set("tags", e.target.value)} />
          </Field>
        </div>
      </Card>

      <Card title="الحلقات والتسعير">        <div className="grid gap-3 sm:grid-cols-3">
          <Field label="عدد الحلقات">
            <TextInput
              type="number"
              min={1}
              value={draft.episodeCount}
              onChange={(e) => set("episodeCount", e.target.value)}
            />
          </Field>
          <Field label="حلقات مجانية">
            <TextInput
              type="number"
              min={0}
              value={draft.freeEpisodes}
              onChange={(e) => set("freeEpisodes", e.target.value)}
            />
          </Field>
          <Field label="سعر فتح الحلقة (عملة)">
            <TextInput
              type="number"
              min={0}
              value={draft.unlockCost}
              onChange={(e) => set("unlockCost", e.target.value)}
            />
          </Field>
          <Field label="التقييم">
            <TextInput
              type="number"
              step="0.1"
              value={draft.rating}
              onChange={(e) => set("rating", e.target.value)}
            />
          </Field>
          <Field label="المشاهدات">
            <TextInput
              type="number"
              min={0}
              value={draft.views}
              onChange={(e) => set("views", e.target.value)}
            />
          </Field>
          <Field label="سنة الإنتاج">
            <TextInput value={draft.year} onChange={(e) => set("year", e.target.value)} />
          </Field>
          <Field label="الحالة">
            <select
              value={draft.status}
              onChange={(e) => set("status", e.target.value)}
              className="w-full rounded-xl border border-white/10 bg-black/30 px-3 py-2 text-sm text-white outline-none"
            >
              <option value="يُعرض">يُعرض</option>
              <option value="مكتمل">مكتمل</option>
            </select>
          </Field>
          <Field label="عناوين حلقات خاصة" hint="سطر لكل حلقة بالشكل: 6: العنوان" className="sm:col-span-2">
            <TextArea
              value={draft.specials}
              onChange={(e) => set("specials", e.target.value)}
              placeholder={"5: بداية الحكاية\n6: القرار الصعب"}
            />
          </Field>
        </div>
      </Card>

      <Card
        title="روابط الحلقات"
        subtitle="الصق رابط الفيديو المباشر — يشتغله المشغّل فورًا، وأي حلقة بلا رابط تستخدم مقطع العرض التجريبي"
      >
        <div className="grid gap-3">
          <Field label="رابط موحّد لكل الحلقات (اختياري)" hint="مثال: https://cdn.example.com/ep1.mp4">
            <TextInput
              dir="ltr"
              value={draft.defaultVideo}
              onChange={(e) => set("defaultVideo", e.target.value)}
              placeholder="https://…/video.mp4"
            />
          </Field>
          <Field
            label="روابط مخصّصة لكل حلقة"
            hint="سطر لكل حلقة بالشكل: رقم الحلقة: الرابط — يدعم https:// أو المسارات المحلية مثل /demo/clip-1.mp4"
          >
            <TextArea
              dir="ltr"
              value={draft.videoLines}
              onChange={(e) => set("videoLines", e.target.value)}
              placeholder={"1: https://cdn.example.com/ep-1.mp4\n2: https://cdn.example.com/ep-2.mp4"}
            />
          </Field>
        </div>
      </Card>

      <Card title="الظهور">
        <div className="grid gap-2 sm:grid-cols-3">
          <Toggle
            label="منشور"
            hint="يظهر للزوار في الموقع"
            checked={draft.published}
            onChange={(v) => set("published", v)}
          />
          <Toggle label="رائج" checked={draft.hot} onChange={(v) => set("hot", v)} />
          <Toggle label="جديد" checked={draft.isNew} onChange={(v) => set("isNew", v)} />
        </div>
      </Card>
    </form>
  );
}
