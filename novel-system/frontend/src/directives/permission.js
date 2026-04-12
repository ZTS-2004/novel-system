import { useUserStore } from '@/stores/user'

const permission = {
    mounted(el, binding) {
        const userStore = useUserStore()
        const userRole = userStore.user?.role
        const requiredRole = binding.value

        const hasPermission = checkPermission(userRole, requiredRole)

        if (!hasPermission) {
            if (el.parentNode) {
                el.parentNode.removeChild(el)
            }
        }
    }
}

function checkPermission(userRole, requiredRole) {
    if (!requiredRole) return true
    if (userRole === 'ADMIN') return true
    if (Array.isArray(requiredRole)) {
        return requiredRole.includes(userRole)
    }
    return userRole === requiredRole
}

export function setupPermission(app) {
    app.directive('permission', permission)
}

export default permission
