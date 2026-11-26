export type NativePlayer = {
  isNative?: () => boolean;
  play: (url: string, title: string, episode: number) => void;
  prefetch?: (url: string) => void;
};

declare global {
  interface Window {
    MashhadNative?: NativePlayer;
  }
}

export function nativePlayer(): NativePlayer | null {
  if (typeof window === "undefined") return null;
  return window.MashhadNative ?? null;
}
