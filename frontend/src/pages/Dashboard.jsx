import { useEffect, useState } from 'react'
import { summaryApi, expenseApi, categoryApi, MONTHS, money } from '../api.js'

// The Dashboard only displays data. Every calculation happens in the backend:
//   Summary Service  -> all-time total, and spent vs budget per category
//   Expense Service  -> the 5 most recent expenses
export default function Dashboard() {
  const now = new Date()
  const year = now.getFullYear()
  const [month, setMonth] = useState(now.getMonth() + 1)
  const [total, setTotal] = useState(null)
  const [status, setStatus] = useState(null)
  const [recent, setRecent] = useState([])
  const [categories, setCategories] = useState([])
  const [error, setError] = useState('')

  const fail = (e) => setError(e.message)

  // Loaded once
  useEffect(() => {
    summaryApi.total().then(setTotal).catch(fail)
    expenseApi.recent().then(setRecent).catch(fail)
    // only used to show a name next to each recent expense
    categoryApi.getAll().then(setCategories).catch(fail)
  }, [])

  // Reloaded when the month changes
  useEffect(() => {
    setStatus(null)
    summaryApi.budgetStatus(month).then(setStatus).catch(fail)
  }, [month])

  const categoryName = (id) => categories.find((c) => c.id === id)?.name ?? '—'
  const show = (n) => (n === null || n === undefined ? '…' : money(n))

  return (
    <section>
      <div className="row-between">
        <h2>Dashboard</h2>
        <select value={month} onChange={(e) => setMonth(Number(e.target.value))}>
          {MONTHS.map((m, i) => (
            <option key={m} value={i + 1}>
              {m} {year}
            </option>
          ))}
        </select>
      </div>

      {error && <p className="error">{error}</p>}

      <div className="cards">
        <div className="card">
          <span className="label">Total spent (all time)</span>
          <span className="value">{show(total)}</span>
        </div>
        <div className="card">
          <span className="label">Spent in {MONTHS[month - 1]}</span>
          <span className="value">{show(status?.totalSpent)}</span>
        </div>
        <div className="card">
          <span className="label">Budget for {MONTHS[month - 1]}</span>
          <span className="value">{show(status?.totalBudget)}</span>
        </div>
        <div className="card">
          <span className="label">Remaining</span>
          <span className={status && Number(status.remaining) < 0 ? 'value over' : 'value'}>
            {show(status?.remaining)}
          </span>
        </div>
      </div>

      <h3>By category, {MONTHS[month - 1]}</h3>
      {!status ? (
        <p className="muted">Loading…</p>
      ) : status.categories.length === 0 ? (
        <p className="muted">No spending or budgets for this month.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Category</th>
              <th className="num">Spent</th>
              <th className="num">Budget</th>
              <th className="num">Remaining</th>
            </tr>
          </thead>
          <tbody>
            {status.categories.map((r) => (
              <tr key={r.categoryId}>
                <td>{r.categoryName}</td>
                <td className="num">{money(r.spent)}</td>
                <td className="num">
                  {r.budget !== null ? money(r.budget) : <span className="muted">no budget</span>}
                </td>
                <td className={r.overBudget ? 'num over' : 'num'}>
                  {r.remaining !== null ? money(r.remaining) : '—'}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <h3>Recent expenses</h3>
      {recent.length === 0 ? (
        <p className="muted">No expenses yet.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Date</th>
              <th>Description</th>
              <th>Category</th>
              <th className="num">Amount</th>
            </tr>
          </thead>
          <tbody>
            {recent.map((e) => (
              <tr key={e.id}>
                <td>{e.date}</td>
                <td>{e.description}</td>
                <td>{categoryName(e.categoryId)}</td>
                <td className="num">{money(e.amount)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
