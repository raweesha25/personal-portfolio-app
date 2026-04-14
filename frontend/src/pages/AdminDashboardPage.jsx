import PageHeader from '../components/PageHeader'
import { pageContent } from '../assets/portfolioData'

const dashboardSections = [
  'Profile management',
  'Project CRUD',
  'Skill CRUD',
  'Certificate CRUD',
  'Contact message review',
]

function AdminDashboardPage() {
  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.adminDashboard.eyebrow}
        title={pageContent.adminDashboard.title}
        description={pageContent.adminDashboard.description}
      />

      <section className="grid gap-4 md:grid-cols-2">
        {dashboardSections.map((section) => (
          <article
            key={section}
            className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
          >
            <h2 className="text-lg font-semibold text-brand-navy">{section}</h2>
            <p className="mt-2 text-sm leading-6 text-slate-600">
              This placeholder card marks where dashboard tools will be connected after backend
              authentication and APIs are ready.
            </p>
          </article>
        ))}
      </section>
    </div>
  )
}

export default AdminDashboardPage
