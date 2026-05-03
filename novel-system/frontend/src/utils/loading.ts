import { ref, Ref } from 'vue'

interface UseLoadingOptions {
  delay?: number
  onDuplicate?: () => void
}

export function useLoading() {
  const loading = ref(false) as Ref<boolean>

  const withLoading = async <T = unknown>(
    asyncFn: () => Promise<T>,
    options: UseLoadingOptions = {}
  ): Promise<T | null> => {
    if (loading.value) {
      options.onDuplicate?.()
      return null
    }

    loading.value = true

    try {
      const result = await asyncFn()
      return result
    } finally {
      setTimeout(() => {
        loading.value = false
      }, options.delay || 300)
    }
  }

  const wrapHandler = <T extends (...args: unknown[]) => Promise<unknown>>(
    handler: T,
    options: UseLoadingOptions = {}
  ): ((...args: Parameters<T>) => Promise<ReturnType<T> | null>) => {
    return async (...args: Parameters<T>) => {
      return withLoading(() => handler(...args), options) as Promise<ReturnType<T> | null>
    }
  }

  return {
    loading,
    withLoading,
    wrapHandler,
  }
}

export function createThrottle<T extends (...args: unknown[]) => void>(
  fn: T,
  delay = 1000
): (...args: Parameters<T>) => void {
  let lastTime = 0
  let timer: ReturnType<typeof setTimeout> | null = null

  return function (this: unknown, ...args: Parameters<T>) {
    const now = Date.now()
    const remaining = delay - (now - lastTime)

    if (remaining <= 0) {
      if (timer) {
        clearTimeout(timer)
        timer = null
      }
      lastTime = now
      fn.apply(this, args)
    } else if (!timer) {
      timer = setTimeout(() => {
        lastTime = Date.now()
        timer = null
        fn.apply(this, args)
      }, remaining)
    }
  }
}

export function createDebounce<T extends (...args: unknown[]) => void>(
  fn: T,
  delay = 500
): (...args: Parameters<T>) => void {
  let timer: ReturnType<typeof setTimeout> | null = null

  return function (this: unknown, ...args: Parameters<T>) {
    if (timer) {
      clearTimeout(timer)
    }

    timer = setTimeout(() => {
      fn.apply(this, args)
      timer = null
    }, delay)
  }
}
