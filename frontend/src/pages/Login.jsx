import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

export default function Login() {
    const { login } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()

    const [form, setForm] = useState({ email: '', password: '' })
    const [error, setError] = useState('')
    const [fieldErrors, setFieldErrors] = useState({})
    const [loading, setLoading] = useState(false)

    const expired = location.state?.expired
    const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const submit = async (e) => {
        e.preventDefault()
        setError('')
        setFieldErrors({})
        setLoading(true)
        try {
            await login(form.email, form.password)
            // Go back to the page they wanted, or the dashboard
            navigate(location.state?.from?.pathname || '/', { replace: true })
        } catch (err) {
            setError(err.message)
            setFieldErrors(err.fieldErrors || {})
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">
            <form className="auth-card" onSubmit={submit}>
                <h1>Expense Tracker</h1>
                <h2>Log in</h2>

                {expired && !error && (
                    <p className="info">Your session has expired. Please log in again.</p>
                )}
                {error && <p className="error">{error}</p>}

                <label>
                    Email
                    <input name="email" type="email" value={form.email} onChange={change} required />
                    {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
                </label>

                <label>
                    Password
                    <input name="password" type="password" value={form.password} onChange={change} required />
                    {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
                </label>

                <button type="submit" className="primary" disabled={loading}>
                    {loading ? 'Logging in…' : 'Log in'}
                </button>

                <p className="muted">
                    No account? <Link to="/register">Register</Link>
                </p>
            </form>
        </div>
    )
}