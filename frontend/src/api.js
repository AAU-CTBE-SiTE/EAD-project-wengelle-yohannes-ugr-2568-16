// One place for every call to the backend.
// Every path goes through the API Gateway, which routes it to the right service:
//   /expenses/**        -> expense-service
//   /api/categories/**  -> category-service
//   /api/budgets/**     -> budget-service
//   /api/summaries/**   -> summary-service

const FALLBACK_ERRORS = {
  400: 'Invalid input. Check the form and try again.',
  403: 'This action is not allowed.',
  404: 'Not found. It may have been deleted.',
  409: 'That already exists.',
  503: 'A service is not running. Check Eureka and the services.',
}

async function request(path, options = {}) {
  const res = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })

  if (!res.ok) {
    // Spring puts the ResponseStatusException reason in "message"
    // (needs server.error.include-message=always in that service)
    let message = ''
    try {
      const body = await res.json()
      message = body.message || ''
    } catch {
      // no JSON body
    }
    throw new Error(message || FALLBACK_ERRORS[res.status] || `Request failed (${res.status})`)
  }

  // DELETE returns 204 No Content, so there is no body to read
  if (res.status === 204) return null

  const text = await res.text()
  return text ? JSON.parse(text) : null
}

const json = (method, body) => ({ method, body: JSON.stringify(body) })

// Expense service
export const expenseApi = {
  getAll: () => request('/expenses'),
  // the 5 newest expenses; Expense Service does the sorting
  recent: () => request('/expenses/recent'),
  create: (e) => request('/expenses', json('POST', e)),
  update: (id, e) => request(`/expenses/${id}`, json('PUT', e)),
  remove: (id) => request(`/expenses/${id}`, { method: 'DELETE' }),
}

// Category service
export const categoryApi = {
  getAll: () => request('/api/categories'),
  create: (c) => request('/api/categories', json('POST', c)),
  update: (id, c) => request(`/api/categories/${id}`, json('PUT', c)),
  remove: (id) => request(`/api/categories/${id}`, { method: 'DELETE' }),
}

// Budget service
export const budgetApi = {
  getAll: () => request('/api/budgets'),
  create: (b) => request('/api/budgets', json('POST', b)),
  update: (id, b) => request(`/api/budgets/${id}`, json('PUT', b)),
  remove: (id) => request(`/api/budgets/${id}`, { method: 'DELETE' }),
}

// Summary service
export const summaryApi = {
  total: () => request('/api/summaries/total'),
  // Spent vs budget per category for one month; all the math is done in Summary Service
  budgetStatus: (month) => request(`/api/summaries/budget-status/${month}`),
}

// Category.isDefault is a boolean named "isDefault", so Lombok + Jackson
// send it as "default" in the JSON. Check both to be safe.
export const isDefaultCategory = (c) => Boolean(c?.default ?? c?.isDefault)

export const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
]

export const money = (n) =>
  Number(n || 0).toLocaleString(undefined, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
