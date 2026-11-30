"use client";

import Link from "next/link";
import { useMemo, useState } from "react";
import { useAdmin } from "@/components/admin/AdminProvider";

type Row = {
  seriesId: string;
  seriesTitle: string;
  n: number;
  title?: string;
  hook?: string;
  src: string;
  poster?: string;
  publishAt?: string;
  vipAccess?: boolean;
  draft?: boolean;
};

type Status = "draft" | "scheduled" | "live";

function statusOf(row: Row, now: number): Status {
  if (row.draft) return "draft";
  if (row.publishAt && new Date(row.publishAt).getTime() > now) return "scheduled";
  return "live";
}

function dayKey(iso?: string) {
  if (!iso) return null;
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return null;
  return d.toISOString().slice(0, 10);
}

function dayLabel(key: string) {
  const date = new Date(`${key}T12:00:00`);
  const today = new Date();
  const diff = Math.round((date.getTime() - new Date(today.toDateString()).getTime()) / 86400000);
  if (diff === 0) return "اليوم";
  if (diff === 1) return "غدًا";
  return date.toLocaleDateString("ar", { weekday: "long", day: "numeric", month: "long" });
}

export default function EpisodesPage() {
  const { site, loading, save, error } = useAdmin();
  const [filter, setFilter] = useState("all");
  const [tab, setTab] = useState<"all" | Status>("all");
  const [busy, setBusy] = useState<string | null>(null);

  const now = Date.now();
  const rows = useMemo<Row[]>(() => {
    if (!site) return [];
    return site.series.flatMap((s) =>
      (s.videos ?? []).map((v) => ({
        seriesId: s.id,
        seriesTitle: s.title,
        n: v.n,
        title: v.title,
        hook: v.hook,
        src: v.src,
        poster: v.poster,
        publishAt: v.publishAt,
        vipAccess: v.vipAccess,
        draft: v.draft,
      })),
    );
  }, [site]);

  const visible = rows.filter(
    (r) => (filter === "all" || r.seriesId === filter) && (tab === "all" || statusOf(r, now) === tab),
  );

  const counts = {
    total: rows.length,
    scheduled: rows.filter((r) => statusOf(r, now) === "scheduled").length,
    drafts: rows.filter((r) => r.draft).length,
    live: rows.filter((r) => statusOf(r, now) === "live").length,
  };

  const run = async (key: string, action: Parameters<typeof save>[0]) => {
    setBusy(key);
    await save(action);
    setBusy(null);
  };

  if (loading && !site) return <p className="text-sm text-white/50">جارٍ التحميل…</p>;
  if (!site) return <p className="text-sm text-rose">{error ?? "لا بيانات"}</p>;

  const scheduled = visible
    .filter((r) => statusOf(r, now) === "scheduled" && r.publishAt)
    .sort((a, b) => new Date(a.publishAt!).getTime() - new Date(b.publishAt!).getTime());
  const drafts = visible.filter((r) => r.draft);
  const grouped = scheduled.reduce<Record<string, Row[]>>((acc, row) => {
    const key = dayKey(row.publishAt) ?? "بلا تاريخ";
    (acc[key] ??= []).push(row);
    return acc;
  }, {});

  return (
    <div className="flex flex-col gap-4">
      <header className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <Link href="/admin" className="text-[11px] font-bold text-[#cfc8d8]">← استوديو الإدارة</Link>
          <h1 className="mt-1 text-xl font-black">إدارة الحلقات والجدولة</h1>
          <p className="text-[11px] text-white/65">خط زمني لكل ما سينشر، وكل مسودة لم تُرَ بعد.</p>
        </div>
        <Link
          href="/admin/upload"
          className="rounded-xl bg-rose px-4 py-2 text-xs font-extrabold text-white shadow-[0_10px_30px_-12px_#ff4f75]"
        >
          ⤒ رفع حلقة
        </Link>
      </header>

      <section className="grid grid-cols-3 gap-2">
        {[
          { label: "إجمالي الحلقات", value: counts.total, tone: "text-white" },
          { label: "مجدولة", value: counts.scheduled, tone: "text-[#fbbf24]" },
          { label: "مسودات", value: counts.drafts, tone: "text-rose" },
        ].map((k) => (
          <div key={k.label} className="rounded-2xl border border-white/8 bg-white/[0.03] p-3 text-center">
            <p className={`text-xl font-black ${k.tone}`}>{k.value}</p>
            <p className="mt-0.5 text-xs font-bold text-[#cfc8d8]">{k.label}</p>
          </div>
        ))}
      </section>

      <section className="flex flex-wrap gap-2">
        <select
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
          className="rounded-xl border border-white/10 bg-black/30 px-3 py-1.5 text-[11px] font-bold text-white outline-none focus:border-rose/60"
        >
          <option value="all" className="bg-[#0b0b12]">كل المسلسلات</option>
          {site.series.map((s) => (
            <option key={s.id} value={s.id} className="bg-[#0b0b12]">{s.title}</option>
          ))}
        </select>
        <div className="flex gap-1 rounded-xl border border-white/10 bg-black/25 p-1">
          {([
            ["all", "الكل"],
            ["live", "منشورة"],
            ["scheduled", "مجدولة"],
            ["draft", "مسودات"],
          ] as const).map(([value, label]) => (
            <button
              key={value}
              type="button"
              onClick={() => setTab(value)}
              className={`rounded-lg px-3 py-1 text-[11px] font-bold transition ${
                tab === value ? "bg-rose text-white" : "text-white/55"
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </section>

      <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
        <h2 className="text-sm font-extrabold">الخط الزمني للجدولة</h2>
        {Object.keys(grouped).length === 0 ? (
          <p className="mt-3 text-[11px] text-[#cfc8d8]">لا حلقات مجدولة — حدد موعدًا عند الرفع لتظهر هنا.</p>
        ) : (
          <div className="mt-3 flex flex-col gap-4">
            {Object.entries(grouped).map(([key, items]) => (
              <div key={key}>
                <p className="mb-2 text-xs font-black tracking-wide text-[#fbbf24]">
                  {key === "بلا تاريخ" ? key : dayLabel(key)}
                </p>
                <div className="flex flex-col gap-2">
                  {items.map((row) => (
                    <EpisodeRow
                      key={`${row.seriesId}-${row.n}`}
                      row={row}
                      busy={busy === `${row.seriesId}-${row.n}`}
                      onDelete={() => run(`${row.seriesId}-${row.n}`, { action: "deleteEpisode", seriesId: row.seriesId, n: row.n })}
                    />
                  ))}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
        <div className="flex items-center justify-between">
          <h2 className="text-sm font-extrabold">المسودات</h2>
          <span className="rounded-full bg-rose/15 px-2 py-0.5 text-xs font-bold text-rose">
            {drafts.length}
          </span>
        </div>
        {drafts.length === 0 ? (
          <p className="mt-3 text-[11px] text-[#cfc8d8]">لا مسودات — كل ما رفعته منشور.</p>
        ) : (
          <div className="mt-3 flex flex-col gap-2">
            {drafts.map((row) => (
              <EpisodeRow
                key={`${row.seriesId}-${row.n}`}
                row={row}
                busy={busy === `${row.seriesId}-${row.n}`}
                onPublish={() => run(`${row.seriesId}-${row.n}`, { action: "publishEpisode", seriesId: row.seriesId, n: row.n })}
                onDelete={() => run(`${row.seriesId}-${row.n}`, { action: "deleteEpisode", seriesId: row.seriesId, n: row.n })}
              />
            ))}
          </div>
        )}
      </section>

      {tab === "live" && (
        <section className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
          <h2 className="text-sm font-extrabold">حلقات ظاهرة الآن</h2>
          <div className="mt-3 flex flex-col gap-2">
            {visible.map((row) => (
              <EpisodeRow
                key={`${row.seriesId}-${row.n}`}
                row={row}
                busy={busy === `${row.seriesId}-${row.n}`}
                onDelete={() => run(`${row.seriesId}-${row.n}`, { action: "deleteEpisode", seriesId: row.seriesId, n: row.n })}
              />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}

function EpisodeRow({
  row,
  busy,
  onPublish,
  onDelete,
}: {
  row: Row;
  busy: boolean;
  onPublish?: () => void;
  onDelete?: () => void;
}) {
  const status = statusOf(row, Date.now());
  const badge =
    status === "draft"
      ? "مسودة"
      : status === "scheduled"
        ? "مجدولة"
        : "منشورة";
  const tone =
    status === "draft"
      ? "bg-rose/15 text-rose"
      : status === "scheduled"
        ? "bg-[#fbbf24]/15 text-[#fbbf24]"
        : "bg-emerald-400/15 text-emerald-300";

  return (
    <div className="flex items-center gap-3 rounded-xl border border-white/6 bg-black/25 p-2.5">
      <div className="grid h-12 w-9 shrink-0 place-items-center overflow-hidden rounded-lg bg-gradient-to-br from-[#2a0f22] to-[#0b0b12] text-xs font-black text-white/50">
        {row.poster ? (
          // eslint-disable-next-line @next/next/no-img-element
          <img src={row.poster} alt="" className="h-full w-full object-cover" />
        ) : (
          row.n
        )}
      </div>
      <div className="min-w-0 flex-1">
        <p className="truncate text-[11px] font-bold text-white/85">
          {row.seriesTitle} · الحلقة {row.n}
          {row.title ? ` — ${row.title}` : ""}
        </p>
        <p className="truncate text-xs text-[#cfc8d8]">
          {row.vipAccess ? "👑 VIP مجانًا · " : ""}
          {row.publishAt
            ? `تُنشر ${new Date(row.publishAt).toLocaleString("ar", { dateStyle: "short", timeStyle: "short" })}`
            : row.draft
              ? "لم تُجدول"
              : "متاحة الآن"}
        </p>
      </div>
      <span className={`shrink-0 rounded-full px-2 py-0.5 text-[9px] font-bold ${tone}`}>{badge}</span>
      {onPublish && (
        <button
          type="button"
          onClick={onPublish}
          disabled={busy}
          className="shrink-0 rounded-lg bg-rose px-2 py-1 text-xs font-bold text-white disabled:opacity-50"
        >
          نشر الآن
        </button>
      )}
      {onDelete && (
        <button
          type="button"
          onClick={onDelete}
          disabled={busy}
          className="shrink-0 rounded-lg border border-white/12 px-2 py-1 text-xs font-bold text-white/50 disabled:opacity-50"
        >
          حذف
        </button>
      )}
    </div>
  );
}
