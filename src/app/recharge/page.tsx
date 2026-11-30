"use client";

import Link from "next/link";
import { useState } from "react";
import { useStore } from "@/lib/store";
import { useContent } from "@/lib/content-client";
import {
  BackIcon,
  CheckIcon,
  CoinIcon,
  PlayIcon,
  SparkIcon,
  StarIcon,
} from "@/components/Icons";

type Pending =
  | { kind: "coins"; coins: number; price: number }
  | { kind: "vip"; days: number; label: string; price: number }
  | null;

export default function RechargePage() {
  const { coins, addCoins, startVip, isVip, vipUntil, hydrated } = useStore();
  const { packs, plans, settings } = useContent();
  const [pending, setPending] = useState<Pending>(null);
  const [done, setDone] = useState<string | null>(null);

  const confirm = () => {
    if (!pending) return;
    if (pending.kind === "coins") {
      addCoins(pending.coins);
      setDone(`أُضيفت ${pending.coins} عملة إلى رصيدك`);
    } else {
      startVip(pending.days);
      setDone(`تم تفعيل VIP لمدة ${pending.label}`);
    }
    setPending(null);
    window.setTimeout(() => setDone(null), 2600);
  };

  return (
    <div className="px-5 pt-4">
      <div className="flex items-center gap-2.5">
        <Link
          href="/me"
          className="grid h-10 w-10 place-items-center rounded-full bg-surface ring-1 ring-line"
          aria-label="رجوع"
        >
          <BackIcon size={17} />
        </Link>
        <div>
          <h1 className="text-[22px] font-extrabold leading-tight">متجر العملات</h1>
          <p className="text-[11px] text-dim">رصيدك واشتراكك في مكان واحد</p>
        </div>
      </div>

      <div className="relative mt-4 overflow-hidden rounded-3xl bg-gradient-to-l from-gold/20 via-surface to-surface p-5 ring-1 ring-gold/25">
        <div className="absolute -left-8 -bottom-10 h-32 w-32 rounded-full bg-gold/25 blur-3xl" />
        <p className="text-[11px] font-semibold text-muted">رصيدك الحالي</p>
        <p className="mt-1 flex items-center gap-2 text-[34px] font-extrabold leading-none text-gold tabular-nums">
          <CoinIcon size={28} />
          {hydrated ? coins.toLocaleString("en-US") : "—"}
          <span className="text-[12px] font-medium text-muted">عملة</span>
        </p>
        <div className="mt-3 flex flex-wrap items-center gap-2">
          <Link
            href="/me"
            className="rounded-full bg-black/25 px-3 py-1.5 text-[11px] font-bold text-white ring-1 ring-line"
          >
            سجل العمليات
          </Link>
          <span
            className={`rounded-full px-3 py-1.5 text-[11px] font-bold ${
              isVip ? "bg-gold/15 text-gold" : "bg-surface-2 text-dim"
            }`}
          >
            {isVip ? `VIP حتى ${new Date(vipUntil).toLocaleDateString("ar-EG")}` : "بدون VIP"}
          </span>
        </div>
      </div>

      <div className="mt-6 flex items-baseline justify-between">
        <h2 className="text-[19px] font-bold">باقات العملات</h2>
        <p className="text-[11px] text-dim">
          {settings.freeEpisodesDefault} حلقات مجانية ثم {settings.unlockCostDefault} عملة
        </p>
      </div>

      {settings.rechargeEnabled ? (
        <div className="mt-3 grid grid-cols-2 gap-3">
          {packs.map((p) => (
            <button
              key={p.id}
              type="button"
              onClick={() => setPending({ kind: "coins", coins: p.coins + p.bonus, price: p.price })}
              className="relative rounded-2xl bg-surface p-3.5 text-start ring-1 ring-line transition hover:ring-gold/50"
            >
              {p.bonus > 0 && (
                <span className="absolute top-2 left-2 rounded-full bg-rose/15 px-2 py-0.5 text-[10px] font-bold text-rose-light">
                  +{p.bonus} هدية
                </span>
              )}
              <span className="flex items-center gap-1.5 text-[20px] font-extrabold text-gold">
                <CoinIcon size={18} />
                {p.coins}
              </span>
              <span className="mt-0.5 block text-[11px] text-dim">
                {p.bonus > 0 ? `المجموع ${p.coins + p.bonus} عملة` : "عملة"}
              </span>
              <span className="mt-3 block rounded-full bg-gradient-to-l from-rose to-rose-soft py-2 text-center text-[12px] font-extrabold text-white">
                ${p.price.toFixed(2)}
              </span>
            </button>
          ))}
        </div>
      ) : (
        <p className="mt-3 rounded-2xl bg-surface p-3 text-[12px] text-muted ring-1 ring-line">
          الشحن متوقف حاليًا.
        </p>
      )}

      <button
        type="button"
        onClick={() => {
          addCoins(settings.adReward);
          setDone(`أُضيفت ${settings.adReward} عملة مقابل مشاهدة الإعلان`);
          window.setTimeout(() => setDone(null), 2400);
        }}
        className="mt-3 flex min-h-12 w-full items-center justify-center gap-2 rounded-full bg-surface py-2.5 text-[12px] font-bold text-white ring-1 ring-line"
      >
        <PlayIcon size={14} className="text-rose" />
        شاهد إعلانًا واحصل على {settings.adReward} عملة
      </button>

      {settings.vipEnabled && (
        <>
          <div className="mt-7 flex items-center gap-2">
            <StarIcon size={16} className="text-gold" />
            <h2 className="text-[19px] font-bold">عضوية VIP الملكية</h2>
          </div>
          <p className="mt-0.5 text-[11px] text-dim">كل الحلقات مفتوحة، بلا إعلانات، وجودة أعلى.</p>
          <div className="mt-3 space-y-2.5">
            {plans.map((plan) => (
              <button
                key={plan.id}
                type="button"
                onClick={() =>
                  setPending({ kind: "vip", days: plan.days, label: plan.label, price: plan.price })
                }
                className={`flex w-full items-center gap-3 rounded-2xl p-3.5 text-start transition ${
                  plan.best
                    ? "bg-gradient-to-l from-violet via-surface to-surface ring-1 ring-rose/50"
                    : "bg-surface ring-1 ring-line hover:ring-rose/30"
                }`}
              >
                <span className="grid h-11 w-11 shrink-0 place-items-center rounded-xl bg-gold/12 text-gold">
                  <SparkIcon size={19} />
                </span>
                <span className="min-w-0 flex-1">
                  <span className="flex flex-wrap items-center gap-2 text-[14px] font-bold">
                    VIP {plan.label}
                    {plan.best && (
                      <span className="rounded-full bg-gold px-2 py-0.5 text-[9px] font-extrabold text-black">
                        الأكثر طلبًا
                      </span>
                    )}
                  </span>
                  <span className="mt-0.5 block text-[11px] text-dim">{plan.note}</span>
                </span>
                <span className="shrink-0 text-[14px] font-extrabold">${plan.price.toFixed(2)}</span>
              </button>
            ))}
          </div>
        </>
      )}

      <div className="mt-6 rounded-2xl bg-surface/70 p-4 ring-1 ring-line">
        <p className="text-[11px] leading-relaxed text-muted">
          <span className="font-bold text-white">ملاحظة الدفع:</span> لم يُربط مزوّد دفع بعد. الضغط
          على «تأكيد» يضيف العملات إلى حسابك في هذا الجهاز مباشرة. عند ربط مزوّد حقيقي (Stripe أو
          متجر التطبيقات) يكفي استبدال دالة التأكيد بنداء الخادم.
        </p>
      </div>

      <Link
        href="/explore"
        className="mt-4 flex min-h-12 items-center justify-center gap-1.5 rounded-full bg-gradient-to-l from-rose to-rose-soft text-[13px] font-extrabold text-white"
      >
        ابدأ المشاهدة الآن
      </Link>

      {done && (
        <div className="animate-fade fixed inset-x-0 bottom-24 z-50 flex justify-center px-4">
          <span className="flex items-center gap-1.5 rounded-full bg-white px-4 py-2 text-[12px] font-extrabold text-black shadow-lg">
            <CheckIcon size={14} />
            {done}
          </span>
        </div>
      )}

      {pending && (
        <div
          className="fixed inset-0 z-50 grid place-items-end bg-black/70 p-0 pb-safe sm:place-items-center sm:p-4"
          onClick={() => setPending(null)}
        >
          <div
            className="animate-pop w-full max-w-sm rounded-t-3xl bg-elevated p-5 ring-1 ring-line sm:rounded-3xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="mx-auto mb-3 h-1 w-10 rounded-full bg-white/20 sm:hidden" />
            <p className="text-[15px] font-extrabold">
              {pending.kind === "coins"
                ? `شراء ${pending.coins} عملة`
                : `تفعيل VIP ${pending.label}`}
            </p>
            <p className="mt-1 text-[12px] leading-relaxed text-muted">
              المبلغ ${pending.price.toFixed(2)} — سيُضاف إلى رصيدك في هذا الجهاز، ولا يوجد
              مزوّد دفع مربوط بعد.
            </p>
            <div className="mt-4 flex gap-2">
              <button
                type="button"
                onClick={confirm}
                className="min-h-11 flex-1 rounded-full bg-gradient-to-l from-rose to-rose-soft text-[12px] font-extrabold text-white"
              >
                تأكيد
              </button>
              <button
                type="button"
                onClick={() => setPending(null)}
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
