import { useEffect, useState } from 'react'
import { STAT_LABELS } from '../utils/pokemon.js'
import './PokemonModal.css'
import './PokemonForm.css'

const STAT_KEYS = Object.keys(STAT_LABELS)
const MIN_STAT = 1
const MAX_STAT_VALUE = 255

function initialState(pokemon) {
  return {
    name: pokemon?.name ?? '',
    stats: Object.fromEntries(
      STAT_KEYS.map((key) => [key, String(pokemon?.stats?.[key] ?? '')])
    ),
    primaryTypeId: String(pokemon?.types?.[0]?.id ?? ''),
    secondaryTypeId: String(pokemon?.types?.[1]?.id ?? ''),
  }
}

function validate(form) {
  if (!form.name.trim()) return 'Informe o nome do Pokémon.'
  for (const key of STAT_KEYS) {
    const value = Number(form.stats[key])
    if (
      form.stats[key] === '' ||
      !Number.isInteger(value) ||
      value < MIN_STAT ||
      value > MAX_STAT_VALUE
    ) {
      return `${STAT_LABELS[key]} deve ser um número inteiro de ${MIN_STAT} a ${MAX_STAT_VALUE}.`
    }
  }
  if (!form.primaryTypeId) return 'Escolha o tipo principal.'
  if (form.secondaryTypeId && form.secondaryTypeId === form.primaryTypeId) {
    return 'O tipo secundário deve ser diferente do principal.'
  }
  return null
}

/**
 * Modal com o formulário de cadastro/edição de Pokémon.
 *
 * Props:
 * - pokemon: Pokémon a editar (null/undefined => cadastro de um novo)
 * - types: tipos disponíveis (vindos de /api/types)
 * - onSubmit: async (data) => void; se lançar erro, a mensagem é exibida
 * - onClose: fecha o modal
 */
function PokemonForm({ pokemon, types, onSubmit, onClose }) {
  const isEdit = Boolean(pokemon)
  const [form, setForm] = useState(() => initialState(pokemon))
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape' && !saving) onClose()
    }
    document.addEventListener('keydown', handleKeyDown)
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', handleKeyDown)
      document.body.style.overflow = ''
    }
  }, [onClose, saving])

  const setField = (field, value) => setForm((f) => ({ ...f, [field]: value }))
  const setStat = (key, value) =>
    setForm((f) => ({ ...f, stats: { ...f.stats, [key]: value } }))

  async function handleSubmit(event) {
    event.preventDefault()
    const problem = validate(form)
    if (problem) {
      setError(problem)
      return
    }

    const typeById = new Map(types.map((t) => [String(t.id), t]))
    const selectedTypes = [form.primaryTypeId, form.secondaryTypeId]
      .filter(Boolean)
      .map((id) => typeById.get(id))
      .filter(Boolean)
      .map((t) => ({ id: t.id, name: t.name }))

    const data = {
      ...(isEdit ? { id: pokemon.id } : {}),
      name: form.name.trim(),
      stats: Object.fromEntries(
        STAT_KEYS.map((key) => [key, Number(form.stats[key])])
      ),
      types: selectedTypes,
    }

    setSaving(true)
    setError(null)
    try {
      await onSubmit(data)
    } catch (err) {
      setError(err.message)
      setSaving(false)
    }
  }

  return (
    <div
      className="modal-overlay"
      role="dialog"
      aria-modal="true"
      aria-label={isEdit ? `Editar ${pokemon.name}` : 'Novo Pokémon'}
      onClick={() => !saving && onClose()}
    >
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <button
          type="button"
          className="modal-close"
          aria-label="Fechar"
          onClick={onClose}
          disabled={saving}
        >
          ×
        </button>

        <form className="pokemon-form" onSubmit={handleSubmit} noValidate>
          <h2>{isEdit ? `✏️ Editar ${pokemon.name}` : '➕ Novo Pokémon'}</h2>

          <label className="form-field">
            <span>Nome</span>
            <input
              type="text"
              value={form.name}
              onChange={(e) => setField('name', e.target.value)}
              maxLength={40}
              required
              autoFocus
            />
          </label>

          <fieldset className="form-stats">
            <legend>Estatísticas base (1 a 255)</legend>
            {STAT_KEYS.map((key) => (
              <label className="form-field" key={key}>
                <span>{STAT_LABELS[key]}</span>
                <input
                  type="number"
                  min={MIN_STAT}
                  max={MAX_STAT_VALUE}
                  step={1}
                  value={form.stats[key]}
                  onChange={(e) => setStat(key, e.target.value)}
                  required
                />
              </label>
            ))}
          </fieldset>

          <div className="form-types">
            <label className="form-field">
              <span>Tipo principal</span>
              <select
                value={form.primaryTypeId}
                onChange={(e) => {
                  const value = e.target.value
                  setForm((f) => ({
                    ...f,
                    primaryTypeId: value,
                    // evita tipo secundário igual ao principal
                    secondaryTypeId:
                      f.secondaryTypeId === value ? '' : f.secondaryTypeId,
                  }))
                }}
                required
              >
                <option value="">Selecione...</option>
                {types.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.name}
                  </option>
                ))}
              </select>
            </label>

            <label className="form-field">
              <span>Tipo secundário</span>
              <select
                value={form.secondaryTypeId}
                onChange={(e) => setField('secondaryTypeId', e.target.value)}
              >
                <option value="">Nenhum</option>
                {types
                  .filter((t) => String(t.id) !== form.primaryTypeId)
                  .map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.name}
                    </option>
                  ))}
              </select>
            </label>
          </div>

          {error && (
            <p className="form-error" role="alert">
              {error}
            </p>
          )}

          <div className="form-actions">
            <button
              type="button"
              className="form-btn secondary"
              onClick={onClose}
              disabled={saving}
            >
              Cancelar
            </button>
            <button type="submit" className="form-btn primary" disabled={saving}>
              {saving ? 'Salvando...' : 'Salvar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default PokemonForm
