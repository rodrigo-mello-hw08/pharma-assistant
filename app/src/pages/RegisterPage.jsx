import AuthForm from '../components/AuthForm'
import { register } from '../services/catalogService'

export default function RegisterPage() {
  return (
    <AuthForm title="Criar conta" description="Cadastre seu usuário para acessar o catálogo."
      authenticate={register} passwordCompletion="new-password"
      prompt="Já tem uma conta?" linkTo="/login" linkText="Entrar" />
  )
}
