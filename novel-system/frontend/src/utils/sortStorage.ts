const SORT_STORAGE_PREFIX = 'admin_sort_'

export interface SortPreference {
  sortField: string
  sortOrder: string
}

export interface SortFilterRef {
  sortField: string
  sortOrder: string
}

export function getSortPreference(entityType: string): SortPreference {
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

export function saveSortPreference(entityType: string, sortField: string, sortOrder: string): void {
  try {
    localStorage.setItem(`${SORT_STORAGE_PREFIX}${entityType}_field`, sortField)
    localStorage.setItem(`${SORT_STORAGE_PREFIX}${entityType}_order`, sortOrder)
  } catch {
    // 静默处理存储异常
  }
}

export function createSortHandler(
  entityType: string,
  filterRef: { value: SortFilterRef },
  loadFunction: (reset?: boolean) => void
): () => void {
  return () => {
    saveSortPreference(entityType, filterRef.value.sortField, filterRef.value.sortOrder)
    loadFunction(true)
  }
}

export function initSortFromStorage(entityType: string, filterRef: { value: SortFilterRef }): void {
  const { sortField, sortOrder } = getSortPreference(entityType)
  filterRef.value.sortField = sortField
  filterRef.value.sortOrder = sortOrder
}
