import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { Activity, ArrowRight, CheckCircle2, LoaderCircle } from 'lucide-react'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../api/client'

export default function Login() {
  const { login, isAuthenticated } = useAuth(); const navigate = useNavigate()
  const [form, setForm] = useState({ email: 'admin@devopsflow.io', password: 'Password123!' }); const [busy, setBusy] = useState(false)
  if (isAuthenticated) return <Navigate to="/" replace />
  const submit = async (event) => { event.preventDefault(); setBusy(true); try { await login(form); toast.success('Welcome back'); navigate('/') } catch (error) { toast.error(errorMessage(error)) } finally { setBusy(false) } }
  return <div className="grid min-h-screen bg-white lg:grid-cols-2">
    <div className="relative hidden overflow-hidden bg-ink p-12 text-white lg:flex lg:flex-col lg:justify-between">
      <div className="absolute inset-0 opacity-30 [background-image:radial-gradient(circle_at_20%_20%,#6172f3_0,transparent_35%),radial-gradient(circle_at_80%_70%,#22d3ee_0,transparent_30%)]" />
      <div className="relative flex items-center gap-3"><span className="grid size-11 place-items-center rounded-xl bg-brand-500"><Activity /></span><span className="text-xl font-bold">DevOpsFlow</span></div>
      <div className="relative max-w-xl"><p className="mb-5 text-sm font-semibold uppercase tracking-[.22em] text-cyan-300">Release with confidence</p><h1 className="text-5xl font-bold leading-[1.1] tracking-tight">One command center for every release.</h1><p className="mt-6 text-lg leading-8 text-slate-300">Connect delivery teams, deployment signals, and incident response in a workspace built for momentum.</p></div>
      <div className="relative grid grid-cols-3 gap-4 text-sm text-slate-300">{['Pipeline visibility', 'Release governance', 'Fast incident response'].map(x => <div key={x} className="flex items-center gap-2"><CheckCircle2 size={16} className="text-cyan-300" />{x}</div>)}</div>
    </div>
    <div className="flex items-center justify-center p-6 sm:p-12"><div className="w-full max-w-md">
      <div className="mb-9 lg:hidden"><div className="flex items-center gap-2 text-xl font-bold"><Activity className="text-brand-600" /> DevOpsFlow</div></div>
      <p className="text-sm font-semibold text-brand-600">WELCOME BACK</p><h2 className="mt-2 text-3xl font-bold tracking-tight">Sign in to your workspace</h2><p className="mt-3 text-slate-500">Use the seeded admin account or your registered credentials.</p>
      <form onSubmit={submit} className="mt-8 space-y-5"><label><span className="label">Email address</span><input className="field" type="email" required value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} /></label><label><span className="label">Password</span><input className="field" type="password" required value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /></label><button className="btn-primary w-full" disabled={busy}>{busy ? <LoaderCircle className="animate-spin" size={18} /> : <>Sign in <ArrowRight size={18} /></>}</button></form>
      <p className="mt-7 text-center text-sm text-slate-500">New to DevOpsFlow? <Link to="/register" className="font-semibold text-brand-600 hover:text-brand-700">Create an account</Link></p>
    </div></div>
  </div>
}
