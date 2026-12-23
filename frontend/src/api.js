// All calls to the backend go through the API Gateway.
const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8083'

// ---------------------------------------------------------------------------
// Where the login is kept
// We use localStorage so the user stays logged in after a page refresh.
// The token expires after 1 hour, which limits the damage if it is stolen.
// ---------------------------------------------------------------------------
const TOKEN_KEY = 'et_token'
const USER_KEY = 'et_user'
const EXPIRES_KEY = 'et_expires_at'

export const authStorage = {
  save(auth) {
    const expiresAt = Date.now() + auth.expiresInSeconds * 1000
    const user = { id: auth.userId, name: auth.name, email: auth.email, role: auth.role }
    try {
      localStorage.setItem(TOKEN_KEY, auth.token)
      localStorage.setItem(USER_KEY, JSON.stringify(user))
      localStorage.setItem(EXPIRES_KEY, String(expiresAt))
    } catch {
      // storage unavailable (e.g. private mode): the user just has to log in again later
    }
    return user
  },

  getToken() {
    try {
      const expiresAt = Number(localStorage.getItem(EXPIRES_KEY))
      if (!expiresAt || Date.now() >= expiresAt) return null   // missing or expired
      return localStorage.getItem(TOKEN_KEY)
    } catch {
      return null
    }
  },

  getUser() {
    if (!this.getToken()) return null
    try {
      return JSON.parse(localStorage.getItem(USER_KEY))
    } catch {
      return null
    }
  },

  clear() {
    try {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      localStorage.removeItem(EXPIRES_KEY)
    } catch {
      // ignore
    }
  },
}

// Called when the backend says 401 (the token expired or is invalid).
// AuthContext sets this to "log out and go to the login page".
let onUnauthorized = () => {}
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

// An error with the backend's message and, for validation, one message per field
export class ApiError extends Error {
  constructor(message, status, fieldErrors = {}) {
    super(message)
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

async function request(path, { method = 'GET', body, auth = true } = {}) {
  const headers = { 'Content-Type': 'application/json' }

  if (auth) {
    const token = authStorage.getToken()
    if (token) headers.Authorization = `Bearer ${token}`
  }

  let res
  try {
    res = await fetch(BASE_URL + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError('Cannot reach the server. Is the API Gateway running?', 0)
  }

  // Logged-in request rejected: the session is over
  if (res.status === 401 && auth) {
    authStorage.clear()
    onUnauthorized()
    throw new ApiError('Your session has expired. Please log in again.', 401)
  }

  if (!res.ok) {
    let data = {}
    try {
      data = await res.json()
    } catch {
      // no JSON body
    }
    // Our services return ProblemDetail: the message is in "detail",
    // validation errors are in "errors"
    const message = data.detail || data.message || FALLBACK[res.status] || `Request failed (${res.status})`
    throw new ApiError(message, res.status, data.errors || {})
  }

  if (res.status === 204) return null
  const text = await res.text()
  return text ? JSON.parse(text) : null
}

const FALLBACK = {
  400: 'Invalid input. Check the form and try again.',
  401: 'Invalid email or password.',
  403: 'You are not allowed to do this.',
  404: 'Not found.',
  409: 'That already exists.',
  503: 'A service is not responding. Please try again later.',
}

// ---------------------------------------------------------------------------
// The API, one object per service
// ---------------------------------------------------------------------------
export const authApi = {
  login: (email, password) =>
      request('/auth/login', { method: 'POST', body: { email, password }, auth: false }),
  register: (name, email, password) =>
      request('/auth/register', { method: 'POST', body: { name, email, password }, auth: false }),
}

export const expenseApi = {
  getAll: () => request('/expenses'),
  recent: () => request('/expenses/recent'),
  create: (e) => request('/expenses', { method: 'POST', body: e }),
  update: (id, e) => request(`/expenses/${id}`, { method: 'PUT', body: e }),
  remove: (id) => request(`/expenses/${id}`, { method: 'DELETE' }),
}

export const categoryApi = {
  getAll: () => request('/api/categories'),
  create: (c) => request('/api/categories', { method: 'POST', body: c }),
  update: (id, c) => request(`/api/categories/${id}`, { method: 'PUT', body: c }),
  remove: (id) => request(`/api/categories/${id}`, { method: 'DELETE' }),
}

export const adminCategoryApi = {
  getDefaults: () => request('/api/admin/categories'),
  create: (c) => request('/api/admin/categories', { method: 'POST', body: c }),
  update: (id, c) => request(`/api/admin/categories/${id}`, { method: 'PUT', body: c }),
}

export const adminUserApi = {
  getAll: () => request('/api/admin/users'),
  setActive: (id, active) => request(`/api/admin/users/${id}/status`, { method: 'PUT', body: { active } }),
  setRole: (id, role) => request(`/api/admin/users/${id}/role`, { method: 'PUT', body: { role } }),
}


export const budgetApi = {
  getAll: () => request('/api/budgets'),
  create: (b) => request('/api/budgets', { method: 'POST', body: b }),
  update: (id, b) => request(`/api/budgets/${id}`, { method: 'PUT', body: b }),
  remove: (id) => request(`/api/budgets/${id}`, { method: 'DELETE' }),
}
export const billApi = {
  // e.g. list({ status: 'DUE', page: 0, size: 10 })
  list: ({ status, page = 0, size = 10 } = {}) => {
    const params = new URLSearchParams({ page, size })
    if (status) params.set('status', status)
    return request(`/api/bills?${params}`)
  },
  get: (id) => request(`/api/bills/${id}`),
  create: (b) => request('/api/bills', { method: 'POST', body: b }),
  update: (id, b) => request(`/api/bills/${id}`, { method: 'PUT', body: b }),
  pay: (id) => request(`/api/bills/${id}/pay`, { method: 'POST' }),
  cancel: (id) => request(`/api/bills/${id}/cancel`, { method: 'POST' }),
}

export const BILL_STATUSES = ['UPCOMING', 'DUE', 'OVERDUE', 'PAID', 'CANCELLED']
export const RECURRENCES = ['NONE', 'WEEKLY', 'MONTHLY', 'YEARLY']

export const summaryApi = {
  total: () => request('/api/summaries/total'),
  budgetStatus: (month) => request(`/api/summaries/budget-status/${month}`),
}

export const assistantApi = {
    ask: (question) => request('/api/ai/chat', { method: 'POST', body: { question } }),
}

// ---------------------------------------------------------------------------
// Small helpers used by the pages
// ---------------------------------------------------------------------------
export const isDefaultCategory = (c) => Boolean(c?.isDefault ?? c?.default)

export const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
]

export const money = (n) =>
    Number(n || 0).toLocaleString(undefined, {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }



    )