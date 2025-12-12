/**
 * API Configuration
 * Centralized configuration for API base URL and settings
 */

// Get the API base URL from environment variables
// In development with Vite proxy, use relative path
// In production, use full backend URL
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

// Other API configuration
export const API_TIMEOUT = 30000 // 30 seconds

export const API_CONFIG = {
  baseUrl: API_BASE_URL,
  timeout: API_TIMEOUT,
} as const
