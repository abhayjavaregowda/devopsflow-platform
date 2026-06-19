import axios from 'axios'

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api', timeout: 15000 })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('devopsflow_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes('/auth/')) {
      localStorage.removeItem('devopsflow_token')
      localStorage.removeItem('devopsflow_user')
      window.location.assign('/login')
    }
    return Promise.reject(error)
  },
)

export const errorMessage = (error) => error.response?.data?.message || error.message || 'Something went wrong'
export default api
