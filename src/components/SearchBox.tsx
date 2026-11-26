"use client";

import { useState } from "react";
import Link from "next/link";
import { useContent } from "@/lib/content-client";
import { Card } from "@/components/Rows";
import { SearchIcon, FireIcon } from "@/components/Icons";

export function SearchBox() {
  const { series, searchSeries } = useContent();
  const [q, setQ] = useState("");
  const results = q.trim() ? searchSeries(q) : [];
  const hot = [...series].sort((a, b) => b.views - a.views).slice(0, 5).map((s) => s.title);

  return (
    <div>
      <label className="flex items-center gap-2 rounded-2xl border border-white/10 bg-surface px-4 py-3">
        <SearchIcon size={18} className="text-muted" />
        <input
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="ابحث عن مسلسل، نوع، أو بطل"
          className="w-full bg-transparent text-sm outline-none placeholder:text-muted/70"
        />
        {q && (
          <button type="button" onClick={() => setQ("")} className="text-xs text-muted">
            مسح
          </button>
        )}
      </label>

      {!q.trim() && (
        <>
          <div className="mt-5 flex items-center gap-1.5 text-xs font-bold text-muted">
            <FireIcon size={14} className="text-rose" />
            الأكثر بحثًا
          </div>
          <div className="mt-2 flex flex-wrap gap-2">
            {hot.map((t) => (
              <button
                key={t}
                type="button"
                onClick={() => setQ(t)}
                className="rounded-full border border-white/10 bg-white/5 px-3 py-1.5 text-xs font-bold text-muted hover:text-white"
              >
                {t}
              </button>
            ))}
          </div>
          <div className="mt-6 grid grid-cols-2 gap-3">
            {[...series]
              .sort((a, b) => b.views - a.views)
              .slice(0, 4)
              .map((s) => (
                <Link key={s.id} href={`/series/${s.id}`} className="rounded-xl border border-white/8 bg-surface p-3">
                  <p className="text-sm font-bold">{s.title}</p>
                  <p className="mt-1 text-[11px] text-muted">{s.tagline}</p>
                </Link>
              ))}
          </div>
        </>
      )}

      {q.trim() && (
        <div className="mt-4">
          <p className="text-xs text-muted">{results.length} نتيجة</p>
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
