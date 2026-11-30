import { SERIES, type Series } from "@/lib/data";

export type CoinPack = {
  id: string;
  coins: number;
  bonus: number;
  price: number;
};

export type VipPlan = {
  id: string;
  days: number;
  label: string;
  note: string;
  price: number;
  best?: boolean;
};

export type SiteSettings = {
  brandName: string;
  brandBadge: string;
  tagline: string;
  announcement: string;
  startingCoins: number;
  dailyReward: number;
  adReward: number;
  adSeconds: number;
  maintenance: boolean;
  featuredId: string | null;
  rechargeEnabled: boolean;
  vipEnabled: boolean;
  freeEpisodesDefault: number;
  unlockCostDefault: number;
};

export type MessageTemplate = {
  id: string;
  title: string;
  body: string;
};

export type Announcement = {
  title: string;
  body: string;
  seriesId: string;
  episode: number;
  channel: "banner" | "ticker";
  vipOnly: boolean;
  active: boolean;
  publishAt?: string;
  createdAt: string;
};

export type SiteData = {
  series: Series[];
  settings: SiteSettings;
  packs: CoinPack[];
  plans: VipPlan[];
  announcement?: Announcement | null;
  templates?: MessageTemplate[];
  updatedAt: string;
};

export const DEFAULT_SETTINGS: SiteSettings = {
  brandName: "مشهد",
  brandBadge: "دراما",
  tagline: "دراما قصيرة عمودية في جيبك",
  announcement: "",
  startingCoins: 500,
  dailyReward: 50,
  adReward: 20,
  adSeconds: 5,
  maintenance: false,
  featuredId: "aqd-akhir",
  rechargeEnabled: true,
  vipEnabled: true,
  freeEpisodesDefault: 5,
  unlockCostDefault: 50,
};

export const DEFAULT_PACKS: CoinPack[] = [
  { id: "pack-100", coins: 100, bonus: 0, price: 0.99 },
  { id: "pack-330", coins: 330, bonus: 30, price: 2.99 },
  { id: "pack-880", coins: 880, bonus: 80, price: 6.99 },
  { id: "pack-2100", coins: 2100, bonus: 210, price: 14.99 },
];

export const DEFAULT_PLANS: VipPlan[] = [
  { id: "vip-7", days: 7, label: "أسبوع", note: "تجربة سريعة", price: 2.99 },
  { id: "vip-30", days: 30, label: "شهر", note: "الأكثر اختيارًا", price: 7.99, best: true },
  { id: "vip-90", days: 90, label: "3 أشهر", note: "أوفر باقة", price: 19.99 },
];

export const DEFAULT_TEMPLATES: MessageTemplate[] = [
  {
    id: "tpl-hot",
    title: "🔥 الحلقة الجديدة وصلت",
    body: "الحلقة الجديدة من مسلسلك المفضل متاحة الآن — شاهديها قبل الجميع.",
  },
  {
    id: "tpl-mystery",
    title: "لحظة لا تُفوّت",
    body: "السر الذي انتظرتِه طويلًا ينكشف في هذه الحلقة… افتحيها الآن.",
  },
  {
    id: "tpl-vip",
    title: "👑 حصريًا لمشتركي VIP",
    body: "حلقة اليوم متاحة لكِ مجانًا ضمن عضويتك — استمتعي بالمشاهدة.",
  },
];

export function isAnnouncementLive(a?: Announcement | null, now = Date.now()): boolean {
  if (!a || !a.active) return false;
  if (a.publishAt && new Date(a.publishAt).getTime() > now) return false;
  return true;
}

export const SEED_SITE: SiteData = {
  series: SERIES,
  settings: DEFAULT_SETTINGS,
  packs: DEFAULT_PACKS,
  plans: DEFAULT_PLANS,
  announcement: null,
  templates: DEFAULT_TEMPLATES,
  updatedAt: new Date(0).toISOString(),
};

export function isPublished(s: Series): boolean {
  return s.published !== false;
}

export function visibleSeries(data: SiteData): Series[] {
  return data.series.filter(isPublished);
}
