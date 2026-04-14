const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

async function apiRequest(endpoint, options = {}) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers ?? {}),
    },
    ...options,
  })

  if (!response.ok) {
    const errorMessage = await response.text()
    throw new Error(errorMessage || 'Something went wrong while contacting the server.')
  }

  if (response.status === 204) {
    return null
  }

  return response.json()
}

export function getApiBaseUrl() {
  return API_BASE_URL
}

export async function fetchProfiles() {
  return apiRequest('/api/profiles')
}

export async function fetchProjects() {
  return apiRequest('/api/projects')
}

export async function fetchSkills() {
  return apiRequest('/api/skills')
}

export async function fetchCertificates() {
  return apiRequest('/api/certificates')
}

export async function submitContactMessage(formData) {
  return apiRequest('/api/contact-messages', {
    method: 'POST',
    body: JSON.stringify(formData),
  })
}
