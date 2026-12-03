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
  showRank?: number;
};

export default function Poster({ series, className = "", showRank }: PosterProps) {
  return (
    <div
      className={`grain relative isolate overflow-hidden rounded-card ring-1 ring-line shadow-[0_6px_20px_rgba(0,0,0,0.45)] ${className}`}
      style={moodStyle(series.mood)}
    >
      {series.poster ? (
        <img
          src={series.poster}
          alt={series.title}
          loading="lazy"
          className="absolute inset-0 h-full w-full object-cover"
        />
      ) : null}
      <div
        className="absolute inset-0 opacity-40"
        style={{
          background:
            "repeating-linear-gradient(115deg, rgba(255,255,255,.05) 0 1px, transparent 1px 26px)",
        }}
      />
      <div className="absolute inset-x-0 bottom-0 h-2/5 bg-gradient-to-t from-ink/85 to-transparent" />

      <div className="absolute top-2 left-2 right-2 flex items-center gap-1 overflow-hidden">
        {series.hot ? (
          <span className="shrink-0 whitespace-nowrap rounded-full bg-[#c92048] px-1.5 py-0.5 text-[10px] font-bold text-white">
            حصري
          </span>
        ) : series.isNew ? (
          <span className="shrink-0 whitespace-nowrap rounded-full bg-gradient-to-l from-[#d92c53] to-[#5b2a86] px-1.5 py-0.5 text-[10px] font-bold text-white">
            جديد
          </span>
        ) : null}
      </div>

      {typeof showRank === "number" && (
        <span className="absolute bottom-1 right-2 text-4xl font-black leading-none text-white/30 drop-shadow">
          {showRank}
        </span>
      )}

      <span className="absolute top-2 left-2 flex items-center gap-0.5 rounded-full bg-black/70 px-1.5 py-0.5 text-[11px] font-bold text-[#fbbf24]">
        {"\u2605"} {series.rating.toFixed(1)}
      </span>
    </div>
  );
}
