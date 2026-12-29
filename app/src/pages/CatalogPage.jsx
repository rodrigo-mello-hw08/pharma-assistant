import { Button } from '@ui5/webcomponents-react/Button'
import { Icon } from '@ui5/webcomponents-react/Icon'
import '@ui5/webcomponents-icons/dist/search.js'
import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router'
import { listProducts } from '../services/catalogService'
import ProductCard from '../components/ProductCard'
import './CatalogPage.css'

const pageSize = 21

export default function CatalogPage({ userId }) {
  const { addProduct } = useOutletContext()
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(1)
  const [result, setResult] = useState(null)
  const [attempt, setAttempt] = useState(0)
  const trimmedQuery = query.trim()
  const term = trimmedQuery.length >= 3 ? trimmedQuery : ''
  const current = result?.term === term ? result : null
  const products = current?.products
  const pageCount = Math.ceil((products?.length ?? 0) / pageSize)

  useEffect(() => {
    const controller = new AbortController()
    async function load() {
      try {
        const items = await listProducts(userId, controller.signal, term)
        if (!controller.signal.aborted) setResult({ term, products: items })
      } catch (failure) {
        if (!controller.signal.aborted) setResult({ term, error: failure.message })
      }
    }
    const timer = term ? setTimeout(load, 250) : undefined
    if (!term) load()
    return () => {
      clearTimeout(timer)
      controller.abort()
    }
  }, [userId, term, attempt])

  function retry() {
    setResult(null)
    setAttempt(attempt + 1)
  }

  return <main className="container catalog">
    <title>Catálogo | Pharma Assistente</title>
    <div className="catalog-title"><h1>Catálogo de produtos</h1>
      {products && <span>{products.length} {products.length === 1 ? 'produto' : 'produtos'}</span>}
    </div>
    <label className="catalog-search">
      <Icon name="search" aria-hidden="true" />
      <input type="search" aria-label="Buscar produtos" placeholder="Buscar produtos" value={query}
        onChange={event => { setQuery(event.target.value); setPage(1) }} />
    </label>
    {current?.error ? <div role="alert"><p>{current.error}</p><Button onClick={retry}>Tentar novamente</Button></div>
      : !products ? <p role="status">Carregando produtos…</p>
      : products.length === 0 ? <p role="status">{term ? 'Nenhum produto encontrado.' : 'Nenhum produto disponível.'}</p>
      : <ul className="products">{products.slice((page - 1) * pageSize, page * pageSize).map(product => (
        <ProductCard key={product.id} product={product} onAdd={addProduct} />
      ))}</ul>}
    {pageCount > 1 && <nav className="catalog-pagination" aria-label="Paginação de produtos">
      <Button disabled={page === 1} onClick={() => setPage(page - 1)}>Anterior</Button>
      <span aria-live="polite">Página {page} de {pageCount}</span>
      <Button disabled={page === pageCount} onClick={() => setPage(page + 1)}>Próxima</Button>
    </nav>}
  </main>
}
