"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import type { Series } from "@/lib/data";
import {
  DEFAULT_PACKS,
  DEFAULT_PLANS,
  DEFAULT_SETTINGS,
  SEED_SITE,
  isPublished,
  visibleSeries,
  type Announcement,
  type CoinPack,
  type SiteSettings,
  type VipPlan,
} from "@/lib/site";

type PublicContent = {
  series: Series[];
  settings: SiteSettings;
  packs: CoinPack[];
  plans: VipPlan[];
  announcement: Announcement | null;
};

type Ctx = PublicContent & {
  ready: boolean;
  error: boolean;
  getSeries: (id: string) => Series | undefined;
  searchSeries: (query: string) => Series[];
  seriesByGenre: (genre: string) => Series[];
  refresh: () => void;
};

const ContentContext = createContext<Ctx | null>(null);

const INITIAL: PublicContent = {
  series: visibleSeries(SEED_SITE),
  settings: DEFAULT_SETTINGS,
  packs: DEFAULT_PACKS,
  plans: DEFAULT_PLANS,
  announcement: null,
};

export function ContentProvider({ children }: { children: React.ReactNode }) {
  const [content, setContent] = useState<PublicContent>(INITIAL);
  const [ready, setReady] = useState(false);
  const [error, setError] = useState(false);
  const [tick, setTick] = useState(0);

  useEffect(() => {
    let alive = true;
    setError(false);
    const draftFlag =
      typeof window !== "undefined" &&
      new URLSearchParams(window.location.search).get("draft") === "1";
    fetch(`/api/site${draftFlag ? "?draft=1" : ""}`, { cache: "no-store" })
      .then((r) => {
        if (!r.ok) throw new Error(`site ${r.status}`);
        return r.json();
      })
      .then((data: PublicContent | null) => {
        if (!alive) return;
        if (!data) throw new Error("site payload missing");
        setContent({
          series: data.series ? data.series.filter(isPublished) : INITIAL.series,
          settings: { ...DEFAULT_SETTINGS, ...(data.settings ?? {}) },
          packs: data.packs ?? DEFAULT_PACKS,
          plans: data.plans ?? DEFAULT_PLANS,
          announcement: data.announcement ?? null,
        });
        setReady(true);
      })
      .catch(() => {
        if (!alive) return;
        setError(true);
        setReady(true);
      });
    return () => {
      alive = false;
    };
  }, [tick]);

  const refresh = useCallback(() => setTick((n) => n + 1), []);

  const getSeries = useCallback(
    (id: string) => content.series.find((s) => s.id === id),
    [content.series],
  );

  const searchSeries = useCallback(
    (query: string) => {
      const q = query.trim();
      if (!q) return [];
      return content.series.filter((s) =>
        [s.title, s.tagline, ...s.genres, ...s.tags, ...s.cast].some((field) =>
          field.includes(q),
        ),
      );
    },
    [content.series],
  );

  const seriesByGenre = useCallback(
    (genre: string) => content.series.filter((s) => s.genres.includes(genre)),
    [content.series],
  );

  const value = useMemo<Ctx>(
    () => ({ ...content, ready, error, getSeries, searchSeries, seriesByGenre, refresh }),
    [content, ready, error, getSeries, searchSeries, seriesByGenre, refresh],
  );

  return <ContentContext.Provider value={value}>{children}</ContentContext.Provider>;
}

export function useContent(): Ctx {
  const ctx = useContext(ContentContext);
  if (!ctx) throw new Error("useContent must be used inside ContentProvider");
  return ctx;
}
