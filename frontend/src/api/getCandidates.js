import { ensureResponseOk } from './getErrorMessage'
import { requireSessionToken } from './session'

export async function getCandidates(token, signal, page = 0, size = 20) {
  const currentToken = requireSessionToken(token)
  const response = await fetch(`/candidates?page=${page}&size=${size}`, {
    signal,
    headers: { Authorization: `Bearer ${currentToken}` },
  })

  await ensureResponseOk(response)

  return response.json()
}
