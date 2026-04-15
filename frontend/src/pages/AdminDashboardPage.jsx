import { useEffect, useState } from 'react'
import { pageContent } from '../assets/portfolioData'
import PageHeader from '../components/PageHeader'
import StatusMessage from '../components/StatusMessage'
import {
  createProfile,
  createProject,
  createSkill,
  createCertificate,
  deleteContactMessage,
  deleteProject,
  deleteSkill,
  deleteCertificate,
  fetchAdminContactMessages,
  fetchAdminSession,
  fetchCertificates,
  fetchProfiles,
  fetchProjects,
  fetchSkills,
  updateContactMessageReadStatus,
  updateProfile,
  updateProject,
  updateSkill,
  updateCertificate,
} from '../services/portfolioService'

const adminSections = [
  { id: 'profile', label: 'Profile' },
  { id: 'projects', label: 'Projects' },
  { id: 'skills', label: 'Skills' },
  { id: 'certificates', label: 'Certificates' },
  { id: 'messages', label: 'Messages' },
]

const emptyProfile = {
  id: '',
  fullName: '',
  headline: '',
  bio: '',
  email: '',
  phoneNumber: '',
  location: '',
  githubUrl: '',
  linkedInUrl: '',
}

const emptyProject = {
  id: '',
  title: '',
  description: '',
  technologies: '',
  githubUrl: '',
  liveDemoUrl: '',
  featured: false,
}

const emptySkill = {
  id: '',
  name: '',
  category: '',
  level: '',
}

const emptyCertificate = {
  id: '',
  title: '',
  issuer: '',
  issueDate: '',
  credentialUrl: '',
}

function AdminDashboardPage() {
  const [activeSection, setActiveSection] = useState('profile')
  const [profileDraft, setProfileDraft] = useState(emptyProfile)
  const [projectDrafts, setProjectDrafts] = useState([])
  const [skillDrafts, setSkillDrafts] = useState([])
  const [certificateDrafts, setCertificateDrafts] = useState([])
  const [messages, setMessages] = useState([])
  const [adminSession, setAdminSession] = useState(null)
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(true)
  const [isSavingProfile, setIsSavingProfile] = useState(false)
  const [savingProjectIndex, setSavingProjectIndex] = useState(null)
  const [deletingProjectIndex, setDeletingProjectIndex] = useState(null)
  const [savingSkillIndex, setSavingSkillIndex] = useState(null)
  const [deletingSkillIndex, setDeletingSkillIndex] = useState(null)
  const [savingCertificateIndex, setSavingCertificateIndex] = useState(null)
  const [deletingCertificateIndex, setDeletingCertificateIndex] = useState(null)
  const [updatingMessageId, setUpdatingMessageId] = useState('')
  const [deletingMessageId, setDeletingMessageId] = useState('')
  const [notice, setNotice] = useState({ type: '', message: '' })

  useEffect(() => {
    async function loadDashboardData() {
      setIsLoading(true)
      setError('')

      try {
        const session = await fetchAdminSession()
        setAdminSession(session)

        if (!session.devMode && !session.admin) {
          setError(
            'Sign in through Admin Login with your authorized Google account before opening the dashboard.'
          )
          return
        }

        const [profiles, projects, skills, certificates, adminMessages] = await Promise.all([
          fetchProfiles(),
          fetchProjects(),
          fetchSkills(),
          fetchCertificates(),
          fetchAdminContactMessages(),
        ])

        const primaryProfile = profiles[0] ?? null

        setProfileDraft(
          primaryProfile
            ? {
                id: primaryProfile.id ?? '',
                fullName: primaryProfile.fullName ?? '',
                headline: primaryProfile.headline ?? '',
                bio: primaryProfile.bio ?? '',
                email: primaryProfile.email ?? '',
                phoneNumber: primaryProfile.phoneNumber ?? '',
                location: primaryProfile.location ?? '',
                githubUrl: primaryProfile.githubUrl ?? '',
                linkedInUrl: primaryProfile.linkedInUrl ?? '',
              }
            : emptyProfile
        )

        setProjectDrafts(
          projects.map((project) => ({
            id: project.id,
            title: project.title ?? '',
            description: project.description ?? '',
            technologies: (project.technologies ?? []).join(', '),
            githubUrl: project.githubUrl ?? '',
            liveDemoUrl: project.liveDemoUrl ?? '',
            featured: Boolean(project.featured),
          }))
        )

        setSkillDrafts(
          skills.map((skill) => ({
            id: skill.id,
            name: skill.name ?? '',
            category: skill.category ?? '',
            level: skill.level ?? '',
          }))
        )

        setCertificateDrafts(
          certificates.map((certificate) => ({
            id: certificate.id,
            title: certificate.title ?? '',
            issuer: certificate.issuer ?? '',
            issueDate: certificate.issueDate ?? '',
            credentialUrl: certificate.credentialUrl ?? '',
          }))
        )

        setMessages(adminMessages)
      } catch {
        setError(
          'The dashboard could not load portfolio data from the backend. Make sure the backend is running in dev mode before using this admin workspace.'
        )
      } finally {
        setIsLoading(false)
      }
    }

    loadDashboardData()
  }, [])

  function showPendingSaveNotice(sectionLabel) {
    setNotice({
      type: 'success',
      message: `${sectionLabel} actions are working in dev mode right now. Google OAuth will protect the same admin APIs later.`,
    })
  }

  async function handleProfileSave() {
    setNotice({ type: '', message: '' })
    setIsSavingProfile(true)

    const profilePayload = {
      fullName: profileDraft.fullName,
      headline: profileDraft.headline,
      bio: profileDraft.bio,
      email: profileDraft.email,
      phoneNumber: profileDraft.phoneNumber,
      location: profileDraft.location,
      githubUrl: profileDraft.githubUrl,
      linkedInUrl: profileDraft.linkedInUrl,
    }

    try {
      const savedProfile = profileDraft.id
        ? await updateProfile(profileDraft.id, profilePayload)
        : await createProfile(profilePayload)

      setProfileDraft({
        id: savedProfile.id ?? '',
        fullName: savedProfile.fullName ?? '',
        headline: savedProfile.headline ?? '',
        bio: savedProfile.bio ?? '',
        email: savedProfile.email ?? '',
        phoneNumber: savedProfile.phoneNumber ?? '',
        location: savedProfile.location ?? '',
        githubUrl: savedProfile.githubUrl ?? '',
        linkedInUrl: savedProfile.linkedInUrl ?? '',
      })
      setNotice({
        type: 'success',
        message: 'Profile changes were saved successfully to the backend.',
      })
    } catch (saveError) {
      setNotice({
        type: 'error',
        message:
          saveError.message ||
          'Profile changes could not be saved. Make sure the backend is running in dev mode.',
      })
    } finally {
      setIsSavingProfile(false)
    }
  }

  function updateProjectDraft(index, field, value) {
    setProjectDrafts((currentDrafts) =>
      currentDrafts.map((draft, draftIndex) =>
        draftIndex === index ? { ...draft, [field]: value } : draft
      )
    )
  }

  async function handleProjectSave(index) {
    const projectDraft = projectDrafts[index]
    if (!projectDraft) {
      return
    }

    setNotice({ type: '', message: '' })
    setSavingProjectIndex(index)

    const projectPayload = {
      title: projectDraft.title,
      description: projectDraft.description,
      technologies: projectDraft.technologies
        .split(',')
        .map((technology) => technology.trim())
        .filter(Boolean),
      githubUrl: projectDraft.githubUrl.trim() || null,
      liveDemoUrl: projectDraft.liveDemoUrl.trim() || null,
      featured: Boolean(projectDraft.featured),
    }

    try {
      const savedProject = projectDraft.id
        ? await updateProject(projectDraft.id, projectPayload)
        : await createProject(projectPayload)

      setProjectDrafts((currentDrafts) =>
        currentDrafts.map((draft, draftIndex) =>
          draftIndex === index
            ? {
                id: savedProject.id ?? '',
                title: savedProject.title ?? '',
                description: savedProject.description ?? '',
                technologies: (savedProject.technologies ?? []).join(', '),
                githubUrl: savedProject.githubUrl ?? '',
                liveDemoUrl: savedProject.liveDemoUrl ?? '',
                featured: Boolean(savedProject.featured),
              }
            : draft
        )
      )
      setNotice({
        type: 'success',
        message: `Project "${savedProject.title}" was saved successfully.`,
      })
    } catch (saveError) {
      setNotice({
        type: 'error',
        message:
          saveError.message ||
          'Project changes could not be saved. Make sure the backend is running in dev mode.',
      })
    } finally {
      setSavingProjectIndex(null)
    }
  }

  async function handleProjectDelete(index) {
    const projectDraft = projectDrafts[index]
    if (!projectDraft) {
      return
    }

    if (!projectDraft.id) {
      setProjectDrafts((currentDrafts) =>
        currentDrafts.filter((_, draftIndex) => draftIndex !== index)
      )
      setNotice({
        type: 'success',
        message: 'Unsaved project draft was removed.',
      })
      return
    }

    setNotice({ type: '', message: '' })
    setDeletingProjectIndex(index)

    try {
      await deleteProject(projectDraft.id)
      setProjectDrafts((currentDrafts) =>
        currentDrafts.filter((_, draftIndex) => draftIndex !== index)
      )
      setNotice({
        type: 'success',
        message: `Project "${projectDraft.title}" was deleted successfully.`,
      })
    } catch (deleteError) {
      setNotice({
        type: 'error',
        message:
          deleteError.message ||
          'Project could not be deleted. Make sure the backend is running in dev mode.',
      })
    } finally {
      setDeletingProjectIndex(null)
    }
  }

  function updateSkillDraft(index, field, value) {
    setSkillDrafts((currentDrafts) =>
      currentDrafts.map((draft, draftIndex) =>
        draftIndex === index ? { ...draft, [field]: value } : draft
      )
    )
  }

  async function handleSkillSave(index) {
    const skillDraft = skillDrafts[index]
    if (!skillDraft) {
      return
    }

    setNotice({ type: '', message: '' })
    setSavingSkillIndex(index)

    const skillPayload = {
      name: skillDraft.name,
      category: skillDraft.category,
      level: skillDraft.level,
    }

    try {
      const savedSkill = skillDraft.id
        ? await updateSkill(skillDraft.id, skillPayload)
        : await createSkill(skillPayload)

      setSkillDrafts((currentDrafts) =>
        currentDrafts.map((draft, draftIndex) =>
          draftIndex === index
            ? {
                id: savedSkill.id ?? '',
                name: savedSkill.name ?? '',
                category: savedSkill.category ?? '',
                level: savedSkill.level ?? '',
              }
            : draft
        )
      )
      setNotice({
        type: 'success',
        message: `Skill "${savedSkill.name}" was saved successfully.`,
      })
    } catch (saveError) {
      setNotice({
        type: 'error',
        message:
          saveError.message ||
          'Skill changes could not be saved. Make sure the backend is running in dev mode.',
      })
    } finally {
      setSavingSkillIndex(null)
    }
  }

  async function handleSkillDelete(index) {
    const skillDraft = skillDrafts[index]
    if (!skillDraft) {
      return
    }

    if (!skillDraft.id) {
      setSkillDrafts((currentDrafts) => currentDrafts.filter((_, draftIndex) => draftIndex !== index))
      setNotice({
        type: 'success',
        message: 'Unsaved skill draft was removed.',
      })
      return
    }

    setNotice({ type: '', message: '' })
    setDeletingSkillIndex(index)

    try {
      await deleteSkill(skillDraft.id)
      setSkillDrafts((currentDrafts) => currentDrafts.filter((_, draftIndex) => draftIndex !== index))
      setNotice({
        type: 'success',
        message: `Skill "${skillDraft.name}" was deleted successfully.`,
      })
    } catch (deleteError) {
      setNotice({
        type: 'error',
        message:
          deleteError.message ||
          'Skill could not be deleted. Make sure the backend is running in dev mode.',
      })
    } finally {
      setDeletingSkillIndex(null)
    }
  }

  function updateCertificateDraft(index, field, value) {
    setCertificateDrafts((currentDrafts) =>
      currentDrafts.map((draft, draftIndex) =>
        draftIndex === index ? { ...draft, [field]: value } : draft
      )
    )
  }

  async function handleCertificateSave(index) {
    const certificateDraft = certificateDrafts[index]
    if (!certificateDraft) {
      return
    }

    setNotice({ type: '', message: '' })
    setSavingCertificateIndex(index)

    const certificatePayload = {
      title: certificateDraft.title,
      issuer: certificateDraft.issuer,
      issueDate: certificateDraft.issueDate,
      credentialUrl: certificateDraft.credentialUrl.trim() || null,
    }

    try {
      const savedCertificate = certificateDraft.id
        ? await updateCertificate(certificateDraft.id, certificatePayload)
        : await createCertificate(certificatePayload)

      setCertificateDrafts((currentDrafts) =>
        currentDrafts.map((draft, draftIndex) =>
          draftIndex === index
            ? {
                id: savedCertificate.id ?? '',
                title: savedCertificate.title ?? '',
                issuer: savedCertificate.issuer ?? '',
                issueDate: savedCertificate.issueDate ?? '',
                credentialUrl: savedCertificate.credentialUrl ?? '',
              }
            : draft
        )
      )
      setNotice({
        type: 'success',
        message: `Certificate "${savedCertificate.title}" was saved successfully.`,
      })
    } catch (saveError) {
      setNotice({
        type: 'error',
        message:
          saveError.message ||
          'Certificate changes could not be saved. Make sure the backend is running in dev mode.',
      })
    } finally {
      setSavingCertificateIndex(null)
    }
  }

  async function handleCertificateDelete(index) {
    const certificateDraft = certificateDrafts[index]
    if (!certificateDraft) {
      return
    }

    if (!certificateDraft.id) {
      setCertificateDrafts((currentDrafts) =>
        currentDrafts.filter((_, draftIndex) => draftIndex !== index)
      )
      setNotice({
        type: 'success',
        message: 'Unsaved certificate draft was removed.',
      })
      return
    }

    setNotice({ type: '', message: '' })
    setDeletingCertificateIndex(index)

    try {
      await deleteCertificate(certificateDraft.id)
      setCertificateDrafts((currentDrafts) =>
        currentDrafts.filter((_, draftIndex) => draftIndex !== index)
      )
      setNotice({
        type: 'success',
        message: `Certificate "${certificateDraft.title}" was deleted successfully.`,
      })
    } catch (deleteError) {
      setNotice({
        type: 'error',
        message:
          deleteError.message ||
          'Certificate could not be deleted. Make sure the backend is running in dev mode.',
      })
    } finally {
      setDeletingCertificateIndex(null)
    }
  }

  async function handleToggleMessageRead(messageId, nextReadState) {
    setNotice({ type: '', message: '' })
    setUpdatingMessageId(messageId)

    try {
      const updatedMessage = await updateContactMessageReadStatus(messageId, nextReadState)
      setMessages((currentMessages) =>
        currentMessages.map((message) => (message.id === messageId ? updatedMessage : message))
      )
      setNotice({
        type: 'success',
        message: `Message was marked as ${nextReadState ? 'read' : 'unread'}.`,
      })
    } catch (updateError) {
      setNotice({
        type: 'error',
        message:
          updateError.message ||
          'Message status could not be updated. Make sure the backend is running in dev mode.',
      })
    } finally {
      setUpdatingMessageId('')
    }
  }

  async function handleDeleteMessage(messageId) {
    setNotice({ type: '', message: '' })
    setDeletingMessageId(messageId)

    try {
      await deleteContactMessage(messageId)
      setMessages((currentMessages) =>
        currentMessages.filter((message) => message.id !== messageId)
      )
      setNotice({
        type: 'success',
        message: 'Message was deleted successfully.',
      })
    } catch (deleteError) {
      setNotice({
        type: 'error',
        message:
          deleteError.message ||
          'Message could not be deleted. Make sure the backend is running in dev mode.',
      })
    } finally {
      setDeletingMessageId('')
    }
  }

  function renderSection() {
    if (activeSection === 'profile') {
      return (
        <section className="rounded-[1.75rem] border border-slate-200 bg-white p-6 shadow-soft">
          <div className="flex items-center justify-between gap-4">
            <div>
              <h2 className="text-xl font-semibold text-brand-navy">Profile Management</h2>
              <p className="mt-2 text-sm leading-6 text-slate-600">
                Edit your main portfolio introduction, contact details, and public links.
              </p>
            </div>
            <button
              type="button"
              onClick={handleProfileSave}
              disabled={isSavingProfile}
              className="rounded-full bg-brand-navy px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800"
            >
              {isSavingProfile ? 'Saving...' : 'Save Profile'}
            </button>
          </div>

          <div className="mt-6 grid gap-4 md:grid-cols-2">
            <DashboardField
              label="Full Name"
              value={profileDraft.fullName}
              onChange={(value) => setProfileDraft((current) => ({ ...current, fullName: value }))}
            />
            <DashboardField
              label="Headline"
              value={profileDraft.headline}
              onChange={(value) => setProfileDraft((current) => ({ ...current, headline: value }))}
            />
            <DashboardField
              label="Email"
              type="email"
              value={profileDraft.email}
              onChange={(value) => setProfileDraft((current) => ({ ...current, email: value }))}
            />
            <DashboardField
              label="Phone Number"
              value={profileDraft.phoneNumber}
              onChange={(value) =>
                setProfileDraft((current) => ({ ...current, phoneNumber: value }))
              }
            />
            <DashboardField
              label="Location"
              value={profileDraft.location}
              onChange={(value) => setProfileDraft((current) => ({ ...current, location: value }))}
            />
            <DashboardField
              label="GitHub URL"
              value={profileDraft.githubUrl}
              onChange={(value) => setProfileDraft((current) => ({ ...current, githubUrl: value }))}
            />
            <DashboardField
              label="LinkedIn URL"
              value={profileDraft.linkedInUrl}
              onChange={(value) =>
                setProfileDraft((current) => ({ ...current, linkedInUrl: value }))
              }
            />
            <div className="md:col-span-2">
              <DashboardTextarea
                label="Bio"
                rows={6}
                value={profileDraft.bio}
                onChange={(value) => setProfileDraft((current) => ({ ...current, bio: value }))}
              />
            </div>
          </div>
        </section>
      )
    }

    if (activeSection === 'projects') {
      return (
        <section className="space-y-4">
          <DashboardSectionHeader
            title="Project Management"
            description="Create, edit, and delete project cards directly from the dashboard in dev mode. These same actions will later stay behind Google OAuth in production."
            actionLabel="Projects Ready"
            onAction={() => showPendingSaveNotice('Project')}
            secondaryActionLabel="Add Draft Project"
            onSecondaryAction={() =>
              setProjectDrafts((currentDrafts) => [
                ...currentDrafts,
                { ...emptyProject, id: '' },
              ])
            }
          />

          {projectDrafts.map((project, index) => (
            <article
              key={project.id ?? `project-draft-${index}`}
              className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
            >
              <div className="grid gap-4 md:grid-cols-2">
                <DashboardField
                  label="Title"
                  value={project.title}
                  onChange={(value) => updateProjectDraft(index, 'title', value)}
                />
                <DashboardField
                  label="Technologies"
                  helper="Use commas between technologies."
                  value={project.technologies}
                  onChange={(value) => updateProjectDraft(index, 'technologies', value)}
                />
                <div className="md:col-span-2">
                  <DashboardTextarea
                    label="Description"
                    rows={4}
                    value={project.description}
                    onChange={(value) => updateProjectDraft(index, 'description', value)}
                  />
                </div>
                <DashboardField
                  label="GitHub URL"
                  value={project.githubUrl}
                  onChange={(value) => updateProjectDraft(index, 'githubUrl', value)}
                />
                <DashboardField
                  label="Live Demo URL"
                  value={project.liveDemoUrl}
                  onChange={(value) => updateProjectDraft(index, 'liveDemoUrl', value)}
                />
                <label className="flex items-center gap-3 text-sm font-medium text-slate-700">
                  <input
                    type="checkbox"
                    checked={project.featured}
                    onChange={(event) =>
                      updateProjectDraft(index, 'featured', event.target.checked)
                    }
                    className="h-4 w-4 rounded border-slate-300 text-brand-accent focus:ring-brand-accent"
                  />
                  Mark as featured project
                </label>
                <div className="md:col-span-2 flex flex-wrap gap-3 pt-2">
                  <button
                    type="button"
                    onClick={() => handleProjectSave(index)}
                    disabled={savingProjectIndex === index}
                    className="rounded-full bg-brand-navy px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800"
                  >
                    {savingProjectIndex === index ? 'Saving...' : 'Save Project'}
                  </button>
                  <button
                    type="button"
                    onClick={() => handleProjectDelete(index)}
                    disabled={deletingProjectIndex === index}
                    className="rounded-full border border-red-200 px-5 py-2.5 text-sm font-semibold text-red-600 transition hover:border-red-300 hover:bg-red-50"
                  >
                    {deletingProjectIndex === index
                      ? 'Deleting...'
                      : project.id
                        ? 'Delete Project'
                        : 'Remove Draft'}
                  </button>
                </div>
              </div>
            </article>
          ))}
        </section>
      )
    }

    if (activeSection === 'skills') {
      return (
        <section className="space-y-4">
          <DashboardSectionHeader
            title="Skill Management"
            description="Create, edit, and delete skills directly from the dashboard in dev mode. These same actions will remain protected behind Google OAuth later."
            actionLabel="Skills Ready"
            onAction={() => showPendingSaveNotice('Skill')}
            secondaryActionLabel="Add Draft Skill"
            onSecondaryAction={() =>
              setSkillDrafts((currentDrafts) => [...currentDrafts, { ...emptySkill, id: '' }])
            }
          />

          <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            {skillDrafts.map((skill, index) => (
              <article
                key={skill.id ?? `skill-draft-${index}`}
                className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
              >
                <div className="space-y-4">
                  <DashboardField
                    label="Skill Name"
                    value={skill.name}
                    onChange={(value) => updateSkillDraft(index, 'name', value)}
                  />
                  <DashboardField
                    label="Category"
                    value={skill.category}
                    onChange={(value) => updateSkillDraft(index, 'category', value)}
                  />
                  <DashboardField
                    label="Level"
                    value={skill.level}
                    onChange={(value) => updateSkillDraft(index, 'level', value)}
                  />
                  <div className="flex flex-wrap gap-3 pt-2">
                    <button
                      type="button"
                      onClick={() => handleSkillSave(index)}
                      disabled={savingSkillIndex === index}
                      className="rounded-full bg-brand-navy px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800"
                    >
                      {savingSkillIndex === index ? 'Saving...' : 'Save Skill'}
                    </button>
                    <button
                      type="button"
                      onClick={() => handleSkillDelete(index)}
                      disabled={deletingSkillIndex === index}
                      className="rounded-full border border-red-200 px-5 py-2.5 text-sm font-semibold text-red-600 transition hover:border-red-300 hover:bg-red-50"
                    >
                      {deletingSkillIndex === index
                        ? 'Deleting...'
                        : skill.id
                          ? 'Delete Skill'
                          : 'Remove Draft'}
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </section>
      )
    }

    if (activeSection === 'certificates') {
      return (
        <section className="space-y-4">
          <DashboardSectionHeader
            title="Certificate Management"
            description="Create, edit, and delete certificate entries directly from the dashboard in dev mode. These same actions will remain behind Google OAuth later."
            actionLabel="Certificates Ready"
            onAction={() => showPendingSaveNotice('Certificate')}
            secondaryActionLabel="Add Draft Certificate"
            onSecondaryAction={() =>
              setCertificateDrafts((currentDrafts) => [
                ...currentDrafts,
                { ...emptyCertificate, id: '' },
              ])
            }
          />

          {certificateDrafts.map((certificate, index) => (
            <article
              key={certificate.id ?? `certificate-draft-${index}`}
              className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
            >
              <div className="grid gap-4 md:grid-cols-2">
                <DashboardField
                  label="Title"
                  value={certificate.title}
                  onChange={(value) => updateCertificateDraft(index, 'title', value)}
                />
                <DashboardField
                  label="Issuer"
                  value={certificate.issuer}
                  onChange={(value) => updateCertificateDraft(index, 'issuer', value)}
                />
                <DashboardField
                  label="Issue Date"
                  type="date"
                  value={certificate.issueDate}
                  onChange={(value) => updateCertificateDraft(index, 'issueDate', value)}
                />
                <DashboardField
                  label="Credential URL"
                  value={certificate.credentialUrl}
                  onChange={(value) => updateCertificateDraft(index, 'credentialUrl', value)}
                />
                <div className="md:col-span-2 flex flex-wrap gap-3 pt-2">
                  <button
                    type="button"
                    onClick={() => handleCertificateSave(index)}
                    disabled={savingCertificateIndex === index}
                    className="rounded-full bg-brand-navy px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800"
                  >
                    {savingCertificateIndex === index ? 'Saving...' : 'Save Certificate'}
                  </button>
                  <button
                    type="button"
                    onClick={() => handleCertificateDelete(index)}
                    disabled={deletingCertificateIndex === index}
                    className="rounded-full border border-red-200 px-5 py-2.5 text-sm font-semibold text-red-600 transition hover:border-red-300 hover:bg-red-50"
                  >
                    {deletingCertificateIndex === index
                      ? 'Deleting...'
                      : certificate.id
                        ? 'Delete Certificate'
                        : 'Remove Draft'}
                  </button>
                </div>
              </div>
            </article>
          ))}
        </section>
      )
    }

    return (
      <section className="space-y-4">
        <DashboardSectionHeader
          title="Message Review"
          description="Review contact form submissions, mark messages as read or unread, and remove spam or resolved messages. These actions work in dev mode now and will stay protected by Google OAuth later."
          actionLabel="Messages Ready"
          onAction={() => showPendingSaveNotice('Message review')}
        />

        {messages.length === 0 ? (
          <article className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft">
            <p className="text-sm leading-6 text-slate-600">
              No contact messages have been submitted yet. When someone uses the contact form,
              their message will appear here.
            </p>
          </article>
        ) : (
          messages.map((message) => (
            <article
              key={message.id}
              className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
            >
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <div className="flex flex-wrap items-center gap-3">
                    <h3 className="text-lg font-semibold text-brand-navy">{message.name}</h3>
                    <span
                      className={`rounded-full px-3 py-1 text-xs font-semibold ${
                        message.read
                          ? 'bg-emerald-100 text-emerald-700'
                          : 'bg-amber-100 text-amber-700'
                      }`}
                    >
                      {message.read ? 'Read' : 'Unread'}
                    </span>
                  </div>
                  <p className="mt-2 text-sm font-medium text-slate-700">{message.email}</p>
                  <p className="mt-1 text-xs uppercase tracking-[0.2em] text-slate-400">
                    Submitted {formatMessageDate(message.submittedAt)}
                  </p>
                </div>

                <div className="flex flex-wrap gap-3">
                  <button
                    type="button"
                    onClick={() => handleToggleMessageRead(message.id, !message.read)}
                    disabled={updatingMessageId === message.id}
                    className="rounded-full border border-slate-300 px-5 py-2.5 text-sm font-semibold text-slate-700 transition hover:border-brand-accent hover:text-brand-accent"
                  >
                    {updatingMessageId === message.id
                      ? 'Updating...'
                      : message.read
                        ? 'Mark as Unread'
                        : 'Mark as Read'}
                  </button>
                  <button
                    type="button"
                    onClick={() => handleDeleteMessage(message.id)}
                    disabled={deletingMessageId === message.id}
                    className="rounded-full border border-red-200 px-5 py-2.5 text-sm font-semibold text-red-600 transition hover:border-red-300 hover:bg-red-50"
                  >
                    {deletingMessageId === message.id ? 'Deleting...' : 'Delete Message'}
                  </button>
                </div>
              </div>

              <div className="mt-5 rounded-[1.25rem] bg-slate-50 p-4">
                <p className="text-sm leading-7 text-slate-700">{message.message}</p>
              </div>
            </article>
          ))
        )}
      </section>
    )
  }

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.adminDashboard.eyebrow}
        title="Admin Dashboard Preview"
        description="This dashboard now loads your current portfolio data and gives you an editable workspace. In dev mode it stays open locally, and outside dev mode it expects Google OAuth admin login."
      />

      {adminSession && !adminSession.devMode ? (
        <StatusMessage
          title={adminSession.admin ? 'Authorized admin session' : 'Google admin login required'}
          description={
            adminSession.admin
              ? `Signed in as ${adminSession.email || adminSession.name || 'the authorized admin account'}.`
              : 'Use the Admin Login page to sign in with your authorized Google account before managing portfolio content.'
          }
          tone={adminSession.admin ? 'success' : 'warning'}
        />
      ) : null}

      {error ? (
        <StatusMessage title="Dashboard data unavailable" description={error} tone="error" />
      ) : null}

      {notice.message ? (
        <StatusMessage
          title={notice.type === 'error' ? 'Save failed' : 'Dashboard update'}
          description={notice.message}
          tone={notice.type === 'error' ? 'error' : 'success'}
        />
      ) : null}

      {isLoading ? (
        <StatusMessage
          title="Loading dashboard"
          description="Fetching your current portfolio data so the admin workspace reflects what is already public."
        />
      ) : (
        <div className="grid gap-6 lg:grid-cols-[260px_1fr]">
          <aside className="rounded-[1.75rem] border border-slate-200 bg-white p-4 shadow-soft">
            <nav className="space-y-2">
              {adminSections.map((section) => (
                <button
                  key={section.id}
                  type="button"
                  onClick={() => setActiveSection(section.id)}
                  className={`w-full rounded-2xl px-4 py-3 text-left text-sm font-semibold transition ${
                    activeSection === section.id
                      ? 'bg-brand-navy text-white'
                      : 'bg-slate-50 text-slate-700 hover:bg-slate-100'
                  }`}
                >
                  {section.label}
                </button>
              ))}
            </nav>
          </aside>

          <div className="space-y-6">{renderSection()}</div>
        </div>
      )}
    </div>
  )
}

function formatMessageDate(dateValue) {
  if (!dateValue) {
    return 'date unavailable'
  }

  return new Intl.DateTimeFormat('en-US', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(dateValue))
}

function DashboardSectionHeader({
  title,
  description,
  actionLabel,
  onAction,
  secondaryActionLabel,
  onSecondaryAction,
}) {
  return (
    <div className="rounded-[1.75rem] border border-slate-200 bg-white p-6 shadow-soft">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h2 className="text-xl font-semibold text-brand-navy">{title}</h2>
          <p className="mt-2 max-w-3xl text-sm leading-6 text-slate-600">{description}</p>
        </div>
        <div className="flex flex-wrap gap-3">
          {secondaryActionLabel ? (
            <button
              type="button"
              onClick={onSecondaryAction}
              className="rounded-full border border-slate-300 px-5 py-2.5 text-sm font-semibold text-slate-700 transition hover:border-brand-accent hover:text-brand-accent"
            >
              {secondaryActionLabel}
            </button>
          ) : null}
          <button
            type="button"
            onClick={onAction}
            className="rounded-full bg-brand-navy px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800"
          >
            {actionLabel}
          </button>
        </div>
      </div>
    </div>
  )
}

function DashboardField({ label, value, onChange, helper = '', type = 'text' }) {
  return (
    <label className="flex flex-col gap-2 text-sm font-medium text-slate-700">
      {label}
      <input
        type={type}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        className="rounded-2xl border border-slate-300 px-4 py-3 outline-none transition focus:border-brand-accent"
      />
      {helper ? <span className="text-xs leading-5 text-slate-500">{helper}</span> : null}
    </label>
  )
}

function DashboardTextarea({ label, value, onChange, rows = 4 }) {
  return (
    <label className="flex flex-col gap-2 text-sm font-medium text-slate-700">
      {label}
      <textarea
        rows={rows}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        className="rounded-2xl border border-slate-300 px-4 py-3 outline-none transition focus:border-brand-accent"
      />
    </label>
  )
}

export default AdminDashboardPage
