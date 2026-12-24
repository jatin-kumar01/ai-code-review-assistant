import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { FileCode2, Plus, RefreshCw } from 'lucide-react';
import api from '../services/api.js';
import StatusBadge from '../components/StatusBadge.jsx';

export default function DashboardPage() {
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchReports = async () => {
    setLoading(true);
    setError('');
    try {
      const { data } = await api.get('/reports');
      setReports(data);
    } catch (err) {
      setError('Failed to load review reports. Is the backend running on port 8080?');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchReports();
  }, []);

  const avgScore =
    reports.length > 0
      ? Math.round(reports.reduce((sum, r) => sum + (r.maintainabilityScore || 0), 0) / reports.length)
      : 0;
  const totalFindings = reports.reduce((sum, r) => sum + (r.totalFindings || 0), 0);

  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-bold text-white">Review Dashboard</h1>
          <p className="text-sm text-slate-400">Track submitted codebases, maintainability scores, and findings.</p>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={fetchReports}
            className="flex items-center gap-1.5 rounded-lg border border-slate-700 px-3 py-2 text-sm text-slate-300 hover:bg-slate-800"
          >
            <RefreshCw className="h-4 w-4" />
            Refresh
          </button>
          <Link
            to="/submit"
            className="flex items-center gap-1.5 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-500"
          >
            <Plus className="h-4 w-4" />
            New Code Review
          </Link>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-5">
          <p className="text-xs font-medium uppercase tracking-wider text-slate-400">Total Submissions</p>
          <p className="mt-2 text-3xl font-bold text-white">{reports.length}</p>
        </div>
        <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-5">
          <p className="text-xs font-medium uppercase tracking-wider text-slate-400">Avg. Maintainability Score</p>
          <p className="mt-2 text-3xl font-bold text-emerald-400">{avgScore}</p>
        </div>
        <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-5">
          <p className="text-xs font-medium uppercase tracking-wider text-slate-400">Total Findings</p>
          <p className="mt-2 text-3xl font-bold text-amber-400">{totalFindings}</p>
        </div>
      </div>

      {error && (
        <div className="rounded-lg border border-rose-500/30 bg-rose-500/10 px-4 py-3 text-sm text-rose-300">
          {error}
        </div>
      )}

      {/* List */}
      <div className="overflow-hidden rounded-xl border border-slate-800 bg-slate-900/60">
        {loading ? (
          <div className="p-8 text-center text-sm text-slate-400">Loading your reviews...</div>
        ) : reports.length === 0 ? (
          <div className="p-12 text-center">
            <FileCode2 className="mx-auto h-10 w-10 text-slate-600" />
            <h3 className="mt-3 text-base font-medium text-white">No code reviews yet</h3>
            <p className="mt-1 text-sm text-slate-400">Upload a source file, ZIP folder, or paste a snippet to begin.</p>
            <Link
              to="/submit"
              className="mt-4 inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-500"
            >
              Submit Code
            </Link>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-800 bg-slate-950/60 text-xs uppercase text-slate-400">
                <tr>
                  <th className="px-5 py-3">Title</th>
                  <th className="px-5 py-3">Status</th>
                  <th className="px-5 py-3">Files</th>
                  <th className="px-5 py-3">Findings</th>
                  <th className="px-5 py-3">Score</th>
                  <th className="px-5 py-3">Submitted</th>
                  <th className="px-5 py-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {reports.map((report) => (
                  <tr key={report.submissionId} className="hover:bg-slate-800/40">
                    <td className="px-5 py-4 font-medium text-white">{report.title}</td>
                    <td className="px-5 py-4">
                      <StatusBadge status={report.status} />
                    </td>
                    <td className="px-5 py-4 text-slate-300">{report.fileCount}</td>
                    <td className="px-5 py-4 text-slate-300">{report.totalFindings}</td>
                    <td className="px-5 py-4 font-semibold text-emerald-400">{report.maintainabilityScore}/100</td>
                    <td className="px-5 py-4 text-slate-400">
                      {new Date(report.createdAt).toLocaleString()}
                    </td>
                    <td className="px-5 py-4 text-right">
                      <Link
                        to={`/reports/${report.submissionId}`}
                        className="font-medium text-indigo-400 hover:underline"
                      >
                        View Report
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
