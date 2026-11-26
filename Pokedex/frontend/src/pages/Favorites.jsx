import { useMemo, useState } from 'react'
import PokemonList from '../components/PokemonList'
import PokemonDetails from '../components/PokemonModal'
import ApiStatus from '../components/ApiStatus'
import './Favorites.css'

export default function Favorites({ favorites, pokedex, onNavigateHome }) {
  const [selected, setSelected] = useState(null)
  const { ids, isFavorite, toggleFavorite, loading, error, reload } = favorites
  const { pokemon: allPokemon } = pokedex

  // Mapeia os ids favoritados (Supabase) para os Pokémon vindos da API.
  const favoritePokemon = useMemo(
    () => allPokemon.filter((p) => ids.has(p.id)),
    [allPokemon, ids]
  )

  if (pokedex.loading || pokedex.error) {
    return (
      <div className="favorites">
        <ApiStatus
          loading={pokedex.loading}
          error={pokedex.error}
          onRetry={pokedex.reload}
        />
      </div>
    )
  }

  return (
    <div className="favorites">
      <div className="favorites-head">
        <h2>❤️ Meus Favoritos</h2>
        <p>{favoritePokemon.length} Pokémon salvos no Supabase</p>
      </div>

      {loading && <p className="favorites-status">Carregando favoritos...</p>}

      {error && (
        <div className="favorites-status favorites-error">
          <p>Não foi possível carregar os favoritos.</p>
          <button type="button" onClick={reload}>
            Tentar novamente
          </button>
        </div>
      )}

      {!loading && !error && favoritePokemon.length === 0 && (
        <div className="favorites-empty">
          <span>🤍</span>
          <p>Você ainda não favoritou nenhum Pokémon.</p>
          <button type="button" onClick={onNavigateHome}>
            Explorar a Pokédex
          </button>
        </div>
      )}

      {!loading && !error && favoritePokemon.length > 0 && (
        <PokemonList
          pokemon={favoritePokemon}
          onSelect={setSelected}
          isFavorite={isFavorite}
          onToggleFavorite={toggleFavorite}
        />
      )}

      {selected && (
        <PokemonDetails
          pokemon={selected}
          allPokemon={allPokemon}
          onClose={() => setSelected(null)}
          onSelect={setSelected}
        />
      )}
    </div>
  )
}
