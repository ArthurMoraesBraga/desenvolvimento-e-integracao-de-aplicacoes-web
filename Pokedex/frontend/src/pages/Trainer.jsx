    import { useMemo } from 'react'
    import { TypeBadge } from '../components/PokemonCard'
    import ApiStatus from '../components/ApiStatus'
    import useTrainers from '../hooks/useTrainers'
    import {
    getArtworkUrl,
    getSpriteUrl,
    handleImageError,
    } from '../utils/pokemon.js'
    import './Trainer.css'

    export default function Trainers({ pokedex }) {
    const { trainers, loading, error, reload } = useTrainers()
    const byId = useMemo(
        () => new Map(pokedex.pokemon.map((p) => [p.id, p])),
        [pokedex.pokemon]
    )

    if (pokedex.loading || pokedex.error || loading || error) {
        return (
        <ApiStatus
            loading={pokedex.loading || loading}
            error={pokedex.error ?? error}
            onRetry={() => {
            if (pokedex.error) pokedex.reload()
            if (error) reload()
            }}
        />
        )
    }

    if (trainers.length === 0) {
        return <p className="trainers-empty">Nenhum treinador encontrado nos dados.</p>
    }

    return (
        <div className="trainers">
        <h2>🧑‍🚀 Treinadores</h2>

        <div className="trainers-grid">
            {trainers.map((trainer) => {
            // pokemonIds vem da API; ids de Pokémon excluídos são ignorados.
            const team = (trainer.pokemonIds ?? [])
                .map((id) => byId.get(id))
                .filter(Boolean)
            return (
                <article key={trainer.id} className="trainer-card">
                <header>
                    <h3>{trainer.name}</h3>
                    <span className="trainer-badges">🏅 {trainer.badges ?? 0}</span>
                </header>

                {team.length === 0 ? (
                    <p className="trainer-none">Sem Pokémon registrados.</p>
                ) : (
                    <ul className="trainer-team">
                    {team.map((p, index) => (
                        <li
                        key={`${p.id}-${index}`}
                        title={p.types.map((t) => t.name).join(' / ')}
                        >
                        <img
                            src={getArtworkUrl(p.id)}
                            alt={p.name}
                            loading="lazy"
                            onError={(e) => handleImageError(e, getSpriteUrl(p.id))}
                        />
                        <span>{p.name}</span>
                        <div>
                            {p.types.map((t) => (
                            <TypeBadge key={t.id} name={t.name} />
                            ))}
                        </div>
                        </li>
                    ))}
                    </ul>
                )}
                </article>
            )
            })}
        </div>
        </div>
    )
    }
