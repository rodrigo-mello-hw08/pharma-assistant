import { requestJson } from './httpClient'

const baseUrl = '/api/catalog'

function submitCredentials(path, credentials, signal) {
  return requestJson(baseUrl + path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(credentials),
    signal,
  })
}

export function login(credentials, signal) {
  return submitCredentials('/login', credentials, signal)
}

export function register(credentials, signal) {
  return submitCredentials('/register', credentials, signal)
}

export function listProducts(userId, signal, name = '', category = '') {
  const params = new URLSearchParams()
  const term = name.trim()
  if (term.length >= 3) params.set('name', term)
  if (category) params.set('category', category)
  const query = params.size ? '?' + params.toString() : ''
  return requestJson(baseUrl + '/products/search' + query, { headers: { 'X-User-Id': String(userId) }, signal })
}
