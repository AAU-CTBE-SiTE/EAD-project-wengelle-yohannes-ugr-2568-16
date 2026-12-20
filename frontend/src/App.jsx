import { useState } from 'react'
import Dashboard from './pages/Dashboard.jsx'
import Expenses from './pages/Expenses.jsx'
import Categories from './pages/Categories.jsx'
import Budgets from './pages/Budgets.jsx'

const TABS = {
  Dashboard: Dashboard,
  Expenses: Expenses,
  Categories: Categories,
  Budgets: Budgets,
}

export default function App() {
  const [tab, setTab] = useState('Dashboard')
  const Page = TABS[tab]

  return (
    <div className="app">
      <header className="topbar">
        <h1>Expense Tracker</h1>
        <nav>
          {Object.keys(TABS).map((name) => (
            <button
              key={name}
              className={name === tab ? 'tab active' : 'tab'}
              onClick={() => setTab(name)}
            >
              {name}
            </button>
          ))}
        </nav>
      </header>

      <main>
        <Page />
      </main>
    </div>
  )
}
