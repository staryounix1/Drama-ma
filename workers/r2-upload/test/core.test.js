import { test } from "node:test";
import assert from "node:assert/strict";
import {
  MAX_BYTES,
  buildObjectKey,
  contentTypeFor,
  parseBearer,
  presignDelete,
  presignPut,
  publicUrlFor,
  slug,
  validateSignInput,
} from "../src/core.js";

const env = {
  R2_ACCOUNT_ID: "acct123",
  R2_BUCKET: "mashhad-videos",
  R2_PUBLIC_BASE: "https://pub-test.r2.dev/",
  R2_ACCESS_KEY_ID: "AKIAEXAMPLEKEY",
  R2_SECRET_ACCESS_KEY: "secret-value-not-real",
};

test("contentTypeFor يعرف امتدادات الفيديو ويرفض غيرها", () => {
  assert.equal(contentTypeFor("clip.mp4"), "video/mp4");
  assert.equal(contentTypeFor("Clip.MKV"), "video/x-matroska");
  assert.equal(contentTypeFor("clip.webm"), "video/webm");
  assert.equal(contentTypeFor("notes.pdf"), null);
  assert.equal(contentTypeFor(""), null);
});

test("slug ينظّف المعرّف ويحصر الطول", () => {
  assert.equal(slug("ذئب-المدينة"), "series");
  assert.equal(slug("th-12_ab"), "th-12_ab");
  assert.equal(slug("a/b c"), "a-b-c");
  assert.equal(slug("x".repeat(60)).length, 40);
});

test("buildObjectKey يبني مسارًا آمنًا", () => {
  const key = buildObjectKey({ seriesId: "zaib-almadina", n: 3, filename: "ep.MP4", tag: "ab12cd34" });
  assert.equal(key, "episodes/zaib-almadina/3-ab12cd34.mp4");
  assert.throws(() => buildObjectKey({ seriesId: "s", n: 1, filename: "x.exe", tag: "t" }), /unsupported/);
  assert.throws(() => buildObjectKey({ seriesId: "s", n: 0, filename: "x.mp4", tag: "t" }), /episode/);
});

test("validateSignInput يقبل الطلب الصحيح", () => {
  const result = validateSignInput({ seriesId: "th-1", n: 2, filename: "a.mp4", size: 1024 });
  assert.equal(result.ok, true);
  assert.equal(result.value.contentType, "video/mp4");
});

test("validateSignInput يرفض الحالات الخاطئة برسائل عربية", () => {
  assert.equal(validateSignInput({ n: 1, filename: "a.mp4", size: 1 }).ok, false);
  assert.match(validateSignInput({ seriesId: "s", n: 1, filename: "a.rar", size: 1 }).error, /امتداد/);
  assert.match(validateSignInput({ seriesId: "s", n: 1, filename: "a.mp4", size: 0 }).error, /حجم/);
  assert.match(
    validateSignInput({ seriesId: "s", n: 1, filename: "a.mp4", size: MAX_BYTES + 1 }).error,
    /يتجاوز/,
  );
  assert.match(
    validateSignInput({ seriesId: "s", n: 1, filename: "a.mp4", size: 10, contentType: "video/webm" }).error,
    /لا يطابق/,
  );
  assert.match(validateSignInput({ seriesId: "s", n: 0, filename: "a.mp4", size: 10 }).error, /رقم الحلقة/);
});

test("parseBearer يقرأ التوكن فقط عند الصيغة الصحيحة", () => {
  assert.equal(parseBearer("Bearer abc.def"), "abc.def");
  assert.equal(parseBearer("bearer  abc"), "abc");
  assert.equal(parseBearer("Basic abc"), "");
  assert.equal(parseBearer(null), "");
});

test("publicUrlFor يزيل الشرطة الأخيرة من الأساس", () => {
  assert.equal(publicUrlFor(env, "episodes/a/1-b.mp4"), "https://pub-test.r2.dev/episodes/a/1-b.mp4");
  assert.throws(() => publicUrlFor({ R2_PUBLIC_BASE: "" }, "k"), /R2_PUBLIC_BASE/);
});

test("presignPut يوقّع query ويثبّت Content-Type في التوقيع", async () => {
  const url = new URL(await presignPut(env, "episodes/s/1-abcd.mp4", "video/mp4", 3600));
  assert.equal(url.host, "acct123.r2.cloudflarestorage.com");
  assert.equal(url.pathname, "/mashhad-videos/episodes/s/1-abcd.mp4");
  assert.equal(url.searchParams.get("X-Amz-Algorithm"), "AWS4-HMAC-SHA256");
  assert.equal(url.searchParams.get("X-Amz-Expires"), "3600");
  // aws4fetch يضمّن host دائمًا، ويضيف content-type لأننا وقّعناه صراحةً.
  const signedHeaders = (url.searchParams.get("X-Amz-SignedHeaders") ?? "").split(";").sort();
  assert.deepEqual(signedHeaders, ["content-type", "host"]);
  assert.match(url.searchParams.get("X-Amz-Signature") ?? "", /^[0-9a-f]{64}$/);
});

test("presignDelete يوقّع DELETE بلا Content-Type", async () => {
  const url = new URL(await presignDelete(env, "episodes/s/1-abcd.mp4"));
  assert.equal(url.searchParams.get("X-Amz-SignedHeaders"), "host");
  assert.equal(url.searchParams.get("X-Amz-Expires"), "60");
});
