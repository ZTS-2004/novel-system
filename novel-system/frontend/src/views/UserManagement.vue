<template>
  <div class="user-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <el-icon><UserFilled /></el-icon>
        用户管理
      </h2>
      <p class="page-desc">
        管理系统所有注册用户，包括普通用户、作者和管理员
      </p>
    </div>

    <!-- 统计卡片 -->
    <el-row
      :gutter="20"
      class="stats-row"
    >
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.totalUsers || 0 }}
              </div>
              <div class="stat-label">
                总用户数
              </div>
            </div>
            <div class="stat-icon total">
              <el-icon><User /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.todayNew || 0 }}
              </div>
              <div class="stat-label">
                今日新增
              </div>
            </div>
            <div class="stat-icon today">
              <el-icon><Calendar /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.monthNew || 0 }}
              </div>
              <div class="stat-label">
                本月新增
              </div>
            </div>
            <div class="stat-icon month">
              <el-icon><TrendCharts /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card
          shadow="hover"
          class="stat-card"
        >
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">
                {{ stats.activeUsers || 0 }}
              </div>
              <div class="stat-label">
                活跃用户
              </div>
            </div>
            <div class="stat-icon active">
              <el-icon><Star /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 角色分布 -->
    <el-row
      :gutter="20"
      class="role-distribution-row"
    >
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>角色分布</span>
            </div>
          </template>
          <div class="role-distribution">
            <div
              v-for="role in roleDistribution"
              :key="role.value"
              class="role-item"
            >
              <div class="role-info">
                <el-tag
                  :type="role.tagType"
                  effect="dark"
                >
                  {{ role.label }}
                </el-tag>
                <span class="role-count">{{ role.count }} 人</span>
              </div>
              <el-progress
                :percentage="getRolePercentage(role.count)"
                :color="role.color"
                :stroke-width="10"
                style="width: 200px"
              />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索和筛选区域 -->
    <el-card
      shadow="never"
      class="filter-card"
    >
      <div class="filter-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchQuery"
            placeholder="搜索用户名/昵称"
            clearable
            prefix-icon="Search"
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </div>

        <!-- 角色筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.role"
            placeholder="角色筛选"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部角色"
              value=""
            />
            <el-option
              label="管理员"
              value="ADMIN"
            />
            <el-option
              label="作者"
              value="AUTHOR"
            />
            <el-option
              label="普通用户"
              value="USER"
            />
          </el-select>
        </div>

        <!-- 状态筛选 -->
        <div class="filter-item">
          <el-select
            v-model="filters.status"
            placeholder="状态筛选"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              label="全部状态"
              value=""
            />
            <el-option
              label="正常"
              value="1"
            />
            <el-option
              label="禁用"
              value="0"
            />
          </el-select>
        </div>

        <!-- 排序选择 -->
        <div class="filter-item">
          <el-select
            v-model="sortBy"
            placeholder="排序方式"
            @change="handleSortChange"
          >
            <el-option
              label="注册时间降序"
              value="createdAt_desc"
            />
            <el-option
              label="注册时间升序"
              value="createdAt_asc"
            />
            <el-option
              label="最后登录降序"
              value="lastLogin_desc"
            />
            <el-option
              label="最后登录升序"
              value="lastLogin_asc"
            />
          </el-select>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button
            type="primary"
            icon="Search"
            @click="handleSearch"
          >
            搜索
          </el-button>
          <el-button
            icon="Refresh"
            @click="resetFilters"
          >
            重置
          </el-button>
          <el-button
            type="danger"
            icon="Delete"
            :disabled="selectedIds.length === 0"
            @click="handleBatchDelete"
          >
            批量删除 ({{ selectedIds.length }})
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 用户列表表格 -->
    <el-card
      shadow="never"
      class="table-card"
    >
      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="userList"
        border
        stripe
        @selection-change="handleSelectionChange"
        @sort-change="handleTableSort"
      >
        <!-- 多选列 -->
        <el-table-column
          type="selection"
          width="50"
          align="center"
        />

        <!-- ID列 -->
        <el-table-column
          prop="id"
          label="ID"
          width="80"
          align="center"
          sortable="custom"
        />

        <!-- 用户信息列 -->
        <el-table-column
          label="用户信息"
          min-width="220"
        >
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar
                :size="40"
                :src="getUserAvatar(row.avatar)"
                :icon="UserFilled"
              />
              <div class="user-info">
                <div class="username">
                  {{ row.username }}
                </div>
                <div class="nickname">
                  {{ row.nickname || '未设置昵称' }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <!-- 角色列 -->
        <el-table-column
          prop="role"
          label="角色"
          width="120"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="getRoleTagType(row.role)"
              effect="dark"
            >
              {{ getRoleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column
          prop="status"
          label="状态"
          width="100"
          align="center"
        >
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'success' : 'info'"
              effect="light"
            >
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 注册时间列 -->
        <el-table-column
          prop="createdAt"
          label="注册时间"
          width="170"
          align="center"
          sortable="custom"
        >
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>

        <!-- 最后登录时间列 -->
        <el-table-column
          prop="lastLoginTime"
          label="最后登录"
          width="170"
          align="center"
          sortable="custom"
        >
          <template #default="{ row }">
            {{ row.lastLoginTime ? formatDateTime(row.lastLoginTime) : '从未登录' }}
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column
          label="操作"
          width="280"
          align="center"
          fixed="right"
        >
          <template #default="{ row }">
            <div class="action-group">
              <el-tooltip
                content="查看详情"
                placement="top"
              >
                <el-button
                  type="primary"
                  link
                  size="small"
                  icon="View"
                  @click="showUserDetail(row)"
                />
              </el-tooltip>
              <el-tooltip
                :content="row.status === 1 ? '禁用账号' : '启用账号'"
                placement="top"
              >
                <el-button
                  :type="row.status === 1 ? 'warning' : 'success'"
                  link
                  size="small"
                  :icon="row.status === 1 ? 'Lock' : 'Unlock'"
                  @click="toggleUserStatus(row)"
                />
              </el-tooltip>
              <el-tooltip
                content="修改角色"
                placement="top"
              >
                <el-button
                  type="primary"
                  link
                  size="small"
                  icon="EditPen"
                  @click="showRoleDialog(row)"
                />
              </el-tooltip>
              <el-tooltip
                content="删除用户"
                placement="top"
              >
                <el-button
                  type="danger"
                  link
                  size="small"
                  icon="Delete"
                  @click="handleDelete(row)"
                />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[15, 30, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 用户详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="用户详情"
      width="600px"
      destroy-on-close
    >
      <div
        v-if="currentUser"
        class="user-detail"
      >
        <div class="detail-header">
          <el-avatar
            :size="80"
            :src="getUserAvatar(currentUser.avatar)"
            :icon="UserFilled"
          />
          <div class="detail-basic">
            <h3>{{ currentUser.username }}</h3>
            <p>{{ currentUser.nickname || '未设置昵称' }}</p>
            <el-tag
              :type="getRoleTagType(currentUser.role)"
              effect="dark"
              size="large"
            >
              {{ getRoleLabel(currentUser.role) }}
            </el-tag>
          </div>
        </div>

        <el-divider />

        <el-descriptions
          :column="2"
          border
        >
          <el-descriptions-item label="用户ID">
            {{ currentUser.id }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag
              :type="currentUser.status === 1 ? 'success' : 'info'"
              size="small"
            >
              {{ currentUser.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">
            {{ formatDateTime(currentUser.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="最后登录">
            {{ currentUser.lastLoginTime ? formatDateTime(currentUser.lastLoginTime) : '从未登录' }}
          </el-descriptions-item>
          <el-descriptions-item label="作品数量">
            <el-text
              type="primary"
              tag="b"
            >
              {{ currentUser.novelCount || 0 }} 部
            </el-text>
          </el-descriptions-item>
          <el-descriptions-item label="评论数量">
            <el-text
              type="primary"
              tag="b"
            >
              {{ currentUser.commentCount || 0 }} 条
            </el-text>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">
          关闭
        </el-button>
      </template>
    </el-dialog>

    <!-- 修改角色弹窗 -->
    <el-dialog
      v-model="roleVisible"
      title="修改用户角色"
      width="400px"
      destroy-on-close
    >
      <div
        v-if="currentEditUser"
        class="role-edit"
      >
        <el-alert
          :title="`确定要修改用户「${currentEditUser.username}」的角色吗？`"
          type="warning"
          show-icon
          :closable="false"
          style="margin-bottom: 20px"
        />

        <el-form label-width="80px">
          <el-form-item label="当前角色">
            <el-tag
              :type="getRoleTagType(currentEditUser.role)"
              effect="dark"
            >
              {{ getRoleLabel(currentEditUser.role) }}
            </el-tag>
          </el-form-item>
          <el-form-item label="新角色">
            <el-select
              v-model="newRole"
              placeholder="请选择新角色"
              style="width: 100%"
            >
              <el-option
                v-for="role in roleOptions"
                :key="role.value"
                :label="role.label"
                :value="role.value"
                :disabled="role.value === currentEditUser.role"
              />
            </el-select>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="roleVisible = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="submitLoading"
          @click="confirmUpdateRole"
        >
          确认修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  UserFilled,
  User,
  Calendar,
  TrendCharts,
  Star,
  Search,
  View,
  Lock,
  Unlock,
  EditPen,
  Delete,
  Refresh
} from '@element-plus/icons-vue'
import request from '@/utils/request'

// ==================== 响应式数据 ====================
const loading = ref(false)
const submitLoading = ref(false)
const userList = ref([])
const tableRef = ref(null)
const selectedIds = ref([])

// 搜索和筛选
const searchQuery = ref('')
const filters = reactive({
  role: '',
  status: ''
})
const sortBy = ref('createdAt_desc')

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 15,
  total: 0
})

// 统计数据
const stats = reactive({
  totalUsers: 0,
  authorCount: 0,
  adminCount: 0,
  userCount: 0,
  todayNew: 0,
  monthNew: 0,
  activeUsers: 0
})

// 弹窗控制
const detailVisible = ref(false)
const roleVisible = ref(false)
const currentUser = ref(null)
const currentEditUser = ref(null)
const newRole = ref('')

// ==================== 角色配置 ====================
const roleOptions = [
  { value: 'USER', label: '普通用户', color: '#67C23A', tagType: 'success' },
  { value: 'AUTHOR', label: '作者', color: '#409EFF', tagType: '' },
  { value: 'ADMIN', label: '管理员', color: '#F56C6C', tagType: 'danger' }
]

// 角色分布计算属性
const roleDistribution = computed(() => {
  const distribution = roleOptions.map(role => {
    let count = 0
    if (role.value === 'USER') {
      count = stats.userCount || 0
    } else if (role.value === 'AUTHOR') {
      count = stats.authorCount || 0
    } else if (role.value === 'ADMIN') {
      count = stats.adminCount || 0
    }
    return {
      ...role,
      count
    }
  })
  return distribution
})

// 获取角色占比
const getRolePercentage = (count) => {
  if (!stats.totalUsers) return 0
  return Math.round((count / stats.totalUsers) * 100)
}

// ==================== 工具函数 ====================
// 获取角色标签类型
const getRoleTagType = (role) => {
  const roleMap = {
    ADMIN: 'danger',
    AUTHOR: 'primary',
    USER: 'success'
  }
  return roleMap[role] || 'info'
}

// 获取角色标签文本
const getRoleLabel = (role) => {
  const roleOption = roleOptions.find(item => item.value === role)
  return roleOption ? roleOption.label : role
}

// 获取用户头像URL
const getUserAvatar = (avatar) => {
  if (!avatar) return '/default-avatar.svg'
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads')) return avatar.replace('/uploads', '/api/upload')
  if (avatar.startsWith('/upload')) return `/api${avatar}`
  const normalizedPath = avatar.startsWith('/') ? avatar.slice(1) : avatar
  return `/api/upload/${normalizedPath}`
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// ==================== 数据加载 ====================

/**
 * 加载用户列表
 */
const loadUserList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      size: pagination.pageSize,
      keyword: searchQuery.value.trim(),
      roleFilter: filters.role || undefined,
      status: filters.status !== '' ? parseInt(filters.status) : undefined,
      sort: sortBy.value
    }

    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    const res = await request.get('/admin/users', { params })

    if (res.code === 200 && res.data) {
      // 处理分页响应数据
      userList.value = res.data.records || res.data.list || res.data.content || []
      pagination.total = res.data.total || 0

      // 更新统计数据
      if (res.data.stats) {
        Object.assign(stats, res.data.stats)
      }
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 加载用户统计数据
 */
const loadStats = async () => {
  try {
    const res = await request.get('/admin/stats')
    if (res.code === 200 && res.data) {
      stats.totalUsers = res.data.totalUsers || 0
      stats.authorCount = res.data.authorCount || 0
      stats.adminCount = res.data.adminCount || 0
      stats.userCount = res.data.userCount || 0
      stats.todayNew = res.data.todayNewUsers || 0
      stats.monthNew = res.data.monthNewUsers || 0
      stats.activeUsers = res.data.activeUsers || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// ==================== 事件处理 ====================

/**
 * 搜索操作
 */
const handleSearch = () => {
  pagination.currentPage = 1
  loadUserList()
}

/**
 * 筛选条件变化
 */
const handleFilterChange = () => {
  pagination.currentPage = 1
  loadUserList()
}

/**
 * 重置筛选条件
 */
const resetFilters = () => {
  searchQuery.value = ''
  filters.role = ''
  filters.status = ''
  sortBy.value = 'createdAt_desc'
  pagination.currentPage = 1
  loadUserList()
}

/**
 * 排序方式变化
 */
const handleSortChange = () => {
  pagination.currentPage = 1
  loadUserList()
}

/**
 * 表格排序变化
 */
const handleTableSort = ({ prop, order }) => {
  if (!prop || !order) return

  const sortField = prop === 'createdAt' ? 'createdAt' : 'lastLoginTime'
  const sortOrder = order === 'ascending' ? 'asc' : 'desc'
  sortBy.value = `${sortField}_${sortOrder}`

  pagination.currentPage = 1
  loadUserList()
}

/**
 * 多选变化
 */
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

/**
 * 分页大小变化
 */
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  loadUserList()
}

/**
 * 当前页变化
 */
const handleCurrentChange = (page) => {
  pagination.currentPage = page
  loadUserList()
}

// ==================== 用户操作 ====================

/**
 * 显示用户详情
 */
const showUserDetail = (user) => {
  currentUser.value = user
  detailVisible.value = true
}

/**
 * 切换用户状态（启用/禁用）
 */
const toggleUserStatus = async (user) => {
  const newStatus = user.status === 1 ? 0 : 1
  const actionText = newStatus === 1 ? '启用' : '禁用'

  try {
    await ElMessageBox.confirm(
      `确定要${actionText}用户「${user.username}」吗？`,
      `${actionText}用户`,
      {
        confirmButtonText: `确认${actionText}`,
        cancelButtonText: '取消',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    )

    const res = await request.patch(`/admin/users/${user.id}/status`, {
      status: newStatus
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success(`已成功${actionText}用户`)
      user.status = newStatus
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${actionText}用户失败:`, error)
      ElMessage.error(`${actionText}用户失败`)
    }
  }
}

/**
 * 显示修改角色对话框
 */
const showRoleDialog = (user) => {
  currentEditUser.value = user
  newRole.value = user.role
  roleVisible.value = true
}

/**
 * 确认修改角色
 */
const confirmUpdateRole = async () => {
  if (!newRole.value || newRole.value === currentEditUser.value.role) {
    ElMessage.warning('请选择不同的角色')
    return
  }

  submitLoading.value = true
  try {
    await ElMessageBox.confirm(
      `确定要将用户「${currentEditUser.value.username}」的角色修改为「${getRoleLabel(newRole.value)}」吗？此操作不可逆！`,
      '修改角色警告',
      {
        confirmButtonText: '确认修改',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await request.patch(`/admin/users/${currentEditUser.value.id}/role`, {
      role: newRole.value
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('角色修改成功')
      currentEditUser.value.role = newRole.value
      roleVisible.value = false
      loadUserList() // 刷新列表以更新统计
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('修改角色失败:', error)
      ElMessage.error('修改角色失败')
    }
  } finally {
    submitLoading.value = false
  }
}

/**
 * 删除单个用户
 */
const handleDelete = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户「${user.username}」吗？<br/><strong style="color: red;">此操作将物理删除该用户及其所有相关数据，且不可恢复！</strong>`,
      '删除用户',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error',
        dangerouslyUseHTMLString: true,
        distinguishCancelAndClose: true
      }
    )

    const res = await request.delete(`/admin/users/${user.id}`)

    if (res.code === 200 || res.code === 204) {
      ElMessage.success('删除成功')
      loadUserList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败')
    }
  }
}

/**
 * 批量删除用户
 */
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的用户')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 个用户吗？<br/><strong style="color: red;">此操作将物理删除这些用户及其所有相关数据，且不可恢复！</strong>`,
      '批量删除用户',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error',
        dangerouslyUseHTMLString: true
      }
    )

    const res = await request.delete('/admin/users', {
      data: { ids: selectedIds.value }
    })

    if (res.code === 200 || res.code === 204) {
      ElMessage.success(`成功删除 ${selectedIds.value.length} 个用户`)
      selectedIds.value = []
      loadUserList()
      loadStats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// ==================== 生命周期 ====================

onMounted(() => {
  loadUserList()
  loadStats()
})
</script>

<style scoped>
/* ==================== 页面布局 ==================== */
.user-management {
  padding: 20px;
  max-width: 1600px;
  margin: 0 auto;
}

/* ==================== 页面标题 ==================== */
.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.page-title .el-icon {
  font-size: 28px;
  color: #409EFF;
}

.page-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

/* ==================== 统计卡片 ==================== */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 16px;
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.today {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.month {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.active {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

/* ==================== 角色分布 ==================== */
.role-distribution-row {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.role-distribution {
  display: flex;
  gap: 40px;
  flex-wrap: wrap;
}

.role-item {
  flex: 1;
  min-width: 250px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.role-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.role-count {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

/* ==================== 筛选区域 ==================== */
.filter-card {
  margin-bottom: 20px;
}

.filter-container {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.search-box {
  flex: 1;
  min-width: 240px;
  max-width: 360px;
}

.filter-item {
  min-width: 150px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

/* ==================== 表格区域 ==================== */
.table-card {
  margin-bottom: 20px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  flex: 1;
}

.username {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
  margin-bottom: 2px;
}

.nickname {
  font-size: 12px;
  color: #909399;
}

.action-group {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
}

/* ==================== 分页 ==================== */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 20px;
}

/* ==================== 用户详情弹窗 ==================== */
.user-detail {
  padding: 20px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 0 20px;
}

.detail-basic h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #303133;
}

.detail-basic p {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #909399;
}

/* ==================== 角色编辑 ==================== */
.role-edit {
  padding: 10px 0;
}

/* ==================== 响应式设计 ==================== */
@media screen and (max-width: 1200px) {
  .stats-row .el-col {
    margin-bottom: 12px;
  }

  .role-distribution {
    gap: 20px;
  }

  .role-item {
    min-width: 200px;
  }
}

@media screen and (max-width: 768px) {
  .user-management {
    padding: 12px;
  }

  .page-title {
    font-size: 20px;
  }

  .stat-value {
    font-size: 26px;
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    font-size: 22px;
  }

  .filter-container {
    flex-direction: column;
  }

  .search-box {
    width: 100%;
    max-width: none;
  }

  .filter-item {
    width: 100%;
  }

  .action-buttons {
    width: 100%;
    margin-left: 0;
    justify-content: flex-start;
  }

  .role-distribution {
    flex-direction: column;
  }

  .role-item {
    width: 100%;
  }

  .detail-header {
    flex-direction: column;
    text-align: center;
  }

  .el-table .el-table__cell {
    padding: 8px 4px;
  }
}
</style>
