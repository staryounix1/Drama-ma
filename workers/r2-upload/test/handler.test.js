import { afterEach, test } from "node:test";
import assert from "node:assert/strict";
import worker from "../src/worker.js";

const env = {
  R2_ACCOUNT_ID: "acct123",
  R2_BUCKET: "mashhad-videos",
  R2_PUBLIC_BASE: "https://pub-test.r2.dev",
  R2_ACCESS_KEY_ID: "AKIAEXAMPLEKEY",
  R2_SECRET_ACCESS_KEY: "secret-value-not-real",
  SUPABASE_URL: "https://proj.supabase.co",
  SUPABASE_PUBLISHABLE_KEY: "pub-key",
};

function signRequest(token) {
  const headers = { "content-type": "application/json" };
  if (token) headers.authorization = `Bearer ${token}`;
  return new Request("https://worker.example/sign", {
    method: "POST",
    headers,
    body: JSON.stringify({ seriesId: "th-1", n: 2, filename: "a.mp4", size: 2048, contentType: "video/mp4" }),
  });
}

function mockSupabase({ admin }) {
  globalThis.fetch = async (input) => {
    const url = String(input?.url ?? input);
    if (url.endsWith("/auth/v1/user")) return new Response(JSON.stringify({ id: "u1" }), { status: 200 });
    if (url.endsWith("/rpc/mashhad_is_admin")) return new Response(JSON.stringify(admin), { status: 200 });
    throw new Error(`unexpected fetch: ${url}`);
  };
}

afterEach(() => {
  delete globalThis.fetch;
});

test("/sign بلا توكن يعيد 401", async () => {
  const response = await worker.fetch(signRequest(null), env);
  assert.equal(response.status, 401);
});

test("/sign بحساب ليس مشرفًا يعيد 403", async () => {
  mockSupabase({ admin: false });
  const response = await worker.fetch(signRequest("user-token"), env);
  assert.equal(response.status, 403);
  assert.match((await response.json()).error, /ليس مشرفًا/);
});

test("/sign لمشرف يعيد رابط PUT موقّعًا ورابطًا عامًا", async () => {
  mockSupabase({ admin: true });
  const response = await worker.fetch(signRequest("admin-token"), env);
  assert.equal(response.status, 200);
  const body = await response.json();
  assert.match(body.key, /^episodes\/th-1\/2-[0-9a-f]{8}\.mp4$/);
  assert.equal(body.method, "PUT");
  assert.equal(body.contentType, "video/mp4");
  assert.equal(body.publicUrl, `https://pub-test.r2.dev/${body.key}`);
  const upload = new URL(body.uploadUrl);
  assert.equal(upload.searchParams.get("X-Amz-Algorithm"), "AWS4-HMAC-SHA256");
  assert.equal(upload.pathname, `/mashhad-videos/${body.key}`);
});

test("/sign يرفض امتدادًا غير فيديو بالرمز 400", async () => {
  mockSupabase({ admin: true });
  const request = new Request("https://worker.example/sign", {
    method: "POST",
    headers: { "content-type": "application/json", authorization: "Bearer admin-token" },
    body: JSON.stringify({ seriesId: "s", n: 1, filename: "x.exe", size: 10 }),
  });
  const response = await worker.fetch(request, env);
  assert.equal(response.status, 400);
  assert.match((await response.json()).error, /امتداد/);
});

test("/health يعمل ويبلّغ عن الإعداد", async () => {
  const response = await worker.fetch(new Request("https://worker.example/health"), env);
  assert.equal(response.status, 200);
  assert.equal((await response.json()).configured, true);
});
