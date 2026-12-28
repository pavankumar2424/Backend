# NOVA Bank Digital Banking Frontend

React 19/Vite frontend for the Nova Bank Spring Boot microservices platform.

## Run locally

```powershell
npm install
Copy-Item .env.example .env
npm run dev
```

Open http://localhost:5173. All API calls go to http://localhost:8080 through the API Gateway.

## Backend prerequisites

Start Eureka, API Gateway, and the required microservices. Eureka is normally at port 8761 and the gateway at port 8080. The frontend never calls individual service ports.

## Scripts

- `npm run dev`
- `npm run build`
- `npm run test`
- `npm run lint`
- `npm run preview`

## Docker

```powershell
docker build -t nova-bank-frontend .
docker run --name nova-bank-frontend -p 5173:80 nova-bank-frontend
```

In Docker Compose, place the frontend and `api-gateway` on the same network. Nginx proxies `/api` to `api-gateway:8080`.

## API modules

- Auth: register, login, refresh, logout-all, sessions, me
- Customer: create, retrieve, update, overview, addresses, nominees, staff list/status
- Account: open, list mine, details, freeze, status history
- KYC: create/update application, mine, queue, assigned, claim, decision, eligibility
- Beneficiary: create, list, deactivate, verify, eligibility
- Transaction: transfer with `Idempotency-Key`, list, details, account history
- Notification: list and mark read

## Security behavior

The inspected backend returns JSON bearer tokens, so tokens are held in browser local storage for this training implementation. Refresh requests are coordinated to avoid concurrent refreshes, and financial POST requests are never automatically retried. Production should use a secure same-origin HttpOnly cookie strategy if added to the backend.
