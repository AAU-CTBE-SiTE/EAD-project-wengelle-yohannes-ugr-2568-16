import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

export default function Register() {
    const { register } = useAuth()
    const navigate = useNavigate()

    const [form, setForm] = useState({ name: '', email: '', password: '' })
    const [error, setError] = useState('')
    const [fieldErrors, setFieldErrors] = useState({})
    const [loading, setLoading] = useState(false)

    const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const submit = async (e) => {
        e.preventDefault()
        setError('')
        setFieldErrors({})
        setLoading(true)
        try {
            await register(form.name, form.email, form.password)
            navigate('/', { replace: true })   // registered = logged in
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
                <h2>Create an account</h2>

                {error && <p className="error">{error}</p>}

                <label>
                    Name
                    <input name="name" value={form.name} onChange={change} required />
                    {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
                </label>

                <label>
                    Email
                    <input name="email" type="email" value={form.email} onChange={change} required />
                    {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
                </label>

                <label>
                    Password
                    <input name="password" type="password" value={form.password} onChange={change}
                           minLength={8} required />
                    {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
                </label>

                <button type="submit" className="primary" disabled={loading}>
                    {loading ? 'Creating account…' : 'Register'}
                </button>

                <p className="muted">
                    Already have an account? <Link to="/login">Log in</Link>
                </p>
            </form>
        </div>
    )
}