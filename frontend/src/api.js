let credentials = null

export function setCredentials(username, password) {
  credentials = btoa(`${username}:${password}`)
}

export function clearCredentials() {
  credentials = null
}

export async function api(path, options = {}) {
  const res = await fetch(`/api${path}`, {
    method: options.method || 'GET',
    headers: {
      'Content-Type': 'application/json',
      ...(credentials ? { Authorization: `Basic ${credentials}` } : {}),
    },
    body: options.body ? JSON.stringify(options.body) : undefined,
  })
  if (!res.ok) {
    const err = await res.json().catch(() => ({}))
    throw Object.assign(new Error(err.message || res.statusText), {
      status: res.status,
      fieldErrors: err.fieldErrors || {},
    })
  }
  return res.status === 204 ? null : res.json()
}