import { useEffect, useState } from 'react'
import { pageContent } from '../assets/portfolioData'
import PageHeader from '../components/PageHeader'
import StatusMessage from '../components/StatusMessage'
import { fetchCertificates } from '../services/portfolioService'
import { formatMonthYear } from '../utils/dateFormat'

function CertificatesPage() {
  const [certificates, setCertificates] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadCertificates() {
      try {
        const data = await fetchCertificates()
        setCertificates(data)
      } catch {
        setError('Certificates could not be loaded from the backend yet.')
      }
    }

    loadCertificates()
  }, [])

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.certificates.eyebrow}
        title={pageContent.certificates.title}
        description={pageContent.certificates.description}
      />

      {error ? (
        <StatusMessage title="Certificates unavailable" description={error} tone="error" />
      ) : null}

      {certificates.length > 0 ? (
        <section className="space-y-4">
          {certificates.map((certificate) => (
            <article
              key={certificate.id}
              className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
            >
              <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
                <div>
                  <h2 className="text-xl font-semibold text-brand-navy">{certificate.title}</h2>
                  <p className="mt-2 text-sm leading-6 text-slate-600">{certificate.issuer}</p>
                </div>
                <p className="text-sm font-semibold text-slate-500">
                  {formatMonthYear(certificate.issueDate)}
                </p>
              </div>
              {certificate.credentialUrl ? (
                <a
                  href={certificate.credentialUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="mt-4 inline-flex text-sm font-semibold text-brand-accent"
                >
                  View Credential
                </a>
              ) : null}
            </article>
          ))}
        </section>
      ) : null}
    </div>
  )
}

export default CertificatesPage
