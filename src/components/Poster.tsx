import type { Mood, Series } from "@/lib/data";

export const MOOD: Record<
  Mood,
  { from: string; via: string; to: string; glow: string }
> = {
  1: { from: "#2b0d1a", via: "#ff3f6d", to: "#450a20", glow: "#ff93b0" },
  2: { from: "#081e22", via: "#22b9a6", to: "#06282c", glow: "#8ff2e0" },
  3: { from: "#170f2b", via: "#7c4dff", to: "#0d0920", glow: "#c8b6ff" },
  4: { from: "#241604", via: "#ffa62f", to: "#2c1206", glow: "#ffd68f" },
  5: { from: "#07172b", via: "#2f7bf6", to: "#061024", glow: "#9ec6ff" },
  6: { from: "#22071f", via: "#d946ef", to: "#1a0620", glow: "#f3aaff" },
};

export function moodStyle(mood: Mood): React.CSSProperties {
  const m = MOOD[mood];
  return {
    background: `radial-gradient(120% 90% at 78% 8%, ${m.via} 0%, ${m.glow}22 32%, transparent 62%), radial-gradient(90% 70% at 12% 92%, ${m.via}bb 0%, transparent 58%), linear-gradient(160deg, ${m.from} 0%, ${m.to} 100%)`,
  };
}

type PosterProps = {
  series: Series;
  className?: string;
  size?: "sm" | "md" | "lg";
  showRank?: number;
};

export default function Poster({ series, className = "", size = "md", showRank }: PosterProps) {
  const titleSize =
    size === "lg" ? "text-3xl" : size === "sm" ? "text-base" : "text-xl";

  return (
    <div
      className={`grain relative isolate overflow-hidden rounded-2xl ring-1 ring-white/10 ${className}`}
      style={moodStyle(series.mood)}
    >
      <div
        className="absolute inset-0 opacity-60"
        style={{
          background:
            "repeating-linear-gradient(115deg, rgba(255,255,255,.06) 0 1px, transparent 1px 26px)",
        }}
      />
      <div className="absolute inset-x-0 bottom-0 h-3/5 bg-gradient-to-t from-black/85 via-black/35 to-transparent" />

      <div className="absolute top-2.5 left-2.5 flex items-center gap-1.5">
        {series.isNew && (
          <span className="rounded-full bg-white px-2 py-0.5 text-[10px] font-bold text-black">
            جديد
          </span>
        )}
        {series.hot && (
          <span className="rounded-full bg-[#b3123a] px-2 py-0.5 text-[10px] font-black text-white">
            الأكثر مشاهدة
          </span>
        )}
      </div>

      {typeof showRank === "number" && (
        <span className="absolute top-1 right-2 text-4xl font-black text-white/25">
          {showRank}
        </span>
      )}

      <div className="absolute inset-x-0 bottom-0 p-3">
        <h3 className={`${titleSize} line-clamp-2 leading-tight font-extrabold text-white drop-shadow`}>
          {series.title}
        </h3>
        <p className="mt-1 flex items-center gap-1.5 text-[11px] text-white/70">
          <span>{series.genres[0]}</span>
          <span className="opacity-40">•</span>
          <span>{series.episodeCount} حلقة</span>
          <span className="opacity-40">•</span>
          <span>{series.status}</span>
        </p>
      </div>

      <span className="absolute top-2.5 right-2.5 rounded-full bg-black/45 px-2 py-0.5 text-[11px] font-bold text-gold backdrop-blur">
        ★ {series.rating.toFixed(1)}
      </span>
    </div>
  );
}
