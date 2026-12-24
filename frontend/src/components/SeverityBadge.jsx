export default function SeverityBadge({ severity }) {
  const styles = {
    HIGH: 'bg-rose-500/15 text-rose-300 border-rose-500/30',
    MEDIUM: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
    LOW: 'bg-sky-500/15 text-sky-300 border-sky-500/30',
  };

  return (
    <span
      className={`inline-flex items-center rounded-full border px-2 py-0.5 text-xs font-semibold ${
        styles[severity] || 'bg-slate-700/40 text-slate-300 border-slate-600'
      }`}
    >
      {severity}
    </span>
  );
}
