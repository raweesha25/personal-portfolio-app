import { useEffect, useState } from 'react'
import { pageContent } from '../assets/portfolioData'
import PageHeader from '../components/PageHeader'
import StatusMessage from '../components/StatusMessage'
import { fetchSkills } from '../services/portfolioService'

function SkillsPage() {
  const [skills, setSkills] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadSkills() {
      try {
        const data = await fetchSkills()
        setSkills(data)
      } catch {
        setError('Skills could not be loaded from the backend yet.')
      }
    }

    loadSkills()
  }, [])

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.skills.eyebrow}
        title={pageContent.skills.title}
        description={pageContent.skills.description}
      />

      {error ? (
        <StatusMessage title="Skills unavailable" description={error} tone="error" />
      ) : null}

      {skills.length > 0 ? (
        <section className="space-y-6">
          <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-3">
            {skills.map((skill) => (
              <article
                key={skill.id}
                className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
              >
                <p className="text-xs font-semibold uppercase tracking-[0.2em] text-blue-700">
                  {skill.category}
                </p>
                <h2 className="mt-3 text-xl font-semibold text-brand-navy">{skill.name}</h2>
                <p className="mt-3 text-sm leading-6 text-slate-600">{skill.level}</p>
              </article>
            ))}
          </div>

          <article className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft">
            <h2 className="text-lg font-semibold text-brand-navy">Skill Groups</h2>
            <div className="mt-4 space-y-3 text-sm leading-6 text-slate-600">
              <p><span className="font-semibold text-slate-800">Programming and Query Languages:</span> Python, SQL, R</p>
              <p><span className="font-semibold text-slate-800">Data Science and Machine Learning:</span> Data Cleaning, Exploratory Data Analysis (EDA), Statistical Analysis, Machine Learning, Predictive Modeling</p>
              <p><span className="font-semibold text-slate-800">Libraries and Frameworks:</span> Pandas, NumPy, Scikit-learn, Seaborn, ggplot2</p>
              <p><span className="font-semibold text-slate-800">Data Visualization and BI Tools:</span> Power BI, Excel, Matplotlib</p>
              <p><span className="font-semibold text-slate-800">Databases and Data Warehousing:</span> MySQL, Microsoft SQL Server, MongoDB, ETL (SSIS), Star Schema, SSAS (OLAP)</p>
              <p><span className="font-semibold text-slate-800">Tools and Platforms:</span> Git, GitHub, Jupyter Notebook, RStudio, SSMS</p>
            </div>
          </article>
        </section>
      ) : null}
    </div>
  )
}

export default SkillsPage
