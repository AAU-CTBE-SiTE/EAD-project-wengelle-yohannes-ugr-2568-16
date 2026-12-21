import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { categoryApi, isDefaultCategory } from '../api.js'
import { useAuth } from '../auth/AuthContext.jsx'
import ErrorMessage from '../components/ErrorMessage.jsx'

const empty = () => ({ name: '', description: '' })

export default function Categories() {
  const { isAdmin } = useAuth()
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState(empty())
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const load = () =>
      categoryApi
          .getAll()
          .then(setCategories)
          .catch(setError)
          .finally(() => setLoading(false))

  useEffect(() => {
    load()
  }, [])

  const defaults = categories.filter(isDefaultCategory)
  const mine = categories.filter((c) => !isDefaultCategory(c))

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    try {
      if (editingId) await categoryApi.update(editingId, form)
      else await categoryApi.create(form)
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
  }

  const cancel = () => {
    setEditingId(null)
    setForm(empty())
  }

  const remove = async (c) => {
    if (!confirm(`Delete "${c.name}"?`)) return
    setError(null)
    try {
      await categoryApi.remove(c.id)
      load()
    } catch (err) {
      setError(err)   // e.g. 409 "Category is in use…"
    }
  }

  return (
      <section>
        <h2>Categories</h2>

        {isAdmin && (
            <p className="info">
              Categories you add here are private to you. To add a category for every user,
              use the <Link to="/admin">Admin</Link> page.
            </p>
        )}

        <ErrorMessage error={error} />

        <form className="form" onSubmit={submit}>
          <input name="name" placeholder="New category name" value={form.name}
                 onChange={change} required />
          <input name="description" placeholder="Description" value={form.description}
                 onChange={change} />
          <button type="submit" className="primary">{editingId ? 'Save' : 'Add'}</button>
          {editingId && <button type="button" onClick={cancel}>Cancel</button>}
        </form>

        {loading ? (
            <p className="muted">Loading…</p>
        ) : (
            <>
              <h3>My categories</h3>
              {mine.length === 0 ? (
                  <p className="muted">You haven't created any categories yet.</p>
              ) : (
                  <table>
                    <thead>
                    <tr><th>Name</th><th>Description</th><th></th></tr>
                    </thead>
                    <tbody>
                    {mine.map((c) => (
                        <tr key={c.id}>
                          <td>{c.name}</td>
                          <td>{c.description}</td>
                          <td className="actions">
                            <button onClick={() => edit(c)}>Edit</button>
                            <button className="danger" onClick={() => remove(c)}>Delete</button>
                          </td>
                        </tr>
                    ))}
                    </tbody>
                  </table>
              )}

              <h3>Default categories</h3>
              <table>
                <thead>
                <tr><th>Name</th><th>Description</th></tr>
                </thead>
                <tbody>
                {defaults.map((c) => (
                    <tr key={c.id}>
                      <td>{c.name}<span className="badge">Default</span></td>
                      <td>{c.description}</td>
                    </tr>
                ))}
                </tbody>
              </table>
            </>
        )}
      </section>
  )
}