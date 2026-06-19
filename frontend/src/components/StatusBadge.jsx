const tones = {
  SUCCEEDED: 'bg-emerald-50 text-emerald-700 ring-emerald-600/20', RELEASED: 'bg-emerald-50 text-emerald-700 ring-emerald-600/20', DONE: 'bg-emerald-50 text-emerald-700 ring-emerald-600/20', RESOLVED: 'bg-emerald-50 text-emerald-700 ring-emerald-600/20',
  FAILED: 'bg-rose-50 text-rose-700 ring-rose-600/20', CRITICAL: 'bg-rose-50 text-rose-700 ring-rose-600/20', OPEN: 'bg-rose-50 text-rose-700 ring-rose-600/20', URGENT: 'bg-rose-50 text-rose-700 ring-rose-600/20',
  RUNNING: 'bg-blue-50 text-blue-700 ring-blue-600/20', IN_PROGRESS: 'bg-blue-50 text-blue-700 ring-blue-600/20', INVESTIGATING: 'bg-blue-50 text-blue-700 ring-blue-600/20',
  HIGH: 'bg-amber-50 text-amber-700 ring-amber-600/20', READY: 'bg-violet-50 text-violet-700 ring-violet-600/20',
}
export default function StatusBadge({ value }) {
  if (!value) return null
  return <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ring-inset ${tones[value] || 'bg-slate-100 text-slate-700 ring-slate-500/20'}`}>{value.replaceAll('_', ' ')}</span>
}
