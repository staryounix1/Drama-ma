"use client";

import Link from "next/link";
import { useMemo, useState } from "react";
import { useAdmin } from "@/components/admin/AdminProvider";
import { Btn, Field, TextArea, TextInput, Toggle } from "@/components/admin/ui";

export default function NotificationsPage() {
  const { site, loading, save, error } = useAdmin();
  const [seriesId, setSeriesId] = useState("");
  const [n, setN] = useState("");
  const [title, setTitle] = useState("");
  const [body, setBody] = useState("");
  const [channel, setChannel] = useState<"banner" | "ticker">("banner");
  const [vipOnly, setVipOnly] = useState(false);
  const [schedule, setSchedule] = useState("");
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState<string | null>(null);

  const series = useMemo(
    () => site?.series.find((s) => s.id === seriesId) ?? site?.series[0],
    [site, seriesId],
  );

  const episodes = useMemo(() => {
    const list = (series?.videos ?? []).slice().sort((a, b) => b.n - a.n);
    if (list.length) return list;
    return [{ n: series?.episodeCount ?? 1, src: "" }];
  }, [series]);

  const episode = useMemo(
    () => episodes.find((e) => String(e.n) === n) ?? episodes[0],
    [episodes, n],
  );

  if (loading && !site) return <p className="text-sm text-white/65">جارٍ التحميل…</p>;
  if (!site) return <p className="text-sm text-rose">{error ?? "لا بيانات"}</p>;

  const templates = site.templates ?? [];
  const issue = new Date();
  const previewTitle = title || (series ? `الحلقة ${episode?.n ?? 1} من ${series.title} وصلت` : "إشعار جديد");
  const previewBody = body || "افتحي الآن وشاهدي اللحظة التي انتظرتها.";

  const apply = (t: { title: string; body: string }) => {
    setTitle(
      series ? `${t.title} — ${series.title} · الحلقة ${episode?.n ?? 1}` : t.title,
    );
    setBody(t.body);
  };

  const launch = async () => {
    if (!series || !episode) return;
    setBusy(true);
    const ok = await save({
      action: "saveAnnouncement",
      announcement: {
        title: previewTitle,
        body: previewBody,
        seriesId: series.id,
        episode: episode.n,
        channel,
        vipOnly,
        active: true,
        ...(schedule ? { publishAt: new Date(schedule).toISOString() } : {}),
        createdAt: new Date().toISOString(),
      },
    });
    setBusy(false);
    if (ok) {
      setDone(
        schedule
          ? `حُفظ الإشعار وجُدول لـ ${new Date(schedule).toLocaleString("ar")}. انشره من الشريط العلوي ليظهر للزوار.`
          : "حُفظ الإشعار. اضغط «نشر على الموقع» في الشريط العلوي ليظهر للزوار فورًا.",
      );
    }
  };

  return (
    <div className="flex flex-col gap-4">
      <header>
        <Link href="/admin" className="text-[11px] font-bold text-[#cfc8d8]">← استوديو الإدارة</Link>
        <h1 className="mt-1 text-xl font-black">إنشاء إشعار حلقة</h1>
        <p className="text-[11px] text-white/65">
          شريط الإعلان داخل الموقع — وهو القناة الوحيدة التي يسلّمها التطبيق فعلًا.
        </p>
      </header>

      <div className="grid gap-4 lg:grid-cols-[1fr_1fr]">
        <section className="flex flex-col gap-3 rounded-2xl border border-white/8 bg-white/[0.03] p-4">
          <div className="rounded-xl border border-rose/25 bg-rose/[0.06] p-3">
            <p className="text-xs font-bold text-rose">أولوية قصوى</p>
            <p className="mt-1 text-xs font-extrabold text-white/85">
              إرسال فوري — {series?.title ?? "اختر مسلسلًا"}
            </p>
            <p className="text-xs text-[#cfc8d8]">
              {series?.views ? `${series.views.toLocaleString("ar")} مشاهدة` : "—"} · الحلقة {episode?.n ?? 1}
              {episode?.vipAccess ? " · VIP" : ""}
            </p>
          </div>

          <div className="grid grid-cols-2 gap-2">
            <Field label="المسلسل">
              <select
                value={series?.id ?? ""}
                onChange={(e) => { setSeriesId(e.target.value); setN(""); }}
                className="w-full rounded-xl border border-white/10 bg-black/30 px-3 py-2 text-xs text-white outline-none focus:border-rose/60"
              >
                {site.series.map((s) => (
                  <option key={s.id} value={s.id} className="bg-[#0b0b12]">{s.title}</option>
                ))}
              </select>
            </Field>
            <Field label="الحلقة">
              <select
                value={String(episode?.n ?? "")}
                onChange={(e) => setN(e.target.value)}
                className="w-full rounded-xl border border-white/10 bg-black/30 px-3 py-2 text-xs text-white outline-none focus:border-rose/60"
              >
                {episodes.map((e) => (
                  <option key={e.n} value={e.n} className="bg-[#0b0b12]">
                    الحلقة {e.n}{e.draft ? " (مسودة)" : ""}
                  </option>
                ))}
              </select>
            </Field>
          </div>

          <Field label="العنوان">
            <TextInput value={title} onChange={(e) => setTitle(e.target.value)} placeholder={previewTitle} />
          </Field>
          <Field label="النص">
            <TextArea value={body} onChange={(e) => setBody(e.target.value)} placeholder={previewBody} className="min-h-16" />
          </Field>

          <div>
            <p className="mb-2 text-xs font-bold">صانع التشويق</p>
            <div className="flex flex-col gap-1.5">
              {templates.slice(0, 3).map((t) => (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => apply(t)}
                  className="rounded-xl border border-white/10 bg-black/25 px-3 py-2 text-start text-[11px] transition hover:border-rose/40"
                >
                  <span className="block font-bold text-white/80">{t.title}</span>
                  <span className="block truncate text-[#cfc8d8]">{t.body}</span>
                </button>
              ))}
            </div>
          </div>

          <Field label="موعد الظهور (اتركه فارغًا للفوري)">
            <TextInput type="datetime-local" value={schedule} onChange={(e) => setSchedule(e.target.value)} dir="ltr" />
          </Field>

          <div>
            <p className="mb-2 text-xs font-bold">القناة</p>
            <div className="grid grid-cols-2 gap-2">
              {(["banner", "ticker"] as const).map((c) => (
                <button
                  key={c}
                  type="button"
                  onClick={() => setChannel(c)}
                  className={`rounded-xl border px-3 py-2 text-[11px] font-bold transition ${
                    channel === c
                      ? "border-rose/60 bg-rose/15 text-white"
                      : "border-white/10 bg-black/25 text-white/55"
                  }`}
                >
                  {c === "banner" ? "شريط إعلان علوي" : "شريط متحرك (Ticker)"}
                </button>
              ))}
            </div>
            <p className="mt-1 text-xs text-[#cfc8d8]">Push وواتساب والبريد غير متصلة — الشريط داخل الموقع هو المتاح.</p>
          </div>

          <Toggle
            label="لمشتركي VIP فقط"
            checked={vipOnly}
            onChange={setVipOnly}
            hint="سيُعرض الإشعار لأعضاء VIP فقط"
          />
        </section>

        <section className="flex flex-col gap-3">
          <div className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
            <p className="text-xs font-bold text-[#cfc8d8]">معاينة شاشة القفل</p>
            <div className="mt-2 rounded-2xl border border-white/10 bg-[#0e0e16] p-3">
              <div className="mb-2 flex items-center justify-between text-[9px] text-[#cfc8d8]">
                <span>{issue.toLocaleTimeString("ar", { hour: "2-digit", minute: "2-digit" })}</span>
                <span>{issue.toLocaleDateString("ar", { weekday: "long", day: "numeric", month: "long" })}</span>
              </div>
              <div className="flex items-start gap-2 rounded-xl bg-white/[0.06] p-3">
                <span className="grid h-8 w-8 shrink-0 place-items-center rounded-lg bg-gradient-to-br from-rose to-[#7a2a52] text-xs">◆</span>
                <div className="min-w-0">
                  <p className="flex items-center gap-1 text-xs font-bold text-white/65">
                    مشهد دراما
                    <span className="ms-auto rounded bg-rose/20 px-1 text-[8px] text-rose">الآن</span>
                  </p>
                  <p className="mt-0.5 text-[11px] font-extrabold leading-4 text-white">{previewTitle}</p>
                  <p className="mt-0.5 text-xs leading-4 text-white/65">{previewBody}</p>
                  {series && episode && (
                    <p className="mt-1 text-[9px] font-bold text-[#fbbf24]">
                      الحلقة {episode.n} · {series.title}
                    </p>
                  )}
                </div>
              </div>
            </div>
          </div>

          <div className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
            <p className="text-xs font-extrabold">حيث سيظهر</p>
            <ul className="mt-2 flex flex-col gap-1.5 text-[11px] text-white/55">
              <li className="rounded-lg bg-black/25 px-3 py-2">
                {channel === "banner"
                  ? "▸ شريط قابل للإغلاق أعلى صفحات الموقع"
                  : "▸ سطر متحرك أسفل رأس الصفحة"}
              </li>
              <li className="rounded-lg bg-black/25 px-3 py-2">▸ يفتح الحلقة عند الضغط</li>
              <li className="rounded-lg bg-black/25 px-3 py-2">▸ يختفي بعد الإغلاق أو بعد يوم</li>
            </ul>
          </div>

          <Btn onClick={launch} disabled={busy} className="py-2.5">
            {busy ? "جارٍ الحفظ…" : "تأكيد الإشعار"}
          </Btn>
          {(done || error) && (
            <p className={`rounded-xl p-3 text-[11px] font-bold ${error ? "bg-rose/10 text-rose" : "bg-emerald-400/10 text-emerald-300"}`}>
              {error ?? done}
            </p>
          )}
        </section>
      </div>
    </div>
  );
}
