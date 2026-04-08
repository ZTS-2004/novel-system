import { ref } from 'vue'

export function useLoading() {
  const loading = ref(false)

  const withLoading = async (asyncFn, options = {}) => {
    if (loading.value) {
      if (options.onDuplicate) {
        options.onDuplicate()
      }
      return null
    }

    loading.value = true
    
    try {
      const result = await asyncFn()
      return result
    } catch (error) {
      throw error
    } finally {
      setTimeout(() => {
        loading.value = false
      }, options.delay || 300)
    }
  }

  const wrapHandler = (handler, options = {}) => {
    return async (...args) => {
      return withLoading(() => handler(...args), options)
    }
  }

  return {
    loading,
    withLoading,
    wrapHandler
  }
}

export function createThrottle(fn, delay = 1000) {
  let lastTime = 0
  let timer = null

  return function(...args) {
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

export function createDebounce(fn, delay = 500) {
  let timer = null

  return function(...args) {
    if (timer) {
      clearTimeout(timer)
    }
    
    timer = setTimeout(() => {
      fn.apply(this, args)
      timer = null
    }, delay)
  }
}
