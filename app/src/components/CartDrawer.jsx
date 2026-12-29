import { useEffect, useRef, useState } from 'react'
import { currency } from '../utils/currency'
import { recommendCart } from '../services/recommendationService'
import './CartDrawer.css'

const labels = {
  COMPLEMENTARY: 'Complementar',
  ALTERNATIVE: 'Alternativa',
  COST_BENEFIT: 'Custo-benefício',
  SAFETY_ALERT: 'Alerta de segurança',
}

function groupProducts(products) {
  const items = new Map()
  for (const product of products) {
    const item = items.get(product.id)
    if (item) item.quantity += 1
    else items.set(product.id, { product, quantity: 1 })
  }
  return Array.from(items.values())
}

export default function CartDrawer({ userId, cart, loading, error, onClose, onRetry, onRemove, triggerRef }) {
  const panel = useRef(null)
  const pending = useRef(null)
  const [result, setResult] = useState(null)
  const ids = [...new Set(cart?.products.map(product => product.id))].sort((a, b) => a - b)
  const composition = JSON.stringify([userId, cart?.id, ids])
  if (result && result.composition !== composition) {
    const keepConflict = result.conflict && result.userId === userId && result.cartId === cart?.id
    setResult(keepConflict ? { ...result, composition } : null)
  }
  const current = result?.composition === composition ? result : null

  useEffect(() => () => pending.current?.abort(), [composition])

  async function suggest() {
    pending.current?.abort()
    const controller = new AbortController()
    pending.current = controller
    setResult({ composition, loading: true })
    try {
      const suggestion = await recommendCart(userId, cart.id, ids, controller.signal)
      if (!controller.signal.aborted) setResult({ composition, suggestion })
    } catch (failure) {
      if (controller.signal.aborted) return
      if (failure.status === 409) onRetry()
      setResult({ composition, userId, cartId: cart.id, conflict: failure.status === 409, error: failure.status === 409
        ? 'O carrinho mudou. Solicite uma nova sugestão.' : failure.message })
    }
  }

  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key !== 'Escape' || event.defaultPrevented) return
      if (panel.current?.contains(document.activeElement)) triggerRef.current?.focus()
      onClose()
    }
    document.addEventListener('keydown', handleKeyDown)
    return () => document.removeEventListener('keydown', handleKeyDown)
  }, [onClose, triggerRef])

  return (
    <aside ref={panel} id="cart-panel" className="cart-drawer" aria-labelledby="cart-title">
      <div className="cart-panel">
        <div className="cart-heading">
          <h2 id="cart-title">Seu carrinho</h2>
          <div className="cart-heading-actions">
            <button type="button" onClick={suggest} disabled={!userId || !ids.length || loading || !!error || current?.loading}>Sugerir</button>
            <button type="button" onClick={() => { triggerRef.current?.focus(); onClose() }}>Fechar</button>
          </div>
        </div>
        <div className="cart-content" aria-busy={loading}>
          {error && <div role="alert"><p>{error}</p><button onClick={onRetry}>Tentar novamente</button></div>}
          {loading && <p role="status">Atualizando carrinho…</p>}
          {cart?.products.length > 0 ? (
            <ul>{groupProducts(cart.products).map(({ product, quantity }) => (
              <li key={product.id}>
                <div className="cart-item-details">
                  <strong>{product.name}</strong>
                  <span>{quantity} × {currency.format(product.price)}</span>
                </div>
                <button type="button" disabled={loading || !!error} onClick={() => onRemove(product.id)}
                  aria-label={`Remover 1 unidade de ${product.name}`}>Remover 1 unidade</button>
              </li>
            ))}</ul>
          ) : !loading && !error && <p>Seu carrinho está vazio.</p>}
          <div aria-live="polite">
            {current?.loading && <p>Buscando sugestão…</p>}
            {current?.error && <p role="alert">{current.error}</p>}
            {current?.suggestion === null && <p>Nenhuma sugestão para este carrinho.</p>}
            {current?.suggestion && <ul className="cart-suggestion"><li>
              <strong>{labels[current.suggestion.type]}</strong> {current.suggestion.message}
            </li></ul>}
          </div>
        </div>
        {(cart || (!error && !loading)) && <footer className="cart-total">
          <span>Total do carrinho</span><strong>{currency.format(cart?.total ?? 0)}</strong>
        </footer>}
      </div>
    </aside>
  )
}
