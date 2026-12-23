import { useState } from 'react'
import { assistantApi } from '../api'

const EXAMPLES = [
    'What bills are due soon?',
    'How is my budget this month?',
    'What are my recent expenses?',
]

const SOURCES = {
    getBills: 'Bills',
    getBudgetStatus: 'Budget',
    getRecentExpenses: 'Recent expenses',
    getTotalSpent: 'Total spending',
}
const sourceName = (call) => SOURCES[call.split('(')[0]] ?? call





export default function Assistant() {
    const [messages, setMessages] = useState([])
    const [input, setInput] = useState('')
    const [loading, setLoading] = useState(false)

    async function ask(question) {
        const text = question.trim()
        if (!text || loading) return

        setMessages((m) => [...m, { role: 'You', text }])
        setInput('')
        setLoading(true)

        try {
            const data = await assistantApi.ask(text)
            setMessages((m) => [...m, { role: 'Assistant', text: data.answer, tools: data.toolsUsed }])
        } catch (err) {
            setMessages((m) => [...m, { role: 'Assistant', text: err.message }])
        } finally {
            setLoading(false)
        }
    }

    function handleSubmit(e) {
        e.preventDefault()
        ask(input)
    }

    return (
        <div>
            <h2>Assistant</h2>

            <div>
                {EXAMPLES.map((q) => (
                    <button key={q} type="button" onClick={() => ask(q)} disabled={loading}>
                        {q}
                    </button>
                ))}
            </div>

            {messages.map((m, i) => (
                <div key={i}>
                    <strong>{m.role}:</strong>
                    <p style={{ whiteSpace: 'pre-wrap' }}>{m.text}</p>
                    {m.tools?.length > 0 && <small>Based on: {m.tools.map(sourceName).join(', ')}</small>}



                </div>
            ))}

            {loading && <p>Thinking...</p>}

            <form onSubmit={handleSubmit}>
                <input
                    value={input}
                    onChange={(e) => setInput(e.target.value)}
                    placeholder="Ask about your money"
                    aria-label="Your question"
                />
                <button type="submit" disabled={loading || !input.trim()}>Send</button>
            </form>
        </div>
    )
}