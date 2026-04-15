const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

async function apiRequest(endpoint, options = {}) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    credentials: 'include',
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

export function getGoogleAdminLoginUrl() {
  return `${API_BASE_URL}/oauth2/authorization/google`
}

export function getAdminLogoutUrl() {
  return `${API_BASE_URL}/logout`
}

export async function fetchAdminSession() {
  return apiRequest('/api/admin/session')
}

export async function fetchProfiles() {
  return apiRequest('/api/profiles')
}

export async function createProfile(profileData) {
  return apiRequest('/api/admin/profiles', {
    method: 'POST',
    body: JSON.stringify(profileData),
  })
}

export async function updateProfile(id, profileData) {
  return apiRequest(`/api/admin/profiles/${id}`, {
    method: 'PUT',
    body: JSON.stringify(profileData),
  })
}

export async function fetchProjects() {
  return apiRequest('/api/projects')
}

export async function createProject(projectData) {
  return apiRequest('/api/admin/projects', {
    method: 'POST',
    body: JSON.stringify(projectData),
  })
}

export async function updateProject(id, projectData) {
  return apiRequest(`/api/admin/projects/${id}`, {
    method: 'PUT',
    body: JSON.stringify(projectData),
  })
}

export async function deleteProject(id) {
  return apiRequest(`/api/admin/projects/${id}`, {
    method: 'DELETE',
  })
}

export async function fetchSkills() {
  return apiRequest('/api/skills')
}

export async function createSkill(skillData) {
  return apiRequest('/api/admin/skills', {
    method: 'POST',
    body: JSON.stringify(skillData),
  })
}

export async function updateSkill(id, skillData) {
  return apiRequest(`/api/admin/skills/${id}`, {
    method: 'PUT',
    body: JSON.stringify(skillData),
  })
}

export async function deleteSkill(id) {
  return apiRequest(`/api/admin/skills/${id}`, {
    method: 'DELETE',
  })
}

export async function fetchCertificates() {
  return apiRequest('/api/certificates')
}

export async function createCertificate(certificateData) {
  return apiRequest('/api/admin/certificates', {
    method: 'POST',
    body: JSON.stringify(certificateData),
  })
}

export async function updateCertificate(id, certificateData) {
  return apiRequest(`/api/admin/certificates/${id}`, {
    method: 'PUT',
    body: JSON.stringify(certificateData),
  })
}

export async function deleteCertificate(id) {
  return apiRequest(`/api/admin/certificates/${id}`, {
    method: 'DELETE',
  })
}

export async function fetchAdminContactMessages() {
  return apiRequest('/api/admin/contact-messages')
}

export async function updateContactMessageReadStatus(id, read) {
  return apiRequest(`/api/admin/contact-messages/${id}/read`, {
    method: 'PATCH',
    body: JSON.stringify({ read }),
  })
}

export async function deleteContactMessage(id) {
  return apiRequest(`/api/admin/contact-messages/${id}`, {
    method: 'DELETE',
  })
}

export async function submitContactMessage(formData) {
  return apiRequest('/api/contact-messages', {
    method: 'POST',
    body: JSON.stringify(formData),
  })
}
