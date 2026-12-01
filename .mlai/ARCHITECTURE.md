# Architecture

## Supabase (in progress)
- Project: `tylhuejvokdhuxejoqhl` (`supabase/config.toml`) — the only Supabase project. The older `fckttatvhrrnohymnlju` project and its keys are not used anywhere.
- App variables: `SUPABASE_URL` (falls back to the ref in `supabase/config.toml`), `SUPABASE_SECRET_KEY` (server only; the script and the app also try `SUPABASE_SECRET_KEY_2`), `SUPABASE_PUBLISHABLE_KEY` (client), `SUPABASE_JWKS_URL`.
- DDL needs an admin credential: `SUPABASE_ACCESS_TOKEN` (`sbp_…`) or `SUPABASE_DB_URL`; otherwise paste `supabase/migrations/*.sql` in the SQL editor, then `node scripts/apply-supabase.mjs --seed-only`. **The schema is created and seeded on the project** (verified 2026-12-01: `GET /rest/v1/mashhad_content?select=id` returns `[{"id":1}]`; the seed reported 14 series, 4 packs, 3 plans, 3 templates). At runtime the site reads and writes Supabase when `SUPABASE_SECRET_KEY(_2)` is accepted, and falls back to `data/site.json` otherwise.
- `supabase/migrations/202611300001_mashhad_init.sql` applies cleanly on a fresh database (verified against local Postgres with `auth` stubs, twice in a row). It is all `mashhad_` prefixed; RLS on every table; balances, unlocks and VIP are written only by SECURITY DEFINER functions (`mashhad_unlock_episode`, `mashhad_claim_daily_reward`, `mashhad_purchase_pack`, `mashhad_grant_vip`, `mashhad_record_progress`); admins pass `mashhad_is_admin()` (plpgsql, because `mashhad_profiles` is created later in the same file).
- `scripts/apply-supabase.mjs` applies the migrations and seeds series/settings/packs/plans/templates/announcement from `data/site.json`, plus the `mashhad_content` row.

## Content: Supabase first, file as fallback
- `mashhad_content` (single row, id = 1) holds the whole site document: `site` = published, `draft` = admin working copy. No per-field mapping, so the draft/publish contract is identical on web and Android.
- `src/lib/server/content.ts` reads and writes that row through `src/lib/server/supabase.ts` (a small PostgREST client that picks the first accepted server key and caches it). It falls back to `data/site.json` / `data/site.draft.json` when the table or the key is unavailable — so the site works before and after the schema exists.
- Read cache is 1.2 s per process and is cleared on every write.
- `mashhad_settings.data` keeps the flat settings fields (`startingCoins`, `dailyReward`) that the SECURITY DEFINER functions read.

## Content: draft vs published (contract)
- `data/site.json` is the fallback published copy; `data/site.draft.json` the fallback draft (`src/lib/server/content.ts`).
- Admin API (`src/app/api/admin/site/route.ts`) reads the working copy (`GET`: `{site, draft, changes}`) and applies actions (`PUT`: `saveEpisode`, `publishEpisode`, `deleteEpisode`, `saveAnnouncement`, `launchAnnouncement`, `publish`, `discard`, `togglePublish`, `moveSeries`). `{action:"publish"}` copies the draft over the published copy; with Supabase active that is one upsert of `site` + `draft = null`.
- `/api/site?draft=1` returns the draft only to an admin session (preview link `/?draft=1`).

## Episodes
- `EpisodeVideo` (src/lib/data.ts) has `draft`, `publishAt`, `hook`, `poster`, `vipAccess`.
- `isEpisodeLive()` filters drafts and future releases; `episodesOf` uses it, and `/api/site` strips non-live videos from the public payload.
- Admin screens: `/admin` dashboard, `/admin/upload`, `/admin/episodes`, `/admin/notifications` (announcement composer).

## Announcement
- `SiteData.announcement` (src/lib/site.ts) is shown by `src/components/AnnouncementBar.tsx` inside `AppChrome` as a banner or ticker; pushes/banners outside the site are not implemented.

## Android app (android/)
- Native Kotlin + Jetpack Compose, no WebView. `MainActivity` hosts a NavHost (home, series, explore, search, recharge, paywall, me, library, admin); `PlayerActivity` is ExoPlayer.
- **Since 2.1.0 the app is standalone**: no `SITE_URL`, no `/api/site`, no `/api/admin/*`. `android/app/src/main/assets/site.json` is seeded into `filesDir/catalog.json` on first launch; the admin draft is `filesDir/catalog.draft.json`. `SiteRepository` takes `(filesDir, seedText)` so it is JVM-testable; `assets/demo/clip-1..6.mp4` back the fallback `asset:///demo/clip-N.mp4` clip URLs.
- The native admin panel is fully local: first entry creates a device admin password stored as a SHA-256 fingerprint in SharedPreferences (`Session.setupAdmin`), then `Session.action` applies the same action names as the web admin API (`saveEpisode` with `publishNow`, `publishEpisode`, `deleteEpisode`, `publish`, `discard`, `togglePublish`, `moveSeries`, `saveAnnouncement`, `launchAnnouncement`). "نشر فوري" and "نشر الآن" write straight to the published copy.
- Viewer hides videos with `draft = true` or a future `publishAt` (`Series.episodes()` in `data/Models.kt`); `ContentState` re-reads the catalog on every app start. `android/app/src/test/.../LocalCatalogTest.kt` covers the draft→publish, publish-now, schedule, delete and bad-URL paths with `./gradlew testDebugUnitTest`.
- User state (coins, unlocked episodes, favorites, watch history, VIP) lives in SharedPreferences on the device; Supabase Auth is not wired yet.
- Cairo font ships as static TTFs in `res/font` (instanced from the variable font).

## Caveat
- The filesystem store is read-only on Vercel, so admin writes only persist in the preview/dev environment until `mashhad_content` exists in Supabase.
- App-admin edits live only on that device: nothing syncs between the app, the web store and other devices yet.
