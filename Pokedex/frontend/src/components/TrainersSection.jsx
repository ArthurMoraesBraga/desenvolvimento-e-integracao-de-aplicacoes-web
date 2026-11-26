import { useMemo } from 'react'
import { getSpriteUrl, getTypeColor, handleImageError } from '../utils/pokemon.js'
import useTrainers from '../hooks/useTrainers'
import ApiStatus from './ApiStatus'
import trainersVisuals from '../data/trainers-data.json'
import './TrainersSection.css'

// Dados só visuais (cidade, cargo, especialidade, insígnia), que não existem
// no Script_Pokedex.sql. Junta com os treinadores da API pelo nome.
const visualsByName = new Map(
  trainersVisuals.trainers.map((t) => [t.name.trim().toLowerCase(), t])
)

// Visual usado para treinadores da API que não estão no JSON (ex.: Ash).
const DEFAULT_VISUAL = {
  city: 'Kanto',
  role: 'Treinador',
  specialtyType: null,
  badge: { name: null, color: '#9aa0bd' },
}

function withVisual(trainer) {
  const visual = visualsByName.get(trainer.name.trim().toLowerCase())
  const badges = trainer.badges ?? 0
  return {
    ...DEFAULT_VISUAL,
    ...visual,
    ...trainer,
    badge: visual?.badge ?? {
      ...DEFAULT_VISUAL.badge,
      name: `${badges} ${badges === 1 ? 'insígnia' : 'insígnias'}`,
    },
  }
}

/**
 * Seção de treinadores, suas insígnias e os Pokémon de cada um. Os
 * treinadores e os times (pokemonIds) vêm da API (/api/trainers); os Pokémon
 * são resolvidos a partir da lista completa e, ao clicar, abrem o modal.
 *
 * Props:
 * - allPokemon: lista completa de Pokémon
 * - onSelectPokemon: callback(pokemon) para abrir o modal de detalhes
 */
function TrainersSection({ allPokemon, onSelectPokemon }) {
  const { trainers, loading, error, reload } = useTrainers()
  const pokemonById = useMemo(
    () => new Map((allPokemon ?? []).map((p) => [p.id, p])),
    [allPokemon]
  )
  const merged = useMemo(() => trainers.map(withVisual), [trainers])

  return (
    <section className="trainers-section" aria-label="Treinadores e insígnias">
      <h2 className="trainers-title">Treinadores &amp; Insígnias</h2>
      <p className="trainers-subtitle">
        Os líderes de ginásio de Kanto e seus Pokémon de confiança.
      </p>

      <ApiStatus loading={loading} error={error} onRetry={reload} />

      <div className="trainers-grid">
        {merged.map((trainer) => (
          <article className="trainer-card" key={trainer.id}>
            <header className="trainer-head">
              <div>
                <h3 className="trainer-name">{trainer.name}</h3>
                <span className="trainer-city">{trainer.city}</span>
              </div>
              <span
                className="trainer-badge"
                title={trainer.badge.name}
                style={{ backgroundColor: trainer.badge.color }}
              >
                ★
              </span>
            </header>

            <div className="trainer-meta">
              {trainer.specialtyType && (
                <span
                  className="trainer-type"
                  style={{ backgroundColor: getTypeColor(trainer.specialtyType) }}
                >
                  {trainer.specialtyType}
                </span>
              )}
              <span className="trainer-role">{trainer.role}</span>
            </div>

            <p className="trainer-badge-name">{trainer.badge.name}</p>

            <div className="trainer-team">
              {(trainer.pokemonIds ?? []).map((pid, index) => {
                const poke = pokemonById.get(pid)
                if (!poke) return null
                return (
                  <button
                    type="button"
                    key={`${pid}-${index}`}
                    className="team-member"
                    title={poke.name}
                    onClick={() => onSelectPokemon?.(poke)}
                  >
                    <img
                      src={getSpriteUrl(pid)}
                      alt={poke.name}
                      loading="lazy"
                      onError={handleImageError}
                    />
                  </button>
                )
              })}
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}

export default TrainersSection
