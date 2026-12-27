import { ensureResponseOk } from './getErrorMessage'
import { requireSessionToken } from './session'

export async function deleteCandidateRequest(id, token) {
  const currentToken = requireSessionToken(token)
  const response = await fetch(`/candidates/${id}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${currentToken}` },
  })

  await ensureResponseOk(response)
}
