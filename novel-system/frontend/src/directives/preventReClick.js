import { createApp } from 'vue'

const preventReClick = {
  mounted(el, binding) {
    let timer = null
    
    el.addEventListener('click', () => {
      if (el.disabled) return
      
      el.disabled = true
      el.classList.add('is-loading')
      
      const delay = binding.value?.delay || binding.value || 1000
      
      if (timer) {
        clearTimeout(timer)
      }
      
      timer = setTimeout(() => {
        el.disabled = false
        el.classList.remove('is-loading')
        timer = null
      }, delay)
    })
  },
  
  unmounted(el) {
    el.removeEventListener('click', () => {})
  }
}

export function setupPreventReClick(app) {
  app.directive('prevent-re-click', preventReClick)
}

export default preventReClick
