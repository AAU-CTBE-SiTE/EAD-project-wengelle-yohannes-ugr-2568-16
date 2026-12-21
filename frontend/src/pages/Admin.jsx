import { useEffect, useState } from 'react'
import { adminCategoryApi } from '../api.js'
import ErrorMessage from '../components/ErrorMessage.jsx'
import AdminUsers from '../components/AdminUsers.jsx'

const empty = () => ({ name: '', description: '' })

export default function Admin() {
    const [defaults, setDefaults] = useState([])
    const [form, setForm] = useState(empty())
    const [editingId, setEditingId] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)
    const [success, setSuccess] = useState('')

    const load = () =>
        adminCategoryApi
            .getDefaults()
            .then(setDefaults)
            .catch(setError)
            .finally(() => setLoading(false))

    useEffect(() => {
        load()
    }, [])

    const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const submit = async (e) => {
        e.preventDefault()
        setError(null)
        setSuccess('')
        try {
            if (editingId) {
                await adminCategoryApi.update(editingId, form)
                setSuccess(`"${form.name}" was updated.`)
            } else {
                await adminCategoryApi.create(form)
                setSuccess(`"${form.name}" is now a default category for every user.`)
            }
            setForm(empty())
            setEditingId(null)
            load()
        } catch (err) {
            setError(err)
        }
    }

    const edit = (c) => {
        setEditingId(c.id)
        setForm({ name: c.name, description: c.description || '' })
        setSuccess('')
    }

    const cancel = () => {
        setEditingId(null)
        setForm(empty())
    }

    return (
        <>
            <AdminUsers />

            <div style={{ height: 32 }} />

            <section>
                <h2>Admin: default categories</h2>
                <p className="muted">
                    Default categories are shared by every user. They can be renamed here, but never deleted.
                </p>

                <ErrorMessage error={error} />
                {success && <p className="info">{success}</p>}

                <form className="form" onSubmit={submit}>
                    <input name="name" placeholder="Name" value={form.name} onChange={change} required />
                    <input name="description" placeholder="Description" value={form.description}
                           onChange={change} />
                    <button type="submit" className="primary">
                        {editingId ? 'Save' : 'Add default category'}
                    </button>
                    {editingId && <button type="button" onClick={cancel}>Cancel</button>}
                </form>

                {loading ? (
                    <p className="muted">Loading…</p>
                ) : defaults.length === 0 ? (
                    <p className="muted">No default categories.</p>
                ) : (
                    <table>
                        <thead>
                        <tr>
                            <th>Name</th>
                            <th>Description</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        {defaults.map((c) => (
                            <tr key={c.id}>
                                <td>{c.name}</td>
                                <td>{c.description}</td>
                                <td className="actions">
                                    <button onClick={() => edit(c)}>Edit</button>
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </section>
        </>
    )
}