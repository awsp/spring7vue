# OpenAPI TypeScript Setup

## Overview
This project uses `openapi-typescript` and `openapi-fetch` to generate fully typed API clients from the Spring Boot backend's OpenAPI specification.

## Architecture

```
Spring Boot Backend (port 8080)
    ↓
OpenAPI Spec: /api/v3/api-docs
    ↓
openapi-typescript (generates types)
    ↓
src/api/schema.d.ts (TypeScript definitions)
    ↓
openapi-fetch + schema = Fully Typed API Client
```

## File Structure

```
src/api/
├── schema.d.ts       # Auto-generated (DO NOT EDIT)
├── client.ts         # Configured API client
├── config.ts         # API configuration
└── interceptors.ts   # Request/response interceptors
```

## Usage

### Basic Usage
```typescript
import { apiClient } from './api/client'

// ✨ Fully typed - no casting needed!
const { data, error } = await apiClient.GET('/foo')
// data is automatically typed as string | undefined
```

### All HTTP Methods
```typescript
// GET request
const { data } = await apiClient.GET('/endpoint')

// POST request
const { data } = await apiClient.POST('/endpoint', {
  body: { /* your data */ }
})

// PUT, DELETE, PATCH also available
```

## Type Regeneration

### Automatic Generation via Gradle (Recommended)
Types are **automatically generated** as part of the Gradle build process:

```bash
# Development - Generates types then starts server
./gradlew bootRun

# Build - Generates types as part of build
./gradlew build
```

**How it works:**
1. `generateOpenApiDocs` task starts Spring Boot temporarily and downloads OpenAPI spec to `build/openapi/openapi.json`
2. `generateFrontendTypes` task runs `openapi-typescript` on that file
3. TypeScript types are generated to `src/api/schema.d.ts`
4. Spring Boot continues to run (for `bootRun`) or build completes

### Manual Generation
If you need to regenerate types manually without Gradle:

```bash
# Option 1: From project root (uses Gradle task)
./gradlew generateFrontendTypes

# Option 2: From frontend directory (requires running server)
cd src/main/frontend
pnpm run generate-types
```

### When Types Are Regenerated

**Automatically:**
- ✅ Every time you run `./gradlew bootRun` (initial start)
- ✅ Every time you run `./gradlew build`
- ✅ **After every Java compilation** (including DevTools restarts!)
- ✅ When you explicitly run `./gradlew generateFrontendTypes`

**How DevTools Auto-Regeneration Works:**
1. You modify a Spring Boot controller
2. DevTools detects the change and recompiles
3. The `classes` task runs (compiles Java)
4. `generateTypesFromLiveEndpoint` task automatically runs after compilation
5. Types are regenerated from the live endpoint
6. Your TypeScript types stay in sync! 🎉

**Note:** The post-compile hook uses the **live endpoint** (`http://localhost:8080/api/v3/api-docs`), so it works seamlessly with DevTools restarts without requiring a full Gradle task chain.

## Configuration

### Development
- Backend: `http://localhost:8080`
- Frontend: `http://localhost:5173`
- Vite proxy: `/api` → `http://localhost:8080`

### Environment Variables
- `.env.development` - Uses Vite proxy (relative paths)
- `.env.production` - Set `VITE_API_BASE_URL` to production URL

## Key Features

✅ **Full Type Safety** - No casting, all endpoints typed  
✅ **Auto-complete** - IntelliSense for all endpoints  
✅ **Request/Response Logging** - Dev-only console logs  
✅ **Error Handling** - Centralized error interceptor  
✅ **Environment Config** - Easy backend URL switching  
✅ **Auto Type Sync** - Types regenerate on dev/build
