import PageHeader from '../components/PageHeader'
import { pageContent } from '../assets/portfolioData'

function AdminLoginPage() {
  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.adminLogin.eyebrow}
        title={pageContent.adminLogin.title}
        description={pageContent.adminLogin.description}
      />

      <section className="max-w-xl rounded-[2rem] border border-slate-200 bg-white p-8 shadow-soft">
        <p className="text-sm leading-7 text-slate-600">
          Google sign-in is not connected yet. In the backend phase, this button will start the
          OAuth2 flow for the portfolio administrator.
        </p>
        <button
          type="button"
          className="mt-6 rounded-full bg-brand-accent px-6 py-3 text-sm font-semibold text-white transition hover:bg-blue-700"
        >
          Continue with Google
        </button>
      </section>
    </div>
  )
}

export default AdminLoginPage
