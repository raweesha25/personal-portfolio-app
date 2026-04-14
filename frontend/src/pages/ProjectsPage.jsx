import { useEffect, useState } from 'react'
import { pageContent } from '../assets/portfolioData'
import PageHeader from '../components/PageHeader'
import StatusMessage from '../components/StatusMessage'
import { fetchProjects } from '../services/portfolioService'

function ProjectsPage() {
  const [projects, setProjects] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadProjects() {
      try {
        const data = await fetchProjects()
        setProjects(data)
      } catch {
        setError('Projects could not be loaded from the backend yet.')
      }
    }

    loadProjects()
  }, [])

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.projects.eyebrow}
        title={pageContent.projects.title}
        description={pageContent.projects.description}
      />

      {error ? (
        <StatusMessage title="Projects unavailable" description={error} tone="error" />
      ) : null}

      {projects.length > 0 ? (
        <section className="grid gap-6 md:grid-cols-2">
          {projects.map((project) => (
            <article
              key={project.id}
              className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
            >
              <div className="flex items-start justify-between gap-4">
                <h2 className="text-xl font-semibold text-brand-navy">{project.title}</h2>
                {project.featured ? (
                  <span className="rounded-full bg-blue-100 px-3 py-1 text-xs font-semibold text-blue-700">
                    Featured
                  </span>
                ) : null}
              </div>
              <p className="mt-4 text-sm leading-6 text-slate-600">{project.description}</p>
              <div className="mt-5 flex flex-wrap gap-2">
                {project.technologies.map((technology) => (
                  <span
                    key={technology}
                    className="rounded-full border border-slate-200 px-3 py-1 text-xs font-medium text-slate-600"
                  >
                    {technology}
                  </span>
                ))}
              </div>
              <div className="mt-6 flex flex-wrap gap-4 text-sm font-semibold text-brand-accent">
                {project.githubUrl ? (
                  <a href={project.githubUrl} target="_blank" rel="noreferrer">
                    GitHub
                  </a>
                ) : null}
                {project.liveDemoUrl ? (
                  <a href={project.liveDemoUrl} target="_blank" rel="noreferrer">
                    Live Demo
                  </a>
                ) : null}
              </div>
            </article>
          ))}
        </section>
      ) : null}
    </div>
  )
}

export default ProjectsPage
