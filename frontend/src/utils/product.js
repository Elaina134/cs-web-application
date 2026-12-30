export const PRODUCT_STATUS_OPTIONS = [
  { value: '', label: '全部商品' },
  { value: 'ON_SALE', label: '在售' },
  { value: 'OFF_SHELF', label: '已下架' },
  { value: 'DELETED', label: '已删除' }
]

const STATUS_TEXT = {
  ON_SALE: '在售',
  OFF_SHELF: '已下架',
  DELETED: '已删除'
}

const STATUS_TAG_TYPE = {
  ON_SALE: 'success',
  OFF_SHELF: 'info',
  DELETED: 'danger'
}

export function productStatusText(status) {
  return STATUS_TEXT[status] || status || '-'
}

export function productStatusTagType(status) {
  return STATUS_TAG_TYPE[status] || 'info'
}
