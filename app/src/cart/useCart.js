import { useCallback, useEffect, useRef, useState } from 'react'
import { getCart, saveCart } from '../services/cartService'

export function useCart(userId) {
  const storageKey = 'pharma-assistant.cart.' + userId
  const [cart, setCart] = useState(null)
  const [pending, setPending] = useState(0)
  const [error, setError] = useState('')
  const session = useRef(null)

  // Reads and writes share a queue because PUT replaces every item in the cart.
  const enqueue = useCallback(operation => {
    const state = session.current
    if (!state) return
    const { signal } = state.controller
    state.queue = state.queue.then(async () => {
      if (signal.aborted) return
      setPending(count => count + 1)
      setError('')
      try {
        await operation(state, signal)
        if (!signal.aborted) setCart(state.cart)
      } catch (failure) {
        state.cart = null
        if (!signal.aborted) setError(failure.message)
      } finally {
        if (!signal.aborted) setPending(count => count - 1)
      }
    })
  }, [])

  const read = useCallback(async (state, signal) => {
    if (!state.id) return
    try {
      state.cart = await getCart(userId, state.id, signal)
    } catch (failure) {
      if (failure.status !== 404 || signal.aborted) throw failure
      sessionStorage.removeItem(storageKey)
      state.id = null
      state.cart = null
    }
  }, [userId, storageKey])

  useEffect(() => {
    if (!userId) return
    const controller = new AbortController()
    const id = sessionStorage.getItem(storageKey)
    session.current = { controller, id, cart: null, queue: Promise.resolve() }
    if (id) enqueue(read)
    return () => {
      controller.abort()
      session.current = null
    }
  }, [userId, storageKey, enqueue, read])

  function addProduct(productId) {
    enqueue(async (state, signal) => {
      if (state.id && !state.cart) await read(state, signal)
      const ids = state.cart?.products.map(product => product.id) ?? []
      const updated = await saveCart(userId, state.id, [...ids, productId], signal)
      if (signal.aborted) return
      state.cart = updated
      state.id = updated.id
      sessionStorage.setItem(storageKey, String(updated.id))
    })
  }

  function removeProduct(productId) {
    enqueue(async (state, signal) => {
      if (!state.cart) await read(state, signal)
      if (!state.cart) return

      const ids = state.cart.products.map(product => product.id)
      const index = ids.indexOf(productId)
      if (index < 0) return
      ids.splice(index, 1)
      state.cart = await saveCart(userId, state.id, ids, signal)
    })
  }

  return { cart, error, loading: pending > 0, addProduct, removeProduct, refresh: () => enqueue(read) }
}
