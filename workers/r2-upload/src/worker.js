import {
  PRESIGN_SECONDS,
  buildObjectKey,
  contentTypeFor,
  errorText,
  parseBearer,
  presignDelete,
  presignPut,
  publicUrlFor,
  randomTag,
  validateSignInput,
} from "./core.js";

const CORS = {
  "access-control-allow-origin": "*",
  "access-control-allow-headers": "authorization, content-type",
  "access-control-allow-methods": "POST, OPTIONS",
  "access-control-max-age": "86400",
};

function json(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "content-type": "application/json; charset=utf-8", ...CORS },
  });
}

class HttpError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

/** يتحقق أن التوكن توكن Supabase صالح وأن صاحبه مشرف (mashhad_profiles.role = 'admin'). */
async function requireAdmin(env, request) {
  const token = parseBearer(request.headers.get("authorization"));
  if (!token) throw new HttpError(401, "يلزم تسجيل الدخول");
  const headers = {
    apikey: env.SUPABASE_PUBLISHABLE_KEY,
    authorization: `Bearer ${token}`,
  };

  const userResponse = await fetch(`${env.SUPABASE_URL}/auth/v1/user`, { headers });
  if (!userResponse.ok) throw new HttpError(401, "الجلسة منتهية — سجّل الدخول من جديد");
  const user = await userResponse.json().catch(() => null);
  if (!user?.id) throw new HttpError(401, "الجلسة منتهية — سجّل الدخول من جديد");

  const adminResponse = await fetch(`${env.SUPABASE_URL}/rest/v1/rpc/mashhad_is_admin`, {
    method: "POST",
    headers: { ...headers, "content-type": "application/json" },
    body: "{}",
  });
  if (!adminResponse.ok) {
    const text = await adminResponse.text().catch(() => "");
    throw new HttpError(403, errorText(text, adminResponse.status));
  }
  const isAdmin = (await adminResponse.json().catch(() => false)) === true;
  if (!isAdmin) throw new HttpError(403, "هذا الحساب ليس مشرفًا");
  return user;
}

async function handleSign(env, request) {
  await requireAdmin(env, request);
  const input = await request.json().catch(() => null);
  const checked = validateSignInput(input);
  if (!checked.ok) throw new HttpError(400, checked.error);

  const { filename, contentType, seriesId, n } = checked.value;
  const key = buildObjectKey({ seriesId, n, filename, tag: randomTag() });
  const uploadUrl = await presignPut(env, key, contentType);
  const expiresAt = Date.now() + PRESIGN_SECONDS * 1000;

  return json({
    key,
    uploadUrl,
    method: "PUT",
    contentType,
    headers: { "Content-Type": contentType },
    publicUrl: publicUrlFor(env, key),
    expiresAt,
  });
}

async function handleDelete(env, request) {
  await requireAdmin(env, request);
  const body = await request.json().catch(() => null);
  const key = String(body?.key ?? "").trim();
  if (!key.startsWith("episodes/") || key.includes("..")) {
    throw new HttpError(400, "مفتاح غير صالح");
  }
  const url = await presignDelete(env, key);
  const response = await fetch(url, { method: "DELETE" });
  if (!response.ok && response.status !== 404) {
    const text = await response.text().catch(() => "");
    throw new HttpError(502, errorText(text, response.status));
  }
  return json({ deleted: true, key });
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: CORS });

    try {
      if (request.method === "GET" && url.pathname === "/health") {
        return json({
          ok: true,
          configured: Boolean(env.R2_ACCOUNT_ID && env.R2_PUBLIC_BASE && env.R2_ACCESS_KEY_ID),
        });
      }
      if (request.method === "POST" && url.pathname === "/sign") return await handleSign(env, request);
      if (request.method === "POST" && url.pathname === "/delete") return await handleDelete(env, request);
      return json({ error: "not found" }, 404);
    } catch (error) {
      if (error instanceof HttpError) return json({ error: error.message }, error.status);
      const message = error?.message ?? "خطأ غير متوقع";
      // لا نكشف تفاصيل المفتاح/التوقيع: رسالة عامة مع رمز 500.
      const known = ["R2_PUBLIC_BASE غير مضبوط"].includes(message);
      return json({ error: known ? message : "تعذّر تجهيز رابط الرفع" }, 500);
    }
  },
};

// يُصدَّر للاختبارات
export { buildObjectKey, contentTypeFor, parseBearer, validateSignInput };
