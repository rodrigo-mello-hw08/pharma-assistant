import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { useSession } from '../auth/SessionContext'
import './AuthForm.css'

export default function AuthForm({ title, description, authenticate, passwordCompletion, prompt, linkTo, linkText }) {
  const { signIn } = useSession()
  const request = useRef(null)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => () => request.current?.abort(), [])

  async function submit(event) {
    event.preventDefault()
    if (request.current) return
    const fields = new FormData(event.currentTarget)
    const login = fields.get('login')
    const password = fields.get('password')
    if (!login.trim() || !password.trim()) {
      setError('Preencha o usuário e a senha.')
      return
    }

    const controller = new AbortController()
    request.current = controller
    setError('')
    setPending(true)
    try {
      const account = await authenticate({ login, password }, controller.signal)
      if (!controller.signal.aborted) signIn(account)
    } catch (failure) {
      if (!controller.signal.aborted) setError(failure.message)
    } finally {
      request.current = null
      if (!controller.signal.aborted) setPending(false)
    }
  }

  return (
    <main className="container auth-layout">
      <title>{title + ' | Pharma Assistente'}</title>
      <aside className="cover">
        <div className="cover-art" aria-hidden="true"><span>✚</span></div>
        <div><p>Catálogo da farmácia</p><small>Medicamentos, cuidados com a pele e higiene.</small></div>
      </aside>
      <section className="auth-panel">
        <h1>{title}</h1>
        <p>{description}</p>
        <form onSubmit={submit}>
          <label htmlFor="login">Usuário</label>
          <input id="login" name="login" autoComplete="username" maxLength={255} required />
          <label htmlFor="password">Senha</label>
          <input id="password" name="password" type="password" autoComplete={passwordCompletion} maxLength={255} required />
          {error && <p role="alert">{error}</p>}
          <button disabled={pending}>{pending ? 'Aguarde…' : title}</button>
        </form>
        <p>{prompt} <Link to={linkTo}>{linkText}</Link></p>
      </section>
    </main>
  )
}
