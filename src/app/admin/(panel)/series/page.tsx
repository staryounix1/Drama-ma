"use client";

import Link from "next/link";
import { useMemo, useState } from "react";
import { useAdmin } from "@/components/admin/AdminProvider";
import { Btn, TextInput } from "@/components/admin/ui";

export default function AdminSeriesPage() {
  const { site, loading, save, error } = useAdmin();
  const [q, setQ] = useState("");
  const [busyId, setBusyId] = useState<string | null>(null);

  const list = useMemo(() => {
    if (!site) return [];
    const needle = q.trim();
    const base = needle
      ? site.series.filter((s) => s.title.includes(needle) || s.genres.join(" ").includes(needle))
      : site.series;
    return [...base].sort((a, b) => (a.order ?? 0) - (b.order ?? 0));
  }, [site, q]);

  if (loading) return <p className="text-sm text-white/50">جارٍ التحميل…</p>;
  if (!site) return <p className="text-sm text-rose">{error ?? "لا بيانات"}</p>;

  const run = async (id: string, action: Parameters<typeof save>[0]) => {
    setBusyId(id);
    await save(action);
    setBusyId(null);
  };

  return (
    <div className="mx-auto max-w-5xl space-y-5">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl font-black">المسلسلات</h1>
          <p className="text-xs text-white/40">{site.series.length} مسلسل في المكتبة</p>
        </div>
        <Link
          href="/admin/series/new"
          className="rounded-xl bg-rose px-4 py-2 text-xs font-extrabold text-white"
        >
          + مسلسل جديد
        </Link>
      </header>

      <TextInput
        value={q}
        onChange={(e) => setQ(e.target.value)}
        placeholder="ابحث بالعنوان أو النوع…"
      />

      {error && <p className="rounded-xl bg-rose/10 p-3 text-xs font-bold text-rose">{error}</p>}

      <ul className="space-y-2">
        {list.map((s, index) => (
          <li
            key={s.id}
            className="flex flex-wrap items-center gap-3 rounded-2xl border border-white/8 bg-white/[0.02] p-3"
          >
            <div className="flex flex-col gap-1">
              <button
                type="button"
                aria-label="لأعلى"
                disabled={index === 0 || busyId === s.id}
                onClick={() => run(s.id, { action: "moveSeries", id: s.id, direction: "up" })}
                className="rounded-md bg-white/5 px-1.5 text-[10px] text-white/60 disabled:opacity-25"
              >
                ▲
              </button>
              <button
                type="button"
                aria-label="لأسفل"
                disabled={index === list.length - 1 || busyId === s.id}
                onClick={() => run(s.id, { action: "moveSeries", id: s.id, direction: "down" })}
                className="rounded-md bg-white/5 px-1.5 text-[10px] text-white/60 disabled:opacity-25"
              >
                ▼
              </button>
            </div>

            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-extrabold">{s.title}</p>
              <p className="truncate text-[11px] text-white/40">
                {s.genres.join(" • ")} — {s.episodeCount} حلقة — {s.views.toLocaleString("ar-EG")} مشاهدة
              </p>
            </div>

            <span
              className={`rounded-lg px-2 py-1 text-[10px] font-black ${
                s.published === false ? "bg-white/10 text-white/50" : "bg-emerald-500/15 text-emerald-300"
              }`}
            >
              {s.published === false ? "مسودة" : "منشور"}
            </span>

            <div className="flex items-center gap-1.5">
              <Btn
                variant="ghost"
                disabled={busyId === s.id}
                onClick={() => run(s.id, { action: "togglePublish", id: s.id })}
              >
                {s.published === false ? "نشر" : "إخفاء"}
              </Btn>
              <Link
                href={`/admin/series/${s.id}`}
                className="rounded-xl border border-white/12 px-3 py-2 text-xs font-extrabold text-white/80"
              >
                تعديل
              </Link>
              <Btn
                variant="danger"
                disabled={busyId === s.id}
                onClick={() => {
                  if (window.confirm(`حذف «${s.title}» نهائيًا؟`)) {
                    void run(s.id, { action: "deleteSeries", id: s.id });
                  }
                }}
              >
                حذف
              </Btn>
            </div>
          </li>
        ))}
        {list.length === 0 && (
          <li className="rounded-2xl border border-dashed border-white/10 p-6 text-center text-xs text-white/40">
            لا نتائج.
          </li>
        )}
      </ul>
    </div>
  );
}
