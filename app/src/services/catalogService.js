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

export function listProducts(userId, signal, searchTerm = '') {
  const path = searchTerm ? '/products/search/' + encodeURIComponent(searchTerm) : '/products'
  return requestJson(baseUrl + path, { headers: { 'X-User-Id': String(userId) }, signal })
}
