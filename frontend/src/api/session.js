import { ApiError } from './getErrorMessage'

export const TOKEN_KEY = 'candidate-management-system.jwt'

export function readSessionToken() {
  return sessionStorage.getItem(TOKEN_KEY)
}

export function saveSessionToken(token) {
  sessionStorage.setItem(TOKEN_KEY, token)
}

export function clearSessionToken() {
  sessionStorage.removeItem(TOKEN_KEY)
}

export function requireSessionToken(expectedToken) {
  const storedToken = readSessionToken()
  if (!storedToken || storedToken !== expectedToken) {
    throw new ApiError('Your session is missing or invalid. Please sign in again.', 401)
  }
  return storedToken
}
