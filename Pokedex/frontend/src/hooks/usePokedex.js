import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  getPokemons,
  getTypes,
  createPokemon,
  updatePokemon,
  deletePokemon,
} from '../services/api'

const byId = (a, b) => a.id - b.id

/**
 * Carrega os Pokémon e os tipos da API e expõe as operações de CRUD.
 * Deve ser usado uma única vez (no App) e repassado às páginas.
 */
export default function usePokedex() {
  const [pokemon, setPokemon] = useState([])
  const [types, setTypes] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const reload = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [pokemonList, typeList] = await Promise.all([
        getPokemons(),
        getTypes(),
      ])
      setPokemon([...(pokemonList ?? [])].sort(byId))
      setTypes([...(typeList ?? [])].sort(byId))
    } catch (err) {
      setError(err)
    } finally {
      setLoading(false)
    }
  }, [])

  // Atualiza só a lista de Pokémon, sem trocar a tela por "Carregando...".
  const refreshPokemon = useCallback(async () => {
    const list = await getPokemons()
    setPokemon([...(list ?? [])].sort(byId))
  }, [])

  useEffect(() => {
    // Mesmo padrão do useFavorites: dispara o carregamento sem setState
    // síncrono no corpo do efeito.
    let active = true
    ;(async () => {
      if (active) await reload()
    })()
    return () => {
      active = false
    }
  }, [reload])

  const create = useCallback(
    async (data) => {
      const saved = await createPokemon(data)
      await refreshPokemon()
      return saved
    },
    [refreshPokemon]
  )

  const update = useCallback(
    async (id, data) => {
      const saved = await updatePokemon(id, data)
      await refreshPokemon()
      return saved
    },
    [refreshPokemon]
  )

  const remove = useCallback(
    async (id) => {
      await deletePokemon(id)
      await refreshPokemon()
    },
    [refreshPokemon]
  )

  return useMemo(
    () => ({ pokemon, types, loading, error, reload, create, update, remove }),
    [pokemon, types, loading, error, reload, create, update, remove]
  )
}
