function StatusMessage({ title, description, tone = 'default' }) {
  const toneClasses = {
    default: 'border-slate-200 bg-white text-slate-600',
    error: 'border-red-200 bg-red-50 text-red-700',
    success: 'border-emerald-200 bg-emerald-50 text-emerald-700',
  }

  return (
    <div className={`rounded-3xl border p-6 shadow-soft ${toneClasses[tone]}`}>
      <h2 className="text-lg font-semibold text-brand-navy">{title}</h2>
      <p className="mt-2 text-sm leading-6">{description}</p>
    </div>
  )
}

export default StatusMessage
