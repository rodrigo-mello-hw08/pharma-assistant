import { useEffect, useRef } from 'react'
import { currency } from '../utils/currency'
import './CartDrawer.css'

function groupProducts(products) {
  const items = new Map()
  for (const product of products) {
    const item = items.get(product.id)
    if (item) item.quantity += 1
    else items.set(product.id, { product, quantity: 1 })
  }
  return Array.from(items.values())
}

export default function CartDrawer({ cart, loading, error, onClose, onRetry, triggerRef }) {
  const panel = useRef(null)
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
          <button type="button" onClick={() => { triggerRef.current?.focus(); onClose() }}>Fechar</button>
        </div>
        <div className="cart-content" aria-busy={loading}>
          {error && <div role="alert"><p>{error}</p><button onClick={onRetry}>Tentar novamente</button></div>}
          {loading && <p role="status">Atualizando carrinho…</p>}
          {cart?.products.length > 0 ? (
            <ul>{groupProducts(cart.products).map(({ product, quantity }) => (
              <li key={product.id}>
                <strong>{product.name}</strong>
                <span>{quantity} × {currency.format(product.price)}</span>
              </li>
            ))}</ul>
          ) : !loading && !error && <p>Seu carrinho está vazio.</p>}
        </div>
        {(cart || (!error && !loading)) && <footer className="cart-total">
          <span>Total do carrinho</span><strong>{currency.format(cart?.total ?? 0)}</strong>
        </footer>}
      </div>
    </aside>
  )
}
