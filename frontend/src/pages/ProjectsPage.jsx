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
        <section className="grid gap-6">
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
              {project.title === 'Chocolate Data Warehouse and BI Solution' ? (
                <ul className="mt-5 list-disc space-y-2 pl-5 text-sm leading-6 text-slate-600">
                  <li>Designed and implemented an end-to-end data warehousing solution using SQL Server.</li>
                  <li>Developed ETL pipelines with SSIS for extraction, transformation, and loading.</li>
                  <li>Built a star schema warehouse with fact and dimension tables.</li>
                  <li>Implemented slowly changing dimensions to manage historical data.</li>
                  <li>Created an SSAS OLAP cube and Power BI dashboards for business insights.</li>
                </ul>
              ) : null}
              {project.title === 'Customer Churn Prediction Model' ? (
                <ul className="mt-5 list-disc space-y-2 pl-5 text-sm leading-6 text-slate-600">
                  <li>Performed data cleaning and preprocessing on a customer dataset.</li>
                  <li>Conducted exploratory data analysis to identify churn patterns.</li>
                  <li>Prepared features and trained Logistic Regression and Random Forest models.</li>
                  <li>Evaluated model performance using accuracy, precision, recall, and classification metrics.</li>
                  <li>Identified contract type, tenure, and monthly charges as key churn factors.</li>
                </ul>
              ) : null}
              {project.title === 'Customer Satisfaction Analysis Using R' ? (
                <ul className="mt-5 list-disc space-y-2 pl-5 text-sm leading-6 text-slate-600">
                  <li>Cleaned and analyzed a large customer dataset using R.</li>
                  <li>Applied logistic regression to study customer satisfaction.</li>
                  <li>Built a prediction model with around 70% accuracy.</li>
                  <li>Showed that better service quality leads to higher satisfaction.</li>
                </ul>
              ) : null}
              {project.title === 'Insurance Claim Management System (Lumiere)' ? (
                <ul className="mt-5 list-disc space-y-2 pl-5 text-sm leading-6 text-slate-600">
                  <li>Built a full-stack insurance claim system using MongoDB, Express, React, and Node.js.</li>
                  <li>Implemented secure authentication with JWT and role-based access.</li>
                  <li>Integrated real-time notifications using Socket.IO.</li>
                  <li>Added document handling with Azure Blob Storage and OCR-based extraction.</li>
                  <li>Developed report generation and filtering features for claim processing.</li>
                </ul>
              ) : null}
            </article>
          ))}
        </section>
      ) : null}
    </div>
  )
}

export default ProjectsPage
