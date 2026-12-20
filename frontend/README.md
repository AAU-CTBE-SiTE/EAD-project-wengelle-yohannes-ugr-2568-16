# Expense Tracker – React Frontend

A basic React (Vite) frontend for the expense-tracker microservices.
Every request goes through the API Gateway on port 8083.

## Run

1. Start the backend in this order: eureka-server, the four services, then api-gateway.
2. In this folder:

```
npm install
npm run dev
```

3. Open http://localhost:5173

## How it talks to the backend

The browser only talks to the Vite dev server (5173). `vite.config.js` forwards
`/expenses/**` and `/api/**` to the gateway (8083), and the gateway uses Eureka
(`lb://SERVICE-NAME`) to find the right service.

| Page       | Calls                         | Service          |
|------------|-------------------------------|------------------|
| Dashboard  | `/api/summaries/total`, `/api/summaries/budget-status/{m}` | summary |
| Expenses   | `/expenses`                   | expense-service  |
| Categories | `/api/categories`             | category-service |
| Budgets    | `/api/budgets`, `/api/categories` | budget-service, category-service |

All the API calls are in `src/api.js`.

## Files

- `src/api.js`: every backend call, in one place
- `src/App.jsx`: top bar and tab switching
- `src/pages/*.jsx`: one page per tab
