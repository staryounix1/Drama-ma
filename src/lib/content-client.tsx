"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import type { Series } from "@/lib/data";
import {
  DEFAULT_PACKS,
  DEFAULT_PLANS,
  DEFAULT_SETTINGS,
  SEED_SITE,
  visibleSeries,
  type CoinPack,
  type SiteSettings,
  type VipPlan,
} from "@/lib/site";

type PublicContent = {
  series: Series[];
  settings: SiteSettings;
  packs: CoinPack[];
  plans: VipPlan[];
};

type Ctx = PublicContent & {
  ready: boolean;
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
};

export function ContentProvider({ children }: { children: React.ReactNode }) {
  const [content, setContent] = useState<PublicContent>(INITIAL);
  const [ready, setReady] = useState(false);
  const [tick, setTick] = useState(0);

  useEffect(() => {
    let alive = true;
    fetch("/api/site", { cache: "no-store" })
      .then((r) => (r.ok ? r.json() : null))
      .then((data: PublicContent | null) => {
        if (!alive || !data) return;
        setContent({
          series: data.series ?? INITIAL.series,
          settings: { ...DEFAULT_SETTINGS, ...(data.settings ?? {}) },
          packs: data.packs ?? DEFAULT_PACKS,
          plans: data.plans ?? DEFAULT_PLANS,
        });
        setReady(true);
      })
      .catch(() => setReady(true));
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
    () => ({ ...content, ready, getSeries, searchSeries, seriesByGenre, refresh }),
    [content, ready, getSeries, searchSeries, seriesByGenre, refresh],
  );

  return <ContentContext.Provider value={value}>{children}</ContentContext.Provider>;
}

export function useContent(): Ctx {
  const ctx = useContext(ContentContext);
  if (!ctx) throw new Error("useContent must be used inside ContentProvider");
  return ctx;
}
