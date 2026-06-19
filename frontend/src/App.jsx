import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute'
import Layout from './components/Layout'

const Login = lazy(() => import('./pages/Login'))
const Register = lazy(() => import('./pages/Register'))
const Dashboard = lazy(() => import('./pages/Dashboard'))
const Projects = lazy(() => import('./pages/Projects'))
const ProjectDetails = lazy(() => import('./pages/ProjectDetails'))
const Releases = lazy(() => import('./pages/Releases'))
const Pipelines = lazy(() => import('./pages/Pipelines'))
const Deployments = lazy(() => import('./pages/Deployments'))
const Incidents = lazy(() => import('./pages/Incidents'))
const Tasks = lazy(() => import('./pages/Tasks'))
const Admin = lazy(() => import('./pages/Admin'))

export default function App() {
  return <Suspense fallback={<div className="grid min-h-screen place-items-center bg-slate-50 text-sm font-medium text-slate-500">Loading workspace...</div>}><Routes>
    <Route path="/login" element={<Login />} /><Route path="/register" element={<Register />} />
    <Route element={<ProtectedRoute />}><Route element={<Layout />}>
      <Route index element={<Dashboard />} /><Route path="projects" element={<Projects />} /><Route path="projects/:id" element={<ProjectDetails />} />
      <Route path="releases" element={<Releases />} /><Route path="pipelines" element={<Pipelines />} /><Route path="deployments" element={<Deployments />} />
      <Route path="incidents" element={<Incidents />} /><Route path="tasks" element={<Tasks />} />
      <Route element={<ProtectedRoute roles={['ADMIN']} />}><Route path="admin" element={<Admin />} /></Route>
    </Route></Route>
    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes></Suspense>
}
