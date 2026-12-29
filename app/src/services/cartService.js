import { requestJson } from './httpClient'

const baseUrl = '/api/catalog/cart'

export function getCart(userId, cartId, signal) {
  return requestJson(`${baseUrl}/${cartId}`, { headers: { 'X-User-Id': String(userId) }, signal })
}

export function saveCart(userId, cartId, productIds, signal) {
  return requestJson(cartId ? `${baseUrl}/${cartId}` : baseUrl, {
    method: cartId ? 'PUT' : 'POST',
    headers: { 'X-User-Id': String(userId), 'Content-Type': 'application/json' },
    body: JSON.stringify({ productIds }),
    signal,
  })
}
