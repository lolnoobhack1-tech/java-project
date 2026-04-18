# AI Analytics Dashboard Frontend

A production-grade Next.js frontend for AI-powered player performance analytics.

## Features

- **Dashboard**: KPI cards, charts, and activity feeds
- **Player Management**: Enterprise data grid with CRUD operations
- **AI Prediction**: Real-time player suitability prediction
- **Model Management**: Training status and retraining controls
- **Dark/Light Mode**: Theme persistence
- **Responsive Design**: Mobile-first approach
- **Accessibility**: WCAG AA compliant

## Tech Stack

- Next.js 14 (App Router)
- TypeScript (strict mode)
- TailwindCSS + ShadCN
- TanStack Query
- Zustand
- Framer Motion
- Recharts

## Getting Started

1. Install dependencies:
   ```bash
   npm install
   ```

2. Start the development server:
   ```bash
   npm run dev
   ```

3. Open [http://localhost:3000](http://localhost:3000)

## Environment Variables

Create `.env.local`:

```
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

## Backend Requirements

Ensure the Spring Boot backend is running on port 8080 with the following endpoints:

- `GET /api/performance`
- `POST /api/performance`
- `PUT /api/performance/{id}`
- `DELETE /api/performance/{id}`
- `POST /api/performance/predict`
- `POST /api/performance/train`
- `GET /api/model/status`

## Project Structure

```
/app
  /(dashboard)
    /dashboard
    /players
    /predict
    /model
/components
  /ui
  /charts
  /forms
  /layout
/lib
  /api
  /utils
  /constants
/hooks
/types
/store
/styles
```
