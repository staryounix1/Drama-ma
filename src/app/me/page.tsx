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
  StarIcon,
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
    <div className="px-5 pt-4">
      <div className="flex items-center justify-between">
        <h1 className="text-[26px] font-extrabold leading-tight">حسابي</h1>
        <Link
          href="/recharge"
          className="grid h-10 w-10 place-items-center rounded-full bg-surface ring-1 ring-line"
          aria-label="الإعدادات والمتجر"
        >
          <UserIcon size={18} className="text-rose-light" />
        </Link>
      </div>

      <div className="mt-4 rounded-3xl bg-gradient-to-l from-violet/40 via-surface to-surface p-4 ring-1 ring-line">
        <div className="flex items-start justify-between">
          <span className="rounded-full bg-rose/15 px-2.5 py-1 text-[10px] font-bold text-rose-light ring-1 ring-rose/25">
            حساب موثّق ✓
          </span>
          <button
            type="button"
            onClick={() => {
              setDraft(nickname);
              setEditing(true);
            }}
            className="grid h-8 w-8 place-items-center rounded-full bg-surface-2 text-muted ring-1 ring-line"
            aria-label="تعديل الاسم"
          >
            <SparkIcon size={14} />
          </button>
        </div>

        <div className="mt-3 flex items-center gap-3.5">
          <span className="relative grid h-[76px] w-[76px] shrink-0 place-items-center rounded-full bg-gradient-to-tr from-rose via-rose-soft to-violet p-[2.5px]">
            <span className="grid h-full w-full place-items-center rounded-full bg-elevated text-xl font-extrabold">
              {nickname.slice(0, 1)}
            </span>
            {isVip && (
              <span className="absolute -bottom-1.5 left-1/2 -translate-x-1/2 rounded-full bg-gradient-to-l from-gold to-rose px-2 py-0.5 text-[9px] font-extrabold text-black">
                VIP
              </span>
            )}
          </span>
          <div className="min-w-0 flex-1">
            {editing ? (
              <div className="flex items-center gap-2">
                <input
                  value={draft}
                  onChange={(e) => setDraft(e.target.value)}
                  maxLength={24}
                  className="w-full rounded-lg bg-black/30 px-2 py-1.5 text-[14px] outline-none ring-1 ring-line focus:ring-rose/50"
                  placeholder="اسمك"
                  autoFocus
                />
                <button
                  type="button"
                  onClick={saveName}
                  className="grid h-8 w-8 shrink-0 place-items-center rounded-lg bg-rose text-white"
                  aria-label="حفظ"
                >
                  <CheckIcon size={15} />
                </button>
              </div>
            ) : (
              <p className="truncate text-[18px] font-extrabold">{nickname}</p>
            )}
            <p className="mt-0.5 truncate text-[11px] text-dim">
              المعرّف: {nickname.toLowerCase().replace(/\s+/g, "_")}@mashhad
            </p>
            <p className="mt-1.5 text-[11px] font-semibold text-muted">
              عاشقة الدراما {"\u2022"} المستوى 5
            </p>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-3 divide-x divide-line divide-x-reverse rounded-2xl bg-black/20 py-3 text-center">
          <div>
            <p className="text-[17px] font-extrabold tabular-nums">
              {hydrated ? unlocked.length : "—"}
            </p>
            <p className="text-[10px] text-dim">حلقة مفتوحة</p>
          </div>
          <div>
            <p className="text-[17px] font-extrabold tabular-nums">
              {hydrated ? favorites.length : "—"}
            </p>
            <p className="text-[10px] text-dim">في قائمتي</p>
          </div>
          <div>
            <p className="text-[17px] font-extrabold tabular-nums">
              {hydrated ? history.length : "—"}
            </p>
            <p className="text-[10px] text-dim">مسلسل بدأته</p>
          </div>
        </div>
      </div>

      <div className="mt-4 rounded-3xl bg-surface p-4 ring-1 ring-line">
        <div className="flex items-center justify-between">
          <h2 className="flex items-center gap-1.5 text-[14px] font-bold">
            <CoinIcon size={16} className="text-gold" />
            محفظتي
          </h2>
          <Link href="/recharge" className="text-[11px] font-bold text-rose-light">
            متجر الشحن
          </Link>
        </div>
        <div className="mt-3 grid grid-cols-2 gap-2">
          <div className="rounded-2xl bg-black/25 p-3">
            <p className="text-[10px] text-dim">رصيد العملات</p>
            <p className="mt-0.5 text-[19px] font-extrabold text-gold tabular-nums">
              {hydrated ? coins.toLocaleString("en-US") : "—"}
            </p>
          </div>
          <div className="rounded-2xl bg-black/25 p-3">
            <p className="text-[10px] text-dim">الاشتراك</p>
            <p className="mt-0.5 text-[13px] font-extrabold">
              {isVip ? `VIP حتى ${new Date(vipUntil).toLocaleDateString("ar-EG")}` : "عضو مجاني"}
            </p>
          </div>
        </div>
        <Link
          href="/recharge"
          className="mt-3 flex min-h-11 items-center justify-center gap-1.5 rounded-full bg-gradient-to-l from-rose to-rose-soft text-[12px] font-extrabold text-white"
        >
          شحن رصيد إضافي + باقات VIP
        </Link>
      </div>

      <div className="mt-4 rounded-3xl bg-surface p-4 ring-1 ring-line">
        <h2 className="text-[14px] font-bold">سجل العمليات الأخير</h2>
        <ul className="mt-2 divide-y divide-line text-[12px]">
          <li className="flex items-center justify-between py-2">
            <span className="text-muted">هدية تجريبية للمشتركين الجدد</span>
            <span className="font-bold text-gold tabular-nums">+{siteSettings.startingCoins}</span>
          </li>
          {[...unlocked].reverse().slice(0, 3).map((key) => (
            <li key={key} className="flex items-center justify-between gap-3 py-2">
              <span className="truncate text-muted">فتح الحلقة {key.split(":")[1]}</span>
              <span className="font-bold text-rose-light tabular-nums">
                -{siteSettings.unlockCostDefault}
              </span>
            </li>
          ))}
        </ul>
      </div>

      <div className="mt-4 rounded-3xl bg-gradient-to-l from-gold/20 via-surface to-surface p-4 ring-1 ring-gold/30">
        <div className="flex items-center gap-2">
          <StarIcon size={16} className="text-gold" />
          <h2 className="text-[14px] font-bold">ترقية VIP</h2>
        </div>
        <p className="mt-1 text-[11px] leading-relaxed text-muted">
          افتح كل الحلقات فورًا، بلا إعلانات، وبجودة 4K وصوت سينمائي.
        </p>
        <Link
          href="/recharge"
          className="mt-3 inline-flex min-h-10 items-center rounded-full bg-gold px-4 text-[12px] font-extrabold text-black"
        >
          عرض الباقات
        </Link>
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
            <p className="text-[13px] font-bold">سرعة التشغيل الافتراضية</p>
            <p className="mt-0.5 text-[11px] text-dim">{settings.speed}x</p>
          </div>
          <div className="flex gap-1">
            {[0.75, 1, 1.25, 1.5, 2].map((s) => (
              <button
                key={s}
                type="button"
                onClick={() => setSetting("speed", s)}
                className={`min-h-8 rounded-lg px-2 text-[11px] font-bold ${
                  settings.speed === s ? "bg-rose text-white" : "bg-surface-2 text-muted"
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
          <span className="text-[13px] font-bold">باقات VIP والعملات</span>
          <ChevronIcon size={16} dir="end" className="text-muted" />
        </Link>
      </Section>

      <Section title="عن مشهد">
        <div className="px-3 py-3">
          <p className="text-[12px] leading-relaxed text-muted">
            مشهد منصة دراما قصيرة عمودية: المسلسلات والأسماء هنا محتوى أصلي كتب لهذا المشروع،
            والفيديوهات تُدار من لوحة التحكم بروابط مباشرة. الشحن و VIP يعملان داخل التطبيق
            حاليًا بلا مزوّد دفع مربوط.
          </p>
          <p className="mt-2 text-[11px] text-dim">الإصدار 1.0.0 {"\u2022"} بياناتك محفوظة في جهازك</p>
        </div>
        <button
          type="button"
          onClick={() => setConfirmReset(true)}
          className="flex w-full items-center gap-2 px-3 py-3 text-start text-[13px] font-bold text-rose"
        >
          <UserIcon size={16} />
          إعادة تعيين بيانات الحساب
        </button>
        <Link
          href="/admin"
          className="flex w-full items-center gap-2 border-t border-line px-3 py-3 text-start text-[13px] font-bold text-muted"
        >
          <SparkIcon size={16} />
          لوحة التحكم
        </Link>
      </Section>

      <p className="mt-6 flex items-center justify-center gap-1.5 pb-4 text-[11px] text-dim">
        <SparkIcon size={13} />
        صُنع بـ <span className="font-bold text-white/70">مشهد</span>
      </p>

      {confirmReset && (
        <div
          className="fixed inset-0 z-50 grid place-items-center bg-black/70 p-4"
          onClick={() => setConfirmReset(false)}
        >
          <div
            className="animate-pop w-full max-w-sm rounded-3xl bg-elevated p-5 ring-1 ring-line"
            onClick={(e) => e.stopPropagation()}
          >
            <p className="text-[15px] font-extrabold">إعادة تعيين كل شيء؟</p>
            <p className="mt-1 text-[12px] leading-relaxed text-muted">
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
                className="min-h-11 flex-1 rounded-full bg-rose text-[12px] font-extrabold text-white"
              >
                نعم، أعد التعيين
              </button>
              <button
                type="button"
                onClick={() => setConfirmReset(false)}
                className="min-h-11 flex-1 rounded-full bg-surface-2 text-[12px] font-bold ring-1 ring-line"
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

function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <section className="mt-5">
      <h2 className="mb-2 px-1 text-[12px] font-bold text-dim">{title}</h2>
      <div className="divide-y divide-line overflow-hidden rounded-2xl bg-surface ring-1 ring-line">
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
        <p className="text-[13px] font-bold">{label}</p>
        {hint && <p className="mt-0.5 text-[11px] text-dim">{hint}</p>}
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
