import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Code, UploadCloud } from 'lucide-react';
import api from '../services/api.js';

export default function SubmitCodePage() {
  const navigate = useNavigate();
  const [mode, setMode] = useState('snippet'); // snippet | upload
  const [title, setTitle] = useState('');
  const [fileName, setFileName] = useState('Example.java');
  const [code, setCode] = useState(
`public class Example {
    public static void main(String[] args) {
        System.out.println("Hello World");
    }
}`
  );
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      if (mode === 'snippet') {
        const { data } = await api.post('/submissions/snippet', { title, fileName, code });
        navigate(`/reports/${data.submissionId}`);
      } else {
        if (!file) {
          setError('Please select a source file or ZIP archive.');
          setLoading(false);
          return;
        }
        const formData = new FormData();
        formData.append('title', title);
        formData.append('file', file);
        const { data } = await api.post('/submissions/upload', formData, {
          headers: { 'Content-Type': 'multipart/form-data' },
        });
        navigate(`/reports/${data.submissionId}`);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Submission failed. Please check your input.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white">Submit Code for Review</h1>
        <p className="text-sm text-slate-400">
          Run Checkstyle, PMD, SpotBugs, and AI-powered code analysis asynchronously.
        </p>
      </div>

      {/* Mode Switch */}
      <div className="flex gap-2 rounded-xl border border-slate-800 bg-slate-900/70 p-1">
        <button
          type="button"
          onClick={() => setMode('snippet')}
          className={`flex flex-1 items-center justify-center gap-2 rounded-lg py-2 text-sm font-medium transition ${
            mode === 'snippet' ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white'
          }`}
        >
          <Code className="h-4 w-4" />
          Paste Code Snippet
        </button>
        <button
          type="button"
          onClick={() => setMode('upload')}
          className={`flex flex-1 items-center justify-center gap-2 rounded-lg py-2 text-sm font-medium transition ${
            mode === 'upload' ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white'
          }`}
        >
          <UploadCloud className="h-4 w-4" />
          Upload File / ZIP Project
        </button>
      </div>

      {error && (
        <div className="rounded-lg border border-rose-500/30 bg-rose-500/10 px-4 py-3 text-sm text-rose-300">
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-4 rounded-2xl border border-slate-800 bg-slate-900/60 p-6">
        <div>
          <label className="mb-1 block text-sm font-medium text-slate-300">Review Title</label>
          <input
            type="text"
            required
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="e.g., AuthService Refactor Review"
            className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white outline-none focus:border-indigo-500"
          />
        </div>

        {mode === 'snippet' ? (
          <>
            <div>
              <label className="mb-1 block text-sm font-medium text-slate-300">File Name</label>
              <input
                type="text"
                required
                value={fileName}
                onChange={(e) => setFileName(e.target.value)}
                placeholder="Example.java"
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white outline-none focus:border-indigo-500"
              />
            </div>
            <div>
              <label className="mb-1 block text-sm font-medium text-slate-300">Source Code</label>
              <textarea
                required
                rows={12}
                value={code}
                onChange={(e) => setCode(e.target.value)}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 p-3 font-mono text-sm text-emerald-300 outline-none focus:border-indigo-500"
              />
            </div>
          </>
        ) : (
          <div>
            <label className="mb-1 block text-sm font-medium text-slate-300">
              Source File or ZIP (`.java`, `.js`, `.ts`, `.py`, `.sql`, `.xml`, `.yml`, `.zip`)
            </label>
            <input
              type="file"
              accept=".java,.js,.ts,.py,.sql,.xml,.yml,.zip"
              onChange={(e) => setFile(e.target.files?.[0] || null)}
              className="w-full cursor-pointer rounded-lg border border-dashed border-slate-700 bg-slate-950 p-6 text-sm text-slate-300 file:mr-4 file:rounded-lg file:border-0 file:bg-indigo-600 file:px-4 file:py-2 file:text-sm file:font-medium file:text-white hover:file:bg-indigo-500"
            />
            {file && <p className="mt-2 text-xs text-slate-400">Selected: {file.name}</p>}
          </div>
        )}

        <button
          type="submit"
          disabled={loading}
          className="w-full rounded-lg bg-indigo-600 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-500 disabled:opacity-60"
        >
          {loading ? 'Submitting...' : 'Start Code Review'}
        </button>
      </form>
    </div>
  );
}
