import { Navigate, Outlet, Route, Routes } from 'react-router'
import { useSession } from '../auth/SessionContext'
import AppLayout from '../components/AppLayout'
import CatalogPage from '../pages/CatalogPage'
import LoginPage from '../pages/LoginPage'
import RegisterPage from '../pages/RegisterPage'

export default function AppRoutes() {
  const { user } = useSession()
  return (
    <Routes>
      <Route element={<AppLayout key={user?.id ?? 'guest'} />}>
        <Route index element={user ? <CatalogPage userId={user.id} /> : <Navigate to="/login" replace />} />
        <Route element={user ? <Navigate to="/" replace /> : <Outlet />}>
          <Route path="login" element={<LoginPage />} />
          <Route path="register" element={<RegisterPage />} />
        </Route>
        <Route path="*" element={<Navigate to={user ? '/' : '/login'} replace />} />
      </Route>
    </Routes>
  )
}
