import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, Loader2 } from 'lucide-react';
import api from '../services/api.js';
import StatusBadge from '../components/StatusBadge.jsx';
import SeverityBadge from '../components/SeverityBadge.jsx';

export default function ReportDetailPage() {
  const { submissionId } = useParams();
  const [summary, setSummary] = useState(null);
  const [findings, setFindings] = useState([]);
  const [severityFilter, setSeverityFilter] = useState('ALL');
  const [toolFilter, setToolFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadReport = async () => {
    try {
      const [summaryRes, findingsRes] = await Promise.all([
        api.get(`/reports/${submissionId}`),
        api.get(`/reports/${submissionId}/findings`),
      ]);
      setSummary(summaryRes.data);
      setFindings(findingsRes.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load report.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadReport();
  }, [submissionId]);

  useEffect(() => {
    if (!summary) return;
    if (summary.status === 'PENDING' || summary.status === 'PROCESSING') {
      const timer = setInterval(loadReport, 2500);
      return () => clearInterval(timer);
    }
  }, [summary?.status]);

  const filtered = findings.filter((f) => {
    const sevOk = severityFilter === 'ALL' || f.severity === severityFilter;
    const toolOk = toolFilter === 'ALL' || f.sourceTool === toolFilter;
    return sevOk && toolOk;
  });

  if (loading) {
    return (
      <div className="flex items-center justify-center py-20 text-slate-400">
        <Loader2 className="mr-2 h-5 w-5 animate-spin" />
        Loading report...
      </div>
    );
  }

  if (error || !summary) {
    return (
      <div className="rounded-lg border border-rose-500/30 bg-rose-500/10 px-4 py-3 text-sm text-rose-300">
        {error || 'Report not found.'}
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <Link to="/" className="inline-flex items-center gap-1.5 text-sm text-slate-400 hover:text-white">
        <ArrowLeft className="h-4 w-4" />
        Back to Dashboard
      </Link>

      {/* Header */}
      <div className="flex flex-col justify-between gap-4 rounded-2xl border border-slate-800 bg-slate-900/60 p-6 sm:flex-row sm:items-center">
        <div>
          <div className="flex items-center gap-3">
            <h1 className="text-2xl font-bold text-white">{summary.title}</h1>
            <StatusBadge status={summary.status} />
          </div>
          <p className="mt-1 text-sm text-slate-400">
            Submitted {new Date(summary.createdAt).toLocaleString()} · {summary.fileCount} file(s)
          </p>
        </div>
        <div className="text-left sm:text-right">
          <p className="text-xs uppercase tracking-wider text-slate-400">Maintainability Score</p>
          <p className="text-3xl font-bold text-emerald-400">{summary.maintainabilityScore}/100</p>
        </div>
      </div>

      {(summary.status === 'PENDING' || summary.status === 'PROCESSING') && (
        <div className="flex items-center gap-2 rounded-xl border border-amber-500/30 bg-amber-500/10 px-4 py-3 text-sm text-amber-300">
          <Loader2 className="h-4 w-4 animate-spin" />
          Analysis is running in the background. This page refreshes automatically.
        </div>
      )}

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-3">
        <select
          value={severityFilter}
          onChange={(e) => setSeverityFilter(e.target.value)}
          className="rounded-lg border border-slate-700 bg-slate-900 px-3 py-1.5 text-sm text-white outline-none focus:border-indigo-500"
        >
          <option value="ALL">All Severities</option>
          <option value="HIGH">HIGH</option>
          <option value="MEDIUM">MEDIUM</option>
          <option value="LOW">LOW</option>
        </select>
        <select
          value={toolFilter}
          onChange={(e) => setToolFilter(e.target.value)}
          className="rounded-lg border border-slate-700 bg-slate-900 px-3 py-1.5 text-sm text-white outline-none focus:border-indigo-500"
        >
          <option value="ALL">All Tools</option>
          <option value="CHECKSTYLE">Checkstyle</option>
          <option value="PMD">PMD</option>
          <option value="SPOTBUGS">SpotBugs</option>
          <option value="AI">AI Review</option>
        </select>
        <span className="text-xs text-slate-400">
          Showing {filtered.length} of {findings.length} finding(s)
        </span>
      </div>

      {/* Findings List */}
      <div className="space-y-3">
        {filtered.length === 0 ? (
          <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-8 text-center text-sm text-slate-400">
            {summary.status === 'COMPLETED'
              ? 'No findings match the selected filters.'
              : 'Waiting for analysis results...'}
          </div>
        ) : (
          filtered.map((f) => (
            <div key={f.id} className="rounded-xl border border-slate-800 bg-slate-900/60 p-5">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex flex-wrap items-center gap-2">
                  <SeverityBadge severity={f.severity} />
                  <span className="rounded bg-slate-800 px-2 py-0.5 text-xs font-medium text-indigo-300">
                    {f.sourceTool}
                  </span>
                  <span className="rounded bg-slate-800 px-2 py-0.5 text-xs text-slate-300">{f.category}</span>
                </div>
                <span className="font-mono text-xs text-slate-400">
                  {f.fileName}
                  {f.lineNumber ? `:${f.lineNumber}` : ''}
                </span>
              </div>
              <p className="mt-3 text-sm font-medium text-white">{f.message}</p>
              {f.suggestion && (
                <p className="mt-2 rounded-lg bg-slate-950/70 px-3 py-2 text-xs text-emerald-300">
                  Suggestion: {f.suggestion}
                </p>
              )}
            </div>
          ))
        )}
      </div>
    </div>
  );
}
