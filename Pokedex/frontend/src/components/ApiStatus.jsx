import './ApiStatus.css'

/**
 * Mostra "Carregando..." ou a falha de conexão com a API (com botão de
 * tentar novamente). Não renderiza nada quando não há loading nem erro.
 *
 * Props:
 * - loading: boolean
 * - error: Error | null
 * - onRetry: callback opcional para recarregar
 */
export default function ApiStatus({ loading, error, onRetry }) {
  if (loading) {
    return <p className="api-status">Carregando...</p>
  }

  if (error) {
    return (
      <div className="api-status api-status-error" role="alert">
        <p>Não foi possível conectar à API</p>
        {error.message && error.message !== 'Não foi possível conectar à API' && (
          <small>{error.message}</small>
        )}
        {onRetry && (
          <button type="button" onClick={onRetry}>
            Tentar novamente
          </button>
        )}
      </div>
    )
  }

  return null
}
