// 无需登录即可访问的路径前缀
export const PUBLIC_PATHS = [
  '/home',
  '/search',
  '/hot',
  '/new',
  '/novel',
  '/chapter',
  '/login',
  '/register',
  '/admin/login',
] as const

// 判断路径是否为公开路径
export function isPublicPath(path: string): boolean {
  return PUBLIC_PATHS.some((p) => path.startsWith(p))
}

// 本地存储 Key 常量
export const STORAGE_KEYS = {
  USER: 'novel-user',
  TOKEN: 'token',
  USER_INFO: 'user',
} as const

// 角色类型
export type RoleType = 'USER' | 'AUTHOR' | 'ADMIN'

// API 基础路径
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'
