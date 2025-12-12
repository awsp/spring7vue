/**
 * Typed API Client
 * Fully typed API client using openapi-fetch with generated types
 */

import createClient from 'openapi-fetch'
import type { paths } from './schema'
import { API_CONFIG } from './config'
import { errorHandler, requestLogger, responseLogger, authInterceptor } from './interceptors'

/**
 * Create the typed API client
 * This client provides full TypeScript inference for all API endpoints
 */
export const apiClient = createClient<paths>({
  baseUrl: API_CONFIG.baseUrl,
})

// Register interceptors
apiClient.use(requestLogger)
apiClient.use(responseLogger)
apiClient.use(errorHandler)
apiClient.use(authInterceptor)

/**
 * Helper function to handle API responses
 * Extracts data or throws error
 */
export async function handleResponse<T>(
  response: Promise<{ data?: T; error?: unknown; response: Response }>,
): Promise<T> {
  const { data, error, response: res } = await response

  if (error || !res.ok) {
    throw new Error(`API Error: ${res.status} ${res.statusText}`)
  }

  return data as T
}

/**
 * Export the client as default for convenience
 */
export default apiClient
