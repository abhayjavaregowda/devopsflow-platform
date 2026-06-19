import { ShieldCheck, UserCheck, UserX } from 'lucide-react'
import toast from 'react-hot-toast'
import api, { errorMessage } from '../api/client'
import { useApi } from '../hooks/useApi'
import PageHeader from '../components/PageHeader'
import DataState from '../components/DataState'
import StatusBadge from '../components/StatusBadge'

const roles=['ADMIN','DEVELOPER','QA','DEVOPS_MANAGER']
export default function Admin(){
  const {data,loading,error,reload}=useApi('/admin/users?size=100')
  const role=async(id,value)=>{try{await api.patch(`/admin/users/${id}/role`,{role:value});toast.success('Role updated');reload()}catch(err){toast.error(errorMessage(err))}}
  const toggle=async id=>{try{await api.patch(`/admin/users/${id}/enabled`);toast.success('Account status updated');reload()}catch(err){toast.error(errorMessage(err))}}
  return <><PageHeader eyebrow="Governance" title="Admin panel" description="Manage access, roles, and account status across the DevOpsFlow workspace."/>
    <div className="mb-6 grid gap-4 sm:grid-cols-3"><div className="panel p-5"><ShieldCheck className="text-brand-600"/><p className="mt-4 text-2xl font-bold">{data?.totalElements||0}</p><p className="text-sm text-slate-500">Workspace users</p></div><div className="panel p-5"><UserCheck className="text-emerald-600"/><p className="mt-4 text-2xl font-bold">{data?.content?.filter(x=>x.enabled).length||0}</p><p className="text-sm text-slate-500">Active accounts</p></div><div className="panel p-5"><UserX className="text-rose-600"/><p className="mt-4 text-2xl font-bold">{data?.content?.filter(x=>!x.enabled).length||0}</p><p className="text-sm text-slate-500">Disabled accounts</p></div></div>
    <DataState loading={loading} error={error}><div className="table-shell overflow-x-auto"><table><thead><tr><th>User</th><th>Role</th><th>Status</th><th>Actions</th></tr></thead><tbody>{data?.content.map(u=><tr key={u.id}><td><div className="flex items-center gap-3"><span className="grid size-9 place-items-center rounded-full bg-brand-50 text-xs font-bold text-brand-700">{u.name.slice(0,2).toUpperCase()}</span><div><p className="font-semibold">{u.name}</p><p className="text-xs text-slate-500">{u.email}</p></div></div></td><td><select className="field !w-auto !py-2" value={u.role} onChange={e=>role(u.id,e.target.value)}>{roles.map(r=><option key={r}>{r}</option>)}</select></td><td><StatusBadge value={u.enabled?'SUCCEEDED':'FAILED'}/></td><td><button className="btn-secondary !py-2" onClick={()=>toggle(u.id)}>{u.enabled?'Disable':'Enable'}</button></td></tr>)}</tbody></table></div></DataState>
  </>
}
