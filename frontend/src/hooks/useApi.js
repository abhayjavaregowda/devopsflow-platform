import { useCallback, useEffect, useState } from 'react'
import api from '../api/client'

export function useApi(url, initialValue = null) {
  const [data, setData] = useState(initialValue)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const reload = useCallback(async () => {
    setLoading(true); setError(null)
    try { const response = await api.get(url); setData(response.data); return response.data }
    catch (err) { setError(err) }
    finally { setLoading(false) }
  }, [url])
  useEffect(() => { reload() }, [reload])
  return { data, loading, error, reload, setData }
}
