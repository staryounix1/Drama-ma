"use client";

import { useEffect, useRef, useState } from "react";
import Link from "next/link";
import { useContent } from "@/lib/content-client";
import { Card } from "@/components/Rows";
import { SearchIcon, FireIcon, CloseIcon, SparkIcon } from "@/components/Icons";

const MOODS = [
  ["🔥", "جرعة تشويق"],
  ["❤️", "رومانسية حالمة"],
  ["👑", "انتقام وقوة"],
  ["😄", "كوميديا خفيفة"],
] as const;

export function SearchBox() {
  const { series, searchSeries } = useContent();
  const [q, setQ] = useState("");
  const inputRef = useRef<HTMLInputElement>(null);
  const results = q.trim() ? searchSeries(q) : [];
  const hot = [...series].sort((a, b) => b.views - a.views).slice(0, 5).map((s) => s.title);

  useEffect(() => {
    const typed = inputRef.current?.value ?? "";
    if (typed.trim()) setQ(typed);
  }, []);

  const typeQuery = (value: string) => {
    if (inputRef.current) inputRef.current.value = value;
    setQ(value);
  };

  return (
    <div>
      <div className="flex items-center gap-2">
        <label className="flex min-h-12 flex-1 items-center gap-2.5 rounded-2xl bg-surface px-4 ring-1 ring-line focus-within:ring-rose/50">
          <SearchIcon size={18} className="text-rose" />
          <input
            ref={inputRef}
            defaultValue=""
            onChange={(e) => setQ(e.target.value)}
            placeholder="ابحث عن مسلسل، ممثل، أو نوع درامي..."
            className="w-full bg-transparent text-[13px] outline-none placeholder:text-dim"
          />
          {q && (
            <button
              type="button"
              onClick={() => typeQuery("")}
              aria-label="مسح"
              className="grid h-6 w-6 place-items-center rounded-full bg-surface-2 text-muted"
            >
              <CloseIcon size={12} />
            </button>
          )}
        </label>
        <Link
          href="/explore"
          className="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-gradient-to-l from-rose to-rose-soft text-white"
          aria-label="فلاتر"
        >
          <SparkIcon size={18} />
        </Link>
      </div>

      {!q.trim() && (
        <>
          <div className="mt-6 flex items-center gap-1.5 text-[13px] font-bold">
            <FireIcon size={14} className="text-rose" />
            الوسوم الرائجة الآن
          </div>
          <div className="mt-2 flex flex-wrap gap-2">
            {hot.map((t) => (
              <button
                key={t}
                type="button"
                onClick={() => typeQuery(t)}
                className="rounded-full bg-surface-2 px-3 py-1.5 text-[12px] font-semibold text-muted ring-1 ring-line hover:text-white"
              >
                #{t.replace(/\s+/g, "_")}
              </button>
            ))}
          </div>

          <div className="mt-6 text-[13px] font-bold">بماذا تشعرين اليوم؟</div>
          <div className="no-scrollbar mt-2 flex gap-2 overflow-x-auto">
            {MOODS.map(([emoji, label], i) => (
              <button
                key={label}
                type="button"
                className={`shrink-0 rounded-full px-4 py-2 text-[12px] font-bold transition ${
                  i === 0
                    ? "bg-rose/20 text-rose-light ring-1 ring-rose/40"
                    : "bg-surface-2/70 text-muted ring-1 ring-line"
                }`}
              >
                {emoji} {label}
              </button>
            ))}
          </div>

          <div className="mt-6 flex items-center justify-between">
            <h2 className="text-[19px] font-bold">المسلسلات المطابقة</h2>
            <span className="text-[11px] text-dim">أعلى تطابق</span>
          </div>
          <div className="mt-3 grid grid-cols-2 gap-3">
            {[...series]
              .sort((a, b) => b.views - a.views)
              .slice(0, 4)
              .map((s) => (
                <Card key={s.id} series={s} width="w-full" />
              ))}
          </div>
        </>
      )}

      {q.trim() && (
        <div className="mt-5">
          <p className="text-[12px] text-dim">
            <span className="font-bold text-white">{results.length}</span> نتيجة
          </p>
          <div className="mt-3 grid grid-cols-2 gap-3 pb-4 sm:grid-cols-3 md:grid-cols-4">
            {results.map((s) => (
              <Card key={s.id} series={s} width="w-full" />
            ))}
          </div>
          {results.length === 0 && (
            <p className="py-10 text-center text-sm text-muted">لا نتائج. جرّب كلمة أخرى.</p>
          )}
        </div>
      )}
    </div>
  );
}
