import { useEffect, useState } from 'react'

import { SessionContext } from './SessionContext'
const sessionKey = 'pharma-assistant.user'

function readUser() {
  try {
    const user = JSON.parse(sessionStorage.getItem(sessionKey))
    if (Number.isSafeInteger(user?.id) && user.id > 0 && typeof user.login === 'string') return user
  } catch {
    // A missing or malformed session opens the login page.
  }
  return null
}

export function SessionProvider({ children }) {
  const [user, setUser] = useState(readUser)

  useEffect(() => {
    function restore(event) {
      if (event.persisted) setUser(readUser())
    }
    window.addEventListener('pageshow', restore)
    return () => window.removeEventListener('pageshow', restore)
  }, [])

  function signIn({ id, login }) {
    const account = { id, login }
    sessionStorage.setItem(sessionKey, JSON.stringify(account))
    setUser(account)
  }

  function signOut() {
    sessionStorage.removeItem(sessionKey)
    setUser(null)
  }

  return <SessionContext.Provider value={{ user, signIn, signOut }}>{children}</SessionContext.Provider>
}
