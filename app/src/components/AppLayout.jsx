import { Button } from '@ui5/webcomponents-react/Button'
import '@ui5/webcomponents-icons/dist/cart.js'
import { useRef, useState } from 'react'
import { Outlet } from 'react-router'
import { useSession } from '../auth/SessionContext'
import { useCart } from '../cart/useCart'
import CartDrawer from './CartDrawer'
import './AppLayout.css'

export default function AppLayout() {
  const { user, signOut } = useSession()
  const { cart, error, loading, refresh, addProduct, removeProduct } = useCart(user?.id)
  const [open, setOpen] = useState(false)
  const cartButton = useRef(null)
  const count = cart?.products.length ?? 0

  function toggleCart() {
    if (!open) refresh()
    setOpen(!open)
  }
  return (
    <>
      <header className="app-header">
        <div className="container bar">
          <div className="brand"><span aria-hidden="true">✚</span>Pharma Assistente</div>
          {user && <div className="account">
            <span>{user.login}</span>
            <Button ref={cartButton} icon="cart" aria-expanded={open} aria-controls={open ? 'cart-panel' : undefined}
              accessibleName={`${open ? 'Fechar' : 'Abrir'} carrinho, ${count} unidades`} onClick={toggleCart}>{count}</Button>
            <Button onClick={signOut}>Sair</Button>
          </div>}
        </div>
      </header>
      {error && !open && <p className="container" role="alert">{error}</p>}
      <div className={open ? 'layout-with-cart' : undefined}>
        {open && <CartDrawer userId={user?.id} cart={cart} loading={loading} error={error} onClose={() => setOpen(false)}
          triggerRef={cartButton} onRetry={refresh} onRemove={removeProduct} />}
        <div className="page-content"><Outlet context={{ addProduct }} /></div>
      </div>
    </>
  )
}
