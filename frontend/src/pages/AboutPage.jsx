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
              {profile.phoneNumber ? (
                <div>
                  <h2 className="text-lg font-semibold text-brand-navy">Phone</h2>
                  <p className="mt-2 text-sm leading-6 text-slate-600">{profile.phoneNumber}</p>
                </div>
              ) : null}
              <div>
                <h2 className="text-lg font-semibold text-brand-navy">Location</h2>
                <p className="mt-2 text-sm leading-6 text-slate-600">{profile.location}</p>
              </div>
              <div className="flex flex-wrap gap-3 pt-2">
                {profile.githubUrl ? (
                  <a
                    href={profile.githubUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="rounded-full border border-slate-300 px-4 py-2 text-sm font-semibold text-slate-700 transition hover:border-brand-accent hover:text-brand-accent"
                  >
                    GitHub
                  </a>
                ) : null}
                {profile.linkedInUrl ? (
                  <a
                    href={profile.linkedInUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="rounded-full border border-slate-300 px-4 py-2 text-sm font-semibold text-slate-700 transition hover:border-brand-accent hover:text-brand-accent"
                  >
                    LinkedIn
                  </a>
                ) : null}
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
              <div className="mt-3 space-y-3 text-sm leading-6 text-slate-600">
                <p className="font-semibold text-slate-800">
                  Part-Time Data Analyst at MAANA Company
                  <span className="ml-2 font-normal text-slate-500">2023 - 2025</span>
                </p>
                <ul className="list-disc space-y-2 pl-5">
                  <li>Analyzed datasets to generate monthly, weekly, and quarterly reports.</li>
                  <li>Collected and processed community-based activity data with 1000+ records.</li>
                  <li>Created interactive dashboards and visual reports in Power BI.</li>
                  <li>Presented clear data insights to support management decision-making.</li>
                  <li>Supported outsourced client operations with data-driven reporting.</li>
                </ul>
              </div>
            </article>
            <article className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft">
              <h2 className="text-lg font-semibold text-brand-navy">Education and Certifications</h2>
              <div className="mt-3 space-y-4 text-sm leading-6 text-slate-600">
                <div>
                  <p className="font-semibold text-slate-800">
                    BSc (Hons) in Information Technology Specialized in Data Science
                    <span className="ml-2 font-normal text-slate-500">2023 - 2027</span>
                  </p>
                  <p>Sri Lanka Institute of Information Technology (SLIIT) | CGPA 3.28</p>
                  <ul className="mt-2 list-disc space-y-1 pl-5">
                    <li>Year 2 Semester 2: GPA 3.24</li>
                    <li>Year 2 Semester 1: GPA 3.03</li>
                    <li>Year 1 Semester 2: GPA 2.88</li>
                    <li>Dean&apos;s List - Year 1 Semester 1: GPA 3.76</li>
                  </ul>
                </div>
                <div>
                  <p className="font-semibold text-slate-800">School Qualifications</p>
                  <p>Saranath College Kuliyapitiya</p>
                  <ul className="mt-2 list-disc space-y-1 pl-5">
                    <li>G.C.E. O/L (2017): 8 A&apos;s including IT, B for Commerce</li>
                    <li>G.C.E. A/L (2021): 2 C&apos;s in Physics and Chemistry, S in Biology</li>
                  </ul>
                </div>
              </div>
            </article>
          </div>
        </section>
      ) : null}
    </div>
  )
}

export default AboutPage
