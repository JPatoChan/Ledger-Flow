# Ledger-Flow

A production-grade financial transaction processing, reconciliation, and anomaly detection platform. Demonstrates real-world financial engineering workflows with React frontend, Spring Boot backend, and PostgreSQL.

## 🎯 Project Status

**Phase 1: Foundation & Integration** ✅ **COMPLETE**

The application now features:
- Functional React + TypeScript frontend integrated with Spring Boot backend
- Real-time dashboards displaying live financial data
- Enterprise design system (mustard-gold, charcoal, warm-ivory palette)
- Comprehensive reusable component library
- Overview dashboard with KPI cards, charts, and batch execution monitoring
- Type-safe API client with error handling and query caching
- All 52 backend tests passing ✅
- Production build successful (~210KB gzipped)
- Zero ESLint errors, zero TypeScript compilation errors

## 🏗️ Technology Stack

### Backend
- **Java 21**, Spring Boot 3.4.0, Spring Batch, Spring Data JPA
- **PostgreSQL 16.6**, Flyway migrations
- **Maven 3.9.9** with Maven Wrapper
- **JUnit 5**, H2 for testing
- **Swagger UI** (SpringDoc OpenAPI)

### Frontend (New - Phase 1)
- **React 18.3**, TypeScript (strict mode)
- **Vite 5.4** (build tooling), pnpm (package manager)
- **TanStack Query v5** (server-state management)
- **Zustand** (UI state management)
- **Axios** (HTTP client with interceptors)
- **React Router** (lazy-loaded routing)
- **Recharts** (financial charts and visualizations)
- **React Hook Form + Zod** (form validation)
- **Lucide Icons** (UI iconography)

## 📂 Project Structure

```
Ledger-Flow/
├── backend (src/)                 Spring Boot application
│   ├── com/ledgerflow/
│   │   ├── account/              Account entities and repositories
│   │   ├── transaction/          Transaction models and processing
│   │   ├── batch/                Batch job configurations and processors
│   │   ├── config/               Spring configuration
│   │   ├── exception/            Exception handling
│   │   ├── logging/              Logging utilities
│   │   ├── shared/               Health endpoints and utilities
│   │   ├── generator/            Synthetic data generation
│   │   └── web/                  REST controllers
│   └── resources/
│       └── db/migration/         Flyway migrations (V1-V4)
│
├── frontend/                       React application
│   ├── src/
│   │   ├── api/                  API client, hooks, query client
│   │   ├── components/           Reusable component library
│   │   │   └── common/           Layout, shell, common UI elements
│   │   ├── pages/                Page components
│   │   │   ├── OverviewPage      Main dashboard
│   │   │   └── components/       Dashboard sub-components
│   │   ├── styles/               Global CSS with design tokens
│   │   ├── types/                TypeScript type definitions
│   │   ├── utils/                Formatting and utility functions
│   │   ├── main.tsx              App entry point
│   │   └── App.tsx               Root component with routing
│   ├── vite.config.ts            Vite configuration
│   ├── tsconfig.json             TypeScript configuration
│   ├── .eslintrc.cjs             ESLint configuration
│   ├── .prettierrc.json          Prettier configuration
│   └── package.json              Dependencies
│
├── docker/                         Docker utilities
├── docker-compose.yml             Docker Compose for local dev
├── pom.xml                         Backend Maven configuration
└── README.md                       This file
```

## 🚀 Quick Start

### Prerequisites
- **Java 21+**
- **Node.js 18+** (pnpm recommended)
- **Docker & Docker Compose**
- **Available ports**: 5173 (frontend), 8080 (backend), 5432 (PostgreSQL)

### Single-Command Startup

**Terminal 1 - Backend Services:**
```bash
cd /workspaces/Ledger-Flow

# Start PostgreSQL
docker-compose up -d postgres

# Wait for database to be ready (15 seconds)
sleep 15

# Build and start backend
./mvnw clean package -DskipTests
java -jar target/ledger-flow-0.1.0-SNAPSHOT.jar
```

**Terminal 2 - Frontend Dev Server:**
```bash
cd /workspaces/Ledger-Flow/frontend

# Install dependencies (first time only)
pnpm install

# Start development server
pnpm run dev
```

**Open Application:**
```
Frontend: http://localhost:5173
Backend API: http://localhost:8080/swagger-ui.html
PostgreSQL: localhost:5432 (user: ledgerflow, password: ledgerflow)
```

## 📋 Available Commands

### Backend

```bash
# Build and run all tests
./mvnw clean package

# Run only tests
./mvnw test

# Run application
java -jar target/ledger-flow-0.1.0-SNAPSHOT.jar

# View database (requires running postgres container)
docker-compose exec postgres psql -U ledgerflow -d ledgerflow
```

### Frontend

```bash
# Install dependencies
pnpm install

# Start development server
pnpm run dev

# Type check
pnpm run type-check

# Lint code
pnpm run lint

# Format code
pnpm run format

# Build for production
pnpm run build

# Run tests
pnpm run test
```

### Docker Compose

```bash
# Start PostgreSQL and PgAdmin (optional)
docker-compose up -d postgres pgadmin

# Stop all services
docker-compose down

# Reset database (WARNING: deletes all data)
docker-compose down -v
```

## 🌍 API Endpoints

### Core Endpoints
- `GET /api/transactions/internal` - List internal transactions (paginated)
- `GET /api/transactions/external` - List external transactions (paginated)
- `GET /api/reconciliation/results` - List reconciliation results (paginated)
- `GET /api/anomalies` - List detected anomalies (paginated)
- `GET /api/batch/stats` - Batch execution summary statistics

### Mutation Endpoints
- `POST /api/batch/import` - Import transaction file
- `POST /api/reconciliation/execute` - Run reconciliation
- `POST /api/anomalies/detect` - Run anomaly detection
- `GET /api/dataset/generate` - Generate synthetic test dataset

### Documentation
- `GET /swagger-ui.html` - Interactive API documentation
- `GET /actuator/health` - Application health status

## 🎨 Design System

### Color Palette
- **Primary Brand**: Mustard Gold (`#C5A047`)
- **Secondary Brand**: Deep Ochre (`#A3822C`)
- **Typography**: Charcoal (`#292824`)
- **Backgrounds**: Warm Ivory (`#F7F4EB`)
- **Surfaces**: White (`#FFFFFF`)
- **Borders**: Subtle (`#E5E0D7`)

### Component Library
✅ **Layout Components**: Layout, Sidebar, TopBar, Breadcrumbs
✅ **Form Components**: Button, Input, Select, search fields
✅ **Display Components**: Card, Badge, KPI display, status indicators
✅ **Data Components**: Tables, pagination, tabs
✅ **Feedback Components**: Toast notifications, modals, drawers
✅ **State Components**: Loading skeletons, empty states, error boundaries

## 📊 Dashboard Features

### Overview Dashboard
1. **KPI Cards** - Total transactions, reconciliation match rate, unmatched records, detected anomalies
2. **Transaction Volume Chart** - Internal vs external transactions by date (Recharts)
3. **Reconciliation Status** - Breakdown of reconciliation results (donut chart)
4. **Recent Batch Executions** - Table showing latest Spring Batch job runs with status and stats
5. **Data Refresh** - Manual refresh button with query invalidation

### Key Features
- ✅ Real-time data from backend API
- ✅ Loading states with skeleton loaders
- ✅ Error handling with graceful degradation
- ✅ Responsive layout (desktop-first)
- ✅ Accessible keyboard navigation

## ✅ Testing & Quality

### Backend Test Results
```
Test Suite: 52/52 PASSED ✅
├── Anomaly Detection: 6 tests
├── Reporting: 8 tests
├── Reconciliation: 8 tests
├── Monetary Precision: 6 tests
├── Processors: 6 tests
├── Data Generation: 5 tests
├── Batch Integration: 6 tests
├── Application Boot: 1 test
├── Health Controller: 2 tests
├── Exception Handling: 2 tests
└── Integration Health Checks: 2 tests
```

### Frontend Quality
- **ESLint**: 0 errors, 0 warnings ✅
- **TypeScript**: 0 compilation errors ✅
- **Build**: Production build successful (~210 KB gzipped) ✅
- **Type Coverage**: 100% type-annotated public APIs ✅

## 🏛️ Architecture Highlights

### API Integration
- **Centralized Axios client** with request/response interceptors
- **Automatic error normalization** with structured error handling
- **Request cancellation** support for clean component unmounting
- **Retry logic** with exponential backoff for transient failures

### Server State Management
- **TanStack Query v5** for automatic cache management
- **Query key factory** for consistent cache invalidation
- **Mutation hooks** with optimistic updates
- **Stale-while-revalidate** semantics for data freshness

### Client State Management
- **Zustand** for lightweight sidebar and navigation state
- **Minimal re-render overhead** compared to Context API
- **Imperative API** for simple state updates

### Financial Data Precision
- **BigDecimal semantics preserved** across API boundaries
- **String-based monetary values** (never parsed to JavaScript Number)
- **Decimal-safe currency formatting** using Intl.NumberFormat
- **Multi-currency support** without automatic conversion

### Code Quality
- **CSS Modules** for style encapsulation
- **CSS Variables** for consistent design tokens
- **TypeScript strict mode** for maximum type safety
- **ESLint + Prettier** for automated formatting and linting

## 🔄 Workflow Example: Guided Demo (Phase 2)

The architecture supports this five-minute demonstration workflow:

1. **Generate Dataset** - Create ~10,000 synthetic transactions
2. **Ingest & Validate** - Upload dataset, verify ingestion
3. **Duplicate Prevention** - Re-ingest same dataset, demonstrate idempotency
4. **Execute Reconciliation** - Run matching algorithm, view results
5. **Investigate Discrepancies** - Side-by-side transaction comparison
6. **Anomaly Detection** - Execute rules, view flagged transactions
7. **Financial Reports** - Review summaries and performance metrics

## 📋 Backend Schema

### Core Tables
- `account` - Account information with balances
- `internal_transaction` - GL/ERP system transactions
- `external_transaction` - Bank statement transactions
- `reconciliation_result` - Matching results with status and discrepancies
- `anomaly_record` - Detected anomalies with rules and severity
- `rejected_transaction` - Failed ingestion records with rejection reasons
- `audit_log` - Audit trail of system operations
- `reports` - Generated financial reports

## 🛠️ Development Guide

### Adding a New Page/Module

1. Create page component: `src/pages/YourPageName.tsx`
2. Add API hooks: `src/api/hooks.ts` (new useYourData query)
3. Add types: `src/types/api.ts` (new response type)
4. Add route: `src/App.tsx` (lazy load with React.lazy)
5. Add navigation: `src/components/common/Sidebar.tsx`

### Adding a New Component

1. Create component: `src/components/YourComponent.tsx`
2. Create styles: `src/components/YourComponent.module.css`
3. Export from: `src/components/index.ts` (or common/index.ts)
4. Use in pages with: `import { YourComponent } from '@/components'`

### Financial Formatting

```typescript
import { formatCurrency, formatNumber, parseDecimal } from '@/utils/formatting';

// Preserve precision
const price = parseDecimal('123.45'); // Returns '123.45' (string)

// Format for display
const display = formatCurrency('123.45', 'USD'); // "$123.45"
```

## ⚠️ Known Limitations

### Phase 1
- No authentication/authorization (assumed secure network)
- Empty database on startup (no seed data)
- Limited batch job monitoring (summary only, not real-time)
- Overview dashboard only (other modules coming Phase 2)

### Future Enhancements (Phase 2+)
- [ ] Transaction Explorer with full CRUD and filtering
- [ ] Data Ingestion UI with file upload
- [ ] Reconciliation Center with detailed investigation
- [ ] Anomaly Explorer with rule explanations
- [ ] Real-time batch job monitoring
- [ ] Financial reporting and exports
- [ ] End-to-end test suite
- [ ] Performance optimization for 100k+ transactions

## 🚦 CI/CD Status

**GitHub Actions** (`.github/workflows/`) configured for:
- ✅ Backend compilation
- ✅ Backend test suite (52 tests)
- ✅ Frontend dependency installation
- ✅ Frontend linting (ESLint)
- ✅ Frontend type checking (TypeScript)
- ✅ Frontend build validation

## 📚 Architecture Decisions

See [ARCHITECTURE.md](ARCHITECTURE.md) for detailed discussion of:
- TanStack Query vs Redux for server state
- Zustand vs Context API for client state
- CSS Modules vs CSS-in-JS
- BigDecimal handling strategy
- Lazy route loading rationale

## 🤝 Contributing

1. Create feature branch: `git checkout -b feature/name`
2. Make changes with type safety and linting in mind
3. Run tests: `pnpm run lint && pnpm run type-check`
4. Commit with meaningful messages
5. Push and create pull request

## 📝 License

MIT License - see LICENSE file for details.

## 📞 Support

For issues or questions:
1. Check existing GitHub issues
2. Create new issue with reproduction steps
3. Include environment details (Node version, OS, etc.)

---

**Next Phase**: Transaction management, reconciliation workflows, and operational dashboards (Phase 2).

