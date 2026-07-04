# Vehicle Registration & Licensing System - Frontend

## Quick Start

### Prerequisites
- Node.js 18+
- npm 9+
- Angular CLI 17+

### Setup

1. Install dependencies:
```bash
npm install
```

2. Configure API URL in `src/environments/environment.ts`

3. Run:
```bash
npm start
```

Application runs at: http://localhost:4200

## Features

- User Authentication (JWT)
- Vehicle Registration
- License Renewal
- Inspection Scheduling
- Fine Management
- Admin Dashboard

## Project Structure

```
src/
├── app/
│   ├── core/          (Services, Guards, Models)
│   ├── shared/        (Shared Components)
│   └── features/      (Feature Modules)
└── environments/      (Configuration)
```