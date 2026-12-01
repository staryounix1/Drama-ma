#!/usr/bin/env node
// Applies supabase/migrations/*.sql to the Mashhad project and seeds the
// catalogue from data/site.json.
//
//   SUPABASE_URL=https://<ref>.supabase.co          (defaults to supabase/config.toml)
//   SUPABASE_SECRET_KEY=...                          (server key; falls back to *_2)
//   SUPABASE_ACCESS_TOKEN=sbp_...  or  SUPABASE_DB_URL=postgresql://...   (apply migrations)
//   node scripts/apply-supabase.mjs [--seed-only]
//
// Without a working secret key the script stops before touching anything.

import { readFile, readdir } from "node:fs/promises";
import path from "node:path";

const root = path.resolve(import.meta.dirname, "..");
const seedOnly = process.argv.includes("--seed-only");

const configText = await readFile(path.join(root, "supabase", "config.toml"), "utf8").catch(() => "");
const projectRef = configText.match(/^project_id\s*=\s*"([^"]+)"/m)?.[1];
const url = process.env.SUPABASE_URL || (projectRef ? `https://${projectRef}.supabase.co` : "");
const candidates = [
  process.env.SUPABASE_SECRET_KEY,
  process.env.SUPABASE_SECRET_KEY_2,
  process.env.MASHHAD_SUPABASE_SECRET_KEY,
].filter(Boolean);
const token = process.env.SUPABASE_ACCESS_TOKEN || process.env.SUPABASE_TOKEN;

if (!url || !candidates.length) {
  console.error(
    "Missing SUPABASE_URL and SUPABASE_SECRET_KEY.\n" +
      "Add them to Vault (Settings > Vault) for the project the app should use."
  );
  process.exit(1);
}

const ref = new URL(url).hostname.split(".")[0];

async function pickSecret() {
  for (const key of candidates) {
    const res = await fetch(`${url}/rest/v1/`, { headers: { apikey: key, Authorization: `Bearer ${key}` } });
    if (res.ok) return key;
  }
  console.error(`No supplied key is accepted by ${url}. Check SUPABASE_SECRET_KEY in Vault.`);
  process.exit(1);
}

const secret = await pickSecret();

function headers(extra = {}) {
  return { apikey: secret, Authorization: `Bearer ${secret}`, ...extra };
}

async function rest(table, init = {}) {
  const res = await fetch(`${url}/rest/v1/${table}`, {
    ...init,
    headers: headers({
      "Content-Type": "application/json",
      Prefer: "resolution=merge-duplicates,return=minimal",
      ...(init.headers || {}),
    }),
  });
  if (!res.ok) {
    throw new Error(`${table}: HTTP ${res.status} ${(await res.text()).slice(0, 400)}`);
  }
}

const dbUrl = process.env.MASHHAD_SUPABASE_DB_URL || process.env.SUPABASE_DB_URL;

async function applyWithPsql(files) {
  const { spawnSync } = await import("node:child_process");
  for (const file of files) {
    const res = spawnSync("psql", [dbUrl, "-v", "ON_ERROR_STOP=1", "-q", "-f", path.join(root, "supabase", "migrations", file)], {
      stdio: "inherit",
    });
    if (res.status !== 0) throw new Error(`${file}: psql exited with ${res.status}`);
    console.log(`applied ${file}`);
  }
}

async function applyMigrations() {
  const dir = path.join(root, "supabase", "migrations");
  const files = (await readdir(dir)).filter((f) => f.endsWith(".sql")).sort();

  if (dbUrl) return applyWithPsql(files);

  if (!token || !token.startsWith("sbp_")) {
    console.error(
      "Creating the tables needs one of:\n" +
        "  SUPABASE_ACCESS_TOKEN=sbp_...   (Supabase account access token)\n" +
        "  SUPABASE_DB_URL=postgresql://... (project database connection string)\n" +
        "or run supabase/migrations/*.sql in the Supabase SQL editor first, then use --seed-only."
    );
    process.exit(1);
  }

  for (const file of files) {
    const query = await readFile(path.join(dir, file), "utf8");
    const res = await fetch(`https://api.supabase.com/v1/projects/${ref}/database/query`, {
      method: "POST",
      headers: { Authorization: `Bearer ${token}`, "Content-Type": "application/json" },
      body: JSON.stringify({ query }),
    });
    const body = await res.text();
    if (!res.ok) throw new Error(`${file}: HTTP ${res.status} ${body.slice(0, 600)}`);
    console.log(`applied ${file}`);
  }
}

async function seed() {
  const site = JSON.parse(await readFile(path.join(root, "data", "site.json"), "utf8"));

  await rest("mashhad_settings", { method: "POST", body: JSON.stringify({ id: 1, data: site.settings }) });

  // The document the website and the app render. `draft` stays untouched so a
  // re-seed never throws away an admin's unpublished work.
  await rest("mashhad_content", {
    method: "POST",
    headers: { Prefer: "resolution=merge-duplicates,return=minimal" },
    body: JSON.stringify({ id: 1, site }),
  });

  const series = (site.series || []).map((s, i) => ({
    id: s.id,
    title: s.title,
    tagline: s.tagline ?? "",
    synopsis: s.synopsis ?? "",
    genres: s.genres ?? [],
    mood: s.mood ?? 1,
    episode_count: s.episodeCount ?? 0,
    free_episodes: s.freeEpisodes ?? 5,
    unlock_cost: s.unlockCost ?? 50,
    rating: s.rating ?? 0,
    views: s.views ?? 0,
    year: s.year ?? new Date().getFullYear(),
    status: s.status ?? "يُعرض",
    cast_members: s.cast ?? [],
    tags: s.tags ?? [],
    special_episodes: s.specialEpisodes ?? {},
    hot: Boolean(s.hot),
    is_new: Boolean(s.isNew),
    published: s.published !== false,
    sort_order: i,
  }));
  if (series.length) await rest("mashhad_series", { method: "POST", body: JSON.stringify(series) });

  const episodes = (site.series || []).flatMap((s) =>
    (s.videos || []).map((v) => ({
      series_id: s.id,
      n: v.n,
      title: v.title ?? null,
      src: v.src,
      hook: v.hook ?? null,
      poster: v.poster ?? null,
      duration: v.duration ?? null,
      vip_access: Boolean(v.vipAccess),
      draft: Boolean(v.draft),
      publish_at: v.publishAt ?? null,
    }))
  );
  if (episodes.length) {
    await rest("mashhad_episodes", {
      method: "POST",
      headers: { Prefer: "resolution=merge-duplicates,return=minimal" },
      body: JSON.stringify(episodes),
    });
  }

  const packs = (site.packs || []).map((p, i) => ({
    id: p.id, coins: p.coins, bonus: p.bonus ?? 0, price: p.price, active: true, sort_order: i,
  }));
  if (packs.length) await rest("mashhad_coin_packs", { method: "POST", body: JSON.stringify(packs) });

  const plans = (site.plans || []).map((p, i) => ({
    id: p.id, days: p.days, label: p.label, note: p.note ?? null,
    price: p.price, best: Boolean(p.best), active: true, sort_order: i,
  }));
  if (plans.length) await rest("mashhad_vip_plans", { method: "POST", body: JSON.stringify(plans) });

  const templates = (site.templates || []).map((t) => ({
    id: t.id, title: t.title, body: t.body, active: true,
  }));
  if (templates.length) await rest("mashhad_message_templates", { method: "POST", body: JSON.stringify(templates) });

  if (site.announcement?.message) {
    await rest("mashhad_announcements", {
      method: "POST",
      body: JSON.stringify({ message: site.announcement.message, kind: "banner", active: true }),
    });
  }

  console.log(
    `seeded ${series.length} series, ${episodes.length} episodes, ${packs.length} packs, ${plans.length} plans, ${templates.length} templates`
  );
}

if (!seedOnly) await applyMigrations();
await seed();
