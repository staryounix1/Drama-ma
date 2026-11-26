"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import type { SiteData } from "@/lib/site";

type Action =
  | { action: "saveSeries"; series: SiteData["series"][number] }
  | { action: "deleteSeries"; id: string }
  | { action: "togglePublish"; id: string }
  | { action: "moveSeries"; id: string; direction: "up" | "down" }
  | { action: "saveSettings"; settings: Partial<SiteData["settings"]> }
  | { action: "saveCommerce"; packs?: SiteData["packs"]; plans?: SiteData["plans"] };

type Ctx = {
  site: SiteData | null;
  loading: boolean;
  error: string | null;
  save: (action: Action) => Promise<boolean>;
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
  const [tick, setTick] = useState(0);

  useEffect(() => {
    if (initialSite && tick === 0) return;
    let alive = true;
    setLoading(true);
    fetch("/api/admin/site", { cache: "no-store" })
      .then(async (r) => {
        if (r.status === 401) {
          router.replace("/admin/login");
          return null;
        }
        if (!r.ok) throw new Error("تعذر تحميل البيانات");
        return (await r.json()) as SiteData;
      })
      .then((data) => {
        if (!alive || !data) return;
        setSite(data);
        setError(null);
      })
      .catch((e: Error) => alive && setError(e.message))
      .finally(() => alive && setLoading(false));
    return () => {
      alive = false;
    };
  }, [tick, router, initialSite]);

  const reload = useCallback(() => setTick((n) => n + 1), []);

  const save = useCallback(
    async (action: Action) => {
      setError(null);
      try {
        const res = await fetch("/api/admin/site", {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(action),
        });
        if (res.status === 401) {
          router.replace("/admin/login");
          return false;
        }
        const data = await res.json();
        if (!res.ok) throw new Error(data.error ?? "فشل الحفظ");
        setSite(data.site as SiteData);
        return true;
      } catch (e) {
        setError(e instanceof Error ? e.message : "فشل الحفظ");
        return false;
      }
    },
    [router],
  );

  const value = useMemo<Ctx>(
    () => ({ site, loading, error, save, reload }),
    [site, loading, error, save, reload],
  );

  return <AdminContext.Provider value={value}>{children}</AdminContext.Provider>;
}

export function useAdmin(): Ctx {
  const ctx = useContext(AdminContext);
  if (!ctx) throw new Error("useAdmin must be used inside AdminProvider");
  return ctx;
}
