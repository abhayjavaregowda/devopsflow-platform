import { AlertCircle, Inbox, LoaderCircle } from 'lucide-react'
import { errorMessage } from '../api/client'

export default function DataState({ loading, error, empty, children }) {
  if (loading) return <div className="flex min-h-52 items-center justify-center text-slate-500"><LoaderCircle className="mr-2 animate-spin" size={20} /> Loading data</div>
  if (error) return <div className="panel flex min-h-44 flex-col items-center justify-center p-6 text-center text-rose-600"><AlertCircle className="mb-2" /><p className="font-medium">{errorMessage(error)}</p></div>
  if (empty) return <div className="panel flex min-h-44 flex-col items-center justify-center p-6 text-center text-slate-500"><Inbox className="mb-2" /><p>Nothing to show yet.</p></div>
  return children
}
