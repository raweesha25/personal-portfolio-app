import { Link } from 'react-router-dom'
import profilePhoto from '../assets/profile-photo.jpeg'
import { heroContent, highlights } from '../assets/portfolioData'

function HeroSection({ profile }) {
  const title = profile?.headline || heroContent.title
  const description = profile?.bio || heroContent.description
  const badgeText = profile?.location
    ? `${heroContent.badge} | ${profile.location}`
    : heroContent.badge
  const _badge = profile?.location
    ? `${heroContent.badge} • ${profile.location}`
    : heroContent.badge

  return (
    <section className="grid gap-10 lg:grid-cols-[1.2fr_0.8fr] lg:items-center">
      <div className="space-y-6">
        <span className="inline-flex rounded-full border border-blue-200 bg-white px-4 py-2 text-sm font-semibold text-blue-700 shadow-sm">
          {badgeText}
        </span>

        <div className="space-y-4">
          <h1 className="max-w-3xl text-4xl font-bold tracking-tight text-brand-navy sm:text-5xl">
            {title}
          </h1>
          <p className="max-w-2xl text-lg leading-8 text-slate-600">
            {description}
          </p>
          {profile?.fullName ? (
            <p className="text-sm font-semibold uppercase tracking-[0.3em] text-slate-500">
              {profile.fullName}
            </p>
          ) : null}
        </div>

        <div className="flex flex-wrap gap-3">
          <Link
            to={heroContent.primaryAction.to}
            className="rounded-full bg-brand-accent px-6 py-3 text-sm font-semibold text-white shadow-soft transition hover:bg-blue-700"
          >
            {heroContent.primaryAction.label}
          </Link>
          <Link
            to={heroContent.secondaryAction.to}
            className="rounded-full border border-slate-300 bg-white px-6 py-3 text-sm font-semibold text-slate-700 transition hover:border-brand-accent hover:text-brand-accent"
          >
            {heroContent.secondaryAction.label}
          </Link>
        </div>

        {profile?.githubUrl || profile?.linkedInUrl ? (
          <div className="flex flex-wrap gap-4 text-sm font-semibold text-brand-accent">
            {profile.githubUrl ? (
              <a href={profile.githubUrl} target="_blank" rel="noreferrer">
                GitHub
              </a>
            ) : null}
            {profile.linkedInUrl ? (
              <a href={profile.linkedInUrl} target="_blank" rel="noreferrer">
                LinkedIn
              </a>
            ) : null}
          </div>
        ) : null}
      </div>

      <div className="rounded-[2rem] border border-white/80 bg-white/80 p-6 shadow-soft">
        <div className="rounded-[1.5rem] bg-brand-navy p-6 text-white">
          <div className="flex flex-col gap-6">
            <div className="mx-auto w-full max-w-xs overflow-hidden rounded-[1.5rem] border border-white/10 bg-white/5">
              <img
                src={profilePhoto}
                alt="Raweesha Madushani profile portrait"
                className="h-[26rem] w-full object-cover object-top"
              />
            </div>
            <div>
              <p className="text-sm font-semibold uppercase tracking-[0.3em] text-blue-200">
                Current Focus
              </p>
              <div className="mt-6 space-y-4">
                {highlights.map((item) => (
                  <article
                    key={item.title}
                    className="rounded-2xl border border-white/10 bg-white/5 p-4"
                  >
                    <h2 className="text-lg font-semibold">{item.title}</h2>
                    <p className="mt-2 text-sm leading-6 text-slate-300">
                      {item.description}
                    </p>
                  </article>
                ))}
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}

export default HeroSection
