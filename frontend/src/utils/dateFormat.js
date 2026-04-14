export function formatMonthYear(dateValue) {
  if (!dateValue) {
    return 'Date not available'
  }

  return new Intl.DateTimeFormat('en-US', {
    year: 'numeric',
    month: 'long',
  }).format(new Date(dateValue))
}
