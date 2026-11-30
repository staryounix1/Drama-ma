"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import type { SiteData } from "@/lib/site";
import type { EpisodeVideo } from "@/lib/data";

export type AdminAction =
  | { action: "saveSeries"; series: SiteData["series"][number] }
  | { action: "deleteSeries"; id: string }
  | { action: "togglePublish"; id: string }
  | { action: "moveSeries"; id: string; direction: "up" | "down" }
  | { action: "saveSettings"; settings: Partial<SiteData["settings"]> }
  | { action: "saveCommerce"; packs?: SiteData["packs"]; plans?: SiteData["plans"] }
  | { action: "saveEpisode"; seriesId: string; episode: EpisodeVideo }
  | { action: "deleteEpisode"; seriesId: string; n: number }
  | { action: "publishEpisode"; seriesId: string; n: number }
  | { action: "saveAnnouncement"; announcement: NonNullable<SiteData["announcement"]> }
  | { action: "launchAnnouncement" }
  | { action: "stopAnnouncement" }
  | { action: "saveTemplate"; template: NonNullable<SiteData["templates"]>[number] };

type Ctx = {
  site: SiteData | null;
  loading: boolean;
  error: string | null;
  draft: boolean;
  changes: number;
  save: (action: AdminAction) => Promise<boolean>;
  publish: () => Promise<boolean>;
  discard: () => Promise<boolean>;
  reload: () => void;
};

const AdminContext = createContext<Ctx | null>(null);

export function AdminProvider({
  children,
  initialSite = null,
}: {
  children: React.ReactNode;
  initialSite?: SiteData | null;
}) {
  const router = useRouter();
  const [site, setSite] = useState<SiteData | null>(initialSite);
  const [loading, setLoading] = useState(!initialSite);
  const [error, setError] = useState<string | null>(null);
  const [draft, setDraft] = useState(false);
  const [changes, setChanges] = useState(0);
  const [tick, setTick] = useState(0);

  useEffect(() => {
    let alive = true;
    setLoading(true);
    fetch("/api/admin/site", { cache: "no-store" })
      .then(async (r) => {
        if (r.status === 401) {
          router.replace("/admin/login");
          return null;
        }
        if (!r.ok) throw new Error("تعذر تحميل البيانات");
        return (await r.json()) as { site: SiteData; draft: boolean; changes: number };
      })
      .then((data) => {
        if (!alive || !data) return;
        setSite(data.site);
        setDraft(Boolean(data.draft));
        setChanges(Number(data.changes ?? 0));
        setError(null);
      })
      .catch((e: Error) => alive && setError(e.message))
      .finally(() => alive && setLoading(false));
    return () => {
      alive = false;
    };
  }, [tick, router]);

  const reload = useCallback(() => setTick((n) => n + 1), []);

  const request = useCallback(
    async (payload: Record<string, unknown>): Promise<boolean> => {
      setError(null);
      try {
        const res = await fetch("/api/admin/site", {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        });
        if (res.status === 401) {
          router.replace("/admin/login");
          return false;
        }
        const data = await res.json();
        if (!res.ok) throw new Error(data.error ?? "فشل الحفظ");
        setSite(data.site as SiteData);
        setDraft(Boolean(data.draft));
        setChanges(Number(data.changes ?? (data.draft ? 1 : 0)));
        return true;
      } catch (e) {
        setError(e instanceof Error ? e.message : "فشل الحفظ");
        return false;
      }
    },
    [router],
  );

  const save = useCallback((action: AdminAction) => request(action), [request]);
  const publish = useCallback(() => request({ action: "publish" }), [request]);
  const discard = useCallback(() => request({ action: "discard" }), [request]);

  const value = useMemo<Ctx>(
    () => ({ site, loading, error, draft, changes, save, publish, discard, reload }),
    [site, loading, error, draft, changes, save, publish, discard, reload],
  );

  return <AdminContext.Provider value={value}>{children}</AdminContext.Provider>;
}

export function useAdmin(): Ctx {
  const ctx = useContext(AdminContext);
  if (!ctx) throw new Error("useAdmin must be used inside AdminProvider");
  return ctx;
}
