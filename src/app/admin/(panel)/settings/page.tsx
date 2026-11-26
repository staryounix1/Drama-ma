"use client";

import { useEffect, useState } from "react";
import { useAdmin } from "@/components/admin/AdminProvider";
import { Btn, Card, Field, TextArea, TextInput, Toggle } from "@/components/admin/ui";
import type { CoinPack, SiteSettings, VipPlan } from "@/lib/site";

export default function AdminSettingsPage() {
  const { site, loading, save, error } = useAdmin();
  const [settings, setSettings] = useState<SiteSettings | null>(null);
  const [packs, setPacks] = useState<CoinPack[]>([]);
  const [plans, setPlans] = useState<VipPlan[]>([]);
  const [loaded, setLoaded] = useState(false);
  const [saving, setSaving] = useState(false);
  const [done, setDone] = useState<string | null>(null);

  useEffect(() => {
    if (!site || loaded) return;
    setSettings(site.settings);
    setPacks(site.packs);
    setPlans(site.plans);
    setLoaded(true);
  }, [site, loaded]);

  if (loading || !settings) return <p className="text-sm text-white/50">جارٍ التحميل…</p>;
  if (!site) return <p className="text-sm text-rose">{error ?? "لا بيانات"}</p>;

  const set = <K extends keyof SiteSettings>(key: K, value: SiteSettings[K]) =>
    setSettings((s) => (s ? { ...s, [key]: value } : s));

  const persist = async () => {
    setSaving(true);
    setDone(null);
    const a = await save({ action: "saveSettings", settings });
    const b = a && (await save({ action: "saveCommerce", packs, plans }));
    setSaving(false);
    if (b) {
      setDone("تم حفظ الإعدادات");
      window.setTimeout(() => setDone(null), 2500);
    }
  };

  return (
    <div className="mx-auto max-w-3xl space-y-4 pb-16">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl font-black">الإعدادات والباقات</h1>
          <p className="text-xs text-white/40">كل ما يظهر في الموقع يُدار من هنا</p>
        </div>
        <Btn onClick={persist} disabled={saving}>
          {saving ? "جارٍ الحفظ…" : "حفظ التغييرات"}
        </Btn>
      </header>

      {(done || error) && (
        <p
          className={`rounded-xl p-3 text-xs font-bold ${
            done ? "bg-emerald-500/10 text-emerald-300" : "bg-rose/10 text-rose"
          }`}
        >
          {done ?? error}
        </p>
      )}

      <Card title="الهوية">
        <div className="grid gap-3 sm:grid-cols-2">
          <Field label="اسم العلامة">
            <TextInput value={settings.brandName} onChange={(e) => set("brandName", e.target.value)} />
          </Field>
          <Field label="الشارة بجانب الاسم">
            <TextInput value={settings.brandBadge} onChange={(e) => set("brandBadge", e.target.value)} />
          </Field>
          <Field label="الوصف القصير" className="sm:col-span-2">
            <TextInput value={settings.tagline} onChange={(e) => set("tagline", e.target.value)} />
          </Field>
          <Field
            label="شريط الإعلان أعلى الموقع"
            hint="اتركه فارغًا لإخفائه"
            className="sm:col-span-2"
          >
            <TextArea value={settings.announcement} onChange={(e) => set("announcement", e.target.value)} />
          </Field>
          <Field label="المسلسل المميز في الرئيسية">
            <select
              value={settings.featuredId ?? ""}
              onChange={(e) => set("featuredId", e.target.value || null)}
              className="w-full rounded-xl border border-white/10 bg-black/30 px-3 py-2 text-sm text-white outline-none"
            >
              <option value="">تلقائي (الأول)</option>
              {site.series.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.title}
                </option>
              ))}
            </select>
          </Field>
        </div>
      </Card>

      <Card title="الاقتصاد">
        <div className="grid gap-3 sm:grid-cols-3">
          <Field label="رصيد البدء">
            <TextInput
              type="number"
              value={settings.startingCoins}
              onChange={(e) => set("startingCoins", Number(e.target.value))}
            />
          </Field>
          <Field label="المكافأة اليومية">
            <TextInput
              type="number"
              value={settings.dailyReward}
              onChange={(e) => set("dailyReward", Number(e.target.value))}
            />
          </Field>
          <Field label="مكافأة الإعلان">
            <TextInput
              type="number"
              value={settings.adReward}
              onChange={(e) => set("adReward", Number(e.target.value))}
            />
          </Field>
          <Field label="مدة الإعلان (ثانية)">
            <TextInput
              type="number"
              value={settings.adSeconds}
              onChange={(e) => set("adSeconds", Number(e.target.value))}
            />
          </Field>
          <Field label="حلقات مجانية افتراضيًا">
            <TextInput
              type="number"
              value={settings.freeEpisodesDefault}
              onChange={(e) => set("freeEpisodesDefault", Number(e.target.value))}
            />
          </Field>
          <Field label="سعر فتح الحلقة الافتراضي">
            <TextInput
              type="number"
              value={settings.unlockCostDefault}
              onChange={(e) => set("unlockCostDefault", Number(e.target.value))}
            />
          </Field>
        </div>
      </Card>

      <Card title="التشغيل">
        <div className="grid gap-2 sm:grid-cols-3">
          <Toggle
            label="وضع الصيانة"
            hint="إظهار صفحة صيانة للزوار"
            checked={settings.maintenance}
            onChange={(v) => set("maintenance", v)}
          />
          <Toggle
            label="الشحن"
            hint="إظهار باقات العملات"
            checked={settings.rechargeEnabled}
            onChange={(v) => set("rechargeEnabled", v)}
          />
          <Toggle
            label="اشتراك VIP"
            hint="إظهار خطط VIP"
            checked={settings.vipEnabled}
            onChange={(v) => set("vipEnabled", v)}
          />
        </div>
      </Card>

      <Card
        title="باقات العملات"
        actions={
          <Btn
            variant="ghost"
            onClick={() =>
              setPacks((p) => [
                ...p,
                { id: `pack-${Date.now()}`, coins: 100, bonus: 0, price: 0.99 },
              ])
            }
          >
            + باقة
          </Btn>
        }
      >
        <div className="space-y-2">
          {packs.map((p, i) => (
            <div key={p.id} className="grid grid-cols-4 items-end gap-2">
              <Field label="العملات">
                <TextInput
                  type="number"
                  value={p.coins}
                  onChange={(e) =>
                    setPacks((list) =>
                      list.map((x, j) => (i === j ? { ...x, coins: Number(e.target.value) } : x)),
                    )
                  }
                />
              </Field>
              <Field label="هدية">
                <TextInput
                  type="number"
                  value={p.bonus}
                  onChange={(e) =>
                    setPacks((list) =>
                      list.map((x, j) => (i === j ? { ...x, bonus: Number(e.target.value) } : x)),
                    )
                  }
                />
              </Field>
              <Field label="السعر $">
                <TextInput
                  type="number"
                  step="0.01"
                  value={p.price}
                  onChange={(e) =>
                    setPacks((list) =>
                      list.map((x, j) => (i === j ? { ...x, price: Number(e.target.value) } : x)),
                    )
                  }
                />
              </Field>
              <Btn variant="danger" onClick={() => setPacks((list) => list.filter((_, j) => j !== i))}>
                حذف
              </Btn>
            </div>
          ))}
          {packs.length === 0 && <p className="text-xs text-white/40">لا باقات.</p>}
        </div>
      </Card>

      <Card
        title="خطط VIP"
        actions={
          <Btn
            variant="ghost"
            onClick={() =>
              setPlans((p) => [
                ...p,
                { id: `vip-${Date.now()}`, days: 30, label: "شهر", note: "", price: 7.99 },
              ])
            }
          >
            + خطة
          </Btn>
        }
      >
        <div className="space-y-3">
          {plans.map((plan, i) => (
            <div key={plan.id} className="grid grid-cols-2 gap-2 rounded-xl border border-white/8 p-2 sm:grid-cols-5">
              <Field label="الأيام">
                <TextInput
                  type="number"
                  value={plan.days}
                  onChange={(e) =>
                    setPlans((list) =>
                      list.map((x, j) => (i === j ? { ...x, days: Number(e.target.value) } : x)),
                    )
                  }
                />
              </Field>
              <Field label="الاسم">
                <TextInput
                  value={plan.label}
                  onChange={(e) =>
                    setPlans((list) =>
                      list.map((x, j) => (i === j ? { ...x, label: e.target.value } : x)),
                    )
                  }
                />
              </Field>
              <Field label="ملاحظة">
                <TextInput
                  value={plan.note}
                  onChange={(e) =>
                    setPlans((list) =>
                      list.map((x, j) => (i === j ? { ...x, note: e.target.value } : x)),
                    )
                  }
                />
              </Field>
              <Field label="السعر $">
                <TextInput
                  type="number"
                  step="0.01"
                  value={plan.price}
                  onChange={(e) =>
                    setPlans((list) =>
                      list.map((x, j) => (i === j ? { ...x, price: Number(e.target.value) } : x)),
                    )
                  }
                />
              </Field>
              <div className="flex items-end gap-2">
                <Toggle
                  label="الأفضل"
                  checked={!!plan.best}
                  onChange={(v) =>
                    setPlans((list) => list.map((x, j) => (i === j ? { ...x, best: v } : x)))
                  }
                />
                <Btn variant="danger" onClick={() => setPlans((list) => list.filter((_, j) => j !== i))}>
                  حذف
                </Btn>
              </div>
            </div>
          ))}
          {plans.length === 0 && <p className="text-xs text-white/40">لا خطط.</p>}
        </div>
      </Card>

      <div className="flex justify-end">
        <Btn onClick={persist} disabled={saving}>
          {saving ? "جارٍ الحفظ…" : "حفظ الكل"}
        </Btn>
      </div>
    </div>
  );
}
