const baseUrl = '/api'

export async function post(url, data) {
  const response = await fetch(`${baseUrl}${url}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(data)
  })
  return response.json()
}

export async function get(url, params) {
  const query = new URLSearchParams(params).toString()
  const response = await fetch(`${baseUrl}${url}${query ? `?${query}` : ''}`)
  return response.json()
}
