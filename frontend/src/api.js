const BASE_URL = 'http://localhost:8081/api/appeals'

export async function fetchAppeals() {
  const res = await fetch(BASE_URL)
  if (!res.ok) throw new Error('Failed to load appeals')
  return res.json()
}

export async function fetchAppeal(id) {
  const res = await fetch(`${BASE_URL}/${id}`)
  if (!res.ok) throw new Error('Failed to load appeal')
  return res.json()
}

export async function postResponse(id, response) {
  const res = await fetch(`${BASE_URL}/${id}/respond`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ response })
  })
  if (!res.ok) {
    const body = await res.json().catch(() => ({}))
    throw new Error(body.message || 'Failed to post response')
  }
  return res.json()
}
