import { useState } from 'react'
import { NavLink, Outlet } from 'react-router-dom'
import { Activity, Boxes, Bug, ChevronLeft, CircleGauge, ClipboardCheck, GitBranch, History, LogOut, Menu, Rocket, Settings, X } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

const items = [
  ['/', 'Overview', CircleGauge], ['/projects', 'Projects', Boxes], ['/releases', 'Releases', Rocket],
  ['/pipelines', 'Pipelines', GitBranch], ['/deployments', 'Deployment history', History],
  ['/incidents', 'Incidents', Bug], ['/tasks', 'Team tasks', ClipboardCheck],
]

export default function Layout() {
  const [open, setOpen] = useState(false)
  const [collapsed, setCollapsed] = useState(false)
  const { user, logout } = useAuth()
  const nav = [...items, ...(user?.role === 'ADMIN' ? [['/admin', 'Admin panel', Settings]] : [])]
  return <div className="min-h-screen bg-slate-50">
    {open && <button aria-label="Close menu" className="fixed inset-0 z-30 bg-slate-950/40 lg:hidden" onClick={() => setOpen(false)} />}
    <aside className={`fixed inset-y-0 left-0 z-40 flex flex-col bg-ink text-white transition-all duration-300 ${collapsed ? 'w-[84px]' : 'w-72'} ${open ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}`}>
      <div className="flex h-16 items-center gap-3 border-b border-white/10 px-4">
        <div className="grid size-9 shrink-0 place-items-center rounded-xl bg-gradient-to-br from-brand-500 to-cyan-400 shadow-lg shadow-brand-500/20"><Activity size={20} /></div>
        {!collapsed && <div><p className="text-lg font-bold tracking-tight">DevOpsFlow</p><p className="text-[11px] uppercase tracking-[.18em] text-slate-400">Release command</p></div>}
        <button onClick={() => setOpen(false)} className="ml-auto lg:hidden"><X /></button>
      </div>
      <nav className="flex-1 space-y-0.5 overflow-y-auto p-3">
        {nav.map(([to, label, Icon]) => <NavLink key={to} to={to} end={to === '/'} onClick={() => setOpen(false)} title={collapsed ? label : undefined}
          className={({ isActive }) => `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition ${isActive ? 'bg-white/10 text-white shadow-inner' : 'text-slate-400 hover:bg-white/5 hover:text-white'}`}>
          <Icon size={20} className="shrink-0" />{!collapsed && <span>{label}</span>}
        </NavLink>)}
      </nav>
      <div className="border-t border-white/10 p-3">
        <div className={`mb-2 flex items-center gap-3 rounded-xl bg-white/5 p-2 ${collapsed ? 'justify-center' : ''}`}>
          <div className="grid size-9 shrink-0 place-items-center rounded-full bg-brand-500 text-sm font-bold">{user?.name?.slice(0, 2).toUpperCase()}</div>
          {!collapsed && <div className="min-w-0"><p className="truncate text-sm font-semibold">{user?.name}</p><p className="truncate text-xs text-slate-400">{user?.role?.replaceAll('_', ' ')}</p></div>}
        </div>
        <button onClick={logout} className={`flex w-full items-center gap-3 rounded-xl px-2 py-2 text-sm text-slate-400 hover:bg-white/5 hover:text-white ${collapsed ? 'justify-center' : ''}`}><LogOut size={18} />{!collapsed && 'Sign out'}</button>
      </div>
      <button onClick={() => setCollapsed(!collapsed)} className="absolute -right-3 top-20 hidden size-7 place-items-center rounded-full border border-slate-200 bg-white text-slate-500 shadow lg:grid"><ChevronLeft size={15} className={`transition ${collapsed ? 'rotate-180' : ''}`} /></button>
    </aside>
    <div className={`transition-all duration-300 ${collapsed ? 'lg:pl-[84px]' : 'lg:pl-72'}`}>
      <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b bg-white/90 px-4 backdrop-blur lg:px-8">
        <button onClick={() => setOpen(true)} className="rounded-lg p-2 hover:bg-slate-100 lg:hidden"><Menu /></button>
        <div className="hidden items-center gap-2 text-sm text-slate-500 lg:flex"><span className="size-2 rounded-full bg-emerald-500" /> All systems operational</div>
        <div className="ml-auto text-xs text-slate-500">Enterprise workspace</div>
      </header>
      <main className="mx-auto max-w-[1600px] p-4 sm:p-6 lg:p-8"><Outlet /></main>
    </div>
  </div>
}
