import { useCallback, useEffect, useState } from 'react'
import { getTrainers } from '../services/api'

/**
 * Carrega os treinadores da API ({ id, name, badges, pokemonIds }).
 */
export default function useTrainers() {
  const [trainers, setTrainers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const reload = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const list = await getTrainers()
      setTrainers([...(list ?? [])].sort((a, b) => a.id - b.id))
    } catch (err) {
      setError(err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    let active = true
    ;(async () => {
      if (active) await reload()
    })()
    return () => {
      active = false
    }
  }, [reload])

  return { trainers, loading, error, reload }
}
