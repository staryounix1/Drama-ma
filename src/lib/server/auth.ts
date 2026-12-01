import "server-only";
import { createHmac, timingSafeEqual } from "node:crypto";
import { cookies } from "next/headers";
import { supabase, supabaseUrl } from "@/lib/server/supabase";

/**
 * Admin session: a real Supabase Auth account with `mashhad_profiles.role = 'admin'`.
 * The password is verified by Supabase, the role is read from the profile, and the
 * cookie holds a signed `uid.expires` pair so the panel does not re-login per page.
 * The role is re-checked against the database (cached for a minute), so demoting an
 * account takes effect without waiting for the cookie to expire.
 */

export const ADMIN_COOKIE = "mashhad_admin";

const SESSION_MS = 1000 * 60 * 60 * 24 * 7;
const ROLE_TTL_MS = 60_000;

type AdminSession = { userId: string; expires: number };
type SignInResult = { ok: true; userId: string; expires: number } | { ok: false; error: string };

function signingSecret(): string {
  return (
    process.env.ADMIN_SESSION_SECRET ||
    process.env.SUPABASE_SECRET_KEY_2 ||
    process.env.SUPABASE_SECRET_KEY ||
    "mashhad-admin-session-v1"
  );
}

function sign(value: string): string {
  return createHmac("sha256", signingSecret()).update(value).digest("hex");
}

function safeEqual(a: string, b: string): boolean {
  const left = Buffer.from(a);
  const right = Buffer.from(b);
  return left.length === right.length && timingSafeEqual(left, right);
}

function authApiKeys(): string[] {
  const keys = [
    process.env.SUPABASE_PUBLISHABLE_KEY_2,
    process.env.SUPABASE_PUBLISHABLE_KEY,
    process.env.SUPABASE_SECRET_KEY_2,
    process.env.SUPABASE_SECRET_KEY,
  ].filter((key): key is string => Boolean(key));
  return [...new Set(keys)];
}

export function encodeSession(session: AdminSession): string {
  const payload = `${session.userId}.${session.expires}`;
  return `${payload}.${sign(payload)}`;
}

function decodeSession(value: string | undefined): AdminSession | null {
  if (!value) return null;
  const parts = value.split(".");
  if (parts.length !== 3) return null;
  const [userId, expires, signature] = parts;
  if (!safeEqual(sign(`${userId}.${expires}`), signature)) return null;
  const expiry = Number(expires);
  if (!Number.isFinite(expiry) || expiry < Date.now()) return null;
  return { userId, expires: expiry };
}

/** Signs in with email/password and returns the id of the account if it is an admin. */
export async function signInAdmin(email: string, password: string): Promise<SignInResult> {
  const url = supabaseUrl();
  const keys = authApiKeys();
  if (!url || keys.length === 0) {
    return { ok: false, error: "Supabase غير مهيأ في هذا النشر." };
  }
  if (!email.includes("@") || password.length === 0) {
    return { ok: false, error: "أدخل البريد الإلكتروني وكلمة المرور." };
  }

  let lastError = "تعذّر تسجيل الدخول.";
  for (const key of keys) {
    let res: Response;
    try {
      res = await fetch(`${url}/auth/v1/token?grant_type=password`, {
        method: "POST",
        headers: { apikey: key, "Content-Type": "application/json" },
        body: JSON.stringify({ email: email.trim(), password }),
        cache: "no-store",
      });
    } catch {
      return { ok: false, error: "تعذّر الاتصال بالخادم." };
    }
    if (!res.ok) {
      const body = (await res.json().catch(() => null)) as Record<string, unknown> | null;
      const reason = String(body?.error_description ?? body?.msg ?? body?.message ?? "");
      if (res.status === 401 && /api key/i.test(reason)) {
        lastError = "مفتاح العميل في الخادم مرفوض.";
        continue;
      }
      lastError =
        res.status === 400 || res.status === 401
          ? "البريد الإلكتروني أو كلمة المرور غير صحيحة."
          : res.status === 429
            ? "محاولات كثيرة — انتظر قليلًا ثم أعد المحاولة."
            : "تعذّر تسجيل الدخول.";
      return { ok: false, error: lastError };
    }
    const session = (await res.json().catch(() => null)) as {
      access_token?: string;
      user?: { id?: string };
    } | null;
    const userId = session?.user?.id;
    const accessToken = session?.access_token;
    if (!userId || !accessToken) return { ok: false, error: "استجابة غير مفهومة من الخادم." };

    const role = await roleFor(userId, accessToken, key, url);
    if (role !== "admin") {
      return { ok: false, error: "هذا الحساب ليس مشرفًا." };
    }
    return { ok: true, userId, expires: Date.now() + SESSION_MS };
  }
  return { ok: false, error: lastError };
}

async function roleFor(
  userId: string,
  accessToken: string,
  apikey: string,
  url: string,
): Promise<string | null> {
  try {
    const res = await fetch(
      `${url}/rest/v1/mashhad_profiles?select=role&id=eq.${encodeURIComponent(userId)}`,
      { headers: { apikey, Authorization: `Bearer ${accessToken}` }, cache: "no-store" },
    );
    if (!res.ok) return null;
    const rows = (await res.json()) as { role?: string }[];
    return rows[0]?.role ?? null;
  } catch {
    return null;
  }
}

const roleCache = new Map<string, { role: string; at: number }>();

/** Re-reads the live role with the server key; null when it cannot be checked. */
async function liveRole(userId: string): Promise<string | null> {
  const cached = roleCache.get(userId);
  if (cached && Date.now() - cached.at < ROLE_TTL_MS) return cached.role;
  const endpoint = await supabase();
  if (!endpoint) return null;
  try {
    const res = await fetch(
      `${endpoint.url}/rest/v1/mashhad_profiles?select=role&id=eq.${encodeURIComponent(userId)}`,
      {
        headers: { apikey: endpoint.key, Authorization: `Bearer ${endpoint.key}` },
        cache: "no-store",
      },
    );
    if (!res.ok) return null;
    const rows = (await res.json()) as { role?: string }[];
    const role = rows[0]?.role ?? null;
    if (role) roleCache.set(userId, { role, at: Date.now() });
    return role;
  } catch {
    return null;
  }
}

export async function isAdmin(): Promise<boolean> {
  const jar = await cookies();
  const session = decodeSession(jar.get(ADMIN_COOKIE)?.value);
  if (!session) return false;
  const role = await liveRole(session.userId);
  // No server key (file-only deployment): the sign-in already checked the role.
  return role === null ? true : role === "admin";
}

export async function adminUserId(): Promise<string | null> {
  const jar = await cookies();
  return decodeSession(jar.get(ADMIN_COOKIE)?.value)?.userId ?? null;
}

export function sessionCookieMaxAge(): number {
  return Math.floor(SESSION_MS / 1000);
}
