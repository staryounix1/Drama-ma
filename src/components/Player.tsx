"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useCallback, useEffect, useRef, useState } from "react";
import type { Episode, Series } from "@/lib/data";
import { formatDuration } from "@/lib/data";
import { useStore } from "@/lib/store";
import { nativePlayer, type NativePlayer } from "@/lib/native-player";
import {
  BackIcon,
  CheckIcon,
  ChevronIcon,
  CloseIcon,
  CoinIcon,
  HeartIcon,
  ListIcon,
  LockIcon,
  PauseIcon,
  PlayIcon,
  ShareIcon,
  SpeedIcon,
  VolumeIcon,
} from "./Icons";

const SPEEDS = [0.75, 1, 1.25, 1.5, 2];

function clock(seconds: number) {
  if (!Number.isFinite(seconds) || seconds < 0) return "0:00";
  const m = Math.floor(seconds / 60);
  const s = Math.floor(seconds % 60);
  return `${m}:${String(s).padStart(2, "0")}`;
}

export default function Player({
  series,
  ep,
  episodes,
  adSeconds = 5,
}: {
  series: Series;
  ep: Episode;
  episodes: Episode[];
  adSeconds?: number;
}) {
  const router = useRouter();
  const {
    coins,
    isVip,
    isUnlocked,
    unlock,
    isFavorite,
    toggleFavorite,
    recordProgress,
    settings,
    setSetting,
    hydrated,
  } = useStore();

  const videoRef = useRef<HTMLVideoElement | null>(null);
  const touchY = useRef<number | null>(null);
  const [playing, setPlaying] = useState(false);
  const [time, setTime] = useState(0);
  const [duration, setDuration] = useState(0);
  const [showEpisodes, setShowEpisodes] = useState(false);
  const [showSpeed, setShowSpeed] = useState(false);
  const [adLeft, setAdLeft] = useState<number | null>(null);
  const [toast, setToast] = useState<string | null>(null);
  const [ended, setEnded] = useState(false);
  const [flash, setFlash] = useState<"play" | "pause" | null>(null);
  const [videoError, setVideoError] = useState(false);
  const [loadKey, setLoadKey] = useState(0);
  const [buffering, setBuffering] = useState(false);
  const [offline, setOffline] = useState(false);
  const [retries, setRetries] = useState(0);
  const retryTimer = useRef<number | null>(null);
  const resumeAt = useRef(0);
  const [nativeHost, setNativeHost] = useState<NativePlayer | null>(null);

  useEffect(() => {
    setNativeHost(nativePlayer());
  }, []);

  const unlocked = hydrated && (isVip || isUnlocked(series.id, ep.n, series.freeEpisodes));
  const nextEp = episodes.find((e) => e.n === ep.n + 1);
  const prevEp = episodes.find((e) => e.n === ep.n - 1);
  const nextUnlocked =
    !!nextEp && hydrated && (isVip || isUnlocked(series.id, nextEp.n, series.freeEpisodes));

  const [chrome, setChrome] = useState(true);
  const chromeTimer = useRef<number | null>(null);
  const chromeOn =
    chrome || !playing || showSpeed || showEpisodes || !unlocked || videoError;
  const chromeShown = chromeOn && !showSpeed && !showEpisodes;
  const sheetOpen = showSpeed || showEpisodes;

  const wake = useCallback(() => {
    setChrome(true);
    if (chromeTimer.current) window.clearTimeout(chromeTimer.current);
    if (playing) {
      chromeTimer.current = window.setTimeout(() => setChrome(false), 3200);
    }
  }, [playing]);

  useEffect(() => {
    wake();
    return () => {
      if (chromeTimer.current) window.clearTimeout(chromeTimer.current);
    };
  }, [wake, ep.n, unlocked]);

  const say = (message: string) => {
    setToast(message);
    window.setTimeout(() => setToast(null), 2200);
  };

  useEffect(() => {
    const v = videoRef.current;
    if (!v) return;
    v.playbackRate = settings.speed;
    v.muted = settings.muted;
  }, [settings.speed, settings.muted]);

  useEffect(() => {
    const v = videoRef.current;
    if (!v) return;
    v.pause();
    setEnded(false);
    setTime(0);
    setVideoError(false);
    setBuffering(false);
  }, [ep.n, loadKey]);

  useEffect(() => {
    setRetries(0);
    resumeAt.current = 0;
  }, [ep.n]);

  useEffect(() => {
    const goOffline = () => setOffline(true);
    const goOnline = () => {
      setOffline(false);
      retryLoad();
    };
    setOffline(!navigator.onLine);
    window.addEventListener("online", goOnline);
    window.addEventListener("offline", goOffline);
    return () => {
      window.removeEventListener("online", goOnline);
      window.removeEventListener("offline", goOffline);
    };
  }, []);

  useEffect(() => {
    return () => {
      if (retryTimer.current) window.clearTimeout(retryTimer.current);
    };
  }, []);

  const retryLoad = () => {
    const v = videoRef.current;
    if (v && Number.isFinite(v.currentTime)) resumeAt.current = v.currentTime;
    setVideoError(false);
    setLoadKey((k) => k + 1);
  };

  const onVideoError = () => {
    if (!navigator.onLine) {
      setOffline(true);
      setBuffering(false);
      setVideoError(true);
      return;
    }
    if (retries >= 3) {
      setVideoError(true);
      setBuffering(false);
      return;
    }
    setBuffering(true);
    const delay = 1200 * 2 ** retries;
    setRetries((r) => r + 1);
    if (retryTimer.current) window.clearTimeout(retryTimer.current);
    retryTimer.current = window.setTimeout(() => {
      retryTimer.current = null;
      retryLoad();
    }, delay);
  };

  useEffect(() => {
    const v = videoRef.current;
    if (!v || !unlocked || nativeHost || nativePlayer()) return;
    v.play()
      .then(() => setPlaying(true))
      .catch(() => setPlaying(false));
  }, [unlocked, ep.n, nativeHost]);

  useEffect(() => {
    if (!nativeHost?.prefetch || !unlocked || !nextEp || !nextUnlocked) return;
    nativeHost.prefetch(nextEp.clip);
  }, [nativeHost, unlocked, nextEp, nextUnlocked]);

  useEffect(() => {
    const timer = window.setInterval(() => {
      const v = videoRef.current;
      if (!v) return;
      setTime(v.currentTime);
      setDuration(Number.isFinite(v.duration) ? v.duration : 0);
    }, 250);
    return () => window.clearInterval(timer);
  }, []);

  useEffect(() => {
    const timer = window.setInterval(() => {
      const v = videoRef.current;
      if (!v || v.paused || !unlocked) return;
      const ratio = v.duration ? v.currentTime / v.duration : 0;
      recordProgress({ id: series.id, ep: ep.n, progress: ratio, at: Date.now() });
    }, 4000);
    return () => window.clearInterval(timer);
  }, [recordProgress, series.id, ep.n, unlocked]);

  useEffect(() => {
    if (adLeft === null) return;
    if (adLeft <= 0) {
      unlock(series.id, ep.n, 0);
      setAdLeft(null);
      say("تم فتح الحلقة بعد الإعلان");
      return;
    }
    const timer = window.setTimeout(() => setAdLeft((n) => (n === null ? null : n - 1)), 1000);
    return () => window.clearTimeout(timer);
  }, [adLeft, unlock, series.id, ep.n]);

  const togglePlay = () => {
    const v = videoRef.current;
    if (!v || !unlocked) return;
    if (nativeHost) {
      nativeHost.play(ep.clip, `${series.title} — الحلقة ${ep.n}`, ep.n);
      setFlash("play");
      window.setTimeout(() => setFlash(null), 550);
      return;
    }
    if (v.paused) {
      v.play().catch(() => undefined);
      setFlash("play");
    } else {
      v.pause();
      setFlash("pause");
    }
    window.setTimeout(() => setFlash(null), 550);
  };

  const goTo = (n: number) => {
    setShowEpisodes(false);
    router.push(`/watch/${series.id}/${n}`);
  };

  const goNext = () => {
    if (nextEp) goTo(nextEp.n);
    else say("أنت في آخر حلقة");
  };

  const goPrev = () => {
    if (prevEp) goTo(prevEp.n);
  };

  const seek = (ratio: number) => {
    const v = videoRef.current;
    if (!v || !duration) return;
    v.currentTime = Math.min(duration - 0.2, Math.max(0, ratio * duration));
  };

  const onEnded = () => {
    setPlaying(false);
    recordProgress({ id: series.id, ep: ep.n, progress: 1, at: Date.now() });
    if (nextEp && settings.autoNext && nextUnlocked) {
      goTo(nextEp.n);
      return;
    }
    setEnded(true);
  };

  const buyUnlock = () => {
    if (unlock(series.id, ep.n, ep.cost)) {
      say("تم فتح الحلقة");
    } else {
      say("رصيد العملات لا يكفي");
    }
  };

  const share = async () => {
    try {
      if (navigator.share) {
        await navigator.share({ title: `${series.title} — ${ep.title}`, url: window.location.href });
      } else {
        await navigator.clipboard.writeText(window.location.href);
        say("تم نسخ الرابط");
      }
    } catch {
      /* cancelled */
    }
  };

  const progressPct = duration ? Math.min(100, (time / duration) * 100) : 0;

  return (
    <div
      className="relative h-dvh w-full overflow-hidden bg-black"
      onPointerDown={wake}
      onPointerMove={wake}
      onTouchStart={(e) => {
        touchY.current = e.touches[0].clientY;
      }}
      onTouchEnd={(e) => {
        const start = touchY.current;
        touchY.current = null;
        if (start === null) return;
        const dy = e.changedTouches[0].clientY - start;
        if (Math.abs(dy) < 80) return;
        if (dy < 0) goNext();
        else goPrev();
      }}
      onKeyDown={(e) => {
        if (e.key === " ") {
          e.preventDefault();
          togglePlay();
        }
        if (e.key === "ArrowDown") goNext();
        if (e.key === "ArrowUp") goPrev();
      }}
      tabIndex={0}
    >
      <video
        ref={videoRef}
        key={ep.clip + ep.n + loadKey}
        src={ep.clip}
        playsInline
        preload="auto"
        className="absolute inset-0 h-full w-full object-cover md:h-[94dvh] md:w-auto md:max-w-none md:object-contain"
        onClick={() => {
          wake();
          togglePlay();
        }}
        onPlay={() => {
          setPlaying(true);
          setBuffering(false);
        }}
        onPlaying={() => setBuffering(false)}
        onCanPlay={() => setBuffering(false)}
        onLoadedData={() => setBuffering(false)}
        onLoadedMetadata={() => {
          const v = videoRef.current;
          if (!v || !resumeAt.current) return;
          v.currentTime = resumeAt.current;
          resumeAt.current = 0;
        }}
        onPause={() => setPlaying(false)}
        onWaiting={() => setBuffering(true)}
        onStalled={() => setBuffering(true)}
        onError={onVideoError}
        onEnded={onEnded}
      />

      {nextEp && nextUnlocked && nextEp.clip !== ep.clip && (
        <video
          key={`prefetch-${nextEp.n}`}
          src={nextEp.clip}
          preload="metadata"
          muted
          playsInline
          aria-hidden
          className="pointer-events-none absolute h-px w-px opacity-0"
        />
      )}

      {buffering && !videoError && !ended && !nativeHost && (
        <div className="pointer-events-none absolute inset-0 z-10 grid place-items-center">
          <span className="h-10 w-10 animate-spin rounded-full border-2 border-white/25 border-t-white" />
        </div>
      )}

      {nativeHost && unlocked && !videoError && (
        <button
          type="button"
          onClick={togglePlay}
          aria-label="تشغيل الحلقة في المشغّل الأصلي"
          className="absolute inset-0 z-10 grid place-items-center bg-black/35"
        >
          <span className="grid h-16 w-16 place-items-center rounded-full bg-white/95 text-black shadow-xl">
            <PlayIcon size={30} />
          </span>
          <span className="absolute bottom-28 rounded-full bg-black/60 px-3 py-1.5 text-[11px] font-bold text-white">
            مشغّل ExoPlayer • بث سلس وتخزين مؤقت
          </span>
        </button>
      )}

      {videoError && (
        <div className="absolute inset-0 z-20 grid place-items-center bg-black/75 px-6 text-center">
          <div>
            <p className="text-sm font-extrabold">
              {offline ? "لا يوجد اتصال بالإنترنت" : "تعذّر تحميل الفيديو"}
            </p>
            <p className="mx-auto mt-1 max-w-64 text-[11px] leading-relaxed text-white/60">
              {offline
                ? "أعد الاتصال بالشبكة وسيُعاد التشغيل من الموضع نفسه تلقائيًا."
                : "تأكد أن الرابط مباشر (mp4/webm) ومسموح بالوصول إليه من المتصفح، أو جرّب حلقة أخرى."}
            </p>
            <button
              type="button"
              onClick={() => {
                if (!navigator.onLine) {
                  setOffline(true);
                  return;
                }
                setOffline(false);
                retryLoad();
              }}
              className="mt-3 rounded-xl bg-rose px-4 py-2 text-xs font-extrabold text-white"
            >
              إعادة المحاولة
            </button>
          </div>
        </div>
      )}

      {offline && !videoError && (
        <div className="absolute inset-x-0 top-0 z-30 bg-gold px-3 py-1.5 text-center text-[11px] font-extrabold text-black">
          لا يوجد اتصال — سيستأنف التشغيل تلقائيًا عند عودة الشبكة
        </div>
      )}

      <div
        className={`pointer-events-none absolute inset-0 bg-gradient-to-b from-black/75 via-black/10 to-transparent transition-opacity duration-300 ${
          chromeOn ? "opacity-100" : "opacity-0"
        }`}
      />

      <div
        className="pointer-events-none absolute inset-x-0 top-0 z-30 h-[3px] bg-white/15"
        role="progressbar"
        aria-label="تقدّم الحلقة"
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={Math.round(progressPct)}
      >
        <div
          className="h-full bg-gradient-to-l from-gold to-rose"
          style={{ width: `${progressPct}%` }}
        />
      </div>

      <div className="pointer-events-none relative mx-auto flex h-full w-full max-w-[560px] flex-col">
        <header
          inert={!chromeShown}
          aria-hidden={!chromeShown}
          className={`flex items-start gap-2 p-3 transition-opacity duration-300 ${
            chromeShown ? "pointer-events-auto opacity-100" : "pointer-events-none opacity-0"
          } ${sheetOpen ? "hidden" : ""}`}
        >
          <button
            type="button"
            onClick={() => router.push(`/series/${series.id}`)}
            className="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-black/40 text-white backdrop-blur"
            aria-label="رجوع"
          >
            <BackIcon size={18} />
          </button>
          <div className="min-w-0 flex-1 pt-0.5">
            <Link
              href={`/series/${series.id}`}
              className="line-clamp-2 block text-[13px] font-extrabold leading-snug"
            >
              {series.title}
            </Link>
            <p className="truncate text-[11px] text-white">
              الحلقة {ep.n} من {episodes.length}
              {isVip && " • VIP"}
            </p>
          </div>
          <Link
            href="/recharge"
            className="flex items-center gap-1 rounded-full bg-black/40 px-2.5 py-1.5 text-[11px] font-bold text-gold backdrop-blur"
          >
            <CoinIcon size={14} />
            {coins.toLocaleString("en-US")}
          </Link>
        </header>

        <div className="flex-1" />

        {flash && (
          <div className="pointer-events-none absolute inset-0 grid place-items-center">
            <span className="animate-pop grid h-20 w-20 place-items-center rounded-full bg-black/45 text-white backdrop-blur">
              {flash === "play" ? <PlayIcon size={34} /> : <PauseIcon size={34} />}
            </span>
          </div>
        )}

        <div
          inert={!chromeShown}
          aria-hidden={!chromeShown}
          className={`relative flex items-end gap-3 p-3 transition-opacity duration-300 ${
            chromeShown ? "pointer-events-auto opacity-100" : "pointer-events-none opacity-0"
          } ${sheetOpen ? "hidden" : ""}`}
        >
          <div className="pointer-events-none absolute inset-x-0 bottom-0 top-[-90px] bg-gradient-to-t from-black/92 via-black/65 to-transparent" />
          <div className="relative min-w-0 flex-1">
            <p className="inline-block max-w-full rounded-lg bg-black/60 px-2 py-1 text-xs leading-relaxed text-white">
              {series.tagline}
            </p>

            <div className="mt-3 flex items-center gap-2">
              <span className="w-9 text-[10px] tabular-nums text-white drop-shadow">{clock(time)}</span>
              <div className="relative h-6 flex-1">
                <div className="absolute inset-x-0 top-1/2 h-[3px] -translate-y-1/2 rounded-full bg-white/25">
                  <div className="h-full rounded-full bg-rose" style={{ width: `${progressPct}%` }} />
                </div>
                <input
                  type="range"
                  min={0}
                  max={1000}
                  value={Math.round(progressPct * 10)}
                  onChange={(e) => seek(Number(e.target.value) / 1000)}
                  aria-label="شريط التقدم"
                  className="absolute inset-0 w-full cursor-pointer opacity-0"
                  dir="ltr"
                />
                <span
                  className="pointer-events-none absolute top-1/2 h-2.5 w-2.5 -translate-y-1/2 rounded-full bg-white shadow"
                  style={{ right: `calc(${progressPct}% - 5px)` }}
                />
              </div>
              <span className="w-9 text-end text-[10px] tabular-nums text-white drop-shadow">
                {clock(duration)}
              </span>
            </div>

            <div className="mt-2 flex items-center justify-between">
              <p className="rounded-md bg-black/60 px-2 py-1 text-[11px] text-white">
                اسحب لأعلى للحلقة التالية • اسحب لأسفل للسابقة
              </p>
              <button
                type="button"
                onClick={goNext}
                className="flex items-center gap-1 rounded-lg bg-white/12 px-2.5 py-1.5 text-[11px] font-bold text-white"
              >
                التالية
                <ChevronIcon size={12} dir="up" />
              </button>
            </div>
          </div>

          <div className="flex flex-col items-center gap-3 pb-2">
            <button
              type="button"
              onClick={() => toggleFavorite(series.id)}
              className="flex flex-col items-center gap-1 text-[10px] font-bold text-white"
            >
              <span className="grid h-10 w-10 place-items-center rounded-full bg-black/40 backdrop-blur">
                <HeartIcon size={19} filled={hydrated && isFavorite(series.id)} className={isFavorite(series.id) ? "text-rose" : ""} />
              </span>
              {isFavorite(series.id) ? "محفوظ" : "أعجبني"}
            </button>
            <button
              type="button"
              onClick={share}
              className="flex flex-col items-center gap-1 text-[10px] font-bold text-white"
            >
              <span className="grid h-10 w-10 place-items-center rounded-full bg-black/40 backdrop-blur">
                <ShareIcon size={19} />
              </span>
              مشاركة
            </button>
            <button
              type="button"
              onClick={() => setShowSpeed((v) => !v)}
              className="flex flex-col items-center gap-1 text-[10px] font-bold text-white"
            >
              <span className="grid h-10 w-10 place-items-center rounded-full bg-black/40 backdrop-blur">
                <SpeedIcon size={19} />
              </span>
              {settings.speed}x
            </button>
            <button
              type="button"
              onClick={() => setSetting("muted", !settings.muted)}
              className="flex flex-col items-center gap-1 text-[10px] font-bold text-white"
            >
              <span className="grid h-10 w-10 place-items-center rounded-full bg-black/40 backdrop-blur">
                <VolumeIcon size={19} muted={settings.muted} />
              </span>
              {settings.muted ? "صامت" : "صوت"}
            </button>
            <button
              type="button"
              onClick={() => setShowEpisodes(true)}
              className="flex flex-col items-center gap-1 text-[10px] font-bold text-white"
            >
              <span className="grid h-10 w-10 place-items-center rounded-full bg-black/40 backdrop-blur">
                <ListIcon size={19} />
              </span>
              الحلقات
            </button>
            <button
              type="button"
              onClick={togglePlay}
              className="grid h-10 w-10 place-items-center rounded-full bg-white/15 backdrop-blur"
              aria-label={playing ? "إيقاف" : "تشغيل"}
            >
              {playing ? <PauseIcon size={18} /> : <PlayIcon size={18} />}
            </button>
          </div>
        </div>
      </div>

      {showSpeed && (
        <div className="animate-fade absolute inset-0 z-20 bg-black/40" onClick={() => setShowSpeed(false)}>
          <div
            className="animate-sheet absolute inset-x-0 bottom-0 rounded-t-3xl border-t border-white/10 bg-surface p-4"
            onClick={(e) => e.stopPropagation()}
          >
            <p className="mb-2 text-sm font-extrabold">سرعة التشغيل</p>
            <div className="flex flex-wrap gap-2">
              {SPEEDS.map((s) => (
                <button
                  key={s}
                  type="button"
                  onClick={() => {
                    setSetting("speed", s);
                    setShowSpeed(false);
                    if (videoRef.current) videoRef.current.playbackRate = s;
                  }}
                  className={`rounded-xl px-4 py-2 text-sm font-bold ${
                    settings.speed === s ? "bg-rose text-white" : "bg-white/8 text-muted"
                  }`}
                >
                  {s}x
                </button>
              ))}
            </div>
          </div>
        </div>
      )}

      {showEpisodes && (
        <div className="animate-fade absolute inset-0 z-30 bg-black/50" onClick={() => setShowEpisodes(false)}>
          <div
            className="animate-sheet absolute inset-x-0 bottom-0 max-h-[72dvh] rounded-t-3xl border-t border-white/10 bg-surface"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between p-4 pb-2">
              <div>
                <p className="text-sm font-extrabold">الحلقات</p>
                <p className="text-[11px] text-muted">
                  {series.episodeCount} حلقة • أول {series.freeEpisodes} مجانية
                </p>
              </div>
              <button type="button" onClick={() => setShowEpisodes(false)} className="text-muted">
                <CloseIcon size={18} />
              </button>
            </div>
            <div className="no-scrollbar max-h-[58dvh] overflow-y-auto px-3 pb-6">
              {episodes.map((item) => {
                const open = isVip || isUnlocked(series.id, item.n, series.freeEpisodes);
                const current = item.n === ep.n;
                return (
                  <button
                    key={item.n}
                    type="button"
                    onClick={() => goTo(item.n)}
                    className={`mb-1.5 flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-start ${
                      current ? "bg-rose/12 ring-1 ring-rose/40" : "hover:bg-white/5"
                    }`}
                  >
                    <span
                      className={`grid h-9 w-9 shrink-0 place-items-center rounded-lg text-xs font-extrabold ${
                        current ? "bg-rose text-white" : "bg-white/8 text-white/80"
                      }`}
                    >
                      {item.n}
                    </span>
                    <span className="min-w-0 flex-1">
                      <span className="block truncate text-sm font-bold">{item.title}</span>
                      <span className="block text-[10px] text-muted">
                        {formatDuration(item.duration)} •{" "}
                        {open ? "مفتوحة" : `${item.cost} عملة`}
                      </span>
                    </span>
                    {open ? (
                      <CheckIcon size={15} className="text-white/30" />
                    ) : (
                      <LockIcon size={15} className="text-gold/80" />
                    )}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {!unlocked && (
        <div className="animate-fade absolute inset-0 z-40 grid place-items-end bg-black/70 backdrop-blur-sm">
          <div className="animate-sheet pb-safe w-full rounded-t-[28px] bg-elevated ring-1 ring-line">
            <div className="p-5">
              <div className="mx-auto mb-4 h-1 w-10 rounded-full bg-white/20" />
              <span className="flex w-fit items-center gap-1 rounded-full bg-rose/15 px-2.5 py-1 text-[10px] font-bold text-rose-light ring-1 ring-rose/25">
                <LockIcon size={11} />
                الحلقة {ep.n}
              </span>
              <h2 className="mt-2 text-[20px] font-extrabold leading-snug">
                {ep.title} مقفلة
              </h2>
              <p className="mt-1 text-[12px] leading-relaxed text-muted">
                أول {series.freeEpisodes} حلقات مجانية. هذه الحلقة تحتاج {ep.cost} عملة، أو إعلانًا
                قصيرًا، أو اشتراك VIP.
              </p>

              <div className="mt-4 flex items-center justify-between rounded-2xl bg-surface px-3.5 py-3 ring-1 ring-line">
                <span className="text-[12px] text-muted">رصيدك المتاح حاليًا</span>
                <span className="flex items-center gap-1.5 text-[13px] font-extrabold text-gold tabular-nums">
                  <CoinIcon size={16} />
                  {coins.toLocaleString("en-US")} عملة
                </span>
              </div>

              <div className="mt-3 rounded-2xl bg-surface p-3.5 ring-1 ring-rose/25">
                <p className="text-[13px] font-bold">
                  افتح هذه الحلقة فورًا {"\u00b7"} {ep.cost} عملة
                </p>
                <p className="mt-0.5 text-[11px] text-dim">خصم مباشر وآمن من رصيدك</p>
                <button
                  type="button"
                  onClick={buyUnlock}
                  className="mt-3 flex min-h-12 w-full items-center justify-center gap-2 rounded-full bg-gradient-to-l from-rose to-rose-soft text-[13px] font-extrabold text-white shadow-[0_8px_24px_rgba(255,79,117,0.4)]"
                >
                  <CoinIcon size={16} />
                  فتح الحلقة الآن ({ep.cost} عملة)
                </button>
              </div>

              <div className="mt-2 grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => setAdLeft(adSeconds)}
                  disabled={adLeft !== null}
                  className="flex min-h-11 items-center justify-center gap-1.5 rounded-full bg-surface text-[11px] font-bold text-white ring-1 ring-line disabled:opacity-60"
                >
                  <PlayIcon size={13} className="text-rose" />
                  {adLeft !== null ? `إعلان… ${adLeft}` : "إعلان مجاني"}
                </button>
                <Link
                  href="/recharge"
                  className="flex min-h-11 items-center justify-center gap-1.5 rounded-full bg-gold/15 text-[11px] font-extrabold text-gold ring-1 ring-gold/25"
                >
                  اشتراك VIP
                </Link>
              </div>

              <button
                type="button"
                onClick={() => router.push(`/series/${series.id}`)}
                className="mt-3 flex min-h-9 w-full items-center justify-center text-[11px] font-bold text-dim"
              >
                العودة لصفحة المسلسل
              </button>
            </div>
          </div>
        </div>
      )}

      {adLeft !== null && <AdOverlay left={adLeft} />}

      {ended && (
        <div className="animate-fade absolute inset-0 z-30 grid place-items-center bg-black/75 p-4">
          <div className="animate-pop w-full max-w-sm rounded-3xl border border-white/10 bg-surface p-5 text-center">
            <p className="text-xs font-bold text-muted">انتهت {ep.title}</p>
            {nextEp ? (
              nextUnlocked ? (
                <button
                  type="button"
                  onClick={() => goTo(nextEp.n)}
                  className="mt-3 flex w-full items-center justify-center gap-2 rounded-xl bg-white py-3 text-sm font-extrabold text-black"
                >
                  <PlayIcon size={15} />
                  {nextEp.title}
                </button>
              ) : (
                <>
                  <h2 className="mt-2 text-lg font-extrabold">{nextEp.title} مقفلة</h2>
                  <button
                    type="button"
                    onClick={() => goTo(nextEp.n)}
                    className="mt-3 flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-l from-rose to-violet py-3 text-sm font-extrabold text-white"
                  >
                    <LockIcon size={15} />
                    فتح التالية
                  </button>
                </>
              )
            ) : (
              <h2 className="mt-2 text-lg font-extrabold">وصلت إلى نهاية المسلسل</h2>
            )}
            <button
              type="button"
              onClick={() => {
                setEnded(false);
                const v = videoRef.current;
                if (v) {
                  v.currentTime = 0;
                  v.play().catch(() => undefined);
                }
              }}
              className="mt-2 w-full rounded-xl border border-white/12 bg-white/8 py-2.5 text-xs font-bold text-white"
            >
              إعادة الحلقة
            </button>
          </div>
        </div>
      )}

      {toast && (
        <div className="animate-fade pointer-events-none absolute inset-x-0 bottom-28 z-50 flex justify-center">
          <span className="rounded-full bg-black/80 px-4 py-2 text-xs font-bold text-white backdrop-blur">
            {toast}
          </span>
        </div>
      )}
    </div>
  );
}

function AdOverlay({ left }: { left: number }) {
  const pct = ((5 - left) / 5) * 100;
  return (
    <div className="absolute inset-0 z-50 grid place-items-center bg-black/85 p-6">
      <div className="w-full max-w-xs text-center">
        <p className="text-[10px] font-bold tracking-widest text-white/50">إعلان</p>
        <div className="mt-3 rounded-2xl border border-white/10 bg-surface p-5">
          <div className="shimmer h-24 rounded-xl" />
          <p className="mt-3 text-sm font-bold">
            {left > 0 ? `ابقَ ${left} ثوانٍ لفتح الحلقة` : "جارٍ الفتح…"}
          </p>
          <div className="mt-3 h-1.5 overflow-hidden rounded-full bg-white/15">
            <div className="h-full rounded-full bg-rose transition-all duration-1000" style={{ width: `${pct}%` }} />
          </div>
        </div>
      </div>
    </div>
  );
}
