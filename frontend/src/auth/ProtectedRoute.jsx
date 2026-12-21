import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext.jsx'

export default function ProtectedRoute({ children, adminOnly = false }) {
    const { user, isAdmin } = useAuth()
    const location = useLocation()

    // Not logged in: go to login, and remember where they wanted to go
    if (!user) {
        return <Navigate to="/login" replace state={{ from: location }} />
    }

    // Logged in but not an admin: back to the dashboard
    if (adminOnly && !isAdmin) {
        return <Navigate to="/" replace />
    }

    return children
}