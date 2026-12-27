import { ensureResponseOk } from './getErrorMessage'
import { requireSessionToken } from './session'

export async function updateCandidate(id, form, token) {
  const currentToken = requireSessionToken(token)
  const response = await fetch(`/candidates/${id}`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${currentToken}`,
    },
    body: JSON.stringify(form),
  })

  await ensureResponseOk(response)

  return response.json()
}
