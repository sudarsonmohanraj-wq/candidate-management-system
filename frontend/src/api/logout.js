import { ensureResponseOk } from './getErrorMessage'

export async function logout(token) {
  const response = await fetch('/auth/logout', {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` },
  })

  if (response.status === 401) {
    return
  }
  await ensureResponseOk(response)
}
