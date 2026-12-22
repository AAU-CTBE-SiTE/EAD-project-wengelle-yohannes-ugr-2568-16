import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { billApi, categoryApi, money, BILL_STATUSES, RECURRENCES } from '../api.js'
import ErrorMessage from '../components/ErrorMessage.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

const PAGE_SIZE = 10
const today = () => new Date().toISOString().slice(0, 10)
const empty = () => ({ name: '', amount: '', dueDate: today(), categoryId: '', recurrence: 'NONE' })

export default function Bills() {
    const [status, setStatus] = useState('')        // '' = all
    const [page, setPage] = useState(0)
    const [data, setData] = useState(null)          // PageResponse from the backend
    const [categories, setCategories] = useState([])
    const [form, setForm] = useState(empty())
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)
    const [success, setSuccess] = useState('')

    const load = () => {
        setLoading(true)
        billApi
            .list({ status, page, size: PAGE_SIZE })
            .then(setData)
            .catch(setError)
            .finally(() => setLoading(false))
    }

    // Reload whenever the filter or page changes
    useEffect(load, [status, page])

    useEffect(() => {
        categoryApi.getAll().then(setCategories).catch(setError)
    }, [])

    const categoryName = (id) => categories.find((c) => c.id === id)?.name ?? `#${id}`

    const changeFilter = (s) => {
        setStatus(s)
        setPage(0)          // a new filter starts again at page 1
    }

    const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const submit = async (e) => {
        e.preventDefault()
        setError(null)
        setSuccess('')
        try {
            const bill = await billApi.create({
                name: form.name,
                amount: Number(form.amount),
                dueDate: form.dueDate,
                categoryId: Number(form.categoryId),
                recurrence: form.recurrence,
            })
            setSuccess(`"${bill.name}" added as ${bill.status}.`)
            setForm(empty())
            load()
        } catch (err) {
            setError(err)
        }
    }

    const pay = async (bill) => {
        if (!confirm(`Pay "${bill.name}" (${money(bill.amount)})? An expense will be created.`)) return
        setError(null)
        setSuccess('')
        try {
            const result = await billApi.pay(bill.id)
            let msg = `"${bill.name}" paid. Expense #${result.paidBill.expenseId} was created.`
            if (result.nextBill) msg += ` Next bill due ${result.nextBill.dueDate}.`
            setSuccess(msg)
            load()
        } catch (err) {
            setError(err)
        }
    }

    const cancel = async (bill) => {
        if (!confirm(`Cancel "${bill.name}"?`)) return
        setError(null)
        setSuccess('')
        try {
            await billApi.cancel(bill.id)
            setSuccess(`"${bill.name}" cancelled.`)
            load()
        } catch (err) {
            setError(err)
        }
    }

    return (
        <section>
            <h2>Bills</h2>
            <ErrorMessage error={error} />
            {success && <p className="info">{success}</p>}

            {/* Create */}
            <form className="form" onSubmit={submit}>
                <input name="name" placeholder="Bill name (e.g. Rent)" value={form.name}
                       onChange={change} required />
                <input name="amount" type="number" step="0.01" min="0.01" placeholder="Amount"
                       value={form.amount} onChange={change} required />
                <input name="dueDate" type="date" value={form.dueDate} onChange={change} required />
                <select name="categoryId" value={form.categoryId} onChange={change} required>
                    <option value="">Category…</option>
                    {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
                <select name="recurrence" value={form.recurrence} onChange={change}>
                    {RECURRENCES.map((r) => (
                        <option key={r} value={r}>{r === 'NONE' ? 'One-time' : r}</option>
                    ))}
                </select>
                <button type="submit" className="primary">Add bill</button>
            </form>

            {/* Filter */}
            <div className="filters">
                <button className={status === '' ? 'tab active' : 'tab'} onClick={() => changeFilter('')}>
                    All
                </button>
                {BILL_STATUSES.map((s) => (
                    <button key={s} className={status === s ? 'tab active' : 'tab'}
                            onClick={() => changeFilter(s)}>
                        {s}
                    </button>
                ))}
            </div>

            {/* List */}
            {loading && !data ? (
                <p className="muted">Loading…</p>
            ) : !data || data.content.length === 0 ? (
                <p className="muted">
                    {status ? `No ${status} bills.` : 'No bills yet. Add your first one above.'}
                </p>
            ) : (
                <>
                    <table>
                        <thead>
                        <tr>
                            <th>Name</th>
                            <th>Due</th>
                            <th>Category</th>
                            <th>Repeats</th>
                            <th>Status</th>
                            <th className="num">Amount</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        {data.content.map((b) => (
                            <tr key={b.id}>
                                <td><Link to={`/bills/${b.id}`}>{b.name}</Link></td>
                                <td>{b.dueDate}</td>
                                <td>{categoryName(b.categoryId)}</td>
                                <td>{b.recurrence === 'NONE' ? '—' : b.recurrence}</td>
                                <td><StatusBadge status={b.status} /></td>
                                <td className="num">{money(b.amount)}</td>
                                <td className="actions">
                                    {b.open && (
                                        <>
                                            <button className="primary" onClick={() => pay(b)}>Pay</button>
                                            <button className="danger" onClick={() => cancel(b)}>Cancel</button>
                                        </>
                                    )}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>

                    {/* Pagination */}
                    <div className="pagination">
                        <button disabled={page === 0} onClick={() => setPage(page - 1)}>← Previous</button>
                        <span>
              Page {data.page + 1} of {Math.max(data.totalPages, 1)} · {data.totalElements} bill(s)
            </span>
                        <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>
                            Next →
                        </button>
                    </div>
                </>
            )}
        </section>
    )
}