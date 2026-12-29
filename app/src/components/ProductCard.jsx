import './ProductCard.css'
import { currency } from '../utils/currency'

const categories = { MEDICATION: 'Medicamentos', SKINCARE: 'Cuidados com a pele', HYGIENE: 'Higiene' }
const images = import.meta.glob('../assets/medicamentos/*.{png,jpg,jpeg,webp,avif,gif,svg}', {
  eager: true,
  query: '?url',
  import: 'default',
})

export default function ProductCard({ product, onAdd }) {
  const imageUrl = images['../assets/medicamentos/' + product.image]
  return (
    <li className="product-card">
      <span className="category" data-category={product.category}>{categories[product.category] || 'Outros'}</span>
      <div className="product-image">
        {imageUrl && <img src={imageUrl} alt="" loading="lazy" />}
      </div>
      <h2>{product.name}</h2>
      <p>{product.description}</p>
      {product.activeIngredient && <small>Princípio ativo: {product.activeIngredient}</small>}
      <div className="product-actions">
        <strong>{currency.format(product.price)}</strong>
        <button type="button" aria-label={`Adicionar ${product.name} ao carrinho`} onClick={() => onAdd(product.id)}>+</button>
      </div>
    </li>
  )
}
