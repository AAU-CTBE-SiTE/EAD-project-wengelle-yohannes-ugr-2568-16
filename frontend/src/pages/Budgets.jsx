import { useEffect, useState } from 'react'
import { budgetApi, categoryApi, MONTHS, money } from '../api.js'
import ErrorMessage from '../components/ErrorMessage.jsx'

const empty = () => {
  const now = new Date()
  return { categoryId: '', amount: '', month: now.getMonth() + 1, year: now.getFullYear() }
}

export default function Budgets() {
  const [budgets, setBudgets] = useState([])
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState(empty())
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const load = () =>
      budgetApi
          .getAll()
          .then(setBudgets)
          .catch(setError)
          .finally(() => setLoading(false))

  useEffect(() => {
    load()
    categoryApi.getAll().then(setCategories).catch(setError)
  }, [])

  const categoryName = (id) =>
      categories.find((c) => c.id === id)?.name ?? `#${id}`

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    const body = {
      categoryId: Number(form.categoryId),
      amount: Number(form.amount),
      month: Number(form.month),
      year: Number(form.year),
    }
    try {
      if (editingId) await budgetApi.update(editingId, body)
      else await budgetApi.create(body)
      setForm(empty())
      setEditingId(null)
      load()
    } catch (err) {
      setError(err)   // e.g. 409 "You already have a budget for this category and month"
    }
  }

  const edit = (b) => {
    setEditingId(b.id)
    setForm({ categoryId: b.categoryId, amount: b.amount, month: b.month, year: b.year })
  }

  const cancel = () => {
    setEditingId(null)
    setForm(empty())
  }

  const remove = async (b) => {
    if (!confirm('Delete this budget?')) return
    setError(null)
    try {
      await budgetApi.remove(b.id)
      load()
    } catch (err) {
      setError(err)
    }
  }

  return (
      <section>
        <h2>Budgets</h2>
        <p className="muted">The most you plan to spend on a category in a month.</p>
        <ErrorMessage error={error} />

        <form className="form" onSubmit={submit}>
          <select name="categoryId" value={form.categoryId} onChange={change} required>
            <option value="">Category…</option>
            {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
          <input name="amount" type="number" step="0.01" min="0.01" placeholder="Amount"
                 value={form.amount} onChange={change} required />
          <select name="month" value={form.month} onChange={change}>
            {MONTHS.map((m, i) => (
                <option key={m} value={i + 1}>{m}</option>
            ))}
          </select>
          <input name="year" type="number" min="2000" max="2100" value={form.year}
                 onChange={change} required />
          <button type="submit" className="primary">{editingId ? 'Save' : 'Add'}</button>
          {editingId && <button type="button" onClick={cancel}>Cancel</button>}
        </form>

        {loading ? (
            <p className="muted">Loading…</p>
        ) : budgets.length === 0 ? (
            <p className="muted">No budgets yet.</p>
        ) : (
            <table>
              <thead>
              <tr>
                <th>Category</th>
                <th>Month</th>
                <th>Year</th>
                <th className="num">Amount</th>
                <th></th>
              </tr>
              </thead>
              <tbody>
              {budgets.map((b) => (
                  <tr key={b.id}>
                    <td>{categoryName(b.categoryId)}</td>
                    <td>{MONTHS[b.month - 1]}</td>
                    <td>{b.year}</td>
                    <td className="num">{money(b.amount)}</td>
                    <td className="actions">
                      <button onClick={() => edit(b)}>Edit</button>
                      <button className="danger" onClick={() => remove(b)}>Delete</button>
                    </td>
                  </tr>
              ))}
              </tbody>
            </table>
        )}
      </section>
  )
}