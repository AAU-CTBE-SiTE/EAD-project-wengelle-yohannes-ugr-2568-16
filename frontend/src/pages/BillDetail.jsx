import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { billApi, categoryApi, money } from '../api.js'
import ErrorMessage from '../components/ErrorMessage.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

const when = (instant) => (instant ? new Date(instant).toLocaleString() : '—')

export default function BillDetail() {
    const { id } = useParams()                       // from the URL: /bills/:id
    const [detail, setDetail] = useState(null)
    const [categories, setCategories] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)
    const [success, setSuccess] = useState('')

    const load = () => {
        setLoading(true)
        billApi
            .get(id)
            .then(setDetail)
            .catch(setError)
            .finally(() => setLoading(false))
    }

    useEffect(load, [id])
    useEffect(() => {
        categoryApi.getAll().then(setCategories).catch(() => {})
    }, [])

    const run = async (action, message) => {
        setError(null)
        setSuccess('')
        try {
            const result = await action()
            setSuccess(message(result))
            load()
        } catch (err) {
            setError(err)
        }
    }

    if (loading && !detail) return <p className="muted">Loading…</p>
    if (!detail) return <ErrorMessage error={error} />

    const b = detail.bill
    const categoryName = categories.find((c) => c.id === b.categoryId)?.name ?? `#${b.categoryId}`

    return (
        <section>
            <p><Link to="/bills">← All bills</Link></p>

            <div className="row-between">
                <h2>{b.name} <StatusBadge status={b.status} /></h2>
                {b.open && (
                    <div className="actions">
                        <button className="primary"
                                onClick={() => confirm('Pay this bill? An expense will be created.') &&
                                    run(() => billApi.pay(b.id), (r) =>
                                        `Paid. Expense #${r.paidBill.expenseId} created.` +
                                        (r.nextBill ? ` Next bill due ${r.nextBill.dueDate}.` : ''))}>
                            Pay
                        </button>
                        <button className="danger"
                                onClick={() => confirm('Cancel this bill?') &&
                                    run(() => billApi.cancel(b.id), () => 'Bill cancelled.')}>
                            Cancel
                        </button>
                    </div>
                )}
            </div>

            <ErrorMessage error={error} />
            {success && <p className="info">{success}</p>}

            <div className="cards">
                <div className="card"><span className="label">Amount</span>
                    <span className="value">{money(b.amount)}</span></div>
                <div className="card"><span className="label">Due date</span>
                    <span className="value">{b.dueDate}</span></div>
                <div className="card"><span className="label">Category</span>
                    <span className="value">{categoryName}</span></div>
                <div className="card"><span className="label">Repeats</span>
                    <span className="value">{b.recurrence === 'NONE' ? 'One-time' : b.recurrence}</span></div>
            </div>

            <h3>Details</h3>
            <table>
                <tbody>
                <tr><th>Paid at</th><td>{when(b.paidAt)}</td></tr>
                <tr><th>Expense created</th>
                    <td>{b.expenseId ? <Link to="/expenses">Expense #{b.expenseId}</Link> : '—'}</td></tr>
                <tr><th>Generated from</th>
                    <td>{b.previousBillId ? <Link to={`/bills/${b.previousBillId}`}>Bill #{b.previousBillId}</Link> : '—'}</td></tr>
                </tbody>
            </table>

            <h3>History</h3>
            <table>
                <thead>
                <tr><th>When</th><th>From</th><th>To</th><th>By</th><th>Note</th></tr>
                </thead>
                <tbody>
                {detail.history.map((h, i) => (
                    <tr key={i}>
                        <td>{when(h.changedAt)}</td>
                        <td>{h.fromStatus ? <StatusBadge status={h.fromStatus} /> : '—'}</td>
                        <td><StatusBadge status={h.toStatus} /></td>
                        <td>{h.changedBy}</td>
                        <td>{h.note}</td>
                    </tr>
                ))}
                </tbody>
            </table>
        </section>
    )
}