import "server-only";
import { promises as fs } from "node:fs";
import path from "node:path";
import {
  DEFAULT_PACKS,
  DEFAULT_PLANS,
  DEFAULT_SETTINGS,
  DEFAULT_TEMPLATES,
  SEED_SITE,
  type Announcement,
  type MessageTemplate,
  type SiteData,
} from "@/lib/site";

const DATA_FILE = path.join(process.cwd(), "data", "site.json");
const DRAFT_FILE = path.join(process.cwd(), "data", "site.draft.json");

let writeQueue: Promise<unknown> = Promise.resolve();

function normalize(raw: unknown): SiteData {
  const parsed = (raw ?? {}) as Partial<SiteData>;
  return {
    series: Array.isArray(parsed.series) ? parsed.series : SEED_SITE.series,
    settings: { ...DEFAULT_SETTINGS, ...(parsed.settings ?? {}) },
    packs: Array.isArray(parsed.packs) && parsed.packs.length ? parsed.packs : DEFAULT_PACKS,
    plans: Array.isArray(parsed.plans) && parsed.plans.length ? parsed.plans : DEFAULT_PLANS,
    announcement: (parsed.announcement as Announcement | null | undefined) ?? null,
    templates:
      Array.isArray(parsed.templates) && parsed.templates.length
        ? (parsed.templates as MessageTemplate[])
        : DEFAULT_TEMPLATES,
    updatedAt: parsed.updatedAt ?? new Date(0).toISOString(),
  };
}

async function readFile(file: string): Promise<SiteData | null> {
  try {
    const raw = await fs.readFile(file, "utf8");
    return normalize(JSON.parse(raw));
  } catch {
    return null;
  }
}

async function writeFile(file: string, data: SiteData): Promise<SiteData> {
  const next: SiteData = { ...data, updatedAt: new Date().toISOString() };
  writeQueue = writeQueue.then(async () => {
    await fs.mkdir(path.dirname(file), { recursive: true });
    const tmp = `${file}.tmp`;
    await fs.writeFile(tmp, JSON.stringify(next, null, 2), "utf8");
    await fs.rename(tmp, file);
  });
  await writeQueue;
  return next;
}

/** النسخة المنشورة التي يراها الزائر — لا تتغيّر إلا بعملية نشر. */
export async function readSite(): Promise<SiteData> {
  return (await readFile(DATA_FILE)) ?? SEED_SITE;
}

export async function writeSite(data: SiteData): Promise<SiteData> {
  return writeFile(DATA_FILE, data);
}

/** مسودة لوحة التحكم: تُكتب هنا كل تعديلات المشرف. */
export async function readDraft(): Promise<SiteData | null> {
  return readFile(DRAFT_FILE);
}

export async function hasDraft(): Promise<boolean> {
  return (await readDraft()) !== null;
}

export async function writeDraft(data: SiteData): Promise<SiteData> {
  return writeFile(DRAFT_FILE, data);
}

/** ما تعرضه اللوحة: المسودة إن وُجدت، وإلا المنشور. */
export async function readWorkingCopy(): Promise<SiteData> {
  return (await readDraft()) ?? (await readSite());
}

export async function updateDraft(
  mutate: (data: SiteData) => SiteData | void,
): Promise<SiteData> {
  const current = await readWorkingCopy();
  const draft: SiteData = {
    ...current,
    series: current.series.map((s) => ({ ...s, videos: s.videos ? [...s.videos] : undefined })),
    settings: { ...current.settings },
    packs: current.packs.map((p) => ({ ...p })),
    plans: current.plans.map((p) => ({ ...p })),
    templates: (current.templates ?? DEFAULT_TEMPLATES).map((t) => ({ ...t })),
    announcement: current.announcement ? { ...current.announcement } : null,
    updatedAt: current.updatedAt,
  };
  const result = mutate(draft) ?? draft;
  return writeDraft(result);
}

/** ناسخ المسودة فوق المنشور: هذه هي اللحظة الوحيدة التي يرى فيها الزائر التعديلات. */
export async function publishDraft(): Promise<SiteData> {
  const draft = await readDraft();
  if (!draft) return readSite();
  await writeFile(DATA_FILE, draft);
  await fs.rm(DRAFT_FILE, { force: true });
  return readSite();
}

export async function discardDraft(): Promise<SiteData> {
  await fs.rm(DRAFT_FILE, { force: true });
  return readSite();
}

/** عدد العناصر المختلفة بين المسودة والمنشور، لعرضه في شريط الحالة. */
export async function draftChanges(): Promise<number> {
  const draft = await readDraft();
  if (!draft) return 0;
  const published = await readSite();
  const byId = new Map(published.series.map((s) => [s.id, JSON.stringify(s)]));
  let changes = 0;
  for (const s of draft.series) {
    if (byId.get(s.id) !== JSON.stringify(s)) changes += 1;
    byId.delete(s.id);
  }
  changes += byId.size;
  if (JSON.stringify(draft.settings) !== JSON.stringify(published.settings)) changes += 1;
  if (JSON.stringify(draft.packs) !== JSON.stringify(published.packs)) changes += 1;
  if (JSON.stringify(draft.plans) !== JSON.stringify(published.plans)) changes += 1;
  if (JSON.stringify(draft.announcement) !== JSON.stringify(published.announcement)) changes += 1;
  return changes;
}
