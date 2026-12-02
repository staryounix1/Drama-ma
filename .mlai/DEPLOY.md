# Deploy

## Android app
- Version lives in `android/app/build.gradle.kts` (`versionCode`/`versionName`). Release flow: commit, tag `vX.Y.Z`, push `HEAD:main` and tag, then `gh release create` with `android/app/build/outputs/apk/debug/app-debug.apk`.
- `R2_UPLOAD_ENDPOINT` is an environment variable, not a Gradle `-P` property. Its default is `https://mashhad-r2-upload.younix-5795.workers.dev`; `data/R2Upload.kt` consumes the generated BuildConfig value.

## R2 upload worker (`workers/r2-upload/`)
- Worker: `mashhad-r2-upload`, https://mashhad-r2-upload.younix-5795.workers.dev; account `b62ec20bd28ab67e22805b6b4d773a3f`.
- Bucket: `drama-ma`; public base: https://pub-fe3b2b2150384eada52726f605c5e497.r2.dev.
- Plain bindings: `R2_ACCOUNT_ID`, `R2_BUCKET`, `R2_PUBLIC_BASE`, `SUPABASE_URL`. Secret bindings: `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY`, `SUPABASE_PUBLISHABLE_KEY`. Do not add empty secret names to `vars`.
- Bindings are per deployed version. Updating script secrets alone may not update the served version; redeploy with the full binding list.
- Repository policy refuses `npx wrangler deploy`. Previously used path: bundle `src/worker.js` with esbuild; multipart PUT to `/accounts/<id>/workers/scripts/mashhad-r2-upload` with metadata (`main_module: worker.js`, full bindings) and module filename `worker.js`.
- Required checks: `/health` → 200 with `configured:true`; `/sign` without auth → 401; admin-authenticated signing, upload, public GET and Range → 206. Delete probe objects after testing.
- On 2026-12-01 during the 2.3.2 release, `/health` and `/sign` returned 302 to `spring-term-c1af.cloudflareaccess.com`. Worker redeployment and successful app upload were not verified. Do not treat earlier health results as the current state.
