import { useEffect, useState } from 'react'
import { expenseApi, categoryApi, money } from '../api.js'

const today = () => new Date().toISOString().slice(0, 10)
const empty = () => ({ description: '', amount: '', date: today(), categoryId: '' })

export default function Expenses() {
  const [expenses, setExpenses] = useState([])
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState(empty())
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')

  const load = () =>
    expenseApi.getAll().then(setExpenses).catch((e) => setError(e.message))

  useEffect(() => {
    load()
    // Expenses store only a categoryId, so we fetch categories for names + dropdown
    categoryApi.getAll().then(setCategories).catch((e) => setError(e.message))
  }, [])

  const categoryName = (id) => {
    if (id == null) return '—'
    return categories.find((c) => c.id === id)?.name ?? `#${id} (deleted)`
  }

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    const body = {
      description: form.description,
      amount: Number(form.amount),
      date: form.date,
      categoryId: Number(form.categoryId),
    }
    try {
      if (editingId) await expenseApi.update(editingId, body)
      else await expenseApi.create(body)
      setForm(empty())
      setEditingId(null)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  const edit = (x) => {
    setEditingId(x.id)
    setForm({
      description: x.description || '',
      amount: x.amount,
      date: x.date || today(),
      // older expenses may have no category; the user must pick one to save
      categoryId: x.categoryId ?? '',
    })
  }

  const cancel = () => {
    setEditingId(null)
    setForm(empty())
  }

  const remove = async (id) => {
    if (!confirm('Delete this expense?')) return
    try {
      await expenseApi.remove(id)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <section>
      <h2>Expenses</h2>
      {error && <p className="error">{error}</p>}

      <form className="form" onSubmit={submit}>
        <input
          name="description"
          placeholder="Description"
          value={form.description}
          onChange={change}
          required
        />
        <input
          name="amount"
          type="number"
          step="0.01"
          min="0"
          placeholder="Amount"
          value={form.amount}
          onChange={change}
          required
        />
        <select name="categoryId" value={form.categoryId} onChange={change} required>
          <option value="">Category…</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
        <input name="date" type="date" value={form.date} onChange={change} required />
        <button type="submit" className="primary">
          {editingId ? 'Update' : 'Add'}
        </button>
        {editingId && (
          <button type="button" onClick={cancel}>
            Cancel
          </button>
        )}
      </form>

      {expenses.length === 0 ? (
        <p className="muted">No expenses yet.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Date</th>
              <th>Description</th>
              <th>Category</th>
              <th className="num">Amount</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {expenses.map((x) => (
              <tr key={x.id}>
                <td>{x.id}</td>
                <td>{x.date}</td>
                <td>{x.description}</td>
                <td>{categoryName(x.categoryId)}</td>
                <td className="num">{money(x.amount)}</td>
                <td className="actions">
                  <button onClick={() => edit(x)}>Edit</button>
                  <button className="danger" onClick={() => remove(x.id)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
