import { useEffect, useState } from 'react'
import { adminUserApi } from '../api.js'
import { useAuth } from '../auth/AuthContext.jsx'
import ErrorMessage from './ErrorMessage.jsx'

export default function AdminUsers() {
    const { user: me } = useAuth()
    const [users, setUsers] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)

    const load = () =>
        adminUserApi
            .getAll()
            .then(setUsers)
            .catch(setError)
            .finally(() => setLoading(false))

    useEffect(() => {
        load()
    }, [])

    const run = async (action) => {
        setError(null)
        try {
            await action()
            load()
        } catch (err) {
            setError(err)
        }
    }

    const toggleActive = (u) => {
        const verb = u.active ? 'Deactivate' : 'Reactivate'
        if (!confirm(`${verb} ${u.name}?`)) return
        run(() => adminUserApi.setActive(u.id, !u.active))
    }

    const toggleRole = (u) => {
        const newRole = u.role === 'ADMIN' ? 'USER' : 'ADMIN'
        if (!confirm(`Make ${u.name} ${newRole}?`)) return
        run(() => adminUserApi.setRole(u.id, newRole))
    }

    return (
        <section>
            <h2>Admin: users</h2>
            <p className="muted">
                Manage accounts. Admins can't see anyone's expenses or budgets.
            </p>
            <ErrorMessage error={error} />

            {loading ? (
                <p className="muted">Loading…</p>
            ) : (
                <table>
                    <thead>
                    <tr>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>Joined</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    {users.map((u) => {
                        const isMe = u.id === me?.id
                        return (
                            <tr key={u.id}>
                                <td>{u.name}{isMe && <span className="badge">You</span>}</td>
                                <td>{u.email}</td>
                                <td>{u.role}</td>
                                <td>{u.active ? 'Active' : <span className="danger">Disabled</span>}</td>
                                <td>{u.createdAt?.slice(0, 10)}</td>
                                <td className="actions">
                                    {!isMe && (
                                        <>
                                            <button onClick={() => toggleRole(u)}>
                                                {u.role === 'ADMIN' ? 'Make user' : 'Make admin'}
                                            </button>
                                            <button className={u.active ? 'danger' : ''} onClick={() => toggleActive(u)}>
                                                {u.active ? 'Deactivate' : 'Reactivate'}
                                            </button>
                                        </>
                                    )}
                                </td>
                            </tr>
                        )
                    })}
                    </tbody>
                </table>
            )}
        </section>
    )
}