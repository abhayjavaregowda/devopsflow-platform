import { useState } from 'react'
import { GitBranch, Play, ShieldCheck } from 'lucide-react'
import toast from 'react-hot-toast'
import api, { errorMessage } from '../api/client'
import { useApi } from '../hooks/useApi'
import PageHeader from '../components/PageHeader'
import DataState from '../components/DataState'
import StatusBadge from '../components/StatusBadge'

const stages=['BUILD','TEST','SECURITY_SCAN','STAGING','PRODUCTION']
export default function Pipelines(){
  const {data,loading,error,reload}=useApi('/pipelines?size=30'); const [running,setRunning]=useState(null); const [stage,setStage]=useState({})
  const trigger=async(pipeline,fail=false)=>{setRunning(pipeline.id);try{await api.post(`/pipelines/${pipeline.id}/trigger`,{stage:stage[pipeline.id]||pipeline.currentStage,commitSha:`web-${Date.now().toString(16)}`,simulateFailure:fail});toast.success(fail?'Failure simulated and incident opened':'Deployment completed');reload()}catch(err){toast.error(errorMessage(err))}finally{setRunning(null)}}
  return <><PageHeader eyebrow="Automation" title="Deployment pipelines" description="Promote releases through controlled build, test, scan, staging, and production stages."/>
    <DataState loading={loading} error={error} empty={!data?.content?.length}><div className="space-y-5">{data?.content.map(p=><section key={p.id} className="panel p-5 sm:p-6"><div className="flex flex-col justify-between gap-5 xl:flex-row xl:items-center"><div className="flex min-w-0 items-start gap-4"><span className="grid size-11 shrink-0 place-items-center rounded-xl bg-brand-50 text-brand-600"><GitBranch size={20}/></span><div><div className="flex flex-wrap items-center gap-3"><h2 className="font-bold">{p.name}</h2><StatusBadge value={p.status}/></div><p className="mt-1 text-sm text-slate-500">{p.projectName} · Release {p.releaseVersion}</p></div></div><div className="flex flex-wrap items-center gap-3"><select className="field !w-auto" value={stage[p.id]||p.currentStage} onChange={e=>setStage({...stage,[p.id]:e.target.value})}>{stages.map(s=><option key={s}>{s}</option>)}</select><button className="btn-primary" disabled={running===p.id} onClick={()=>trigger(p)}><Play size={16}/>{running===p.id?'Running...':'Run stage'}</button><button className="btn-secondary text-rose-600" disabled={running===p.id} onClick={()=>trigger(p,true)}>Simulate failure</button></div></div><div className="mt-6 flex overflow-x-auto pb-1">{stages.map((s,i)=><div key={s} className="flex min-w-[150px] flex-1 items-center"><div className={`grid size-8 shrink-0 place-items-center rounded-full text-xs font-bold ${stages.indexOf(p.currentStage)>=i?'bg-brand-600 text-white':'bg-slate-100 text-slate-400'}`}>{stages.indexOf(p.currentStage)>i?<ShieldCheck size={16}/>:i+1}</div><span className="ml-2 text-xs font-semibold text-slate-600">{s.replaceAll('_',' ')}</span>{i<stages.length-1&&<span className="mx-3 h-px min-w-5 flex-1 bg-slate-200"/>}</div>)}</div></section>)}</div></DataState>
  </>
}
