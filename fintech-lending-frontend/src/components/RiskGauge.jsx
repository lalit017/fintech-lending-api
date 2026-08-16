const MIN_SCORE = 300;
const MAX_SCORE = 900;
const REVIEW_THRESHOLD = 550;
const APPROVAL_THRESHOLD = 700;

// Maps a score to an angle in degrees along a 180 degree arc, left (300) to right (900).
function angleForScore(score) {
  const clamped = Math.max(MIN_SCORE, Math.min(MAX_SCORE, score));
  const ratio = (clamped - MIN_SCORE) / (MAX_SCORE - MIN_SCORE);
  return 180 * ratio;
}

// Converts polar (center, radius, angle-from-left-baseline) to cartesian x/y
// for drawing arc path segments on the gauge.
function polarToCartesian(cx, cy, r, angleDeg) {
  const angleRad = ((180 - angleDeg) * Math.PI) / 180;
  return {
    x: cx + r * Math.cos(angleRad),
    y: cy - r * Math.sin(angleRad),
  };
}

function arcPath(cx, cy, r, startAngle, endAngle) {
  const start = polarToCartesian(cx, cy, r, startAngle);
  const end = polarToCartesian(cx, cy, r, endAngle);
  const largeArc = endAngle - startAngle > 180 ? 1 : 0;
  return `M ${start.x} ${start.y} A ${r} ${r} 0 ${largeArc} 1 ${end.x} ${end.y}`;
}

const ZONES = [
  { from: MIN_SCORE, to: REVIEW_THRESHOLD, color: "#E5484D", label: "Reject" },
  { from: REVIEW_THRESHOLD, to: APPROVAL_THRESHOLD, color: "#F2A93B", label: "Review" },
  { from: APPROVAL_THRESHOLD, to: MAX_SCORE, color: "#34B896", label: "Approve" },
];

export default function RiskGauge({ score }) {
  const cx = 150;
  const cy = 140;
  const r = 110;
  const needleAngle = angleForScore(score ?? MIN_SCORE);
  const needleTip = polarToCartesian(cx, cy, r - 18, needleAngle);

  const zoneColor =
    score >= APPROVAL_THRESHOLD ? "#34B896" : score >= REVIEW_THRESHOLD ? "#F2A93B" : "#E5484D";

  return (
    <div className="flex flex-col items-center">
      <svg viewBox="0 0 300 170" className="w-full max-w-xs">
        {ZONES.map((zone) => (
          <path
            key={zone.label}
            d={arcPath(cx, cy, r, angleForScore(zone.from), angleForScore(zone.to))}
            fill="none"
            stroke={zone.color}
            strokeWidth="16"
            strokeLinecap="butt"
            opacity="0.9"
          />
        ))}

        {/* Threshold ticks */}
        {[REVIEW_THRESHOLD, APPROVAL_THRESHOLD].map((t) => {
          const inner = polarToCartesian(cx, cy, r - 10, angleForScore(t));
          const outer = polarToCartesian(cx, cy, r + 10, angleForScore(t));
          return (
            <line
              key={t}
              x1={inner.x}
              y1={inner.y}
              x2={outer.x}
              y2={outer.y}
              stroke="#0B1220"
              strokeWidth="2"
            />
          );
        })}

        {/* Needle */}
        {typeof score === "number" && (
          <>
            <line
              x1={cx}
              y1={cy}
              x2={needleTip.x}
              y2={needleTip.y}
              stroke="#EDEFF5"
              strokeWidth="3"
              strokeLinecap="round"
            />
            <circle cx={cx} cy={cy} r="6" fill="#EDEFF5" />
          </>
        )}

        <text x={cx - r + 4} y={cy + 24} fontSize="11" fill="#8793AD" fontFamily="IBM Plex Mono">
          300
        </text>
        <text x={cx + r - 24} y={cy + 24} fontSize="11" fill="#8793AD" fontFamily="IBM Plex Mono">
          900
        </text>
      </svg>

      <div className="-mt-6 text-center">
        <div className="font-mono text-4xl font-semibold tracking-tight" style={{ color: zoneColor }}>
          {score ?? "—"}
        </div>
        <div className="mt-1 text-xs uppercase tracking-[0.2em] text-muted">Risk score</div>
      </div>
    </div>
  );
}
