import "server-only";
import { promises as fs } from "node:fs";
import path from "node:path";
import {
  DEFAULT_PACKS,
  DEFAULT_PLANS,
  DEFAULT_SETTINGS,
  SEED_SITE,
  type SiteData,
} from "@/lib/site";

const DATA_FILE = path.join(process.cwd(), "data", "site.json");

let writeQueue: Promise<unknown> = Promise.resolve();

function normalize(raw: unknown): SiteData {
  const parsed = (raw ?? {}) as Partial<SiteData>;
  return {
    series: Array.isArray(parsed.series) ? parsed.series : SEED_SITE.series,
    settings: { ...DEFAULT_SETTINGS, ...(parsed.settings ?? {}) },
    packs: Array.isArray(parsed.packs) && parsed.packs.length ? parsed.packs : DEFAULT_PACKS,
    plans: Array.isArray(parsed.plans) && parsed.plans.length ? parsed.plans : DEFAULT_PLANS,
    updatedAt: parsed.updatedAt ?? new Date(0).toISOString(),
  };
}

export async function readSite(): Promise<SiteData> {
  try {
    const raw = await fs.readFile(DATA_FILE, "utf8");
    return normalize(JSON.parse(raw));
  } catch {
    return SEED_SITE;
  }
}

export async function writeSite(data: SiteData): Promise<SiteData> {
  const next: SiteData = { ...data, updatedAt: new Date().toISOString() };
  writeQueue = writeQueue.then(async () => {
    await fs.mkdir(path.dirname(DATA_FILE), { recursive: true });
    const tmp = `${DATA_FILE}.tmp`;
    await fs.writeFile(tmp, JSON.stringify(next, null, 2), "utf8");
    await fs.rename(tmp, DATA_FILE);
  });
  await writeQueue;
  return next;
}

export async function updateSite(
  mutate: (data: SiteData) => SiteData | void,
): Promise<SiteData> {
  const current = await readSite();
  const draft: SiteData = {
    ...current,
    series: [...current.series],
    settings: { ...current.settings },
    packs: [...current.packs],
    plans: [...current.plans],
  };
  const result = mutate(draft) ?? draft;
  return writeSite(result);
}
