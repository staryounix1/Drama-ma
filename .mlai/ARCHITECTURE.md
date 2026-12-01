# Architecture

## Admin access (one real account, no shared password)
- `mashhad_profiles.role` ('user' | 'admin') is the only source of truth; `mashhad_is_admin()` gates every write policy.
- Web panel: `/admin/login` signs in with email + password through Supabase Auth (`signInAdmin` in `src/lib/server/auth.ts`), reads `role` with the user's own token, then sets the httpOnly cookie `mashhad_admin` = `uid.expires.hmac` (7 days, HMAC with `ADMIN_SESSION_SECRET`, falling back to the Supabase server key). `isAdmin()` re-checks the live role with the server key (60 s cache), so demotion takes effect without waiting for the cookie. The old shared password (`ADMIN_PASSWORD`, `mashhad2026`) is gone; `/api/admin/login` takes `{email,password}`.
- Login accepts the publishable key or, if none is set in the deployment, the server key as the GoTrue `apikey` (both are accepted by this project).
- Android: `CloudSession.isAdmin` is read from `mashhad_profiles.role` in `refreshProfile` and persisted; the "لوحة التحكم" row appears only for admins and `AdminRoot(isAdmin=…)` refuses everyone else with a "للمشرفين فقط" screen. The local device password still guards the local write actions.
- Promotion: `supabase/migrations/202612010003_mashhad_admin_role.sql` defines `public.mashhad_promote_admin(email)` (security definer, revoked from anon/authenticated). **Not applied yet** — the row for `younix.lox@gmail.com` was promoted directly with the service key (verified `role = 'admin'`). Roles cannot be self-assigned: `authenticated` holds UPDATE only on `display_name`.

## Supabase (in progress)
- Project: `tylhuejvokdhuxejoqhl` (`supabase/config.toml`) — the only Supabase project. The older `fckttatvhrrnohymnlju` project and its keys are not used anywhere.
- App variables: `SUPABASE_URL` (falls back to the ref in `supabase/config.toml`), `SUPABASE_SECRET_KEY` (server only; the script and the app also try `SUPABASE_SECRET_KEY_2`), `SUPABASE_PUBLISHABLE_KEY` / `SUPABASE_PUBLISHABLE_KEY_2` (client; for `tylhuejvokdhuxejoqhl` the working client key is **`_2`** — the unsuffixed publishable key is rejected with `Invalid API key`), `SUPABASE_JWKS_URL`.
- DDL needs an admin credential: `SUPABASE_ACCESS_TOKEN` (`sbp_…`) or `SUPABASE_DB_URL`; otherwise paste `supabase/migrations/*.sql` in the SQL editor, then `node scripts/apply-supabase.mjs --seed-only`. **The base schema is created and seeded** (verified 2026-12-01). At runtime the site reads and writes Supabase when `SUPABASE_SECRET_KEY(_2)` is accepted, and falls back to `data/site.json` otherwise. `SUPABASE_TOKEN` is not a Management API PAT (401 `JWT could not be decoded`).
- `supabase/migrations/202611300001_mashhad_init.sql` applies cleanly on a fresh database (verified against local Postgres with `auth` stubs, twice in a row). It is all `mashhad_` prefixed; RLS on every table; balances, unlocks and VIP are written only by SECURITY DEFINER functions (`mashhad_unlock_episode`, `mashhad_claim_daily_reward`, `mashhad_purchase_pack`, `mashhad_grant_vip`, `mashhad_record_progress`); admins pass `mashhad_is_admin()` (plpgsql, because `mashhad_profiles` is created later in the same file).
- `supabase/migrations/202612010002_mashhad_welcome_bonus.sql` adds `mashhad_profiles.welcome_bonus_at` and the SECURITY DEFINER RPC `mashhad_claim_welcome_bonus()` (50 coins once per account). **Not applied yet** — the app tolerates the missing function (`PGRST202`/404 is swallowed); paste this file in the SQL editor to enable the bonus.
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
- `SiteData.announcement` (src/lib/site.ts)
