import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './auth/ProtectedRoute.jsx'
import Layout from './components/Layout.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Dashboard from './pages/Dashboard.jsx'
import Expenses from './pages/Expenses.jsx'
import Categories from './pages/Categories.jsx'
import Budgets from './pages/Budgets.jsx'
import Admin from './pages/Admin.jsx'
import Bills from './pages/Bills.jsx'
import BillDetail from './pages/BillDetail.jsx'
import Assistant from './pages/Assistant.jsx'

export default function App() {
    return (
        <Routes>
            {/* Public pages */}
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />

            {/* Everything inside needs a login and shows the top bar */}
            <Route
                element={
                    <ProtectedRoute>
                        <Layout />
                    </ProtectedRoute>
                }
            >
                <Route path="/" element={<Dashboard />} />
                <Route path="/expenses" element={<Expenses />} />
                <Route path="/categories" element={<Categories />} />
                <Route path="/budgets" element={<Budgets />} />
                <Route path="/bills" element={<Bills />} />
                <Route path="/bills/:id" element={<BillDetail />} />
                <Route path="/assistant" element={<Assistant />} />

                <Route
                    path="/admin"
                    element={
                        <ProtectedRoute adminOnly>
                            <Admin />
                        </ProtectedRoute>
                    }
                />
            </Route>

            {/* Any unknown address: go to the dashboard */}
            <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
    )
}