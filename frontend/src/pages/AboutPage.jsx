import { useEffect, useState } from 'react'
import profilePhoto from '../assets/profile-photo.jpeg'
import { pageContent } from '../assets/portfolioData'
import PageHeader from '../components/PageHeader'
import StatusMessage from '../components/StatusMessage'
import { fetchProfiles } from '../services/portfolioService'

function AboutPage() {
  const [profile, setProfile] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadProfile() {
      try {
        const profiles = await fetchProfiles()
        setProfile(profiles[0] ?? null)
      } catch {
        setError('Profile details are currently unavailable from the backend.')
      }
    }

    loadProfile()
  }, [])

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.about.eyebrow}
        title={profile?.fullName ? `Meet ${profile.fullName}` : pageContent.about.title}
        description={profile?.bio || pageContent.about.description}
      />

      {error ? (
        <StatusMessage title="Profile data unavailable" description={error} tone="error" />
      ) : null}

      {profile ? (
        <section className="grid gap-6 lg:grid-cols-[0.9fr_1.1fr]">
          <article className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft">
            <div className="overflow-hidden rounded-[1.25rem]">
              <img
                src={profilePhoto}
                alt="Raweesha Madushani profile portrait"
                className="h-[26rem] w-full object-cover object-top"
              />
            </div>
            <div className="mt-6 space-y-4">
              <div>
                <h2 className="text-lg font-semibold text-brand-navy">Email</h2>
                <p className="mt-2 text-sm leading-6 text-slate-600">{profile.email}</p>
              </div>
              <div>
                <h2 className="text-lg font-semibold text-brand-navy">Location</h2>
                <p className="mt-2 text-sm leading-6 text-slate-600">{profile.location}</p>
              </div>
            </div>
          </article>
          <div className="grid gap-6">
            <article className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft">
              <h2 className="text-lg font-semibold text-brand-navy">Headline</h2>
              <p className="mt-3 text-sm leading-6 text-slate-600">{profile.headline}</p>
            </article>
            <article className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft">
              <h2 className="text-lg font-semibold text-brand-navy">Education</h2>
              <p className="mt-3 text-sm leading-6 text-slate-600">
                BSc (Hons) in Information Technology specialized in Data Science at SLIIT
                with a current CGPA of 3.28.
              </p>
            </article>
            <article className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft">
              <h2 className="text-lg font-semibold text-brand-navy">Experience</h2>
              <p className="mt-3 text-sm leading-6 text-slate-600">
                Part-time Data Analyst experience focused on reporting, dashboard creation,
                data processing, and presenting insights for data-driven decisions.
              </p>
            </article>
          </div>
        </section>
      ) : null}
    </div>
  )
}

export default AboutPage
