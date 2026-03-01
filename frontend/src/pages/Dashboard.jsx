import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'
import './Dashboard.css'

export default function Dashboard() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="dashboard">
      <header className="dashboard-header">
        <h1>Dashboard</h1>
        <button type="button" className="dashboard-logout" onClick={handleLogout}>
          Log out
        </button>
      </header>
      <main className="dashboard-main">
        <div className="dashboard-card">
          <h2>Welcome, {user?.name || user?.email || 'User'}!</h2>
          <p className="dashboard-email">{user?.email}</p>
          <p className="dashboard-id">User ID: {user?.userId ?? user?.id}</p>
        </div>
      </main>
    </div>
  )
}
