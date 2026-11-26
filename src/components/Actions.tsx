"use client";

import { useStore } from "@/lib/store";
import { BookmarkIcon, ShareIcon } from "./Icons";
import { useState } from "react";

export function FavButton({
  id,
  variant = "solid",
}: {
  id: string;
  variant?: "solid" | "ghost";
}) {
  const { isFavorite, toggleFavorite, hydrated } = useStore();
  const active = hydrated && isFavorite(id);

  return (
    <button
      type="button"
      onClick={() => toggleFavorite(id)}
      aria-pressed={active}
      className={`flex items-center gap-1.5 rounded-xl px-3.5 py-2.5 text-xs font-bold transition ${
        variant === "solid"
          ? "border border-white/12 bg-white/8 text-white hover:bg-white/14"
          : "bg-black/40 text-white backdrop-blur"
      }`}
    >
      <BookmarkIcon size={17} filled={active} className={active ? "text-rose" : ""} />
      {active ? "في قائمتي" : "أضف لقائمتي"}
    </button>
  );
}

export function ShareButton({ title }: { title: string }) {
  const [copied, setCopied] = useState(false);

  const share = async () => {
    const url = window.location.href;
    try {
      if (navigator.share) {
        await navigator.share({ title, url });
        return;
      }
      await navigator.clipboard.writeText(url);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      /* the user cancelled the share sheet */
    }
  };

  return (
    <button
      type="button"
      onClick={share}
      className="flex items-center gap-1.5 rounded-xl border border-white/12 bg-white/8 px-3.5 py-2.5 text-xs font-bold text-white hover:bg-white/14"
    >
      <ShareIcon size={17} />
      {copied ? "تم نسخ الرابط" : "مشاركة"}
    </button>
  );
}
