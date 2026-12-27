export async function getErrorMessage(response) {
  const body = await response.text()
  return body || `Request failed with status ${response.status}`
}

export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export async function ensureResponseOk(response) {
  if (response.ok) {
    return
  }

  const message =
    response.status === 401
      ? 'Your session is invalid or has expired. Please sign in again.'
      : await getErrorMessage(response)
  throw new ApiError(message, response.status)
}
