"use client";

import Link from "next/link";
import { useState } from "react";
import { useStore } from "@/lib/store";
import { useContent } from "@/lib/content-client";
import {
  ChevronIcon,
  CoinIcon,
  CheckIcon,
  SparkIcon,
  UserIcon,
  PlayIcon,
} from "@/components/Icons";

export default function MePage() {
  const {
    nickname,
    setNickname,
    coins,
    unlocked,
    history,
    favorites,
    isVip,
    vipUntil,
    settings,
    setSetting,
    reset,
    hydrated,
  } = useStore();
  const { settings: siteSettings } = useContent();
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState(nickname);
  const [confirmReset, setConfirmReset] = useState(false);

  const saveName = () => {
    setNickname(draft);
    setEditing(false);
  };

  return (
    <div className="px-4 pt-4">
      <h1 className="text-2xl font-black">حسابي</h1>

      <div className="mt-4 rounded-2xl border border-white/8 bg-gradient-to-l from-violet/15 via-surface to-surface p-4">
        <div className="flex items-center gap-3">
          <span className="grid h-14 w-14 place-items-center rounded-2xl bg-gradient-to-br from-rose to-violet text-lg font-black">
            {nickname.slice(0, 1)}
          </span>
          <div className="min-w-0 flex-1">
            {editing ? (
              <div className="flex items-center gap-2">
                <input
                  value={draft}
                  onChange={(e) => setDraft(e.target.value)}
                  maxLength={24}
                  className="w-full rounded-lg border border-white/15 bg-black/30 px-2 py-1.5 text-sm outline-none"
                  placeholder="اسمك"
                  autoFocus
                />
                <button
                  type="button"
                  onClick={saveName}
                  className="grid h-8 w-8 place-items-center rounded-lg bg-white text-black"
                  aria-label="حفظ"
                >
                  <CheckIcon size={15} />
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-2">
                <p className="truncate text-base font-extrabold">{nickname}</p>
                <button
                  type="button"
                  onClick={() => {
                    setDraft(nickname);
                    setEditing(true);
                  }}
                  className="rounded-md border border-white/12 px-2 py-0.5 text-[10px] font-bold text-muted"
                >
                  تعديل
                </button>
              </div>
            )}
            <p className="mt-1 text-[11px] text-muted">
              {isVip
                ? `عضو VIP حتى ${new Date(vipUntil).toLocaleDateString("ar-EG")}`
                : "عضو مجاني • افتح الحلقات بالعملات"}
            </p>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-3 gap-2 text-center">
          <Stat label="عملة" value={hydrated ? coins.toLocaleString("en-US") : "—"} />
          <Stat label="حلقة مفتوحة" value={hydrated ? String(unlocked.length) : "—"} />
          <Stat label="مسلسل محفوظ" value={hydrated ? String(favorites.length) : "—"} />
        </div>

        <div className="mt-3 flex gap-2">
          <Link
            href="/recharge"
            className="flex flex-1 items-center justify-center gap-1.5 rounded-xl bg-gradient-to-l from-rose to-violet py-2.5 text-xs font-extrabold text-white"
          >
            <CoinIcon size={15} />
            شحن العملات
          </Link>
          <Link
            href="/library"
            className="flex flex-1 items-center justify-center gap-1.5 rounded-xl border border-white/12 bg-white/8 py-2.5 text-xs font-bold"
          >
            <PlayIcon size={13} />
            مكتبتي
          </Link>
        </div>
      </div>

      <Section title="التشغيل">
        <Toggle
          label="تشغيل الحلقة التالية تلقائيًا"
          hint="يمرّ تلقائيًا إلى الحلقة التالية عند الانتهاء"
          checked={settings.autoNext}
          onChange={(v) => setSetting("autoNext", v)}
        />
        <Toggle
          label="الصوت مكتوم افتراضيًا"
          hint="مفيد داخل المواصلات"
          checked={settings.muted}
          onChange={(v) => setSetting("muted", v)}
        />
        <div className="flex items-center justify-between px-3 py-3">
          <div>
            <p className="text-sm font-bold">سرعة التشغيل الافتراضية</p>
            <p className="mt-0.5 text-[11px] text-muted">{settings.speed}x</p>
          </div>
          <div className="flex gap-1">
            {[0.75, 1, 1.25, 1.5, 2].map((s) => (
              <button
                key={s}
                type="button"
                onClick={() => setSetting("speed", s)}
                className={`rounded-lg px-2 py-1 text-[11px] font-bold ${
                  settings.speed === s ? "bg-rose text-white" : "bg-white/8 text-muted"
                }`}
              >
                {s}x
              </button>
            ))}
          </div>
        </div>
      </Section>

      <Section title="التطبيق">
        <Toggle
          label="إشعارات الحلقات الجديدة"
          hint="تنبيه عند نزول حلقة لمسلسل تتابعه"
          checked={settings.notifications}
          onChange={(v) => setSetting("notifications", v)}
        />
        <Toggle
          label="توفير البيانات"
          hint="جودة أوضح على Wi-Fi فقط"
          checked={settings.dataSaver}
          onChange={(v) => setSetting("dataSaver", v)}
        />
        <Link href="/recharge" className="flex items-center justify-between px-3 py-3">
          <span className="text-sm font-bold">باقات VIP والعملات</span>
          <ChevronIcon size={16} dir="end" className="text-muted" />
        </Link>
      </Section>

      <Section title="عن مشهد">
        <div className="px-3 py-3">
          <p className="text-xs leading-relaxed text-muted">
            مشهد منصة دراما قصيرة عمودية: المسلسلات والأسماء هنا محتوى أصلي كتب لهذا المشروع،
            والفيديوهات تُدار من لوحة التحكم بروابط مباشرة. الشحن و VIP يعملان داخل التطبيق
            حاليًا بلا مزوّد دفع مربوط.
          </p>
          <p className="mt-2 text-[11px] text-muted/70">الإصدار 1.0.0 • بياناتك محفوظة في جهازك</p>
        </div>
        <button
          type="button"
          onClick={() => setConfirmReset(true)}
          className="flex w-full items-center gap-2 px-3 py-3 text-start text-sm font-bold text-rose"
        >
          <UserIcon size={16} />
          إعادة تعيين بيانات الحساب
        </button>
        <Link
          href="/admin"
          className="flex w-full items-center gap-2 border-t border-white/5 px-3 py-3 text-start text-sm font-bold text-muted"
        >
          <SparkIcon size={16} />
          لوحة التحكم
        </Link>
      </Section>

      <p className="mt-6 flex items-center justify-center gap-1.5 pb-4 text-[11px] text-muted/60">
        <SparkIcon size={13} />
        صُنع بـ <span className="font-bold text-white/70">مشهد</span>
      </p>

      {confirmReset && (
        <div className="fixed inset-0 z-50 grid place-items-center bg-black/70 p-4" onClick={() => setConfirmReset(false)}>
          <div
            className="animate-pop w-full max-w-sm rounded-2xl border border-white/10 bg-surface p-5"
            onClick={(e) => e.stopPropagation()}
          >
            <p className="text-sm font-extrabold">إعادة تعيين كل شيء؟</p>
            <p className="mt-1 text-xs leading-relaxed text-muted">
              سيُمسح سجل المشاهدة، المحفوظات، الحلقات المفتوحة، والعملات، ويعود الحساب إلى حالته
              الأولى ({siteSettings.startingCoins} عملة).
            </p>
            <div className="mt-4 flex gap-2">
              <button
                type="button"
                onClick={() => {
                  reset();
                  setConfirmReset(false);
                }}
                className="flex-1 rounded-xl bg-rose py-2.5 text-xs font-extrabold text-white"
              >
                نعم، أعد التعيين
              </button>
              <button
                type="button"
                onClick={() => setConfirmReset(false)}
                className="flex-1 rounded-xl border border-white/12 bg-white/8 py-2.5 text-xs font-bold"
              >
                إلغاء
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function Stat({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-xl bg-black/25 py-2">
      <p className="text-base font-black tabular-nums">{value}</p>
      <p className="text-[10px] text-muted">{label}</p>
    </div>
  );
}

function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <section className="mt-5">
      <h2 className="mb-2 px-1 text-xs font-extrabold text-muted">{title}</h2>
      <div className="divide-y divide-white/5 overflow-hidden rounded-2xl border border-white/8 bg-surface">
        {children}
      </div>
    </section>
  );
}

function Toggle({
  label,
  hint,
  checked,
  onChange,
}: {
  label: string;
  hint?: string;
  checked: boolean;
  onChange: (v: boolean) => void;
}) {
  return (
    <div className="flex items-center justify-between gap-3 px-3 py-3">
      <div className="min-w-0">
        <p className="text-sm font-bold">{label}</p>
        {hint && <p className="mt-0.5 text-[11px] text-muted">{hint}</p>}
      </div>
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        aria-label={label}
        onClick={() => onChange(!checked)}
        className={`relative h-6 w-11 shrink-0 rounded-full transition ${
          checked ? "bg-rose" : "bg-white/15"
        }`}
      >
        <span
          className={`absolute top-0.5 h-5 w-5 rounded-full bg-white transition-all ${
            checked ? "right-0.5" : "right-[22px]"
          }`}
        />
      </button>
    </div>
  );
}
