import { useEffect, useState } from 'react'
import { pageContent } from '../assets/portfolioData'
import PageHeader from '../components/PageHeader'
import StatusMessage from '../components/StatusMessage'
import {
  createProfile,
  fetchCertificates,
  fetchProfiles,
  fetchProjects,
  fetchSkills,
  updateProfile,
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
  title: '',
  description: '',
  technologies: '',
  githubUrl: '',
  liveDemoUrl: '',
  featured: false,
}

const emptySkill = {
  name: '',
  category: '',
  level: '',
}

const emptyCertificate = {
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
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(true)
  const [isSavingProfile, setIsSavingProfile] = useState(false)
  const [notice, setNotice] = useState({ type: '', message: '' })

  useEffect(() => {
    async function loadDashboardData() {
      setIsLoading(true)
      setError('')

      try {
        const [profiles, projects, skills, certificates] = await Promise.all([
          fetchProfiles(),
          fetchProjects(),
          fetchSkills(),
          fetchCertificates(),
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
      } catch {
        setError(
          'The dashboard could not load portfolio data from the backend. Make sure the public API is running before using this admin preview.'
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
      message: `${sectionLabel} edits are ready in the UI, but saving to the protected admin API will be connected after Google OAuth is added.`,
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

  function updateSkillDraft(index, field, value) {
    setSkillDrafts((currentDrafts) =>
      currentDrafts.map((draft, draftIndex) =>
        draftIndex === index ? { ...draft, [field]: value } : draft
      )
    )
  }

  function updateCertificateDraft(index, field, value) {
    setCertificateDrafts((currentDrafts) =>
      currentDrafts.map((draft, draftIndex) =>
        draftIndex === index ? { ...draft, [field]: value } : draft
      )
    )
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
            description="Review and edit each project card before we connect create, update, and delete actions to the protected admin API."
            actionLabel="Save Projects"
            onAction={() => showPendingSaveNotice('Project')}
            secondaryActionLabel="Add Draft Project"
            onSecondaryAction={() =>
              setProjectDrafts((currentDrafts) => [...currentDrafts, { ...emptyProject }])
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
            description="Maintain your skill list and categories in one place before we connect live save support."
            actionLabel="Save Skills"
            onAction={() => showPendingSaveNotice('Skill')}
            secondaryActionLabel="Add Draft Skill"
            onSecondaryAction={() => setSkillDrafts((currentDrafts) => [...currentDrafts, { ...emptySkill }])}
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
            description="Edit achievement and certification entries before secure admin save support is enabled."
            actionLabel="Save Certificates"
            onAction={() => showPendingSaveNotice('Certificate')}
            secondaryActionLabel="Add Draft Certificate"
            onSecondaryAction={() =>
              setCertificateDrafts((currentDrafts) => [...currentDrafts, { ...emptyCertificate }])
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
              </div>
            </article>
          ))}
        </section>
      )
    }

    return (
      <section className="rounded-[1.75rem] border border-slate-200 bg-white p-6 shadow-soft">
        <h2 className="text-xl font-semibold text-brand-navy">Message Review</h2>
        <p className="mt-3 text-sm leading-6 text-slate-600">
          Contact message review will be connected after admin authentication is enabled, because
          those endpoints are protected under `/api/admin/contact-messages`.
        </p>
        <div className="mt-6 rounded-[1.25rem] border border-dashed border-slate-300 bg-slate-50 p-5">
          <p className="text-sm leading-6 text-slate-600">
            Next step here: add Google OAuth login, store the admin session, then load and manage
            inbox messages safely from the backend.
          </p>
        </div>
      </section>
    )
  }

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.adminDashboard.eyebrow}
        title="Admin Dashboard Preview"
        description="This dashboard now loads your current portfolio data and gives you an editable workspace. The next backend integration step is connecting these draft changes to authenticated admin save actions."
      />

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
