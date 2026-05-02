// 通用 API 响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 分页请求参数
export interface PageQuery {
  page: number
  size: number
  [key: string]: any
}

// 分页响应数据
export interface PageResult<T = any> {
  records: T[]
  total: number
  current: number
  size: number
}

// 用户角色类型
export type UserRole = 'USER' | 'AUTHOR' | 'ADMIN'

// 用户信息
export interface UserInfo {
  id: number
  username: string
  email: string
  phone: string
  avatar: string
  role: UserRole
  status: number
  createTime: string
  updateTime: string
  [key: string]: any
}

// 登录参数
export interface LoginParams {
  username: string
  password: string
}

// 登录结果
export interface LoginResult {
  token: string
  user: UserInfo
}

// 注册参数
export interface RegisterParams {
  username: string
  email: string
  password: string
  confirmPassword: string
}

// 小说信息
export interface NovelInfo {
  id: number
  title: string
  authorId: number
  authorName: string
  cover: string
  categoryId: number
  category: string
  intro: string
  price: number
  readCount: number
  status: number
  createTime: string
  updateTime: string
  [key: string]: any
}

// 章节信息
export interface ChapterInfo {
  id: number
  novelId: number
  title: string
  content: string
  chapterNumber: number
  wordCount: number
  price: number
  status: number
  createTime: string
  updateTime: string
  [key: string]: any
}

// 小说列表查询参数
export interface NovelListParams extends PageQuery {
  category?: string
  keyword?: string
  status?: number
}

// 评论信息
export interface CommentInfo {
  id: number
  novelId: number
  userId: number
  username: string
  content: string
  likeCount: number
  createTime: string
  [key: string]: any
}

// 订单信息
export interface OrderInfo {
  id: number
  orderNo: string
  userId: number
  amount: number
  status: number
  createTime: string
  [key: string]: any
}

// 充值记录
export interface RechargeInfo {
  id: number
  userId: number
  amount: number
  status: number
  createTime: string
  [key: string]: any
}

// 钱包信息
export interface WalletInfo {
  balance: number
  totalRecharge: number
  totalSpend: number
}

// 通知信息
export interface NotificationInfo {
  id: number
  userId: number
  title: string
  content: string
  isRead: boolean
  createTime: string
}

// 分类信息
export interface CategoryInfo {
  id: number
  name: string
  icon: string
  description: string
}

// 搜索参数
export interface SearchParams extends PageQuery {
  keyword: string
  category?: string
  status?: number
}

// 作者申请信息
export interface AuthorApplyInfo {
  id: number
  userId: number
  username: string
  penName: string
  reason: string
  status: number
  createTime: string
}

// 作者收入信息
export interface AuthorIncomeInfo {
  totalIncome: number
  monthIncome: number
  withdrawableAmount: number
  records: any[]
}

// 反馈信息
export interface FeedbackInfo {
  id: number
  userId: number
  type: string
  content: string
  status: number
  createTime: string
}

// 新闻信息
export interface NewsInfo {
  id: number
  title: string
  content: string
  cover: string
  status: number
  isCarousel: boolean
  createTime: string
}

// 审核信息
export interface AuditInfo {
  id: number
  type: 'novel' | 'chapter'
  novelId: number
  novelTitle: string
  authorName: string
  status: number
  createTime: string
}

// 消费订单信息（管理后台）
export interface PurchaseOrder {
  id: number
  userId: number
  username: string
  novelId: number
  novelTitle: string
  chapterId: number | null
  chapterTitle: string | null
  amount: number
  status: number
  statusText: string
  cancelReason: string | null
  operateName: string | null
  createTime: string
  updateTime: string
}

// 充值订单信息（管理后台）
export interface RechargeOrder {
  id: number
  userId: number
  username: string
  amount: number
  bonus: number
  status: number
  statusText: string
  orderNo: string
  createTime: string
}

// 充值订单列表响应（包含分页数据和统计信息）
export interface RechargeListResponse {
  pageResult: PageResult<RechargeOrder>
  totalAmount: number
  completedCount: number
  pendingCount: number
}

// 订单筛选参数
export interface OrderFilterParams {
  page: number
  pageSize: number
  keyword: string
  status: number | null
}

// 充值订单筛选参数
export interface RechargeFilterParams {
  page: number
  pageSize: number
  keyword: string
  status: number | null
  sortBy: string
  sortOrder: string
}

// 订单状态枚举
export enum PurchaseStatus {
  UNPAID = 0,
  PAID = 1,
  CANCELLED = 2,
  REFUNDED = 3,
}

// 充值状态枚举
export enum RechargeStatus {
  PENDING = 0,
  COMPLETED = 1,
  CANCELLED = 2,
}
