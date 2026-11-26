    import { useEffect, useMemo, useState } from 'react'
    import SearchBar from '../components/SearchBar'
    import Filters from '../components/Filters'
    import PokemonList from '../components/PokemonList'
    import PokemonDetails from '../components/PokemonModal'
    import PokemonForm from '../components/PokemonForm'
    import ApiStatus from '../components/ApiStatus'
    import './Home.css'

    export default function Home({ favorites, pokedex }) {
    const { pokemon, loading, error, reload, create, update, remove } = pokedex
    const [search, setSearch] = useState('')
    const [type, setType] = useState('all')
    const [selected, setSelected] = useState(null)
    // null = fechado; { pokemon: null } = novo; { pokemon } = edição
    const [formState, setFormState] = useState(null)
    const [message, setMessage] = useState(null)

    // "Typeless" não é usado por nenhum Pokémon: fica fora do filtro e do form.
    const types = useMemo(
        () => pokedex.types.filter((t) => t.name !== 'Typeless'),
        [pokedex.types]
    )

    const filtered = useMemo(() => {
        const term = search.trim().toLowerCase().replace('#', '')

        return pokemon.filter((p) => {
        const matchesType =
            type === 'all' || p.types.some((t) => t.name === type)
        const matchesSearch =
            term === '' ||
            p.name.toLowerCase().includes(term) ||
            String(p.id).includes(term)
        return matchesType && matchesSearch
        })
    }, [pokemon, search, type])

    // Esconde a mensagem de sucesso/erro depois de alguns segundos.
    useEffect(() => {
        if (!message) return
        const timer = setTimeout(() => setMessage(null), 4000)
        return () => clearTimeout(timer)
    }, [message])

    const pickRandom = () => {
        const list = filtered.length ? filtered : pokemon
        if (list.length === 0) return
        setSelected(list[Math.floor(Math.random() * list.length)])
    }

    const openEdit = (p) => {
        setSelected(null)
        setFormState({ pokemon: p })
    }

    const handleSubmit = async (data) => {
        const editing = formState?.pokemon
        // Erros sobem para o PokemonForm, que mostra a mensagem da API.
        const saved = editing ? await update(editing.id, data) : await create(data)
        setFormState(null)
        const name = saved?.name ?? data.name
        setMessage({
        kind: 'success',
        text: editing
            ? `${name} atualizado com sucesso.`
            : `${name} cadastrado com sucesso.`,
        })
    }

    const handleDelete = async (p) => {
        if (!window.confirm(`Excluir ${p.name}? Esta ação não pode ser desfeita.`)) {
        return
        }
        try {
        await remove(p.id)
        setSelected(null)
        // Tira dos favoritos do Supabase um Pokémon que não existe mais.
        if (favorites?.isFavorite(p.id)) favorites.toggleFavorite(p)
        setMessage({ kind: 'success', text: `${p.name} excluído com sucesso.` })
        } catch (err) {
        setMessage({ kind: 'error', text: err.message })
        }
    }

    if (loading || error) {
        return (
        <div className="home">
            <ApiStatus loading={loading} error={error} onRetry={reload} />
        </div>
        )
    }

    return (
        <div className="home">
        <div className="home-toolbar">
            <SearchBar value={search} onChange={setSearch} />
            <button className="random-btn" onClick={pickRandom}>
            🎲 Aleatório
            </button>
            <button
            type="button"
            className="new-pokemon-btn"
            onClick={() => setFormState({ pokemon: null })}
            >
            ➕ Novo Pokémon
            </button>
        </div>

        {message && (
            <p
            className={`home-message ${message.kind}`}
            role={message.kind === 'error' ? 'alert' : 'status'}
            >
            {message.text}
            </p>
        )}

        <Filters types={types} selected={type} onSelect={setType} />

        <p className="home-count">
            {filtered.length} de {pokemon.length} Pokémon
        </p>

        <PokemonList
            pokemon={filtered}
            onSelect={setSelected}
            isFavorite={favorites?.isFavorite}
            onToggleFavorite={favorites?.toggleFavorite}
        />

        {selected && (
            <PokemonDetails
            pokemon={selected}
            allPokemon={pokemon}
            onClose={() => setSelected(null)}
            onSelect={setSelected}
            onEdit={openEdit}
            onDelete={handleDelete}
            />
        )}

        {formState && (
            <PokemonForm
            pokemon={formState.pokemon}
            types={types}
            onSubmit={handleSubmit}
            onClose={() => setFormState(null)}
            />
        )}
        </div>
    )
    }
