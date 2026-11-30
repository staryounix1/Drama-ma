# Architecture

## Content: draft vs published
- `data/site.json` is the **published** copy and the only one the public reads (`src/app/api/site/route.ts`).
- `data/site.draft.json` stores every admin edit (`src/lib/server/content.ts`: `updateDraft`, `publishDraft`, `discardDraft`, `draftChanges`).
- Admin API (`src/app/api/admin/site/route.ts`) reads the working copy (`GET`: `{site, draft, changes}`) and applies actions (`PUT`: `saveEpisode`, `publishEpisode`, `deleteEpisode`, `saveAnnouncement`, `launchAnnouncement`, `publish`, `discard`, `togglePublish`, `moveSeries`). `{action:"publish"}` copies the draft over the published file and deletes the draft.
- `/api/site?draft=1` returns the draft only to an admin session (preview link `/?draft=1`).

## Episodes
- `EpisodeVideo` (src/lib/data.ts) has `draft`, `publishAt`, `hook`, `poster`, `vipAccess`.
- `isEpisodeLive()` filters drafts and future releases; `episodesOf` uses it, and `/api/site` strips non-live videos from the public payload.
- Admin screens: `/admin` dashboard, `/admin/upload`, `/admin/episodes`, `/admin/notifications` (announcement composer).

## Announcement
- `SiteData.announcement` (src/lib/site.ts) is shown by `src/components/AnnouncementBar.tsx` inside `AppChrome` as a banner or ticker; pushes/banners outside the site are not implemented.

## Android app (android/)
- Native Kotlin + Jetpack Compose, no WebView. `MainActivity` hosts a NavHost (home, series, explore, search, recharge, paywall, me, library, admin); `PlayerActivity` is ExoPlayer.
- Data layer mirrors the site contract: `ai.mashhad.app.data` (`SiteData`, `Series`, `EpisodeVideo`, `SiteRepository`, `Session`, `UserStore`). It reads `BuildConfig.SITE_URL`'s `/api/site` and caches JSON in `filesDir`.
- User state (coins, unlocked episodes, favorites, watch history, VIP) lives in SharedPreferences on the device.
- Admin panel is native: login via `/api/admin/login` (cookie `mashhad_admin`, stored in prefs), then the same admin API actions. It edits the site's draft.
- Cairo font ships as static TTFs in `res/font` (instanced from the variable font).

## Caveat
- The filesystem store is read-only on Vercel, so admin writes only persist in the preview/dev environment until content moves to Supabase.
