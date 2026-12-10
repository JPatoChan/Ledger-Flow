# Ledger-Flow Frontend

React + TypeScript financial operations dashboard for Ledger-Flow.

## Overview

This is the frontend application for Ledger-Flow, a production-grade financial transaction processing and reconciliation platform. The frontend provides:

- **Overview Dashboard** - Real-time KPI cards, charts, and batch execution monitoring
- **API Integration** - Type-safe Axios client with TanStack Query caching
- **Design System** - Mustard-gold and charcoal enterprise aesthetic
- **Component Library** - Reusable, accessible components for financial operations UI

## Technology Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| **React** | 18.3 | UI framework |
| **TypeScript** | 5.6 | Type safety |
| **Vite** | 5.4 | Build tooling |
| **TanStack Query** | 5.59 | Server-state management |
| **Zustand** | 4.5 | Client-state management |
| **Axios** | 1.7 | HTTP client |
| **React Router** | 7.1 | Routing with lazy loading |
| **Recharts** | 2.15 | Financial charts |
| **React Hook Form** | 7.52 | Form handling |
| **Zod** | 3.23 | Validation |
| **Lucide Icons** | 0.407 | Icon library |

## Project Structure

```
frontend/
├── src/
│   ├── api/
│   │   ├── client.ts           Axios HTTP client with interceptors
│   │   ├── hooks.ts            TanStack Query hooks for all endpoints
│   │   └── queryClient.ts       Query client configuration
│   │
│   ├── components/
│   │   └── common/             Reusable component library
│   │       ├── Layout.tsx       Main application shell
│   │       ├── Sidebar.tsx      Mustard-gold navigation sidebar
│   │       ├── TopBar.tsx       Top navigation bar
│   │       ├── Breadcrumbs.tsx  Breadcrumb navigation
│   │       ├── Common.tsx       Common UI components (Button, Card, Badge, etc.)
│   │       └── index.ts         Barrel export
│   │
│   ├── pages/
│   │   ├── OverviewPage.tsx     Main dashboard page
│   │   └── components/
│   │       ├── KPICard.tsx      KPI display card
│   │       ├── TransactionVolumeChart.tsx  Transaction volume chart
│   │       ├── ReconciliationStatusChart.tsx  Reconciliation breakdown
│   │       └── RecentBatchExecutions.tsx  Batch job execution table
│   │
│   ├── types/
│   │   └── api.ts              All TypeScript type definitions from backend DTOs
│   │
│   ├── utils/
│   │   └── formatting.ts       Currency, number, and date formatting utilities
│   │
│   ├── styles/
│   │   └── global.css          Global styles and CSS variable design tokens
│   │
│   ├── env.ts                  Environment configuration
│   ├── main.tsx                Application entry point
│   └── App.tsx                 Root component with routing
│
├── vite.config.ts              Vite configuration
├── vitest.config.ts            Vitest configuration
├── tsconfig.json               TypeScript configuration
├── tsconfig.node.json          TypeScript config for Vite
├── .eslintrc.cjs               ESLint configuration
├── .prettierrc.json            Prettier configuration
├── package.json                Dependencies and scripts
├── pnpm-lock.yaml              Dependency lock file
└── README.md                   This file
```

## Getting Started

### Prerequisites

- **Node.js** 18+ (20+ recommended)
- **pnpm** (or npm/yarn)
- Backend running at `http://localhost:8080`

### Installation

```bash
# Install dependencies
pnpm install

# Start development server
pnpm run dev

# Navigate to http://localhost:5173
```

## Available Commands

### Development

```bash
# Start Vite dev server with hot module replacement
pnpm run dev

# Type-check without building
pnpm run type-check
```

### Code Quality

```bash
# Run ESLint
pnpm run lint

# Format code with Prettier
pnpm run format

# Run all checks (lint + type-check)
pnpm run check
```

### Building

```bash
# Production build
pnpm run build

# Preview production build locally
pnpm run preview
```

### Testing

```bash
# Run Vitest unit tests
pnpm run test

# Run with coverage
pnpm run test:coverage
```

## Design System

### Color Palette

```css
/* Primary Brand */
--color-mustard: #C5A047;
--color-ochre: #A3822C;

/* Typography */
--color-charcoal: #292824;
--color-graphite: #45433E;
--color-secondary: #716B60;

/* Backgrounds */
--color-bg-primary: #F7F4EB;  /* Warm Ivory */
--color-bg-secondary: #FFFFFF; /* White */

/* Borders & Accents */
--color-border: #E5E0D7;
--color-selected: #EEE5CB;

/* Semantic */
--color-success: #22c55e;      /* Green */
--color-warning: #f59e0b;      /* Amber */
--color-error: #ef4444;        /* Red */
--color-info: #3b82f6;         /* Blue */
```

### Typography

- **Font Family**: Inter, system fonts
- **Body**: 14px line-height 1.5
- **Headings**: 16px-24px depending on level
- **Tabular Numbers**: Enabled for financial data

### Component Library

#### Layout
- `<Layout>` - Main application shell with sidebar
- `<Sidebar>` - Mustard-gold collapsible navigation
- `<TopBar>` - Top bar with logo and controls
- `<Breadcrumbs>` - Hierarchical navigation

#### Form Controls
- `<Button>` - Primary, secondary, ghost variants
- `<Input>` - Text input with validation
- `<Select>` - Dropdown selection
- `<SearchField>` - Text search with icons

#### Display
- `<Card>` - Content container
- `<Badge>` - Status labels
- `<KPICard>` - Financial metric display
- `<StatusIndicator>` - Status dots and labels

#### Data
- `<Table>` - Sortable, paginated data tables
- `<Pagination>` - Page navigation controls
- `<Tabs>` - Tabbed content

#### Feedback
- `<Modal>` - Centered modal dialog
- `<Drawer>` - Side panel for details
- `<Toast>` - Notification messages
- `<ConfirmDialog>` - Confirmation prompt

#### States
- `<SkeletonLoader>` - Loading placeholder
- `<EmptyState>` - Empty content message
- `<ErrorState>` - Error display
- `<ErrorBoundary>` - Error boundary wrapper

## API Integration

### Client Configuration

```typescript
// src/api/client.ts
import { api } from '@/api/client';

// Make API calls
const data = await api.transactions.getInternalTransactions({
  accountId: 'account-123',
  page: 1,
  size: 50,
});
```

### Query Hooks

```typescript
// src/api/hooks.ts
import { useInternalTransactions } from '@/api/hooks';

function MyComponent() {
  const { data, isLoading, error } = useInternalTransactions({
    page: 0,
    pageSize: 50,
  });
  
  if (isLoading) return <Skeleton />;
  if (error) return <ErrorState />;
  
  return <Table data={data} />;
}
```

### Error Handling

```typescript
// All errors normalized to ApiClientError
interface ApiClientError {
  code: string;        // 'NETWORK_ERROR', 'TIMEOUT', 'VALIDATION_ERROR', etc.
  message: string;     // Human-readable error message
  statusCode?: number; // HTTP status code
  response?: unknown;  // Original response body
}
```

## Financial Utilities

### Currency Formatting

```typescript
import { formatCurrency, parseDecimal } from '@/utils/formatting';

// Always preserve precision with strings
const price = parseDecimal('1234.5678'); // Returns string '1234.5678'

// Format for display
const display = formatCurrency('1234.5678', 'USD');   // "$1,234.57"
const display = formatCurrency('1234.5678', 'EUR');   // "€1,234.57"

// Parse user input safely
const userInput = '$1,234.56';
const value = parseDecimal(userInput);                // '1234.56'
```

### Number Formatting

```typescript
import { formatNumber, formatPercentage } from '@/utils/formatting';

const count = formatNumber(1000000);        // "1,000,000"
const rate = formatPercentage(0.9875);      // "98.75%"
```

## TypeScript & Type Safety

### Strict Mode Enabled

```json
{
  "compilerOptions": {
    "strict": true,
    "noImplicitAny": true,
    "strictNullChecks": true,
    "strictFunctionTypes": true,
    "noUnusedLocals": true,
    "noUnusedParameters": true
  }
}
```

### Type Definitions

All API types are defined in `src/types/api.ts`:

```typescript
// Strongly typed responses
interface TransactionResponse {
  content: Transaction[];
  page: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
}

// Use in components
const { data: response } = useInternalTransactions();
// response is typed as TransactionResponse
```

## Performance Optimizations

### Code Splitting

- Route-based lazy loading with `React.lazy()`
- Automatic chunk splitting for large dependencies (Recharts)
- Vite chunk size analysis

### Caching Strategy

- TanStack Query stale-while-revalidate
- 5-minute default cache timeout
- Manual invalidation after mutations
- Background refetch on window focus

### Bundle Size

```
Production Build: ~210 KB gzipped
├── Main app: 37.74 KB
├── Charts library: 154.85 KB (Recharts - lazy loaded)
├── Query client: 14.45 KB
└── Other chunks: ~3 KB
```

## Development Workflow

### Adding a New Page

1. Create component in `src/pages/YourPage.tsx`
2. Add route in `src/App.tsx` with lazy loading
3. Add navigation item in `src/components/common/Sidebar.tsx`
4. Create API hooks in `src/api/hooks.ts` if needed
5. Add types in `src/types/api.ts`

### Adding a New Component

1. Create component in `src/components/YourComponent.tsx`
2. Create styles in `src/components/YourComponent.module.css`
3. Export from component folder or main barrel export
4. Document props with JSDoc comments
5. Add TypeScript annotations

### Testing Components

```typescript
// Example unit test
import { render, screen } from '@testing-library/react';
import { Button } from '@/components';

describe('Button', () => {
  it('renders correctly', () => {
    render(<Button>Click me</Button>);
    expect(screen.getByRole('button')).toBeInTheDocument();
  });
});
```

## Environment Configuration

Backend connection configured via environment variables:

```bash
# .env or environment
VITE_API_URL=http://localhost:8080
VITE_API_TIMEOUT=30000
```

Access in code:

```typescript
import { API_BASE_URL } from '@/env';

const client = axios.create({
  baseURL: API_BASE_URL,
});
```

## Accessibility

- Semantic HTML (`<button>`, `<nav>`, `<main>`, etc.)
- ARIA labels where needed
- Keyboard navigation throughout
- Color contrast verified (WCAG AA)
- Focus management in modals

## Browser Support

- Chrome/Edge 90+
- Firefox 88+
- Safari 14+
- Modern mobile browsers

## Troubleshooting

### API Connection Issues

```
Error: "Failed to fetch from http://localhost:8080"
Solution: Ensure backend is running and CORS configured
```

### TypeScript Errors

```bash
# Rebuild types
pnpm run type-check

# Clear cache and reinstall
rm -rf node_modules .pnpm-store
pnpm install
```

### Build Issues

```bash
# Clean build
rm -rf dist
pnpm run build

# Check for circular dependencies
pnpm run lint
```

## Contributing

1. Create feature branch: `git checkout -b feature/name`
2. Follow existing code style and patterns
3. Ensure TypeScript strict compliance
4. Run linting: `pnpm run lint`
5. Run tests: `pnpm run test`
6. Commit with descriptive message
7. Create pull request with clear description

## Resources

- [React Documentation](https://react.dev)
- [TypeScript Handbook](https://www.typescriptlang.org/docs/)
- [Vite Guide](https://vitejs.dev/guide/)
- [TanStack Query Docs](https://tanstack.com/query/latest)
- [Design System](../ARCHITECTURE.md#design-system)

## License

MIT License - see [LICENSE](../LICENSE) file for details.
