# Architecture

## Content: draft vs published
- `data/site.json` is the **published** copy and the only one the public reads (`src/app/api/site/route.ts`).
- `data/site.draft.json` stores every admin edit (`src/lib/server/content.ts`: `updateDraft`, `publishDraft`, `discardDraft`, `draftChanges`).
- Admin API (`src/app/api/admin/site/route.ts`) writes to the draft; `{action:"publish"}` copies the draft over the published file and deletes the draft; `{action:"discard"}` drops it.
- `/api/site?draft=1` returns the draft only to an admin session (preview link `/?draft=1`).

## Episodes
- `EpisodeVideo` (src/lib/data.ts) has `draft`, `publishAt`, `hook`, `poster`, `vipAccess`.
- `isEpisodeLive()` filters drafts and future releases; `episodesOf` uses it, and `/api/site` strips non-live videos from the public payload.
- Admin screens: `/admin` dashboard, `/admin/upload`, `/admin/episodes`, `/admin/notifications` (announcement composer).

## Announcement
- `SiteData.announcement` (src/lib/site.ts) is shown by `src/components/AnnouncementBar.tsx` inside `AppChrome` as a banner or ticker; pushes/banners outside the site are not implemented.

## Caveat
- The filesystem store is read-only on Vercel, so admin writes only persist in the preview/dev environment until content moves to Supabase.
