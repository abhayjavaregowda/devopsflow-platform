import { useState } from 'react'
import { CalendarDays, Plus, Rocket } from 'lucide-react'
import toast from 'react-hot-toast'
import api, { errorMessage } from '../api/client'
import { useApi } from '../hooks/useApi'
import PageHeader from '../components/PageHeader'
import DataState from '../components/DataState'
import StatusBadge from '../components/StatusBadge'
import Modal from '../components/Modal'

const initial = { projectId:'', version:'', name:'', releaseNotes:'', status:'DRAFT', targetDate:'' }
export default function Releases() {
  const [open,setOpen]=useState(false); const [form,setForm]=useState(initial); const [busy,setBusy]=useState(false); const [status,setStatus]=useState('')
  const list=useApi(`/releases?size=30${status?`&status=${status}`:''}`); const projects=useApi('/projects?size=100&active=true')
  const submit=async e=>{e.preventDefault();setBusy(true);try{await api.post('/releases',{...form,projectId:Number(form.projectId),targetDate:form.targetDate||null});toast.success('Release and pipeline created');setOpen(false);setForm(initial);list.reload()}catch(err){toast.error(errorMessage(err))}finally{setBusy(false)}}
  return <><PageHeader eyebrow="Release train" title="Releases" description="Plan versions, communicate scope, and move software toward production."><button className="btn-primary" onClick={()=>setOpen(true)}><Plus size={17}/> New release</button></PageHeader>
    <div className="mb-6 flex flex-wrap gap-2">{['','DRAFT','PLANNED','IN_PROGRESS','READY','RELEASED'].map(s=><button key={s||'all'} onClick={()=>setStatus(s)} className={`rounded-lg px-3 py-2 text-sm font-semibold ${status===s?'bg-ink text-white':'border bg-white text-slate-600'}`}>{s?s.replaceAll('_',' '):'All releases'}</button>)}</div>
    <DataState loading={list.loading} error={list.error} empty={!list.data?.content?.length}><div className="table-shell overflow-x-auto"><table><thead><tr><th>Release</th><th>Project</th><th>Status</th><th>Target date</th><th>Owner</th></tr></thead><tbody>{list.data?.content.map(r=><tr key={r.id}><td><div className="flex items-center gap-3"><span className="grid size-9 place-items-center rounded-lg bg-brand-50 text-brand-600"><Rocket size={17}/></span><div><p className="font-semibold">{r.name}</p><p className="text-xs text-slate-500">{r.version}</p></div></div></td><td>{r.projectName}</td><td><StatusBadge value={r.status}/></td><td><span className="flex items-center gap-2 text-slate-600"><CalendarDays size={15}/>{r.targetDate||'Unscheduled'}</span></td><td>{r.createdBy.name}</td></tr>)}</tbody></table></div></DataState>
    <Modal open={open} title="Create release" onClose={()=>setOpen(false)}><form onSubmit={submit} className="space-y-4"><label><span className="label">Project</span><select className="field" required value={form.projectId} onChange={e=>setForm({...form,projectId:e.target.value})}><option value="">Select a project</option>{projects.data?.content?.map(p=><option key={p.id} value={p.id}>{p.name}</option>)}</select></label><div className="grid grid-cols-2 gap-4"><label><span className="label">Version</span><input className="field" required placeholder="v1.2.0" value={form.version} onChange={e=>setForm({...form,version:e.target.value})}/></label><label><span className="label">Target date</span><input className="field" type="date" value={form.targetDate} onChange={e=>setForm({...form,targetDate:e.target.value})}/></label></div><label><span className="label">Release name</span><input className="field" required value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></label><label><span className="label">Initial status</span><select className="field" value={form.status} onChange={e=>setForm({...form,status:e.target.value})}>{['DRAFT','PLANNED','IN_PROGRESS','READY'].map(x=><option key={x}>{x}</option>)}</select></label><label><span className="label">Release notes</span><textarea className="field min-h-28" value={form.releaseNotes} onChange={e=>setForm({...form,releaseNotes:e.target.value})}/></label><button className="btn-primary w-full" disabled={busy}>{busy?'Creating...':'Create release'}</button></form></Modal>
  </>
}
