export type Mood = 1 | 2 | 3 | 4 | 5 | 6;

export type Series = {
  id: string;
  title: string;
  tagline: string;
  synopsis: string;
  genres: string[];
  mood: Mood;
  episodeCount: number;
  freeEpisodes: number;
  unlockCost: number;
  rating: number;
  views: number;
  year: number;
  status: "مكتمل" | "يُعرض";
  cast: string[];
  tags: string[];
  specialEpisodes: Record<number, string>;
  hot?: boolean;
  isNew?: boolean;
  published?: boolean;
  order?: number;
  videos?: EpisodeVideo[];
  defaultVideo?: string;
  poster?: string;
};

export type SubtitleCue = {
  start: number;
  end: number;
  text: string;
};

export type EpisodeVideo = {
  n: number;
  src: string;
  title?: string;
  duration?: number;
  hook?: string;
  poster?: string;
  height?: number;
  publishAt?: string;
  vipAccess?: boolean;
  draft?: boolean;
  hookAt?: number;
  autoNext?: boolean;
  subtitles?: SubtitleCue[];
};

export function isEpisodeLive(video: EpisodeVideo, now = Date.now()): boolean {
  if (video.draft) return false;
  if (video.publishAt && new Date(video.publishAt).getTime() > now) return false;
  return true;
}

export const GENRES = [
  "رومانسي",
  "انتقام",
  "غموض",
  "خيال",
  "أكشن",
  "دراما عائلية",
  "كوميدي",
  "رياضي",
];

export const SERIES: Series[] = [
  {
    id: "aqd-akhir",
    title: "عقد الزواج الأخير",
    tagline: "تزوّجته كي تنقذ شركة أبيها… فصار أغلى ما تملك.",
    synopsis:
      "ليلى، الابنة الوسطى لعائلة تجارية على حافة الإفلاس، تُضطر إلى توقيع عقد زواج لمدة سنة مع رجل أعمال بارد القلب يشترط ألّا يعرف أحد بالزواج. لكن الشروط تبدأ بالانهيار حين يظهر حب قديم، وتكشف أوراق الشركة سرًّا دُفن قبل عشرين سنة.",
    genres: ["رومانسي", "انتقام"],
    mood: 1,
    episodeCount: 42,
    freeEpisodes: 5,
    unlockCost: 50,
    rating: 4.8,
    views: 12_400_000,
    year: 2026,
    status: "يُعرض",
    cast: ["نور الشامي", "كريم عادل", "هدى منصور", "سليم راضي"],
    tags: ["زواج بالعقد", "رئيس تنفيذي", "بطلة قوية", "حب بعد الزواج"],
    specialEpisodes: {
      1: "العقد",
      5: "الشرط الأول",
      21: "من تحت الطاولة",
      42: "التوقيع الأخير",
    },
    hot: true,
  },
  {
    id: "dhiib-madina",
    title: "ذئب المدينة",
    tagline: "هو يحمي المدينة… وهي الوحيدة التي تعرف ما يخفيه.",
    synopsis:
      "في مدينة لا تنام، يصل طبيب شاب للعمل في مستشفى ليلي، ليكتشف أن نصف زملائه يخفون طبيعة أخرى. وحين يظهر جسد غريب في المشرحة، يجد نفسه بين عائلتين من الذئاب، وبين حب لا يُسمح له أن يكتمل.",
    genres: ["خيال", "رومانسي", "غموض"],
    mood: 5,
    episodeCount: 36,
    freeEpisodes: 4,
    unlockCost: 55,
    rating: 4.7,
    views: 9_800_000,
    year: 2025,
    status: "مكتمل",
    cast: ["آدم عوض", "ريتا نبيل", "فارس خوري"],
    tags: ["ذئاب", "مصاصو دماء", "قدر", "مدينة الليل"],
    specialEpisodes: {
      1: "المشرحة",
      12: "قمر أحمر",
      36: "نهاية الحلف",
    },
    hot: true,
  },
  {
    id: "sabaa-daqaiq",
    title: "سبع دقائق",
    tagline: "تفقد ذاكرتها كل سبع دقائق… ولهذا لا تستطيع أن تثق بأحد.",
    synopsis:
      "بعد حادث في نفق، تستيقظ سارة كل سبع دقائق ناسيةً ما قبلها، وتحمل في هاتفها مقاطع مسجّلة لنفسها. مع كل مقطع تقترب من جريمة عائلية محكمة الإغلاق، وتسأل السؤال نفسه: من في هذه الغرفة كان موجودًا تلك الليلة؟",
    genres: ["غموض", "إثارة"],
    mood: 3,
    episodeCount: 30,
    freeEpisodes: 4,
    unlockCost: 45,
    rating: 4.9,
    views: 15_200_000,
    year: 2026,
    status: "يُعرض",
    cast: ["سارة فهمي", "زياد العطار", "منى الحسن"],
    tags: ["فقدان الذاكرة", "تحقيق", "توتر عالٍ"],
    specialEpisodes: {
      1: "سبع دقائق",
      16: "الشاهد الصامت",
      30: "النفق",
    },
    isNew: true,
  },
  {
    id: "waritha",
    title: "وريثة بلا اسم",
    tagline: "عملت خادمة في بيت يحمل اسمها.",
    synopsis:
      "تُطرد طفلة من قصر عائلتها بعد موت أمها الغامض، وتعود بعد خمسة عشر عامًا تحت اسم آخر لتخدم في البيت نفسه. طبقة فوق طبقة، تكشف كيف سُرقت الشركة والأم والاسم، وتقرر أن تأخذ كل شيء بيدها، بلا أن تفقد نفسها.",
    genres: ["انتقام", "دراما عائلية"],
    mood: 6,
    episodeCount: 40,
    freeEpisodes: 5,
    unlockCost: 50,
    rating: 4.6,
    views: 7_100_000,
    year: 2025,
    status: "مكتمل",
    cast: ["جنى مراد", "طلال شوقي", "عفاف نبيل"],
    tags: ["عودة الخادمة", "إرث", "امرأة قوية"],
    specialEpisodes: { 1: "الطرد", 20: "الاعتراف", 40: "الاسم" },
  },
  {
    id: "rajul-thalathin",
    title: "الرجل الذي عاد في الثلاثين",
    tagline: "مات فقيرًا… واستيقظ شابًا في يوم زواجه.",
    synopsis:
      "رجل ستيني يموت وحيدًا في شقته، ليستيقظ في جسد شاب عشريني في صبيحة زواجه القديم. لديه شهر واحد ليصلح ما أفسدته ثلاثون سنة، قبل أن يعود الوقت إلى مساره.",
    genres: ["خيال", "دراما عائلية"],
    mood: 2,
    episodeCount: 28,
    freeEpisodes: 4,
    unlockCost: 40,
    rating: 4.5,
    views: 5_600_000,
    year: 2025,
    status: "مكتمل",
    cast: ["حسام لطفي", "دانة سمير"],
    tags: ["السفر بالزمن", "فرصة ثانية", "نهاية مؤثرة"],
    specialEpisodes: { 1: "الصبيحة", 14: "الشهر", 28: "العودة" },
  },
  {
    id: "nuqtat-sifr",
    title: "نقطة الصفر",
    tagline: "لا شيء يبقى في الحلبة… إلا من يقرر أن يقف مرة أخيرة.",
    synopsis:
      "ملاكمة شابة تُصاب في المباراة التي كان يفترض أن ترفع فيها اسم مدربها الراحل، فتعود إلى صالة قديمة في حي شعبي. بين ديون وأحلام وأصدقاء قدامى، تكتشف أن خصمها الحقيقي ليس في الحلبة.",
    genres: ["رياضي", "أكشن", "دراما عائلية"],
    mood: 4,
    episodeCount: 32,
    freeEpisodes: 5,
    unlockCost: 45,
    rating: 4.7,
    views: 6_300_000,
    year: 2026,
    status: "يُعرض",
    cast: ["ميار سعيد", "عمر زكي", "كابتن صابر"],
    tags: ["ملاكمة", "بطل شعبي", "صعود"],
    specialEpisodes: { 1: "الجولة الأولى", 32: "الجولة الأخيرة" },
    isNew: true,
  },
  {
    id: "shasha-rabia",
    title: "حب من الشاشة الرابعة",
    tagline: "يكرهها في الشات… ويحبّها في الحياة دون أن يعرف.",
    synopsis:
      "مصممة ألعاب هادئة تتناقش يوميًا مع لاعب مزعج في لعبة أونلاين، وفي العمل يقتحم حياتها مدير منتج متغطرس. المفارقة أن الاثنين شخص واحد، وأن أحدهما يعرف الحقيقة.",
    genres: ["رومانسي", "كوميدي"],
    mood: 4,
    episodeCount: 26,
    freeEpisodes: 6,
    unlockCost: 35,
    rating: 4.4,
    views: 4_200_000,
    year: 2025,
    status: "مكتمل",
    cast: ["لينا فؤاد", "باسل حداد"],
    tags: ["أونلاين", "أعداء للأحباب", "كوميديا خفيفة"],
    specialEpisodes: { 1: "الشاشة الرابعة", 26: "أونلاين" },
  },
  {
    id: "jarat-alqamar",
    title: "جارة القمر",
    tagline: "كل ليلة تظهر على سطحه… وهو لا يعرف أنها ليست بشرًا.",
    synopsis:
      "شاب ينتقل إلى عمارة قديمة في حي هادئ، فيلاحظ جارته التي تظهر على السطح كل ليلة تمام الثانية عشرة. حين يحاول أن يعرف سبب بكائها، يجد نفسه داخل حكاية أقدم من الحي نفسه.",
    genres: ["خيال", "رومانسي", "غموض"],
    mood: 3,
    episodeCount: 24,
    freeEpisodes: 5,
    unlockCost: 40,
    rating: 4.6,
    views: 3_900_000,
    year: 2026,
    status: "يُعرض",
    cast: ["يارا سليم", "مجد الدين"],
    tags: ["خيال حضري", "عمارة قديمة", "قمر"],
    specialEpisodes: { 1: "الثانية عشرة", 12: "سطح العمارة", 24: "الجارة" },
    isNew: true,
  },
  {
    id: "tabdil",
    title: "تبديل",
    tagline: "صحوا في جسدين متبادلين… وأمام كل منهما حياة الآخر.",
    synopsis:
      "طبيبة منظمة وزوجها المهمل يستيقظان في جسدي بعضهما. في محاولة للعودة، يضطران إلى أن يعيشا يوميات الآخر بالكامل، ويكتشف كل منهما ما لم يقله الآخر لسنوات.",
    genres: ["كوميدي", "رومانسي", "خيال"],
    mood: 2,
    episodeCount: 22,
    freeEpisodes: 6,
    unlockCost: 35,
    rating: 4.3,
    views: 3_100_000,
    year: 2024,
    status: "مكتمل",
    cast: ["مروة أنور", "سامي قاسم"],
    tags: ["تبادل أجساد", "زوجان", "كوميديا"],
    specialEpisodes: { 1: "الصباح", 22: "الرجوع" },
  },
  {
    id: "dam-dhahab",
    title: "دم وذهب",
    tagline: "قسمًا بالدم… سيبقى الذهب في العائلة، ولو فوق جثثهم.",
    synopsis:
      "عائلتان تتقاسمان منجمًا قديمًا وعداوة عمرها أربعون سنة. حين يعود الابن الأصغر من الخارج بهدية لا يعرف قيمتها، يشتعل صراع يكشف من قتل من، ومن سرق من.",
    genres: ["أكشن", "انتقام", "غموض"],
    mood: 5,
    episodeCount: 34,
    freeEpisodes: 4,
    unlockCost: 55,
    rating: 4.5,
    views: 5_000_000,
    year: 2025,
    status: "يُعرض",
    cast: ["رامي ديب", "سلمى ناصر", "أبو خليل"],
    tags: ["عائلات", "منجم", "ثأر"],
    specialEpisodes: { 1: "الهدية", 34: "الحساب" },
  },
  {
    id: "kull-shay",
    title: "كل شيء ليس كما يبدو",
    tagline: "في كل غرفة كاميرا… وفي كل كاميرا كذبة.",
    synopsis:
      "محققة تأمين تصل إلى منزل فاخر للتحقيق في سرقة لوحة، فتجد فيه سبعة أشخاص لكل منهم قصة مختلفة عن الليلة نفسها. كل حلقة تكشف رواية جديدة، والحقيقة في النهاية أبسط وأقسى مما توقعت.",
    genres: ["غموض", "إثارة"],
    mood: 6,
    episodeCount: 20,
    freeEpisodes: 5,
    unlockCost: 45,
    rating: 4.6,
    views: 4_800_000,
    year: 2026,
    status: "يُعرض",
    cast: ["ريم القاضي", "نبيل حداد"],
    tags: ["سرقة", "روايات متضاربة", "قصر"],
    specialEpisodes: { 1: "اللوحة", 20: "الرواية الأخيرة" },
    isNew: true,
  },
  {
    id: "ummi-akhbaratni",
    title: "أمي أخبرتني",
    tagline: "كل ما قالته أمها كان صحيحًا… إلا الوصية الأخيرة.",
    synopsis:
      "ثلاث شقيقات يعودن إلى بيت الأم بعد وفاتها لتنفيذ وصية غريبة: العيش معًا ثلاثين يومًا. في البيت، تظهر رسائلها اليومية، وتتشابك الأخطاء القديمة مع أسرار لم يعرفها أحد.",
    genres: ["دراما عائلية", "رومانسي"],
    mood: 1,
    episodeCount: 30,
    freeEpisodes: 5,
    unlockCost: 40,
    rating: 4.8,
    views: 6_900_000,
    year: 2024,
    status: "مكتمل",
    cast: ["سميرة توفيق", "دانا عيسى", "هيا ماجد"],
    tags: ["أخوات", "وصية", "بيت العائلة"],
    specialEpisodes: { 1: "الوصية", 15: "الرسائل", 30: "الثلاثون يومًا" },
  },
  {
    id: "kharita",
    title: "الفتى الذي أحرق الخريطة",
    tagline: "حين لا تعرف الطريق… اصنع طريقك.",
    synopsis:
      "فتى من قرية صغيرة يجد خريطة قديمة في مكتبة مهجورة، فيقرر أن يتبعها إلى مدينة لم يسمع بها أحد. رحلة بين صحراء وأسواق وممرات جبلية، يكتشف فيها أن الخريطة ليست مكانًا بل وعدًا.",
    genres: ["خيال", "أكشن"],
    mood: 4,
    episodeCount: 18,
    freeEpisodes: 6,
    unlockCost: 30,
    rating: 4.2,
    views: 2_400_000,
    year: 2023,
    status: "مكتمل",
    cast: ["يوسف عمار", "خالد بن سعيد"],
    tags: ["رحلة", "مغامرة", "خريطة"],
    specialEpisodes: { 1: "الخريطة", 18: "الوعد" },
  },
  {
    id: "usbu-milyarder",
    title: "أسبوع واحد لتصبح ملياردير",
    tagline: "أمامه سبعة أيام وثلاثة أصدقاء وفكرة واحدة مجنونة.",
    synopsis:
      "موظف بنك مفلس يقرر أن يثبت لخطيبته السابقة أنه قادر على النجاح في أسبوع واحد. مع صديقين وشقة صغيرة، يبدأ مشروعًا غريبًا يتحول من نكتة إلى ظاهرة في الحي.",
    genres: ["كوميدي", "دراما عائلية"],
    mood: 2,
    episodeCount: 24,
    freeEpisodes: 6,
    unlockCost: 30,
    rating: 4.1,
    views: 2_100_000,
    year: 2024,
    status: "مكتمل",
    cast: ["حسن الديب", "نادية كمال"],
    tags: ["مشروع صغير", "أصدقاء", "طموح"],
    specialEpisodes: { 1: "اليوم الأول", 7: "الفكرة", 24: "المليار" },
  },
];

export type Episode = {
  n: number;
  title: string;
  duration: number;
  locked: boolean;
  cost: number;
  clip: string;
  episodeKey: string;
};

export function episodesOf(series: Series): Episode[] {
  const custom = new Map<number, EpisodeVideo>();
  for (const video of series.videos ?? []) {
    if (video && Number.isFinite(video.n) && video.src.trim() && isEpisodeLive(video)) {
      custom.set(Number(video.n), { ...video, src: video.src.trim() });
    }
  }
  const fallback = series.defaultVideo?.trim();

  const list: Episode[] = [];
  for (let n = 1; n <= series.episodeCount; n++) {
    const video = custom.get(n);
    list.push({
      n,
      title: video?.title?.trim() || series.specialEpisodes[n] || `الحلقة ${n}`,
      duration: video?.duration ?? 65 + ((n * 17 + series.mood * 11) % 95),
      locked: n > series.freeEpisodes,
      cost: series.unlockCost,
      clip: video?.src || fallback || `/demo/clip-${series.mood}.mp4`,
      episodeKey: `${series.id}:${n}`,
    });
  }
  return list;
}

export function getSeries(id: string): Series | undefined {
  return SERIES.find((s) => s.id === id);
}

export function seriesByGenre(genre: string): Series[] {
  return SERIES.filter((s) => s.genres.includes(genre));
}

export function searchSeries(query: string): Series[] {
  const q = query.trim();
  if (!q) return [];
  return SERIES.filter((s) =>
    [s.title, s.tagline, ...s.genres, ...s.tags, ...s.cast].some((field) =>
      field.includes(q),
    ),
  );
}

export function formatViews(n: number): string {
  if (n >= 1_000_000) return `${(n / 1_000_000).toFixed(1)}M`;
  if (n >= 1_000) return `${Math.round(n / 1_000)}K`;
  return String(n);
}

export function formatDuration(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = Math.floor(seconds % 60);
  return `${m}:${String(s).padStart(2, "0")}`;
}
