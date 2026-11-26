	import {
	getArtworkUrl,
	getSpriteUrl,
	handleImageError,
	} from '../utils/pokemon.js'
	import './PokemonCard.css'

	const STATS = [
	['hp', 'HP'],
	['attack', 'ATK'],
	['defense', 'DEF'],
	['specialAttack', 'SP.ATK'],
	['specialDefense', 'SP.DEF'],
	['speed', 'SPD'],
	]

	export function TypeBadge({ name }) {
	return (
		<span className={`type-badge type-${name.toLowerCase()}`}>{name}</span>
	)
	}

	export default function PokemonCard({
	pokemon,
	onSelect,
	isFavorite = false,
	onToggleFavorite,
	}) {
	const mainType = pokemon.types[0]?.name.toLowerCase() ?? 'normal'

	return (
		<article
		className={`pokemon-card type-${mainType}`}
		onClick={() => onSelect(pokemon)}
		tabIndex={0}
		onKeyDown={(e) => e.key === 'Enter' && onSelect(pokemon)}
		>
		<span className="pokemon-card-id">
			#{String(pokemon.id).padStart(3, '0')}
		</span>

		{onToggleFavorite && (
			<button
			type="button"
			className={`fav-btn ${isFavorite ? 'is-fav' : ''}`}
			aria-label={
				isFavorite ? 'Remover dos favoritos' : 'Adicionar aos favoritos'
			}
			aria-pressed={isFavorite}
			onClick={(e) => {
				e.stopPropagation()
				onToggleFavorite(pokemon)
			}}
			>
			{isFavorite ? '❤️' : '🤍'}
			</button>
		)}

		<img
			src={getArtworkUrl(pokemon.id)}
			alt={pokemon.name}
			loading="lazy"
			onError={(e) => handleImageError(e, getSpriteUrl(pokemon.id))}
		/>

		<h3>{pokemon.name}</h3>

		<div className="pokemon-card-types">
			{pokemon.types.map((t) => (
			<TypeBadge key={t.id} name={t.name} />
			))}
		</div>

		<dl className="pokemon-card-stats">
			{STATS.map(([key, label]) => (
			<div key={key}>
				<dt>{label}</dt>
				<dd>{pokemon.stats[key]}</dd>
			</div>
			))}
		</dl>
		</article>
	)
	}
