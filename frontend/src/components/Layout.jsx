import { NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

export default function Layout() {
    const { user, isAdmin, logout } = useAuth()

    const linkClass = ({ isActive }) => (isActive ? 'tab active' : 'tab')

    return (
        <div className="app">
            <header className="topbar">
                <h1>Expense Tracker</h1>

                <nav>
                    <NavLink to="/" end className={linkClass}>Dashboard</NavLink>
                    <NavLink to="/expenses" className={linkClass}>Expenses</NavLink>
                    <NavLink to="/categories" className={linkClass}>Categories</NavLink>
                    <NavLink to="/budgets" className={linkClass}>Budgets</NavLink>
                    <NavLink to="/bills" className={linkClass}>Bills</NavLink>
                    <NavLink to="/assistant" className={linkClass}>Assistant</NavLink>
                    {/* Only admins see this link */}
                    {isAdmin && <NavLink to="/admin" className={linkClass}>Admin</NavLink>}
                </nav>

                <div className="user-box">
                    <span>{user?.name}</span>
                    <span className={isAdmin ? 'badge admin' : 'badge'}>{user?.role}</span>
                    <button onClick={logout}>Log out</button>
                </div>
            </header>

            <main>
                {/* The current page is shown here */}
                <Outlet />
            </main>
        </div>
    )
}