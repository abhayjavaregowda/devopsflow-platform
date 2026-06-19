import { useState } from 'react'
import { Activity, LoaderCircle } from 'lucide-react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../api/client'

export default function Register() {
  const { register, isAuthenticated } = useAuth(); const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '' }); const [busy, setBusy] = useState(false)
  if (isAuthenticated) return <Navigate to="/" replace />
  const submit = async (e) => { e.preventDefault(); setBusy(true); try { await register(form); toast.success('Workspace account created'); navigate('/') } catch (err) { toast.error(errorMessage(err)) } finally { setBusy(false) } }
  return <div className="flex min-h-screen items-center justify-center bg-slate-50 p-6"><div className="panel w-full max-w-lg p-7 sm:p-10">
    <div className="mb-8 flex items-center gap-3"><span className="grid size-11 place-items-center rounded-xl bg-brand-600 text-white"><Activity /></span><div><p className="text-xl font-bold">DevOpsFlow</p><p className="text-xs text-slate-500">Create your workspace account</p></div></div>
    <form className="space-y-5" onSubmit={submit}><label><span className="label">Full name</span><input className="field" required maxLength="80" value={form.name} onChange={e => setForm({...form, name:e.target.value})} /></label><label><span className="label">Work email</span><input className="field" type="email" required value={form.email} onChange={e => setForm({...form, email:e.target.value})} /></label><label><span className="label">Password</span><input className="field" type="password" minLength="8" required value={form.password} onChange={e => setForm({...form, password:e.target.value})} /><span className="mt-1 block text-xs text-slate-400">At least 8 characters. New accounts start with Developer access.</span></label><button className="btn-primary w-full" disabled={busy}>{busy && <LoaderCircle className="animate-spin" size={18} />} Create account</button></form>
    <p className="mt-6 text-center text-sm text-slate-500">Already have an account? <Link to="/login" className="font-semibold text-brand-600">Sign in</Link></p>
  </div></div>
}
