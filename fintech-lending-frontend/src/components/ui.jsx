export function Card({ children, className = "" }) {
  return (
    <div className={`rounded-2xl border border-border bg-surface p-6 shadow-lg shadow-black/20 ${className}`}>
      {children}
    </div>
  );
}

export function SectionLabel({ eyebrow, title, description }) {
  return (
    <div className="mb-6">
      {eyebrow && (
        <div className="mb-2 text-xs font-semibold uppercase tracking-[0.2em] text-gold">{eyebrow}</div>
      )}
      <h2 className="font-display text-2xl font-semibold text-ink">{title}</h2>
      {description && <p className="mt-1 text-sm text-muted">{description}</p>}
    </div>
  );
}

const STATUS_STYLES = {
  PENDING: "bg-surface2 text-muted border-border",
  UNDER_REVIEW: "bg-review/10 text-review border-review/30",
  APPROVED: "bg-approved/10 text-approved border-approved/30",
  REJECTED: "bg-rejected/10 text-rejected border-rejected/30",
  DISBURSED: "bg-gold/10 text-gold border-gold/30",
  CLOSED: "bg-surface2 text-muted border-border",
  MANUAL_REVIEW: "bg-review/10 text-review border-review/30",
};

export function StatusBadge({ status }) {
  const style = STATUS_STYLES[status] || "bg-surface2 text-muted border-border";
  return (
    <span className={`inline-flex items-center rounded-full border px-3 py-1 text-xs font-medium tracking-wide ${style}`}>
      {status?.replace("_", " ")}
    </span>
  );
}

export function Button({ children, variant = "primary", className = "", ...props }) {
  const base = "inline-flex items-center justify-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium transition disabled:opacity-40 disabled:cursor-not-allowed";
  const variants = {
    primary: "bg-gold text-base hover:bg-gold-soft",
    ghost: "border border-border text-ink hover:bg-surface2",
    danger: "border border-rejected/40 text-rejected hover:bg-rejected/10",
  };
  return (
    <button className={`${base} ${variants[variant]} ${className}`} {...props}>
      {children}
    </button>
  );
}

export function Field({ label, children, hint, error }) {
  return (
    <label className="block">
      <span className="mb-1.5 block text-xs font-medium uppercase tracking-wide text-muted">{label}</span>
      {children}
      {hint && !error && <span className="mt-1 block text-xs text-muted">{hint}</span>}
      {error && <span className="mt-1 block text-xs text-rejected">{error}</span>}
    </label>
  );
}

export function Input(props) {
  return (
    <input
      className="w-full rounded-lg border border-border bg-surface2 px-3 py-2.5 text-sm text-ink placeholder:text-muted/60 outline-none transition focus:border-gold focus:ring-1 focus:ring-gold"
      {...props}
    />
  );
}

export function Select(props) {
  return (
    <select
      className="w-full rounded-lg border border-border bg-surface2 px-3 py-2.5 text-sm text-ink outline-none transition focus:border-gold focus:ring-1 focus:ring-gold"
      {...props}
    />
  );
}

export function Money({ value, currency = "₹" }) {
  if (value === null || value === undefined) return <span className="text-muted">—</span>;
  const num = Number(value);
  return (
    <span className="font-mono font-tabular">
      {currency}
      {num.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
    </span>
  );
}

export function ErrorBanner({ message, onDismiss }) {
  if (!message) return null;
  return (
    <div className="mb-4 flex items-start justify-between gap-4 rounded-xl border border-rejected/30 bg-rejected/10 px-4 py-3 text-sm text-rejected">
      <span>{message}</span>
      {onDismiss && (
        <button onClick={onDismiss} className="text-rejected/70 hover:text-rejected">
          ✕
        </button>
      )}
    </div>
  );
}
