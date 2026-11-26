"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from "react";
import { useContent } from "@/lib/content-client";

export type HistoryItem = {
  id: string;
  ep: number;
  progress: number;
  at: number;
};

export type Settings = {
  autoNext: boolean;
  speed: number;
  muted: boolean;
  dataSaver: boolean;
  notifications: boolean;
};

type State = {
  coins: number;
  unlocked: string[];
  favorites: string[];
  history: HistoryItem[];
  vipUntil: number;
  nickname: string;
  settings: Settings;
};

const STORAGE_KEY = "mashhad.state.v1";

const DEFAULT_STATE: State = {
  coins: 500,
  unlocked: [],
  favorites: [],
  history: [],
  vipUntil: 0,
  nickname: "ضيف",
  settings: {
    autoNext: true,
    speed: 1,
    muted: false,
    dataSaver: false,
    notifications: true,
  },
};

type Ctx = State & {
  hydrated: boolean;
  isUnlocked: (id: string, ep: number, freeEpisodes: number) => boolean;
  isVip: boolean;
  unlock: (id: string, ep: number, cost: number) => boolean;
  addCoins: (amount: number) => void;
  startVip: (days: number) => void;
  toggleFavorite: (id: string) => void;
  isFavorite: (id: string) => boolean;
  recordProgress: (item: HistoryItem) => void;
  lastWatched: (id: string) => HistoryItem | undefined;
  setSetting: <K extends keyof Settings>(key: K, value: Settings[K]) => void;
  setNickname: (value: string) => void;
  reset: () => void;
  ready: boolean;
};

const StoreContext = createContext<Ctx | null>(null);

function loadState(): State {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_STATE;
    const parsed = JSON.parse(raw) as Partial<State>;
    return {
      ...DEFAULT_STATE,
      ...parsed,
      settings: { ...DEFAULT_STATE.settings, ...(parsed.settings ?? {}) },
    };
  } catch {
    return DEFAULT_STATE;
  }
}

export function StoreProvider({ children }: { children: React.ReactNode }) {
  const { settings: siteSettings, ready } = useContent();
  const [state, setState] = useState<State>(DEFAULT_STATE);
  const [hydrated, setHydrated] = useState(false);
  const initRef = useRef(false);
  const coinsRef = useRef(false);
  const hadStoredRef = useRef(false);

  useEffect(() => {
    if (initRef.current) return;
    initRef.current = true;
    try {
      hadStoredRef.current = !!window.localStorage.getItem(STORAGE_KEY);
    } catch {
      hadStoredRef.current = false;
    }
    setState(loadState());
    setHydrated(true);
  }, []);

  useEffect(() => {
    if (!ready || coinsRef.current) return;
    coinsRef.current = true;
    if (!hadStoredRef.current && siteSettings.startingCoins !== DEFAULT_STATE.coins) {
      setState((prev) =>
        prev.unlocked.length === 0 && prev.history.length === 0
          ? { ...prev, coins: siteSettings.startingCoins }
          : prev,
      );
    }
  }, [ready, siteSettings.startingCoins]);

  useEffect(() => {
    if (!hydrated) return;
    try {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      /* storage full or blocked: the app keeps running in memory */
    }
  }, [state, hydrated]);

  const isVip = state.vipUntil > Date.now();

  const isUnlocked = useCallback(
    (id: string, ep: number, freeEpisodes: number) =>
      ep <= freeEpisodes || state.unlocked.includes(`${id}:${ep}`),
    [state.unlocked],
  );

  const unlock = useCallback(
    (id: string, ep: number, cost: number) => {
      const key = `${id}:${ep}`;
      if (state.unlocked.includes(key)) return true;
      if (state.coins < cost) return false;
      setState((prev) =>
        prev.unlocked.includes(key)
          ? prev
          : { ...prev, coins: prev.coins - cost, unlocked: [...prev.unlocked, key] },
      );
      return true;
    },
    [state.coins, state.unlocked],
  );

  const addCoins = useCallback((amount: number) => {
    setState((prev) => ({ ...prev, coins: Math.max(0, prev.coins + amount) }));
  }, []);

  const startVip = useCallback((days: number) => {
    setState((prev) => ({
      ...prev,
      vipUntil: Math.max(Date.now(), prev.vipUntil) + days * 86_400_000,
    }));
  }, []);

  const toggleFavorite = useCallback((id: string) => {
    setState((prev) => ({
      ...prev,
      favorites: prev.favorites.includes(id)
        ? prev.favorites.filter((f) => f !== id)
        : [...prev.favorites, id],
    }));
  }, []);

  const isFavorite = useCallback(
    (id: string) => state.favorites.includes(id),
    [state.favorites],
  );

  const recordProgress = useCallback((item: HistoryItem) => {
    setState((prev) => {
      const rest = prev.history.filter((h) => h.id !== item.id);
      return {
        ...prev,
        history: [item, ...rest].slice(0, 30),
      };
    });
  }, []);

  const lastWatched = useCallback(
    (id: string) => state.history.find((h) => h.id === id),
    [state.history],
  );

  const setSetting = useCallback(
    <K extends keyof Settings>(key: K, value: Settings[K]) => {
      setState((prev) => ({ ...prev, settings: { ...prev.settings, [key]: value } }));
    },
    [],
  );

  const setNickname = useCallback((value: string) => {
    setState((prev) => ({ ...prev, nickname: value.trim().slice(0, 24) || "ضيف" }));
  }, []);

  const reset = useCallback(() => {
    setState({ ...DEFAULT_STATE, coins: siteSettings.startingCoins });
  }, [siteSettings.startingCoins]);

  const value = useMemo<Ctx>(
    () => ({
      ...state,
      hydrated,
      isVip,
      isUnlocked,
      unlock,
      addCoins,
      startVip,
      toggleFavorite,
      isFavorite,
      recordProgress,
      lastWatched,
      setSetting,
      setNickname,
      reset,
      ready: true,
    }),
    [
      state,
      hydrated,
      isVip,
      isUnlocked,
      unlock,
      addCoins,
      startVip,
      toggleFavorite,
      isFavorite,
      recordProgress,
      lastWatched,
      setSetting,
      setNickname,
      reset,
    ],
  );

  return <StoreContext.Provider value={value}>{children}</StoreContext.Provider>;
}

export function useStore(): Ctx {
  const ctx = useContext(StoreContext);
  if (!ctx) throw new Error("useStore must be used inside StoreProvider");
  return ctx;
}
