import type { App, Directive, DirectiveBinding } from 'vue'

interface ExtendedHTMLElement extends HTMLElement {
  _preventReClickTimer?: ReturnType<typeof setTimeout> | null
}

export const vPreventReClick: Directive<ExtendedHTMLElement> = {
  mounted(el: ExtendedHTMLElement, binding: DirectiveBinding) {
    let timer: ReturnType<typeof setTimeout> | null = null

    const handler = (e: Event) => {
      if (el.disabled) {
        e.stopImmediatePropagation()
        return
      }

      el.disabled = true
      el.classList.add('is-loading')

      const delay = binding.value?.delay ?? binding.value ?? 1000

      if (timer) {
        clearTimeout(timer)
      }

      timer = setTimeout(() => {
        el.disabled = false
        el.classList.remove('is-loading')
        timer = null
      }, delay)
    }

    el._preventReClickTimer = timer
    el.addEventListener('click', handler, true)

    // 保存引用以便卸载时移除
    ;(el as any)._preventReClickHandler = handler
  },

  unmounted(el: ExtendedHTMLElement) {
    const handler = (el as any)._preventReClickHandler
    if (handler) {
      el.removeEventListener('click', handler, true)
      ;(el as any)._preventReClickHandler = null
    }
    if (el._preventReClickTimer) {
      clearTimeout(el._preventReClickTimer)
      el._preventReClickTimer = null
    }
  }
}

export function setupPreventReClick(app: App) {
  app.directive('prevent-re-click', vPreventReClick)
}

export default vPreventReClick
