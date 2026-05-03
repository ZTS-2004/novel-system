import type { App, Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/stores/user'
import type { UserRole } from '@/types'

export const vPermission: Directive<HTMLElement, UserRole | UserRole[]> = {
  mounted(el: HTMLElement, binding: DirectiveBinding<UserRole | UserRole[]>) {
    const userStore = useUserStore()
    const userRole = userStore.user?.role
    const requiredRole = binding.value

    const hasPermission = checkPermission(userRole, requiredRole)

    if (!hasPermission) {
      if (el.parentNode) {
        el.parentNode.removeChild(el)
      }
    }
  },
}

function checkPermission(userRole: UserRole | undefined, requiredRole: UserRole | UserRole[] | undefined): boolean {
  if (!requiredRole) return true
  if (userRole === 'ADMIN') return true
  if (Array.isArray(requiredRole)) {
    return requiredRole.includes(userRole as UserRole)
  }
  return userRole === requiredRole
}

export function setupPermission(app: App) {
  app.directive('permission', vPermission)
}

export default vPermission
