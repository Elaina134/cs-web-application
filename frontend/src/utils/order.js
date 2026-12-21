export const ORDER_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'PENDING_PAYMENT', label: '待支付' },
  { value: 'PAID', label: '待发货' },
  { value: 'SHIPPED', label: '已发货' },
  { value: 'COMPLETED', label: '已完成' },
  { value: 'CANCELLED', label: '已取消' }
]

const STATUS_TEXT = {
  PENDING_PAYMENT: '待支付',
  PAID: '待发货',
  SHIPPED: '已发货',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

const STATUS_TAG_TYPE = {
  PENDING_PAYMENT: 'warning',
  PAID: 'primary',
  SHIPPED: 'success',
  COMPLETED: 'info',
  CANCELLED: 'danger'
}

export function orderStatusText(status) {
  return STATUS_TEXT[status] || status || '-'
}

export function orderStatusTagType(status) {
  return STATUS_TAG_TYPE[status] || 'info'
}
