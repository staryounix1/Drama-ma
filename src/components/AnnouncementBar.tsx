"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { useContent } from "@/lib/content-client";

const DISMISS_KEY = "mashhad:announcement-dismissed";

export default function AnnouncementBar() {
  const { announcement } = useContent();
  const [hidden, setHidden] = useState(true);

  useEffect(() => {
    if (!announcement) return;
    try {
      const raw = window.localStorage.getItem(DISMISS_KEY);
      const at = raw ? Number(raw) : 0;
      setHidden(at > 0 && Date.now() - at < 24 * 60 * 60 * 1000);
    } catch {
      setHidden(false);
    }
  }, [announcement]);

  if (!announcement || hidden) return null;

  const href = `/watch/${announcement.seriesId}/${announcement.episode}`;

  const dismiss = () => {
    try {
      window.localStorage.setItem(DISMISS_KEY, String(Date.now()));
    } catch {
      /* ignore */
    }
    setHidden(true);
  };

  const content = (
    <>
      <span className="rounded-full bg-rose/25 px-2 py-0.5 text-[9px] font-black text-rose-light">
        {announcement.vipOnly ? "VIP" : "جديد"}
      </span>
      <span className="min-w-0">
        <span className="font-extrabold">{announcement.title}</span>
        <span className="text-white/55"> — {announcement.body}</span>
      </span>
      <span className="shrink-0 text-[10px] font-black text-gold">افتح الحلقة {announcement.episode} ←</span>
    </>
  );

  if (announcement.channel === "ticker") {
    return (
      <div className="relative overflow-hidden border-b border-rose/20 bg-rose/10 py-1.5">
        <Link href={href} className="flex w-max animate-[ticker_18s_linear_infinite] items-center gap-3 whitespace-nowrap px-4 text-[11px] text-white">
          {content}
        </Link>
        <button
          type="button"
          onClick={dismiss}
          aria-label="إغلاق الإعلان"
          className="absolute end-1 top-1/2 -translate-y-1/2 rounded-full bg-black/40 px-1.5 text-[10px] text-white/60"
        >
          ×
        </button>
      </div>
    );
  }

  return (
    <div className="relative flex items-center gap-2 border-b border-rose/20 bg-gradient-to-l from-rose/15 via-rose/10 to-transparent px-4 py-2 text-[11px] text-white md:px-6">
      <Link href={href} className="flex min-w-0 flex-1 items-center gap-2">
        {content}
      </Link>
      <button
        type="button"
        onClick={dismiss}
        aria-label="إغلاق الإعلان"
        className="shrink-0 rounded-full border border-white/15 px-2 text-[10px] text-white/50 hover:text-white"
      >
        ×
      </button>
    </div>
  );
}
