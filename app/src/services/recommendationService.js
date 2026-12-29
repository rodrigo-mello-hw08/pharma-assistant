import { requestJson } from './httpClient'

export function recommendCart(userId, cartId, products, signal) {
  return requestJson('/api/recommendation/recommendation/cart', {
    method: 'POST',
    headers: { 'X-User-Id': String(userId), 'Content-Type': 'application/json' },
    body: JSON.stringify({ cartId, products }),
    signal,
  })
}
