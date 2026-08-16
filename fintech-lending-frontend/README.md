# Lending Desk — Dashboard for the Fintech Digital Lending API

A React + Tailwind dashboard for the Fintech Digital Lending API Service (see the
sibling `fintech-lending-api` folder). Register an applicant, submit a loan, run the
credit decision engine, and watch the result land on a live risk-score gauge — then
disburse and track repayments.

Built by **Lalit Suthar**.

## Stack

- React 18 + Vite
- Tailwind CSS (custom "ledger" design tokens — dark navy surfaces, gold accent, Fraunces/Inter/IBM Plex Mono type)
- Recharts (requested vs. approved amount visualization)
- Axios (API client)
- lucide-react (icons)

## Running locally

The backend must be running first (see the backend README — `docker compose up --build`
from the `fintech-lending-api` folder is the easiest way).

```bash
npm install
npm run dev
```

Opens at `http://localhost:5173`. By default it talks to the backend at
`http://localhost:8080` — override this by copying `.env.example` to `.env` and setting
`VITE_API_BASE_URL`.

## Building for production

```bash
npm run build
```

Outputs static files to `dist/` — deployable to any static host (Render Static Site,
Vercel, Netlify, S3 + CloudFront, etc).

## Project structure

```
src/
├── api/client.js         Axios wrapper for every backend endpoint
├── components/
│   ├── NavBar.jsx          Top navigation
│   ├── RegisterPanel.jsx   Step 1: applicant registration
│   ├── ApplyPanel.jsx      Step 2: loan application
│   ├── WorkspacePanel.jsx  Step 3: decision engine, gauge, disbursement, ledger
│   ├── RiskGauge.jsx       The 300-900 risk score gauge (signature visual)
│   └── ui.jsx              Shared Card/Button/Field/Badge primitives
├── App.jsx
└── index.css               Tailwind entrypoint + base styles
```

## Deploying

See the root-level `DEPLOYMENT.md` (packaged alongside this project) for the full guide
to deploying both the backend and this frontend live on Render.
