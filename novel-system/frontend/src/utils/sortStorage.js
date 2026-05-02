const SORT_STORAGE_PREFIX = 'admin_sort_'

export function getSortPreference(entityType) {
  try {
    const field = localStorage.getItem(`${SORT_STORAGE_PREFIX}${entityType}_field`)
    const order = localStorage.getItem(`${SORT_STORAGE_PREFIX}${entityType}_order`)
    return {
      sortField: field || 'id',
      sortOrder: order || 'desc',
    }
  } catch {
    return { sortField: 'id', sortOrder: 'desc' }
  }
}

export function saveSortPreference(entityType, sortField, sortOrder) {
  try {
    localStorage.setItem(`${SORT_STORAGE_PREFIX}${entityType}_field`, sortField)
    localStorage.setItem(`${SORT_STORAGE_PREFIX}${entityType}_order`, sortOrder)
  } catch {
  }
}

export function createSortHandler(entityType, filterRef, loadFunction) {
  return () => {
    saveSortPreference(entityType, filterRef.value.sortField, filterRef.value.sortOrder)
    loadFunction(true)
  }
}

export function initSortFromStorage(entityType, filterRef) {
  const { sortField, sortOrder } = getSortPreference(entityType)
  filterRef.value.sortField = sortField
  filterRef.value.sortOrder = sortOrder
}
