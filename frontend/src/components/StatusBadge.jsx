export default function StatusBadge({ status }) {
  const styles = {
    COMPLETED: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30',
    PROCESSING: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
    PENDING: 'bg-sky-500/15 text-sky-300 border-sky-500/30',
    FAILED: 'bg-rose-500/15 text-rose-300 border-rose-500/30',
  };

  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium ${
        styles[status] || 'bg-slate-700/40 text-slate-300 border-slate-600'
      }`}
    >
      {status}
    </span>
  );
}
