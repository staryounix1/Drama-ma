"use client";

import Link from "next/link";
import { useMemo, useState } from "react";
import { useAdmin } from "@/components/admin/AdminProvider";
import { Btn, Field, TextArea, TextInput, Toggle } from "@/components/admin/ui";

export default function UploadEpisodePage() {
  const { site, loading, save, error } = useAdmin();
  const [seriesId, setSeriesId] = useState("");
  const [n, setN] = useState("");
  const [src, setSrc] = useState("");
  const [title, setTitle] = useState("");
  const [hook, setHook] = useState("");
  const [poster, setPoster] = useState("");
  const [duration, setDuration] = useState("");
  const [vip, setVip] = useState(false);
  const [schedule, setSchedule] = useState("");
  const [busy, setBusy] = useState<"draft" | "publish" | null>(null);
  const [done, setDone] = useState<string | null>(null);

  const selected = useMemo(
    () => site?.series.find((s) => s.id === seriesId) ?? site?.series[0],
    [site, seriesId],
  );

  const suggestedEpisode = useMemo(() => {
    const videos = selected?.videos ?? [];
    const max = videos.reduce((m, v) => Math.max(m, v.n), 0);
    return Math.max(selected?.episodeCount ?? 1, max + 1);
  }, [selected]);

  if (loading && !site) return <p className="text-sm text-white/65">جارٍ التحميل…</p>;
  if (!site) return <p className="text-sm text-rose">{error ?? "لا بيانات"}</p>;

  const submit = async (mode: "draft" | "publish") => {
    setDone(null);
    if (!selected) return;
    const episodeNumber = Number(n || suggestedEpisode);
    if (!src.trim()) {
      setDone("أضف رابط الفيديو أولًا.");
      return;
    }
    setBusy(mode);
    const ok = await save({
      action: "saveEpisode",
      seriesId: selected.id,
      episode: {
        n: episodeNumber,
        src: src.trim(),
        ...(title.trim() ? { title: title.trim() } : {}),
        ...(hook.trim() ? { hook: hook.trim() } : {}),
        ...(poster.trim() ? { poster: poster.trim() } : {}),
        ...(Number(duration) > 0 ? { duration: Number(duration) } : {}),
        ...(vip ? { vipAccess: true } : {}),
        ...(mode === "draft"
          ? { draft: true }
          : schedule
            ? { publishAt: new Date(schedule).toISOString() }
            : {}),
      },
    });
    setBusy(null);
    if (ok) {
      setDone(
        mode === "draft"
          ? `حُفظت الحلقة ${episodeNumber} كمسودة — لن يراها الزوار حتى تنشرها.`
          : schedule
            ? `الحلقة ${episodeNumber} مجدولة للنشر في ${new Date(schedule).toLocaleString("ar")}.`
            : `الحلقة ${episodeNumber} جاهزة في المسودة — اضغط «نشر على الموقع» أعلى الصفحة لتظهر للزوار.`,
      );
      setN(""); setSrc(""); setTitle(""); setHook(""); setPoster(""); setDuration(""); setVip(false); setSchedule("");
    }
  };

  return (
    <div className="flex flex-col gap-4">
      <header>
        <Link href="/admin" className="text-xs font-bold text-[#cfc8d8]">← استوديو الإدارة</Link>
        <h1 className="mt-1 text-xl font-black">رفع حلقة جديدة</h1>
        <p className="text-xs text-[#cfc8d8]">ارفع الفيديو، جهّز التشويق، وحدد موعد الظهور.</p>
      </header>

      <div className="grid gap-4 lg:grid-cols-[1fr_1.15fr]">
        <section className="rounded-2xl border border-white/10 bg-[#0d0d16] p-4">
          <div className="flex aspect-[9/16] max-h-[320px] items-center justify-center overflow-hidden rounded-xl border border-dashed border-white/15 bg-black/40">
            {poster ? (
              // eslint-disable-next-line @next/next/no-img-element
              <img src={poster} alt="غلاف الحلقة" className="h-full w-full object-cover" />
            ) : (
              <div className="p-6 text-center">
                <p className="text-3xl">🎬</p>
                <p className="mt-2 text-xs font-bold text-[#e6e1ee]">معاينة الغلاف العمودي 9:16</p>
                <p className="mt-1 text-xs text-[#cfc8d8]">ألصق رابط صورة الغلاف يمينًا</p>
              </div>
            )}
          </div>
          <div className="mt-3 grid gap-2">
            <Field label="رابط فيديو الحلقة (mp4 / m3u8 / رابط مباشر)">
              <TextInput value={src} onChange={(e) => setSrc(e.target.value)} placeholder="https://…/episode.mp4" dir="ltr" />
            </Field>
            <Field label="رابط صورة الغلاف (اختياري)">
              <TextInput value={poster} onChange={(e) => setPoster(e.target.value)} placeholder="https://…/cover.jpg" dir="ltr" />
            </Field>
          </div>
        </section>

        <section className="flex flex-col gap-3 rounded-2xl border border-white/10 bg-[#0d0d16] p-4">
          <Field label="المسلسل المستهدف">
            <select
              value={selected?.id ?? ""}
              onChange={(e) => setSeriesId(e.target.value)}
              className="w-full rounded-xl border border-white/10 bg-black/30 px-3 py-2 text-sm text-white outline-none focus:border-rose/60"
            >
              {site.series.map((s) => (
                <option key={s.id} value={s.id} className="bg-[#0b0b12]">
                  {s.title}
                </option>
              ))}
            </select>
          </Field>
          <div className="grid grid-cols-2 gap-2">
            <Field label="رقم الحلقة">
              <TextInput
                value={n}
                onChange={(e) => setN(e.target.value)}
                inputMode="numeric"
                placeholder={String(suggestedEpisode)}
              />
            </Field>
            <Field label="المدة بالدقائق (اختياري)">
              <TextInput value={duration} onChange={(e) => setDuration(e.target.value)} inputMode="numeric" placeholder="7" />
            </Field>
          </div>
          <Field label="عنوان الحلقة">
            <TextInput value={title} onChange={(e) => setTitle(e.target.value)} placeholder="همسات في العتمة" />
          </Field>
          <Field label="خطّاف التشويق (يظهر في الإشعارات وبطاقة الحلقة)">
            <TextArea value={hook} onChange={(e) => setHook(e.target.value)} placeholder="لحظة واحدة تقلب كل شيء…" className="min-h-16" />
          </Field>

          <div className="rounded-xl border border-[#fbbf24]/25 bg-[#fbbf24]/[0.06] p-3">
            <p className="text-xs font-extrabold text-[#fbbf24]">جدار الدفع</p>
            <p className="mt-1 text-xs text-[#e6e1ee]">
              أول {selected?.freeEpisodes ?? 5} حلقة مجانية، ثم {selected?.unlockCost ?? 50} عملة للحلقة.
            </p>
            <div className="mt-2">
              <Toggle label="فتح مجاني لمشتركي VIP" checked={vip} onChange={setVip} hint="يُتجاوز سعر العملات لأعضاء VIP" />
            </div>
          </div>

          <Field label="موعد النشر (اتركه فارغًا للنشر حسب طلبك)">
            <TextInput type="datetime-local" value={schedule} onChange={(e) => setSchedule(e.target.value)} dir="ltr" />
          </Field>

          <div className="mt-1 flex flex-col gap-2 sm:flex-row">
            <Btn onClick={() => submit("publish")} disabled={busy !== null} className="flex-1 py-2.5">
              {busy === "publish" ? "جارٍ الحفظ…" : "تأكيد الحفظ في المسودة"}
            </Btn>
            <Btn variant="ghost" onClick={() => submit("draft")} disabled={busy !== null} className="flex-1 py-2.5">
              {busy === "draft" ? "جارٍ الحفظ…" : "حفظ كمسودة"}
            </Btn>
          </div>
          {(done || error) && (
            <p className={`rounded-xl p-3 text-[11px] font-bold ${error ? "bg-rose/10 text-rose" : "bg-emerald-400/10 text-emerald-300"}`}>
              {error ?? done}
            </p>
          )}
          <p className="text-xs leading-5 text-[#cfc8d8]">
            الحفظ لا يظهر على الموقع. بعد الحفظ استخدم شريط «نشر على الموقع» أعلى الشاشة لتحديث ما يراه الزوار.
          </p>
        </section>
      </div>
    </div>
  );
}
