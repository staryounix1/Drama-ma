import "server-only";
import { readFileSync } from "node:fs";
import path from "node:path";

/**
 * Minimal PostgREST client for the Mashhad project.
 *
 * The server key never leaves the server. Keys are tried in order and the first
 * one the project accepts is reused; a rejected key means Supabase is treated
 * as not configured, so callers fall back to the file store.
 */

export type Endpoint = { url: string; key: string };

let resolved: Endpoint | null | undefined;

function projectUrl(): string {
  if (process.env.SUPABASE_URL) return process.env.SUPABASE_URL.replace(/\/+$/, "");
  try {
    const config = readFileSync(path.join(process.cwd(), "supabase", "config.toml"), "utf8");
    const ref = config.match(/^project_id\s*=\s*"([^"]+)"/m)?.[1];
    if (ref) return `https://${ref}.supabase.co`;
  } catch {
    // no config file in this deployment
  }
  return "";
}

/** The project URL, or "" when neither the env nor the config file names one. */
export function supabaseUrl(): string {
  return projectUrl();
}

function serverKeys(): string[] {
  return [process.env.SUPABASE_SECRET_KEY, process.env.SUPABASE_SECRET_KEY_2].filter(
    (key): key is string => Boolean(key),
  );
}

async function acceptKey(url: string, key: string): Promise<boolean> {
  try {
    const res = await fetch(`${url}/rest/v1/`, {
      headers: { apikey: key, Authorization: `Bearer ${key}` },
      cache: "no-store",
    });
    return res.ok;
  } catch {
    return false;
  }
}

/** The endpoint to use, or null when no URL/key pair works (offline or unset). */
export async function supabase(): Promise<Endpoint | null> {
  if (resolved !== undefined) return resolved;
  const url = projectUrl();
  if (!url) return (resolved = null);
  for (const key of serverKeys()) {
    if (await acceptKey(url, key)) return (resolved = { url, key });
  }
  return (resolved = null);
}

export function supabaseHeaders(key: string, extra: Record<string, string> = {}) {
  return { apikey: key, Authorization: `Bearer ${key}`, ...extra };
}

/** True when a server key is accepted by the project (used by status screens). */
export async function supabaseReady(): Promise<boolean> {
  return (await supabase()) !== null;
}
