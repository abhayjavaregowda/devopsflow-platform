import { useState } from 'react'
import { ArrowRight, Boxes, GitBranch, Plus, Search, Users } from 'lucide-react'
import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'
import api, { errorMessage } from '../api/client'
import { useApi } from '../hooks/useApi'
import { useAuth } from '../context/AuthContext'
import PageHeader from '../components/PageHeader'
import DataState from '../components/DataState'
import Modal from '../components/Modal'

const blank = { name: '', key: '', description: '', repositoryUrl: '', active: true }
export default function Projects() {
  const [query, setQuery] = useState(''); const [search, setSearch] = useState(''); const [open, setOpen] = useState(false); const [form, setForm] = useState(blank); const [busy, setBusy] = useState(false)
  const { user } = useAuth(); const canCreate = ['ADMIN', 'DEVOPS_MANAGER'].includes(user.role)
  const { data, loading, error, reload } = useApi(`/projects?size=30${search ? `&search=${encodeURIComponent(search)}` : ''}`)
  const submit = async (e) => { e.preventDefault(); setBusy(true); try { await api.post('/projects', form); toast.success('Project created'); setOpen(false); setForm(blank); reload() } catch(err) { toast.error(errorMessage(err)) } finally { setBusy(false) } }
  return <><PageHeader eyebrow="Portfolio" title="Projects" description="Organize repositories, release ownership, and delivery teams in one place.">{canCreate && <button className="btn-primary" onClick={()=>setOpen(true)}><Plus size={17}/> New project</button>}</PageHeader>
    <form onSubmit={e => {e.preventDefault();setSearch(query)}} className="panel mb-6 flex max-w-xl items-center gap-3 p-2"><Search size={18} className="ml-2 text-slate-400"/><input className="min-w-0 flex-1 border-0 bg-transparent px-1 py-2 text-sm outline-none" placeholder="Search by project name or key" value={query} onChange={e=>setQuery(e.target.value)}/><button className="btn-secondary !py-2">Search</button></form>
    <DataState loading={loading} error={error} empty={!data?.content?.length}><div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">{data?.content.map(p=><Link to={`/projects/${p.id}`} key={p.id} className="panel group p-6 transition hover:-translate-y-0.5 hover:border-brand-200 hover:shadow-lg"><div className="flex items-start justify-between"><span className="grid size-12 place-items-center rounded-2xl bg-gradient-to-br from-brand-50 to-cyan-50 text-brand-600"><Boxes/></span><span className={`rounded-full px-2.5 py-1 text-xs font-semibold ${p.active?'bg-emerald-50 text-emerald-700':'bg-slate-100 text-slate-600'}`}>{p.active?'Active':'Paused'}</span></div><div className="mt-5 flex items-center gap-2"><span className="rounded-md bg-slate-100 px-2 py-1 text-[11px] font-bold tracking-wide text-slate-600">{p.key}</span><h2 className="font-bold">{p.name}</h2></div><p className="mt-3 line-clamp-2 min-h-10 text-sm leading-5 text-slate-500">{p.description || 'No description provided.'}</p><div className="mt-6 flex items-center justify-between border-t pt-4 text-xs text-slate-500"><span className="flex items-center gap-1.5"><Users size={15}/>{p.members.length} members</span><span className="flex items-center gap-1 text-brand-600 opacity-0 transition group-hover:opacity-100">Open <ArrowRight size={14}/></span></div></Link>)}</div></DataState>
    <Modal open={open} title="Create project" onClose={()=>setOpen(false)}><form onSubmit={submit} className="space-y-4"><label><span className="label">Project name</span><input className="field" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></label><label><span className="label">Project key</span><input className="field uppercase" required pattern="[A-Z][A-Z0-9]{1,9}" placeholder="FLOW" value={form.key} onChange={e=>setForm({...form,key:e.target.value.toUpperCase()})}/></label><label><span className="label">Repository URL</span><div className="relative"><GitBranch size={16} className="absolute left-3 top-3.5 text-slate-400"/><input className="field pl-9" type="url" value={form.repositoryUrl} onChange={e=>setForm({...form,repositoryUrl:e.target.value})}/></div></label><label><span className="label">Description</span><textarea className="field min-h-24" value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></label><button className="btn-primary w-full" disabled={busy}>{busy?'Creating...':'Create project'}</button></form></Modal>
  </>
}
