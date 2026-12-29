import AuthForm from '../components/AuthForm'
import { login } from '../services/catalogService'

export default function LoginPage() {
  return (
    <AuthForm title="Entrar" description="Acesse sua conta para consultar os produtos."
      authenticate={login} passwordCompletion="current-password"
      prompt="Ainda não tem uma conta?" linkTo="/register" linkText="Criar conta" />
  )
}
