import { useState } from 'react'
import { AlertTriangle, CheckCircle2, Plus } from 'lucide-react'
import toast from 'react-hot-toast'
import api, { errorMessage } from '../api/client'
import { useApi } from '../hooks/useApi'
import PageHeader from '../components/PageHeader'
import DataState from '../components/DataState'
import StatusBadge from '../components/StatusBadge'
import Modal from '../components/Modal'

const initial={title:'',description:'',severity:'MEDIUM',projectId:''}
export default function Incidents(){
  const [status,setStatus]=useState(''); const [open,setOpen]=useState(false); const [form,setForm]=useState(initial); const [busy,setBusy]=useState(false)
  const list=useApi(`/incidents?size=30${status?`&status=${status}`:''}`); const projects=useApi('/projects?size=100')
  const create=async e=>{e.preventDefault();setBusy(true);try{await api.post('/incidents',{...form,projectId:Number(form.projectId)});toast.success('Incident opened');setOpen(false);setForm(initial);list.reload()}catch(err){toast.error(errorMessage(err))}finally{setBusy(false)}}
  const resolve=async id=>{try{await api.patch(`/incidents/${id}`,{status:'RESOLVED',resolution:'Verified and resolved from the operations workspace.'});toast.success('Incident resolved');list.reload()}catch(err){toast.error(errorMessage(err))}}
  return <><PageHeader eyebrow="Operations" title="Incidents" description="Track deployment failures from detection through ownership and resolution."><button className="btn-primary" onClick={()=>setOpen(true)}><Plus size={17}/> Report incident</button></PageHeader>
    <div className="mb-6 flex gap-2">{['','OPEN','INVESTIGATING','RESOLVED','CLOSED'].map(x=><button key={x||'all'} onClick={()=>setStatus(x)} className={`rounded-lg px-3 py-2 text-sm font-semibold ${status===x?'bg-ink text-white':'border bg-white text-slate-600'}`}>{x?x.replaceAll('_',' '):'All'}</button>)}</div>
    <DataState loading={list.loading} error={list.error} empty={!list.data?.content?.length}><div className="space-y-4">{list.data?.content.map(i=><section className="panel p-5 sm:p-6" key={i.id}><div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-start"><div className="flex gap-4"><span className={`grid size-11 shrink-0 place-items-center rounded-xl ${i.severity==='CRITICAL'?'bg-rose-100 text-rose-700':'bg-amber-50 text-amber-700'}`}><AlertTriangle size={20}/></span><div><div className="flex flex-wrap items-center gap-2"><h2 className="font-bold">{i.title}</h2><StatusBadge value={i.severity}/><StatusBadge value={i.status}/></div><p className="mt-2 max-w-3xl text-sm text-slate-500">{i.description}</p><p className="mt-3 text-xs text-slate-400">{i.projectName} · Assigned to {i.assignedTo?.name||'Unassigned'}{i.deploymentId?` · Deployment #${i.deploymentId}`:''}</p>{i.resolution&&<p className="mt-3 rounded-lg bg-emerald-50 p-3 text-sm text-emerald-800"><strong>Resolution:</strong> {i.resolution}</p>}</div></div>{!['RESOLVED','CLOSED'].includes(i.status)&&<button className="btn-secondary shrink-0" onClick={()=>resolve(i.id)}><CheckCircle2 size={16}/> Resolve</button>}</div></section>)}</div></DataState>
    <Modal open={open} title="Report incident" onClose={()=>setOpen(false)}><form className="space-y-4" onSubmit={create}><label><span className="label">Title</span><input className="field" required value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/></label><label><span className="label">Project</span><select className="field" required value={form.projectId} onChange={e=>setForm({...form,projectId:e.target.value})}><option value="">Select project</option>{projects.data?.content?.map(p=><option value={p.id} key={p.id}>{p.name}</option>)}</select></label><label><span className="label">Severity</span><select className="field" value={form.severity} onChange={e=>setForm({...form,severity:e.target.value})}>{['LOW','MEDIUM','HIGH','CRITICAL'].map(x=><option key={x}>{x}</option>)}</select></label><label><span className="label">Description</span><textarea className="field min-h-28" required value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></label><button className="btn-primary w-full" disabled={busy}>{busy?'Opening...':'Open incident'}</button></form></Modal>
  </>
}
