// منطق نقي بلا شبكة: يُستخدم من worker.js ومن الاختبارات.
import { AwsClient } from "aws4fetch";

export const MAX_BYTES = 4 * 1024 ** 3; // سقف PUT واحد في R2 هو 5GiB؛ نترك هامشًا.
export const PRESIGN_SECONDS = 3600;
export const ALLOWED_EXTENSIONS = ["mp4", "mkv", "webm", "m4v", "mov"];

const CONTENT_TYPES = {
  mp4: "video/mp4",
  m4v: "video/mp4",
  mov: "video/quicktime",
  mkv: "video/x-matroska",
  webm: "video/webm",
};

export function contentTypeFor(name) {
  const ext = String(name ?? "").split(".").pop()?.toLowerCase() ?? "";
  return CONTENT_TYPES[ext] ?? null;
}

/** يبقي حروفًا وأرقامًا وشرطة فقط، حتى لا يخرج المفتاح عن المسار المتوقع. */
export function slug(value, fallback = "series") {
  const clean = String(value ?? "")
    .toLowerCase()
    .replace(/[^a-z0-9_-]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 40);
  return clean || fallback;
}

export function randomTag(bytes = 4) {
  const view = new Uint8Array(bytes);
  crypto.getRandomValues(view);
  return Array.from(view, (b) => b.toString(16).padStart(2, "0")).join("");
}

export function buildObjectKey({ seriesId, n, filename, tag }) {
  const ext = String(filename ?? "").split(".").pop()?.toLowerCase() ?? "";
  if (!ALLOWED_EXTENSIONS.includes(ext)) throw new Error("unsupported-extension");
  const episode = Number.parseInt(String(n), 10);
  if (!Number.isInteger(episode) || episode < 1 || episode > 99999) throw new Error("bad-episode-number");
  return `episodes/${slug(seriesId)}/${episode}-${slug(tag, "0000")}.${ext}`;
}

export function parseBearer(headerValue) {
  const match = /^Bearer\s+(.+)$/i.exec(String(headerValue ?? "").trim());
  return match ? match[1].trim() : "";
}

/** يتحقق من جسم طلب التوقيع ويعيد قيمة منظّفة أو رسالة خطأ عربية. */
export function validateSignInput(input) {
  const body = input && typeof input === "object" ? input : {};
  const filename = String(body.filename ?? "").trim();
  if (!filename) return { ok: false, error: "اسم الملف مطلوب" };
  const contentType = contentTypeFor(filename);
  if (!contentType) {
    return { ok: false, error: "امتداد غير مدعوم: استخدم MP4 أو MKV أو WEBM أو MOV" };
  }
  if (body.contentType && String(body.contentType).toLowerCase() !== contentType) {
    return { ok: false, error: `نوع الملف لا يطابق الامتداد (${contentType})` };
  }
  const size = Number(body.size ?? 0);
  if (!Number.isFinite(size) || size <= 0) return { ok: false, error: "حجم الملف غير معروف" };
  if (size > MAX_BYTES) return { ok: false, error: "حجم الملف يتجاوز 4 جيجابايت" };
  const seriesId = String(body.seriesId ?? "").trim();
  if (!slug(seriesId, "")) return { ok: false, error: "رقم المسلسل مطلوب" };
  const n = Number.parseInt(String(body.n ?? ""), 10);
  if (!Number.isInteger(n) || n < 1) return { ok: false, error: "رقم الحلقة مطلوب" };
  return { ok: true, value: { filename, contentType, size, seriesId, n } };
}

export function publicUrlFor(env, key) {
  const base = String(env.R2_PUBLIC_BASE ?? "").trim().replace(/\/+$/, "");
  if (!base) throw new Error("R2_PUBLIC_BASE غير مضبوط");
  return `${base}/${key}`;
}

function aws(env) {
  return new AwsClient({
    accessKeyId: env.R2_ACCESS_KEY_ID,
    secretAccessKey: env.R2_SECRET_ACCESS_KEY,
    service: "s3",
    region: "auto",
  });
}

function objectUrl(env, key) {
  return new URL(
    `https://${env.R2_ACCOUNT_ID}.r2.cloudflarestorage.com/${env.R2_BUCKET}/${key}`,
  );
}

/** يوقّع رابط PUT واحد بمفتاح R2 السري (SigV4 عبر aws4fetch) بلا أي اتصال بـR2. */
export async function presignPut(env, key, contentType, expiresIn = PRESIGN_SECONDS) {
  const url = objectUrl(env, key);
  url.searchParams.set("X-Amz-Expires", String(expiresIn));
  const signed = await aws(env).sign(url.toString(), {
    method: "PUT",
    headers: { "content-type": contentType },
    aws: { signQuery: true, allHeaders: true },
  });
  return signed.url;
}

export async function presignDelete(env, key) {
  const url = objectUrl(env, key);
  url.searchParams.set("X-Amz-Expires", "60");
  const signed = await aws(env).sign(url.toString(), {
    method: "DELETE",
    aws: { signQuery: true },
  });
  return signed.url;
}

export function errorText(text, status) {
  const trimmed = String(text ?? "").trim();
  if (!trimmed) return `فشل الطلب (${status})`;
  try {
    const parsed = JSON.parse(trimmed);
    const message = parsed?.error_description ?? parsed?.message ?? parsed?.error;
    if (typeof message === "string" && message) return message;
  } catch {
    // ليس JSON: نعيد نصًا مختصرًا.
  }
  return trimmed.slice(0, 160);
}
