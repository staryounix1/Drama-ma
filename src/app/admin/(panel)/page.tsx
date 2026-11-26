"use client";

import Link from "next/link";
import { useAdmin } from "@/components/admin/AdminProvider";

function Stat({ label, value, hint }: { label: string; value: string; hint?: string }) {
  return (
    <div className="rounded-2xl border border-white/8 bg-white/[0.03] p-4">
      <p className="text-[11px] font-bold text-white/40">{label}</p>
      <p className="mt-1 text-2xl font-black">{value}</p>
      {hint && <p className="mt-0.5 text-[11px] text-white/35">{hint}</p>}
    </div>
  );
}

export default function AdminOverviewPage() {
  const { site, loading, error } = useAdmin();

  if (loading) {
    return <p className="text-sm text-white/50">جارٍ التحميل…</p>;
  }
  if (!site) {
    return <p className="text-sm text-rose">{error ?? "لا بيانات"}</p>;
  }

  const episodes = site.series.reduce((sum, s) => sum + s.episodeCount, 0);
  const views = site.series.reduce((sum, s) => sum + s.views, 0);
  const published = site.series.filter((s) => s.published !== false).length;
  const featured = site.series.find((s) => s.id === site.settings.featuredId);
  const top = [...site.series].sort((a, b) => b.views - a.views).slice(0, 5);

  return (
    <div className="mx-auto max-w-5xl space-y-6">
      <header className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-xl font-black">نظرة عامة</h1>
          <p className="text-xs text-white/40">
            آخر تحديث: {new Date(site.updatedAt).toLocaleString("ar")}
          </p>
        </div>
        <Link
          href="/admin/series/new"
          className="rounded-xl bg-rose px-4 py-2 text-xs font-extrabold text-white"
        >
          + مسلسل جديد
        </Link>
      </header>

      {site.settings.maintenance && (
        <p className="rounded-xl border border-gold/30 bg-gold/10 p-3 text-xs font-bold text-gold">
          وضع الصيانة مفعّل — الزوار يرون صفحة صيانة. أوقفه من الإعدادات.
        </p>
      )}
      {site.settings.announcement && (
        <p className="rounded-xl border border-white/10 bg-white/5 p-3 text-xs">
          إعلان الشريط: {site.settings.announcement}
        </p>
      )}

      <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
        <Stat label="المسلسلات" value={String(site.series.length)} hint={`${published} منشور`} />
        <Stat label="الحلقات" value={String(episodes)} />
        <Stat label="إجمالي المشاهدات" value={views.toLocaleString("ar-EG")} />
        <Stat label="رصيد البدء" value={`${site.settings.startingCoins} عملة`} />
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-2xl border border-white/8 bg-white/[0.02] p-4">
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-sm font-extrabold">الأكثر مشاهدة</h2>
            <Link href="/admin/series" className="text-[11px] font-bold text-rose">
              إدارة الكل
            </Link>
          </div>
          <ul className="space-y-2">
            {top.map((s, i) => (
              <li key={s.id} className="flex items-center gap-3 text-xs">
                <span className="w-4 text-white/30">{i + 1}</span>
                <Link href={`/admin/series/${s.id}`} className="flex-1 truncate font-bold">
                  {s.title}
                </Link>
                <span className="text-white/40">{s.views.toLocaleString("ar-EG")}</span>
              </li>
            ))}
            {top.length === 0 && <li className="text-xs text-white/40">لا يوجد محتوى بعد.</li>}
          </ul>
        </section>

        <section className="rounded-2xl border border-white/8 bg-white/[0.02] p-4">
          <h2 className="mb-3 text-sm font-extrabold">حالة الموقع</h2>
          <dl className="space-y-2 text-xs">
            <div className="flex justify-between">
              <dt className="text-white/45">المسلسل المميز بالرئيسية</dt>
              <dd className="font-bold">{featured?.title ?? "غير محدد"}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-white/45">الشحن</dt>
              <dd className="font-bold">{site.settings.rechargeEnabled ? "مفعّل" : "متوقف"}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-white/45">اشتراك VIP</dt>
              <dd className="font-bold">{site.settings.vipEnabled ? "مفعّل" : "متوقف"}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-white/45">مكافأة الإعلان</dt>
              <dd className="font-bold">{site.settings.adReward} عملة / {site.settings.adSeconds} ث</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-white/45">الباقات / خطط VIP</dt>
              <dd className="font-bold">
                {site.packs.length} / {site.plans.length}
              </dd>
            </div>
          </dl>
          <Link
            href="/admin/settings"
            className="mt-4 inline-block rounded-xl border border-white/12 px-3 py-1.5 text-[11px] font-bold text-white/80"
          >
            تعديل الإعدادات
          </Link>
        </section>
      </div>
    </div>
  );
}
