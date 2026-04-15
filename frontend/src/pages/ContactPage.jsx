import { useEffect, useState } from 'react'
import { pageContent } from '../assets/portfolioData'
import PageHeader from '../components/PageHeader'
import StatusMessage from '../components/StatusMessage'
import { fetchProfiles, getApiBaseUrl, submitContactMessage } from '../services/portfolioService'

function ContactPage() {
  const [profile, setProfile] = useState(null)
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    message: '',
  })
  const [status, setStatus] = useState({
    type: '',
    message: '',
  })
  const [isSubmitting, setIsSubmitting] = useState(false)

  useEffect(() => {
    async function loadProfile() {
      try {
        const profiles = await fetchProfiles()
        setProfile(profiles[0] ?? null)
      } catch {
        setProfile(null)
      }
    }

    loadProfile()
  }, [])

  function handleChange(event) {
    const { name, value } = event.target
    setFormData((currentData) => ({
      ...currentData,
      [name]: value,
    }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setIsSubmitting(true)
    setStatus({ type: '', message: '' })

    try {
      await submitContactMessage(formData)
      setFormData({
        name: '',
        email: '',
        message: '',
      })
      setStatus({
        type: 'success',
        message: 'Your message was sent successfully.',
      })
    } catch {
      setStatus({
        type: 'error',
        message:
          'The contact form could not reach the backend. Make sure the Spring Boot server is running on ' +
          getApiBaseUrl() +
          '.',
      })
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.contact.eyebrow}
        title={pageContent.contact.title}
        description={pageContent.contact.description}
      />

      {status.message ? (
        <StatusMessage
          title={status.type === 'success' ? 'Message sent' : 'Message not sent'}
          description={status.message}
          tone={status.type === 'success' ? 'success' : 'error'}
        />
      ) : null}

      <section className="grid gap-6 lg:grid-cols-[0.8fr_1.2fr]">
        <article className="rounded-[2rem] border border-slate-200 bg-white p-8 shadow-soft">
          <h2 className="text-xl font-semibold text-brand-navy">Contact Details</h2>
          <div className="mt-6 space-y-4 text-sm leading-6 text-slate-600">
            {profile?.email ? (
              <p>
                <span className="font-semibold text-brand-navy">Email:</span> {profile.email}
              </p>
            ) : null}
            {profile?.phoneNumber ? (
              <p>
                <span className="font-semibold text-brand-navy">Phone:</span> {profile.phoneNumber}
              </p>
            ) : null}
            {profile?.location ? (
              <p>
                <span className="font-semibold text-brand-navy">Location:</span> {profile.location}
              </p>
            ) : null}
            {profile?.githubUrl ? (
              <p>
                <a
                  href={profile.githubUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="font-semibold text-brand-accent"
                >
                  GitHub Profile
                </a>
              </p>
            ) : null}
            {profile?.linkedInUrl ? (
              <p>
                <a
                  href={profile.linkedInUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="font-semibold text-brand-accent"
                >
                  LinkedIn Profile
                </a>
              </p>
            ) : null}
          </div>
        </article>

        <article className="rounded-[2rem] border border-slate-200 bg-white p-8 shadow-soft">
          <form className="grid gap-5 md:grid-cols-2" onSubmit={handleSubmit}>
            <label className="flex flex-col gap-2 text-sm font-medium text-slate-700">
              Name
              <input
                type="text"
                name="name"
                placeholder="Your name"
                value={formData.name}
                onChange={handleChange}
                className="rounded-2xl border border-slate-300 px-4 py-3 outline-none transition focus:border-brand-accent"
              />
            </label>

            <label className="flex flex-col gap-2 text-sm font-medium text-slate-700">
              Email
              <input
                type="email"
                name="email"
                placeholder="you@example.com"
                value={formData.email}
                onChange={handleChange}
                className="rounded-2xl border border-slate-300 px-4 py-3 outline-none transition focus:border-brand-accent"
              />
            </label>

            <label className="flex flex-col gap-2 text-sm font-medium text-slate-700 md:col-span-2">
              Message
              <textarea
                name="message"
                rows="5"
                placeholder="Write your message here"
                value={formData.message}
                onChange={handleChange}
                className="rounded-2xl border border-slate-300 px-4 py-3 outline-none transition focus:border-brand-accent"
              />
            </label>

            <button
              type="submit"
              className="w-full rounded-full bg-brand-navy px-6 py-3 text-sm font-semibold text-white transition hover:bg-slate-800 md:w-fit"
              disabled={isSubmitting}
            >
              {isSubmitting ? 'Sending...' : 'Send Message'}
            </button>
          </form>
        </article>
      </section>
    </div>
  )
}

export default ContactPage
