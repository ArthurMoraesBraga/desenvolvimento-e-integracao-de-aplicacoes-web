// Cliente HTTP da API Spring Boot da Pokédex.
// A URL base vem de VITE_API_URL (ver .env.example).

const BASE_URL = (
  import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
).replace(/\/+$/, '')

export const CONNECTION_ERROR = 'Não foi possível conectar à API'

/** Erro lançado quando a API responde com status fora de 2xx (ou não responde). */
export class ApiError extends Error {
  constructor(message, status = 0) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function request(path, { method = 'GET', body } = {}) {
  const headers = { Accept: 'application/json' }
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  let response
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    // fetch só rejeita em falha de rede (API fora do ar, CORS, URL errada).
    throw new ApiError(CONNECTION_ERROR)
  }

  if (!response.ok) {
    // A API devolve erros no formato { status, error, message }.
    let message = `Erro ${response.status} ao chamar a API`
    try {
      const data = await response.json()
      if (data?.message) message = data.message
    } catch {
      // corpo vazio ou não-JSON: mantém a mensagem genérica
    }
    throw new ApiError(message, response.status)
  }

  if (response.status === 204) return null
  const text = await response.text()
  return text ? JSON.parse(text) : null
}

const id = (value) => encodeURIComponent(value)

export const getPokemons = () => request('/pokemons')
export const getPokemon = (pokemonId) => request(`/pokemons/${id(pokemonId)}`)
export const createPokemon = (data) =>
  request('/pokemons', { method: 'POST', body: data })
export const updatePokemon = (pokemonId, data) =>
  request(`/pokemons/${id(pokemonId)}`, { method: 'PUT', body: data })
export const deletePokemon = (pokemonId) =>
  request(`/pokemons/${id(pokemonId)}`, { method: 'DELETE' })

export const getTypes = () => request('/types')

export const getTrainers = () => request('/trainers')
export const getTrainerPokemons = (trainerId) =>
  request(`/trainers/${id(trainerId)}/pokemons`)
