function PageHeader({ eyebrow, title, description }) {
  return (
    <section className="rounded-[2rem] border border-slate-200 bg-white/90 p-8 shadow-soft">
      <p className="text-sm font-semibold uppercase tracking-[0.3em] text-blue-700">
        {eyebrow}
      </p>
      <h1 className="mt-4 max-w-3xl text-3xl font-bold tracking-tight text-brand-navy sm:text-4xl">
        {title}
      </h1>
      <p className="mt-4 max-w-2xl text-base leading-7 text-slate-600 sm:text-lg">
        {description}
      </p>
    </section>
  )
}

export default PageHeader
