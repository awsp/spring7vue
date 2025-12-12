/**
 * API Interceptors
 * Request/response interceptors for error handling, logging, and authentication
 */

import type { Middleware } from 'openapi-fetch'

/**
 * Error handler interceptor
 * Provides consistent error handling across all API calls
 */
export const errorHandler: Middleware = {
  async onResponse({ response }) {
    if (!response.ok) {
      const error = {
        status: response.status,
        statusText: response.statusText,
        url: response.url,
      }

      // Log error in development
      if (import.meta.env.DEV) {
        console.error('API Error:', error)
      }

      // You can add custom error handling here
      // For example, redirect to login on 401, show toast notifications, etc.
    }
    return response
  },
}

/**
 * Request logger interceptor (development only)
 * Logs all API requests for debugging
 */
export const requestLogger: Middleware = {
  async onRequest({ request }) {
    if (import.meta.env.DEV) {
      console.log(`🌐 ${request.method} ${request.url}`)
    }
    return request
  },
}

/**
 * Response logger interceptor (development only)
 * Logs all API responses for debugging
 */
export const responseLogger: Middleware = {
  async onResponse({ response }) {
    if (import.meta.env.DEV) {
      const status = response.ok ? '✅' : '❌'
      console.log(`${status} ${response.status} ${response.url}`)
    }
    return response
  },
}

/**
 * Authentication interceptor (placeholder)
 * Add authentication headers to requests
 */
export const authInterceptor: Middleware = {
  async onRequest({ request }) {
    // Add authentication logic here
    // For example:
    // const token = localStorage.getItem('authToken')
    // if (token) {
    //   request.headers.set('Authorization', `Bearer ${token}`)
    // }
    return request
  },
}
