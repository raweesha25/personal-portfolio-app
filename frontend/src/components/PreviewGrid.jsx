import { Link } from 'react-router-dom'
import { previewCards } from '../assets/portfolioData'

function PreviewGrid() {
  return (
    <section className="grid gap-6 md:grid-cols-3">
      {previewCards.map((card) => (
        <article
          key={card.title}
          className="rounded-[1.5rem] border border-slate-200 bg-white p-6 shadow-soft"
        >
          <h2 className="text-xl font-semibold text-brand-navy">{card.title}</h2>
          <p className="mt-3 text-sm leading-6 text-slate-600">{card.description}</p>
          <Link
            to={card.to}
            className="mt-5 inline-flex text-sm font-semibold text-brand-accent hover:text-blue-700"
          >
            Explore section
          </Link>
        </article>
      ))}
    </section>
  )
}

export default PreviewGrid
