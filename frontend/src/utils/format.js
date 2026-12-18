export function formatPrice(value) {
  const number = Number(value)
  return Number.isFinite(number) ? number.toFixed(2) : '--'
}

export function formatAmount(value) {
  const number = Number(value)
  if (!Number.isFinite(number)) {
    return '--'
  }
  const sign = number > 0 ? '+' : ''
  return `${sign}${number.toFixed(2)}`
}
