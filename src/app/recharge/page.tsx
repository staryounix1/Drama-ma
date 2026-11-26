"use client";

import Link from "next/link";
import { useState } from "react";
import { useStore } from "@/lib/store";
import { useContent } from "@/lib/content-client";
import { BackIcon, CheckIcon, CoinIcon, PlayIcon, SparkIcon, StarIcon } from "@/components/Icons";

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
    <div className="px-4 pt-4">
      <div className="flex items-center gap-2">
        <Link href="/me" className="grid h-9 w-9 place-items-center rounded-full bg-white/8" aria-label="رجوع">
          <BackIcon size={17} />
        </Link>
        <h1 className="text-xl font-black">العملات و VIP</h1>
      </div>

      <div className="mt-4 flex items-center justify-between rounded-2xl border border-gold/20 bg-gradient-to-l from-gold/15 to-surface p-4">
        <div>
          <p className="text-[11px] text-muted">رصيدك الحالي</p>
          <p className="mt-1 flex items-center gap-1.5 text-2xl font-black text-gold tabular-nums">
            <CoinIcon size={22} />
            {hydrated ? coins.toLocaleString("en-US") : "—"}
          </p>
        </div>
        <div className="text-end">
          <p className="text-[11px] text-muted">الاشتراك</p>
          <p className="mt-1 text-sm font-extrabold">
            {isVip ? `VIP حتى ${new Date(vipUntil).toLocaleDateString("ar-EG")}` : "بدون VIP"}
          </p>
        </div>
      </div>

      <h2 className="mt-6 text-sm font-extrabold">باقات العملات</h2>
      <p className="mt-0.5 text-[11px] text-muted">
        أول {settings.freeEpisodesDefault} حلقات مجانية، ثم {settings.unlockCostDefault} عملة للحلقة.
      </p>
      {settings.rechargeEnabled ? (
        <div className="mt-3 grid grid-cols-2 gap-3">
          {packs.map((p) => (
            <button
              key={p.id}
              type="button"
              onClick={() => setPending({ kind: "coins", coins: p.coins + p.bonus, price: p.price })}
              className="relative rounded-2xl border border-white/8 bg-surface p-3 text-start transition hover:border-gold/40"
            >
              {p.bonus > 0 && (
                <span className="absolute top-2 left-2 rounded-full bg-rose/15 px-2 py-0.5 text-[10px] font-bold text-rose">
                  +{p.bonus} هدية
                </span>
              )}
              <span className="flex items-center gap-1.5 text-lg font-black text-gold">
                <CoinIcon size={18} />
                {p.coins}
              </span>
              <span className="mt-0.5 block text-[11px] text-muted">
                {p.bonus > 0 ? `المجموع ${p.coins + p.bonus} عملة` : "عملة"}
              </span>
              <span className="mt-2 block rounded-lg bg-white/8 py-1.5 text-center text-xs font-extrabold">
                ${p.price.toFixed(2)}
              </span>
            </button>
          ))}
        </div>
      ) : (
        <p className="mt-3 rounded-xl border border-white/8 bg-surface p-3 text-xs text-muted">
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
        className="mt-3 flex w-full items-center justify-center gap-2 rounded-xl border border-white/10 bg-white/5 py-2.5 text-xs font-bold text-white"
      >
        <PlayIcon size={14} />
        شاهد إعلانًا واحصل على {settings.adReward} عملة
      </button>

      {settings.vipEnabled && (
        <>
          <h2 className="mt-6 flex items-center gap-1.5 text-sm font-extrabold">
            <StarIcon size={14} className="text-gold" />
            اشتراك VIP
          </h2>
          <p className="mt-0.5 text-[11px] text-muted">
            كل الحلقات مفتوحة، بلا إعلانات، وجودة أعلى.
          </p>
          <div className="mt-3 space-y-2">
            {plans.map((plan) => (
              <button
                key={plan.id}
                type="button"
                onClick={() =>
                  setPending({ kind: "vip", days: plan.days, label: plan.label, price: plan.price })
                }
                className={`flex w-full items-center gap-3 rounded-2xl border p-3 text-start transition ${
                  plan.best
                    ? "border-gold/40 bg-gradient-to-l from-gold/12 to-surface"
                    : "border-white/8 bg-surface hover:border-white/20"
                }`}
              >
                <span className="grid h-11 w-11 shrink-0 place-items-center rounded-xl bg-gold/12 text-gold">
                  <SparkIcon size={19} />
                </span>
                <span className="min-w-0 flex-1">
                  <span className="block text-sm font-extrabold">
                    VIP {plan.label}
                    {plan.best && (
                      <span className="ms-2 rounded-md bg-gold px-1.5 py-0.5 text-[9px] font-black text-black">
                        الأفضل
                      </span>
                    )}
                  </span>
                  <span className="block text-[11px] text-muted">{plan.note}</span>
                </span>
                <span className="text-sm font-black">${plan.price.toFixed(2)}</span>
              </button>
            ))}
          </div>
        </>
      )}

      <div className="mt-6 rounded-2xl border border-white/6 bg-surface/70 p-4">
        <p className="text-[11px] leading-relaxed text-muted">
          <span className="font-bold text-white">ملاحظة الدفع:</span> لم يُربط مزوّد دفع بعد. الضغط
          على «تأكيد» يضيف العملات إلى حسابك في هذا الجهاز مباشرة. عند ربط مزوّد حقيقي (Stripe أو
          متجر التطبيقات) يكفي استبدال دالة التأكيد بنداء الخادم.
        </p>
      </div>

      <Link
        href="/explore"
        className="mt-4 flex items-center justify-center gap-1.5 rounded-xl bg-white py-3 text-sm font-extrabold text-black"
      >
        ابدأ المشاهدة الآن
      </Link>

      {done && (
        <div className="animate-fade fixed inset-x-0 bottom-24 z-50 flex justify-center px-4">
          <span className="flex items-center gap-1.5 rounded-full bg-white px-4 py-2 text-xs font-extrabold text-black shadow-lg">
            <CheckIcon size={14} />
            {done}
          </span>
        </div>
      )}

      {pending && (
        <div className="fixed inset-0 z-50 grid place-items-center bg-black/70 p-4" onClick={() => setPending(null)}>
          <div
            className="animate-pop w-full max-w-sm rounded-2xl border border-white/10 bg-surface p-5"
            onClick={(e) => e.stopPropagation()}
          >
            <p className="text-sm font-extrabold">
              {pending.kind === "coins"
                ? `شراء ${pending.coins} عملة`
                : `تفعيل VIP ${pending.label}`}
            </p>
            <p className="mt-1 text-xs text-muted">
              المبلغ ${pending.price.toFixed(2)} — سيُضاف إلى رصيدك في هذا الجهاز، ولا يوجد
              مزوّد دفع مربوط بعد.
            </p>
            <div className="mt-4 flex gap-2">
              <button
                type="button"
                onClick={confirm}
                className="flex-1 rounded-xl bg-gradient-to-l from-rose to-violet py-2.5 text-xs font-extrabold text-white"
              >
                تأكيد
              </button>
              <button
                type="button"
                onClick={() => setPending(null)}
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
