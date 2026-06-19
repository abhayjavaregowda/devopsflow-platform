import { Clock3, GitCommit, History } from 'lucide-react'
import PageHeader from '../components/PageHeader'
import DataState from '../components/DataState'
import StatusBadge from '../components/StatusBadge'
import { useApi } from '../hooks/useApi'

const formatDate=value=>value?new Intl.DateTimeFormat('en',{dateStyle:'medium',timeStyle:'short'}).format(new Date(value)):'-'
export default function Deployments(){
  const {data,loading,error}=useApi('/deployments?size=50')
  return <><PageHeader eyebrow="Audit trail" title="Deployment history" description="A durable execution record for every release promotion and pipeline stage."/>
    <DataState loading={loading} error={error} empty={!data?.content?.length}><div className="table-shell overflow-x-auto"><table><thead><tr><th>Deployment</th><th>Stage</th><th>Status</th><th>Commit</th><th>Duration</th><th>Triggered by</th><th>Started</th></tr></thead><tbody>{data?.content.map(d=><tr key={d.id}><td><div className="flex items-center gap-3"><span className="grid size-9 place-items-center rounded-lg bg-slate-100 text-slate-600"><History size={17}/></span><div><p className="font-semibold">{d.projectName}</p><p className="text-xs text-slate-500">{d.releaseVersion} · Run #{d.id}</p></div></div></td><td>{d.stage.replaceAll('_',' ')}</td><td><StatusBadge value={d.status}/></td><td><span className="flex items-center gap-1.5 font-mono text-xs"><GitCommit size={14}/>{d.commitSha}</span></td><td><span className="flex items-center gap-1.5"><Clock3 size={14}/>{d.durationSeconds}s</span></td><td>{d.triggeredBy.name}</td><td className="whitespace-nowrap text-slate-500">{formatDate(d.startedAt)}</td></tr>)}</tbody></table></div></DataState>
  </>
}
