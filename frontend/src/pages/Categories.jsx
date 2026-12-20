import { useEffect, useState } from 'react'
import { categoryApi, isDefaultCategory } from '../api.js'

const empty = () => ({ name: '', description: '' })

export default function Categories() {
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState(empty())
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')

  const load = () =>
    categoryApi.getAll().then(setCategories).catch((e) => setError(e.message))

  useEffect(() => {
    load()
  }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      if (editingId) await categoryApi.update(editingId, form)
      else await categoryApi.create(form)
      setForm(empty())
      setEditingId(null)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  const edit = (c) => {
    setEditingId(c.id)
    setForm({ name: c.name || '', description: c.description || '' })
  }

  const cancel = () => {
    setEditingId(null)
    setForm(empty())
  }

  const remove = async (id) => {
    if (!confirm('Delete this category?')) return
    try {
      await categoryApi.remove(id)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <section>
      <h2>Categories</h2>
      {error && <p className="error">{error}</p>}

      <form className="form" onSubmit={submit}>
        <input name="name" placeholder="Name" value={form.name} onChange={change} required />
        <input
          name="description"
          placeholder="Description"
          value={form.description}
          onChange={change}
        />
        <button type="submit" className="primary">
          {editingId ? 'Update' : 'Add'}
        </button>
        {editingId && (
          <button type="button" onClick={cancel}>
            Cancel
          </button>
        )}
      </form>

      {categories.length === 0 ? (
        <p className="muted">No categories yet.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Description</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {categories.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td>
                <td>
                  {c.name}
                  {isDefaultCategory(c) && <span className="badge">Default</span>}
                </td>
                <td>{c.description}</td>
                <td className="actions">
                  <button onClick={() => edit(c)}>Edit</button>
                  {/* the backend refuses to delete default categories (403) */}
                  {!isDefaultCategory(c) && (
                    <button className="danger" onClick={() => remove(c.id)}>
                      Delete
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
