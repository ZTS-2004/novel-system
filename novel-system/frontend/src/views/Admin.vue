<template>
  <div class="admin-layout">
    <div
      class="sidebar-overlay"
      :class="{ show: mobileMenuOpen }"
      @click="mobileMenuOpen = false"
    />
    <aside
      class="sidebar"
      :class="{ collapsed: sidebarCollapsed, 'mobile-open': mobileMenuOpen }"
    >
      <div class="sidebar-header">
        <div
          class="brand"
          @click="$router.push('/admin/dashboard')"
        >
          <div class="brand-icon">
            <svg
              viewBox="0 0 40 40"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <rect
                x="4"
                y="6"
                width="24"
                height="30"
                rx="2"
                fill="var(--color-ink)"
              />
              <rect
                x="12"
                y="6"
                width="24"
                height="30"
                rx="2"
                fill="var(--color-ink-light)"
              />
              <path
                d="M20 6V36"
                stroke="var(--color-paper)"
                stroke-width="1.5"
              />
              <rect
                x="8"
                y="10"
                width="8"
                height="1.5"
                rx="0.75"
                fill="var(--color-paper)"
              />
              <rect
                x="8"
                y="14"
                width="6"
                height="1"
                rx="0.5"
                fill="var(--color-paper)"
                opacity="0.6"
              />
              <rect
                x="24"
                y="10"
                width="8"
                height="1.5"
                rx="0.75"
                fill="var(--color-paper)"
              />
              <rect
                x="24"
                y="14"
                width="6"
                height="1"
                rx="0.5"
                fill="var(--color-paper)"
                opacity="0.6"
              />
            </svg>
          </div>
          <transition name="fade">
            <div
              v-if="!sidebarCollapsed"
              class="brand-text"
            >
              <span class="brand-name">墨韵书阁</span>
              <span class="admin-badge">管理后台</span>
            </div>
          </transition>
        </div>
        <button
          class="collapse-btn"
          @click="sidebarCollapsed = !sidebarCollapsed"
        >
          <el-icon><Expand v-if="sidebarCollapsed" /><Fold v-else /></el-icon>
        </button>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section">
          <transition name="fade">
            <span
              v-if="!sidebarCollapsed"
              class="nav-section-title"
            >导航菜单</span>
          </transition>
          <template
            v-for="item in menuItems"
            :key="item.key"
          >
            <div
              v-if="item.children"
              class="nav-item-group"
            >
              <div
                :class="['nav-item', { active: activeMenu.startsWith(item.key) || activeMenu === item.key }]"
                @click="toggleSubmenu(item.key)"
              >
                <div class="nav-item-icon">
                  <el-icon><component :is="item.icon" /></el-icon>
                </div>
                <transition name="fade">
                  <span
                    v-if="!sidebarCollapsed"
                    class="nav-item-text"
                  >{{ item.label }}</span>
                </transition>
                <transition name="fade">
                  <el-icon
                    v-if="!sidebarCollapsed"
                    class="submenu-arrow"
                    :class="{ expanded: expandedMenus.includes(item.key) }"
                  >
                    <ArrowRight />
                  </el-icon>
                </transition>
              </div>
              <transition name="slide">
                <div
                  v-if="!sidebarCollapsed && expandedMenus.includes(item.key)"
                  class="nav-submenu"
                >
                  <div
                    v-for="child in item.children"
                    :key="child.key"
                    :class="['nav-item nav-item-child', { active: activeMenu === child.key }]"
                    @click="activeMenu = child.key; mobileMenuOpen = false"
                  >
                    <div class="nav-item-icon">
                      <el-icon><component :is="child.icon" /></el-icon>
                    </div>
                    <span class="nav-item-text">{{ child.label }}</span>
                    <transition name="fade">
                      <el-badge
                        v-if="menuStore.unreadCount[getMenuKey(child.key)] > 0"
                        :value="menuStore.unreadCount[getMenuKey(child.key)]"
                        :max="99"
                        class="nav-badge"
                      />
                    </transition>
                  </div>
                </div>
              </transition>
            </div>
            <div
              v-else
              :class="['nav-item', { active: activeMenu === item.key }]"
              @click="activeMenu = item.key; mobileMenuOpen = false"
            >
              <div class="nav-item-icon">
                <el-icon><component :is="item.icon" /></el-icon>
              </div>
              <transition name="fade">
                <span
                  v-if="!sidebarCollapsed"
                  class="nav-item-text"
                >{{ item.label }}</span>
              </transition>
              <transition name="fade">
                <el-badge
                  v-if="item.badge && !sidebarCollapsed"
                  :value="item.badge"
                  :max="99"
                  class="nav-badge"
                />
              </transition>
            </div>
          </template>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div
          class="user-card"
          :class="{ compact: sidebarCollapsed }"
        >
          <div
            class="user-avatar-wrapper"
            :class="{ loading: avatarLoading }"
          >
            <el-avatar
              :key="userStore.user?.avatar || 'default'"
              :size="sidebarCollapsed ? 36 : 44"
              class="user-avatar"
              :src="avatarError ? null : getFileUrl(userStore.user?.avatar)"
            >
              <span>{{ userStore.user?.username?.charAt(0)?.toUpperCase() }}</span>
            </el-avatar>
            <div
              v-if="avatarLoading"
              class="avatar-loading-overlay"
            >
              <el-icon class="loading-spinner">
                <Loading />
              </el-icon>
            </div>
            <div class="avatar-status" />
          </div>
          <transition name="fade">
            <div
              v-if="!sidebarCollapsed"
              class="user-info"
            >
              <span class="username">{{ userStore.user?.username }}</span>
              <span class="role">超级管理员</span>
            </div>
          </transition>
        </div>
        <transition name="fade">
          <button
            v-if="!sidebarCollapsed"
            class="logout-btn"
            @click="handleLogout"
          >
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </button>
        </transition>
      </div>
    </aside>

    <main class="main-area">
      <header class="topbar glass-effect-strong">
        <div class="topbar-left">
          <button
            class="mobile-menu-btn"
            @click="mobileMenuOpen = !mobileMenuOpen"
          >
            <el-icon><Menu /></el-icon>
          </button>
          <div class="breadcrumb">
            <div class="breadcrumb-icon">
              <el-icon><HomeFilled /></el-icon>
            </div>
            <span class="separator">/</span>
            <span class="current">{{ currentPageTitle }}</span>
          </div>
        </div>
        <div class="topbar-right">
          <el-button
            text
            class="topbar-btn"
            @click="$router.push('/home')"
          >
            <el-icon><Monitor /></el-icon>
            <span>访问前台</span>
          </el-button>
          <div class="topbar-divider" />
          <el-popover
            v-model:visible="showNotifications"
            placement="bottom-end"
            :width="360"
            trigger="click"
          >
            <template #reference>
              <el-badge
                :value="unreadCount"
                :hidden="unreadCount === 0"
                :max="99"
                class="notification-badge"
              >
                <el-button
                  text
                  class="topbar-btn icon-btn"
                >
                  <el-icon><Bell /></el-icon>
                </el-button>
              </el-badge>
            </template>
            <div class="notification-panel">
              <div class="notification-header">
                <span class="title">通知消息</span>
                <el-button
                  v-if="unreadCount > 0"
                  text
                  type="primary"
                  size="small"
                  @click="markAllAsRead"
                >
                  全部已读
                </el-button>
              </div>
              <div
                v-loading="notificationsLoading"
                class="notification-list"
              >
                <div
                  v-if="notifications.length === 0"
                  class="empty-notification"
                >
                  暂无通知
                </div>
                <div 
                  v-for="item in notifications" 
                  :key="item.id" 
                  :class="['notification-item', { unread: item.isRead === 0 }]"
                  @click="handleNotificationClick(item)"
                >
                  <div class="notification-icon">
                    <el-icon v-if="item.type === 'AUTHOR_APPLY'">
                      <EditPen />
                    </el-icon>
                    <el-icon v-else>
                      <Bell />
                    </el-icon>
                  </div>
                  <div class="notification-content">
                    <div class="notification-title">
                      {{ item.title }}
                    </div>
                    <div class="notification-text">
                      {{ item.content }}
                    </div>
                    <div class="notification-time">
                      {{ formatTime(item.createTime) }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-popover>
          <div class="datetime">
            <span class="time">{{ currentTime }}</span>
            <span class="date">{{ currentDate }}</span>
          </div>
        </div>
      </header>

      <div class="content-wrapper">
        <div
          v-if="activeMenu === 'dashboard'"
          class="dashboard-page"
        >
          <!-- 数据看板头部：欢迎横幅 + 刷新控制 -->
          <div class="welcome-banner glass-effect animate-fadeIn">
            <div class="banner-content">
              <div class="banner-badge">
                <span class="badge-dot" />
                <span>管理控制台</span>
              </div>
              <h1>欢迎回来，{{ userStore.user?.username }}</h1>
              <p>{{ currentDate }} · 祝您工作愉快</p>
            </div>
            <div class="banner-right">
              <div class="refresh-control">
                <el-switch
                  v-model="autoRefresh"
                  size="small"
                  active-text="自动刷新"
                  inactive-text=""
                  style="--el-switch-on-color: var(--primary-color)"
                  @change="handleAutoRefreshChange"
                />
                <el-button
                  :icon="RefreshRight"
                  :loading="dashboardLoading"
                  circle
                  size="small"
                  class="refresh-btn"
                  @click="manualRefresh"
                />
                <span
                  v-if="lastUpdateTime"
                  class="last-update-time"
                >更新于 {{ lastUpdateTime }}</span>
              </div>
              <div class="banner-illustration">
                <el-avatar
                  :size="80"
                  :src="getFileUrl(userStore.user?.avatar)"
                  class="banner-avatar"
                  @error="(e) => { e.target.src = null }"
                >
                  {{ userStore.user?.username?.charAt(0)?.toUpperCase() }}
                </el-avatar>
              </div>
            </div>
          </div>

          <!-- 骨架屏加载状态 -->
          <div
            v-if="dashboardLoading && !stats.totalUsers"
            class="stats-grid animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-skeleton
              v-for="i in 6"
              :key="i"
              animated
              class="stat-card-skeleton"
            >
              <template #template>
                <div class="skeleton-content">
                  <el-skeleton-item
                    variant="circle"
                    style="width: 48px; height: 48px"
                  />
                  <div class="skeleton-text">
                    <el-skeleton-item
                      variant="h3"
                      style="width: 80px"
                    />
                    <el-skeleton-item
                      variant="text"
                      style="width: 60px; margin-top: 8px"
                    />
                    <el-skeleton-item
                      variant="text"
                      style="width: 100px; margin-top: 8px"
                    />
                  </div>
                </div>
              </template>
            </el-skeleton>
          </div>

          <!-- 统计卡片 - 6个关键指标 -->
          <div
            v-else
            class="stats-grid animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <!-- 总用户数 -->
            <div class="stat-card enhanced">
              <div class="stat-header">
                <div class="stat-icon users">
                  <el-icon><User /></el-icon>
                </div>
                <div
                  class="trend-badge"
                  :class="stats.todayNewUsers > 0 ? 'up' : 'neutral'"
                >
                  <el-icon v-if="stats.todayNewUsers > 0">
                    <Top />
                  </el-icon>
                  <span>{{ stats.todayNewUsers > 0 ? '+' : '' }}{{ stats.todayNewUsers }}</span>
                </div>
              </div>
              <div class="stat-body">
                <span class="stat-value">{{ formatNumber(animatedStats.totalUsers) }}</span>
                <span class="stat-label">总用户数</span>
              </div>
              <div class="stat-footer">
                <span>今日新增 {{ stats.todayNewUsers }} 人</span>
              </div>
            </div>

            <!-- 总小说数 -->
            <div class="stat-card enhanced">
              <div class="stat-header">
                <div class="stat-icon novels">
                  <el-icon><Notebook /></el-icon>
                </div>
                <div
                  class="trend-badge"
                  :class="stats.todayNewNovels > 0 ? 'up' : 'neutral'"
                >
                  <el-icon v-if="stats.todayNewNovels > 0">
                    <Top />
                  </el-icon>
                  <span>{{ stats.todayNewNovels > 0 ? '+' : '' }}{{ stats.todayNewNovels }}</span>
                </div>
              </div>
              <div class="stat-body">
                <span class="stat-value">{{ formatNumber(animatedStats.totalNovels) }}</span>
                <span class="stat-label">总小说数</span>
              </div>
              <div class="stat-footer">
                <span>今日新增 {{ stats.todayNewNovels || 0 }} 本</span>
              </div>
            </div>

            <!-- 今日收入 -->
            <div class="stat-card enhanced income-card">
              <div class="stat-header">
                <div class="stat-icon income">
                  <el-icon><Coin /></el-icon>
                </div>
                <div
                  class="trend-badge"
                  :class="stats.incomeGrowthRate >= 0 ? 'up' : 'down'"
                >
                  <el-icon><component :is="stats.incomeGrowthRate >= 0 ? 'Top' : 'Bottom'" /></el-icon>
                  <span>{{ stats.incomeGrowthRate >= 0 ? '+' : '' }}{{ stats.incomeGrowthRate || 0 }}%</span>
                </div>
              </div>
              <div class="stat-body">
                <span class="stat-value">¥{{ formatNumber(animatedStats.todayIncome || 0) }}</span>
                <span class="stat-label">今日收入</span>
              </div>
              <div class="stat-footer">
                <span>累计 ¥{{ formatNumber(stats.totalIncome || 0) }}</span>
              </div>
            </div>

            <!-- 待审核内容数 -->
            <div
              class="stat-card enhanced pending-card"
              @click="activeMenu = 'novelReview'"
            >
              <div class="stat-header">
                <div class="stat-icon pending">
                  <el-icon><Warning /></el-icon>
                </div>
                <el-badge
                  :value="animatedStats.pendingTotal || 0"
                  :max="99"
                  class="pending-badge"
                />
              </div>
              <div class="stat-body">
                <span class="stat-value">{{ formatNumber(animatedStats.pendingTotal || 0) }}</span>
                <span class="stat-label">待审核内容</span>
              </div>
              <div class="stat-footer">
                <span class="click-hint">点击前往审核</span>
              </div>
            </div>
          </div>

          <!-- 数据可视化图表区域 - 第一行：用户增长趋势 + 小说分类分布 -->
          <div
            class="dashboard-row animate-fadeInUp"
            style="animation-delay: 0.2s"
          >
            <div class="chart-section">
              <div class="section-header">
                <div class="section-title-wrapper">
                  <div class="section-icon trend">
                    <el-icon><TrendCharts /></el-icon>
                  </div>
                  <h3>用户增长趋势</h3>
                </div>
                <el-radio-group
                  v-model="userTrendRange"
                  size="small"
                  @change="updateUserTrendChart"
                >
                  <el-radio-button value="7">
                    近7天
                  </el-radio-button>
                  <el-radio-button value="30">
                    近30天
                  </el-radio-button>
                </el-radio-group>
              </div>
              <div
                v-loading="chartsLoading"
                class="chart-container"
              >
                <div
                  ref="userTrendChartRef"
                  class="chart-canvas"
                />
                <el-empty
                  v-if="!chartsLoading && !userTrendData.length"
                  description="暂无数据"
                  :image-size="100"
                />
              </div>
            </div>

            <div class="chart-section">
              <div class="section-header">
                <div class="section-title-wrapper">
                  <div class="section-icon pie">
                    <el-icon><PieChart /></el-icon>
                  </div>
                  <h3>小说分类分布</h3>
                </div>
              </div>
              <div
                v-loading="chartsLoading"
                class="chart-container"
              >
                <div
                  ref="categoryPieChartRef"
                  class="chart-canvas"
                />
                <el-empty
                  v-if="!chartsLoading && !categoryData.length"
                  description="暂无数据"
                  :image-size="100"
                />
              </div>
            </div>
          </div>

          <!-- 数据可视化图表区域 - 第二行：收入趋势柱状图 + 审核状态环形图 -->
          <div
            class="dashboard-row animate-fadeInUp"
            style="animation-delay: 0.22s"
          >
            <div class="chart-section">
              <div class="section-header">
                <div class="section-title-wrapper">
                  <div class="section-icon income-chart">
                    <el-icon><Coin /></el-icon>
                  </div>
                  <h3>收入趋势（近30天）</h3>
                </div>
              </div>
              <div
                v-loading="chartsLoading"
                class="chart-container"
              >
                <div
                  ref="incomeBarChartRef"
                  class="chart-canvas"
                />
                <el-empty
                  v-if="!chartsLoading && !incomeData.length"
                  description="暂无数据"
                  :image-size="100"
                />
              </div>
            </div>

            <div class="chart-section">
              <div class="section-header">
                <div class="section-title-wrapper">
                  <div class="section-icon audit">
                    <el-icon><CircleCheck /></el-icon>
                  </div>
                  <h3>审核状态分布</h3>
                </div>
                <el-button
                  text
                  type="primary"
                  size="small"
                  @click="activeMenu = 'novelReview'"
                >
                  前往审核 <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
              <div
                v-loading="chartsLoading"
                class="chart-container"
              >
                <div
                  ref="auditStatusChartRef"
                  class="chart-canvas"
                />
                <el-empty
                  v-if="!chartsLoading && !auditStatusData.length"
                  description="暂无数据"
                  :image-size="100"
                />
              </div>
            </div>
          </div>

          <!-- 快捷操作面板 - 待审核入口、最新用户、热门小说、最近日志 -->
          <div
            class="dashboard-row animate-fadeInUp"
            style="animation-delay: 0.25s"
          >
            <!-- 左侧：待审核快捷入口 + 最新注册用户 -->
            <div class="quick-panel-left">
              <!-- 待审核入口 -->
              <div class="quick-card pending-quick-card">
                <div class="section-header">
                  <div class="section-title-wrapper">
                    <div class="section-icon warning">
                      <el-icon><Warning /></el-icon>
                    </div>
                    <h3>待审核中心</h3>
                  </div>
                  <el-badge
                    :value="stats.pendingTotal || 0"
                    :max="99"
                    class="pending-total-badge"
                  />
                </div>
                <div class="pending-grid">
                  <div
                    class="pending-item"
                    @click="activeMenu = 'novelReview'"
                  >
                    <div class="pending-icon novels">
                      <el-icon><Document /></el-icon>
                    </div>
                    <div class="pending-info">
                      <span class="pending-count">{{ stats.pendingNovels || 0 }}</span>
                      <span class="pending-label">待审小说</span>
                    </div>
                    <el-icon class="pending-arrow">
                      <ArrowRight />
                    </el-icon>
                  </div>
                  <div
                    class="pending-item"
                    @click="activeMenu = 'chapterReview'"
                  >
                    <div class="pending-icon chapters">
                      <el-icon><Notebook /></el-icon>
                    </div>
                    <div class="pending-info">
                      <span class="pending-count">{{ stats.pendingChaptersCount || 0 }}</span>
                      <span class="pending-label">待审章节</span>
                    </div>
                    <el-icon class="pending-arrow">
                      <ArrowRight />
                    </el-icon>
                  </div>
                  <div
                    class="pending-item"
                    @click="activeMenu = 'commentManage'"
                  >
                    <div class="pending-icon comments">
                      <el-icon><ChatDotRound /></el-icon>
                    </div>
                    <div class="pending-info">
                      <span class="pending-count">{{ stats.pendingCommentsCount || 0 }}</span>
                      <span class="pending-label">待审评论</span>
                    </div>
                    <el-icon class="pending-arrow">
                      <ArrowRight />
                    </el-icon>
                  </div>
                  <div
                    class="pending-item"
                    @click="activeMenu = 'authorApplies'"
                  >
                    <div class="pending-icon authors">
                      <el-icon><EditPen /></el-icon>
                    </div>
                    <div class="pending-info">
                      <span class="pending-count">{{ stats.pendingAuthorAppliesCount || 0 }}</span>
                      <span class="pending-label">作者申请</span>
                    </div>
                    <el-icon class="pending-arrow">
                      <ArrowRight />
                    </el-icon>
                  </div>
                </div>
              </div>

              <!-- 最新注册用户列表 -->
              <div class="quick-card">
                <div class="section-header">
                  <div class="section-title-wrapper">
                    <div class="section-icon users">
                      <el-icon><User /></el-icon>
                    </div>
                    <h3>最新注册用户</h3>
                  </div>
                  <el-button
                    text
                    type="primary"
                    size="small"
                    @click="activeMenu = 'userInfo'"
                  >
                    查看全部 <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
                <div class="list-content">
                  <div
                    v-for="(user, index) in recentUsers"
                    :key="user.id"
                    class="list-item"
                  >
                    <div
                      class="item-rank"
                      :class="{ top3: index < 3 }"
                    >
                      {{ index + 1 }}
                    </div>
                    <el-avatar
                      :size="36"
                      :src="getFileUrl(user.avatar)"
                      class="item-avatar"
                    >
                      {{ user.username?.charAt(0)?.toUpperCase() }}
                    </el-avatar>
                    <div class="item-info">
                      <span class="item-name">{{ user.username }}</span>
                      <span class="item-desc">{{ formatTime(user.createTime) }}</span>
                    </div>
                    <el-tag
                      :type="user.role === 'AUTHOR' ? 'success' : 'info'"
                      size="small"
                    >
                      {{ user.role === 'AUTHOR' ? '作者' : '用户' }}
                    </el-tag>
                  </div>
                  <el-empty
                    v-if="!recentUsers.length && !dashboardLoading"
                    description="暂无用户数据"
                    :image-size="60"
                  />
                  <el-skeleton
                    v-if="dashboardLoading && !recentUsers.length"
                    :rows="5"
                    animated
                  />
                </div>
              </div>
            </div>

            <!-- 右侧：热门小说排行 + 最近订单/操作日志 -->
            <div class="quick-panel-right">
              <!-- 热门小说排行 -->
              <div class="quick-card">
                <div class="section-header">
                  <div class="section-title-wrapper">
                    <div class="section-icon hot">
                      <el-icon><Top /></el-icon>
                    </div>
                    <h3>热门小说排行</h3>
                  </div>
                  <el-select
                    v-model="hotNovelTimeRange"
                    size="small"
                    class="time-range-select-mini"
                    @change="loadHotNovels"
                  >
                    <el-option
                      label="7天"
                      value="7"
                    />
                    <el-option
                      label="30天"
                      value="30"
                    />
                  </el-select>
                </div>
                <div class="list-content">
                  <div
                    v-for="(novel, index) in hotNovels.slice(0, 5)"
                    :key="novel.id"
                    class="list-item novel-item"
                  >
                    <div
                      class="item-rank"
                      :class="{ top3: index < 3 }"
                    >
                      {{ index + 1 }}
                    </div>
                    <div class="novel-cover-wrapper">
                      <img
                        :src="getFileUrl(novel.coverImage)"
                        alt=""
                        class="novel-cover-mini"
                        @error="handleImageErrorFallback"
                      >
                    </div>
                    <div class="item-info">
                      <span class="item-name novel-title">{{ novel.novelTitle }}</span>
                      <span class="item-desc">作者: {{ novel.author || '未知' }}</span>
                    </div>
                    <div class="novel-stats">
                      <span class="stat-item">
                        <el-icon><View /></el-icon> {{ formatNumber(novel.viewCount) }}
                      </span>
                    </div>
                  </div>
                  <el-empty
                    v-if="!hotNovels.length && !hotNovelLoading"
                    description="暂无排行数据"
                    :image-size="60"
                  />
                  <el-skeleton
                    v-if="hotNovelLoading && !hotNovels.length"
                    :rows="5"
                    animated
                  />
                </div>
              </div>

              <!-- 最近订单 -->
              <div class="quick-card">
                <div class="section-header">
                  <div class="section-title-wrapper">
                    <div class="section-icon orders">
                      <el-icon><ShoppingCart /></el-icon>
                    </div>
                    <h3>最近订单</h3>
                  </div>
                  <el-button
                    text
                    type="primary"
                    size="small"
                    @click="activeMenu = 'orders'"
                  >
                    查看全部 <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
                <div class="order-list">
                  <div
                    v-for="order in recentOrders.slice(0, 5)"
                    :key="order.id"
                    class="order-item"
                  >
                    <div class="order-user">
                      <el-avatar
                        :size="36"
                        class="order-avatar"
                      >
                        {{ order.username?.charAt(0) }}
                      </el-avatar>
                      <div class="user-detail">
                        <span class="name">{{ order.username }}</span>
                        <span class="novel">{{ order.novelTitle }}</span>
                      </div>
                    </div>
                    <div class="order-info">
                      <div class="order-amount">
                        ¥{{ order.amount }}
                      </div>
                      <div class="order-time">
                        {{ order.createTime }}
                      </div>
                    </div>
                  </div>
                  <el-empty
                    v-if="!recentOrders.length && !dashboardLoading"
                    description="暂无订单"
                    :image-size="60"
                  />
                  <el-skeleton
                    v-if="dashboardLoading && !recentOrders.length"
                    :rows="5"
                    animated
                  />
                </div>
              </div>
            </div>
          </div>

          <!-- 快捷操作面板 -->
          <div
            class="dashboard-row animate-fadeInUp"
            style="animation-delay: 0.28s"
          >
            <div class="quick-actions-enhanced">
              <div class="section-header">
                <div class="section-title-wrapper">
                  <div class="section-icon operation">
                    <el-icon><Operation /></el-icon>
                  </div>
                  <h3>快捷操作</h3>
                </div>
              </div>
              <div class="action-grid-enhanced">
                <div
                  class="action-item-enhanced"
                  @click="activeMenu = 'novelReview'"
                >
                  <div class="action-icon novels">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="action-text">
                    <span class="action-title">审核小说</span>
                    <span class="action-desc">待审 {{ stats.pendingNovels || 0 }} 本</span>
                  </div>
                </div>
                <div
                  class="action-item-enhanced"
                  @click="activeMenu = 'userInfo'"
                >
                  <div class="action-icon users">
                    <el-icon><User /></el-icon>
                  </div>
                  <div class="action-text">
                    <span class="action-title">用户管理</span>
                    <span class="action-desc">共 {{ stats.totalUsers || 0 }} 人</span>
                  </div>
                </div>
                <div
                  class="action-item-enhanced"
                  @click="activeMenu = 'orders'"
                >
                  <div class="action-icon orders">
                    <el-icon><ShoppingCart /></el-icon>
                  </div>
                  <div class="action-text">
                    <span class="action-title">订单查询</span>
                    <span class="action-desc">今日收入 ¥{{ stats.todayIncome || 0 }}</span>
                  </div>
                </div>
                <div
                  class="action-item-enhanced"
                  @click="$router.push('/home')"
                >
                  <div class="action-icon site">
                    <el-icon><Monitor /></el-icon>
                  </div>
                  <div class="action-text">
                    <span class="action-title">访问前台</span>
                    <span class="action-desc">查看用户视角</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div
            class="ai-assistant-section animate-fadeInUp"
            style="animation-delay: 0.3s"
          >
            <div class="section-header">
              <div class="section-title-wrapper">
                <div class="section-icon ai">
                  <el-icon><Monitor /></el-icon>
                </div>
                <h3>智能助手</h3>
                <el-tag
                  size="small"
                  type="warning"
                >
                  Beta
                </el-tag>
              </div>
            </div>
            <div class="ai-assistant-container">
              <div
                ref="aiMessagesRef"
                class="ai-messages"
              >
                <div class="ai-message ai-message-assistant">
                  <div class="ai-avatar">
                    <el-icon><Monitor /></el-icon>
                  </div>
                  <div class="ai-content">
                    <p>你好！我是墨韵智能小助手。我可以帮你：</p>
                    <ul>
                      <li>📚 推荐小说 - "推荐玄幻小说"</li>
                      <li>📊 查询统计 - "网站有多少用户"</li>
                      <li>📋 生成报告 - "生成运营报告"</li>
                      <li>🛠️ 实用工具 - "今天星期几"</li>
                      <li>🚀 快捷入口 - "充值中心怎么进"</li>
                    </ul>
                    <p>试试问我："帮助" 查看全部功能！</p>
                  </div>
                </div>
                <div
                  v-for="(msg, index) in aiMessages"
                  :key="index"
                  :class="['ai-message', msg.role === 'user' ? 'ai-message-user' : 'ai-message-assistant']"
                >
                  <div class="ai-avatar">
                    <el-icon v-if="msg.role === 'assistant'">
                      <Monitor />
                    </el-icon>
                    <el-avatar
                      v-else
                      :size="32"
                      :src="getFileUrl(userStore.user?.avatar)"
                    >
                      {{ userStore.user?.username?.charAt(0)?.toUpperCase() }}
                    </el-avatar>
                  </div>
                  <div class="ai-content">
                    <p
                      v-if="msg.loading"
                      class="ai-typing"
                    >
                      <span /><span /><span />
                    </p>
                    <p v-else>
                      {{ msg.content }}
                    </p>
                  </div>
                </div>
              </div>
              <div class="ai-input-wrapper">
                <el-input
                  v-model="aiInput"
                  type="textarea"
                  :rows="2"
                  placeholder="输入你的问题... (Ctrl+Enter 发送)"
                  class="ai-input"
                  @keydown.ctrl.enter="sendAiMessage"
                />
                <el-button
                  type="primary"
                  class="ai-send-btn"
                  :loading="aiLoading"
                  @click="sendAiMessage"
                >
                  <el-icon><Top /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'novelReview'"
          key="novelReview"
          class="novels-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>小说管理</h2>
              <p>管理平台所有小说，审核新上传作品</p>
            </div>
          </div>

          <div class="filter-bar animate-fadeInUp">
            <div class="filter-left">
              <el-button
                v-if="selectedNovels.length > 0"
                type="danger"
                class="batch-delete-btn"
                @click="handleBatchDeleteNovels"
              >
                <el-icon><Delete /></el-icon>
                批量删除 ({{ selectedNovels.length }})
              </el-button>
              <el-select
                v-model="novelFilter.status"
                placeholder="审核状态"
                clearable
                class="filter-select"
                @change="loadNovels(true)"
              >
                <el-option
                  label="待审核"
                  :value="0"
                />
                <el-option
                  label="已通过"
                  :value="1"
                />
                <el-option
                  label="已拒绝"
                  :value="2"
                />
                <el-option
                  label="已下架"
                  :value="3"
                />
              </el-select>
              <el-select
                v-model="novelFilter.category"
                placeholder="分类"
                clearable
                class="filter-select"
                @change="loadNovels(true)"
              >
                <el-option
                  label="玄幻"
                  value="玄幻"
                />
                <el-option
                  label="都市"
                  value="都市"
                />
                <el-option
                  label="穿越"
                  value="穿越"
                />
                <el-option
                  label="科幻"
                  value="科幻"
                />
                <el-option
                  label="仙侠"
                  value="仙侠"
                />
              </el-select>
              <el-input
                v-model="novelFilter.keyword"
                placeholder="搜索小说标题或作者"
                clearable
                class="filter-input"
                @keyup.enter="loadNovels(true)"
                @clear="loadNovels(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <el-button
              type="primary"
              class="search-btn"
              @click="loadNovels(true)"
            >
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <div
            class="table-container animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-table
              v-loading="novelsLoading"
              :data="novels"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleNovelSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
              />
              <el-table-column
                prop="id"
                label="ID"
                width="80"
              />
              <el-table-column
                label="小说信息"
                min-width="220"
              >
                <template #default="{ row }">
                  <div class="novel-cell">
                    <img
                      :src="getCoverUrl(row.cover)"
                      class="novel-cover"
                      loading="lazy"
                      @error="handleImageError"
                    >
                    <div class="novel-info">
                      <span class="novel-title">{{ row.title }}</span>
                      <span class="novel-author">{{ row.authorName }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                prop="category"
                label="分类"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    size="small"
                    class="category-tag"
                  >
                    {{ row.category }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="price"
                label="价格"
                width="100"
              >
                <template #default="{ row }">
                  <span :class="['price', { free: row.price === 0 }]">
                    {{ row.price > 0 ? row.price + '书币' : '免费' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column
                prop="readCount"
                label="阅读量"
                width="100"
              />
              <el-table-column
                prop="status"
                label="状态"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getStatusType(row.status)"
                    size="small"
                    effect="dark"
                    class="status-tag"
                  >
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="280"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    size="small"
                    @click="viewNovel(row)"
                  >
                    查看详情
                  </el-button>
                  <el-button
                    v-if="row.status === 3"
                    type="success"
                    size="small"
                    @click="handleOnlineNovel(row)"
                  >
                    上架
                  </el-button>
                  <el-button
                    v-else-if="row.status === 4"
                    type="warning"
                    size="small"
                    @click="handleOfflineNovel(row)"
                  >
                    下架
                  </el-button>
                  <el-button
                    v-if="row.status === 2 || row.status === 3"
                    type="danger"
                    size="small"
                    @click="handleDeleteNovel(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-if="novelsTotal > 0"
                :current-page="novelFilter.page"
                :page-size="10"
                :total="novelsTotal"
                layout="total, prev, pager, next"
                background
                @current-change="handleNovelPageChange"
              />
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'userInfo'"
          key="userInfo"
          class="users-page"
        >
          <UserManagement />
        </div>
        <div
          v-else-if="activeMenu === 'authorApplies'"
          key="authorApplies"
          class="author-applies-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>作者申请管理</h2>
              <p>审核用户提交的作者申请</p>
            </div>
            <div class="filter-section">
              <el-button
                v-if="selectedAuthorApplies.length > 0"
                type="danger"
                style="margin-right: 10px;"
                @click="handleBatchDeleteAuthorApplies"
              >
                <el-icon><Delete /></el-icon>
                批量删除 ({{ selectedAuthorApplies.length }})
              </el-button>
              <el-input
                v-model="applyFilter.keyword"
                placeholder="搜索申请人"
                clearable
                style="width: 160px; margin-right: 10px;"
                @keyup.enter="loadAuthorApplies(true)"
                @clear="loadAuthorApplies(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select
                v-model="applyFilter.status"
                placeholder="申请状态"
                clearable
                style="width: 140px"
                @change="loadAuthorApplies"
              >
                <el-option
                  label="全部"
                  value=""
                />
                <el-option
                  label="待审核"
                  :value="0"
                />
                <el-option
                  label="已通过"
                  :value="1"
                />
                <el-option
                  label="已拒绝"
                  :value="2"
                />
              </el-select>
            </div>
          </div>

          <div class="table-container animate-fadeInUp">
            <el-table
              v-loading="appliesLoading"
              :data="authorApplies"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleAuthorApplySelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
              />
              <el-table-column
                prop="id"
                label="申请ID"
                width="100"
              />
              <el-table-column
                prop="username"
                label="申请人"
                width="180"
              >
                <template #default="{ row }">
                  <div style="display: flex; align-items: center; gap: 8px;">
                    <el-avatar
                      :size="32"
                      :src="getUserAvatar(row.avatar)"
                    />
                    <div>
                      <div style="font-weight: 500;">
                        {{ row.username }}
                      </div>
                      <div style="font-size: 12px; color: #999;">
                        {{ row.penName || '未设置笔名' }}
                      </div>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                prop="reason"
                label="申请理由"
                min-width="250"
              >
                <template #default="{ row }">
                  <el-tooltip
                    :content="row.reason"
                    placement="top"
                    :disabled="!row.reason || row.reason.length < 30"
                  >
                    <span class="reason-text">{{ row.reason || '无' }}</span>
                  </el-tooltip>
                </template>
              </el-table-column>
              <el-table-column
                prop="statusText"
                label="状态"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getApplyStatusType(row.status)"
                    size="small"
                  >
                    {{ row.statusText }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="createTime"
                label="申请时间"
                width="180"
              >
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column
                prop="adminName"
                label="处理人"
                width="120"
              >
                <template #default="{ row }">
                  {{ row.adminName || '-' }}
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="180"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    size="small"
                    @click="showApplyDetail(row)"
                  >
                    查看详情
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="handleDeleteAuthorApply(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-if="appliesTotal > 0"
                :current-page="applyFilter.page"
                :page-size="10"
                :total="appliesTotal"
                layout="total, prev, pager, next"
                background
                @current-change="handleApplyPageChange"
              />
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'chapterReview'"
          key="chapterReview"
          class="chapters-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>章节审核</h2>
              <p>审核作者提交的章节内容</p>
            </div>
          </div>

          <div class="filter-bar animate-fadeInUp">
            <div class="filter-left">
              <el-button
                v-if="selectedChapters.length > 0"
                type="danger"
                class="batch-delete-btn"
                @click="handleBatchDeleteChapters"
              >
                <el-icon><Delete /></el-icon>
                批量删除 ({{ selectedChapters.length }})
              </el-button>
              <el-select
                v-model="chapterFilter.status"
                placeholder="审核状态"
                clearable
                class="filter-select"
                @change="loadPendingChapters(true)"
              >
                <el-option
                  label="待审核"
                  :value="0"
                />
                <el-option
                  label="已通过"
                  :value="1"
                />
                <el-option
                  label="已拒绝"
                  :value="2"
                />
              </el-select>
              <el-input
                v-model="chapterFilter.keyword"
                placeholder="搜索小说/章节/章节ID"
                clearable
                class="filter-input"
                @keyup.enter="loadPendingChapters(true)"
                @clear="loadPendingChapters(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <el-button
              type="primary"
              class="search-btn"
              @click="loadPendingChapters(true)"
            >
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <div class="table-container animate-fadeInUp">
            <el-alert
              v-if="chaptersTotal > 0"
              :title="getChapterAlertTitle()"
              type="info"
              :closable="false"
              show-icon
              class="audit-tip"
            >
              <template #default>
                <span v-if="chapterFilter.status === null">请仔细审核章节内容，点击「查看详情」进行审核操作。审核通过后，用户即可阅读该章节。</span>
                <span v-else-if="chapterFilter.status === 0">请仔细审核待审核的章节内容，点击「查看详情」进行审核操作。</span>
                <span v-else-if="chapterFilter.status === 1">以下是已通过的章节列表，管理员可以查看审核历史记录。</span>
                <span v-else-if="chapterFilter.status === 2">以下是已拒绝的章节列表，可根据需要执行删除操作。</span>
              </template>
            </el-alert>
            <el-table
              v-loading="chaptersLoading"
              :data="pendingChapters"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleChapterSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
              />
              <el-table-column
                prop="id"
                label="ID"
                width="80"
              />
              <el-table-column
                prop="novelTitle"
                label="所属小说"
                min-width="150"
              />
              <el-table-column
                prop="title"
                label="章节标题"
                min-width="200"
              />
              <el-table-column
                prop="chapterOrder"
                label="章节序号"
                width="100"
              />
              <el-table-column
                label="状态"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    v-if="row.status === 0"
                    type="warning"
                    size="small"
                  >
                    待审核
                  </el-tag>
                  <el-tag
                    v-else-if="row.status === 1"
                    type="success"
                    size="small"
                  >
                    已通过
                  </el-tag>
                  <el-tag
                    v-else-if="row.status === 2"
                    type="danger"
                    size="small"
                  >
                    已拒绝
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="createTime"
                label="提交时间"
                width="180"
              />
              <el-table-column
                label="操作"
                width="180"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    size="small"
                    @click="viewChapterDetail(row)"
                  >
                    查看详情
                  </el-button>
                  <el-button
                    v-if="row.status === 2"
                    type="danger"
                    size="small"
                    @click="handleDeleteChapter(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-if="chaptersTotal > 0"
                :current-page="chapterFilter.page"
                :page-size="10"
                :total="chaptersTotal"
                layout="total, prev, pager, next"
                background
                @current-change="handleChapterPageChange"
              />
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'orders'"
          key="orders"
          class="orders-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>订单管理</h2>
              <p>查看平台所有交易订单记录</p>
            </div>
          </div>

          <div class="filter-bar animate-fadeInUp">
            <div class="filter-left">
              <el-button
                v-if="selectedOrders.length > 0"
                type="danger"
                class="batch-delete-btn"
                @click="handleBatchDeleteOrders"
              >
                <el-icon><Delete /></el-icon>
                批量删除 ({{ selectedOrders.length }})
              </el-button>
              <el-input
                v-model="orderFilter.keyword"
                placeholder="搜索订单号/用户名/小说名"
                clearable
                class="filter-input"
                @keyup.enter="loadOrders(true)"
                @clear="loadOrders(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select
                v-model="orderFilter.status"
                placeholder="订单状态"
                clearable
                class="filter-select"
                @change="loadOrders(true)"
              >
                <el-option
                  label="待支付"
                  :value="0"
                />
                <el-option
                  label="已支付"
                  :value="1"
                />
                <el-option
                  label="已取消"
                  :value="2"
                />
                <el-option
                  label="已退款"
                  :value="3"
                />
              </el-select>
            </div>
            <el-button
              type="primary"
              class="search-btn"
              @click="loadOrders(true)"
            >
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <div
            class="table-container animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-table
              v-loading="ordersLoading"
              :data="orders"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleOrderSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
              />
              <el-table-column
                prop="id"
                label="订单ID"
                width="100"
              />
              <el-table-column
                prop="username"
                label="用户"
                width="120"
              />
              <el-table-column
                prop="novelTitle"
                label="小说"
                min-width="180"
              />
              <el-table-column
                prop="amount"
                label="金额"
                width="100"
              >
                <template #default="{ row }">
                  <span class="amount">¥{{ row.amount }}</span>
                </template>
              </el-table-column>
              <el-table-column
                prop="statusText"
                label="状态"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getOrderStatusType(row.status)"
                    size="small"
                  >
                    {{ row.statusText || '已支付' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="cancelReason"
                label="退款原因"
                width="150"
              >
                <template #default="{ row }">
                  <span
                    v-if="row.status === 3 && row.cancelReason"
                    class="refund-reason"
                  >{{ row.cancelReason }}</span>
                  <span
                    v-else-if="row.status === 3 && !row.cancelReason"
                    class="text-muted"
                  >-</span>
                  <span
                    v-else
                    class="text-muted"
                  >-</span>
                </template>
              </el-table-column>
              <el-table-column
                prop="createTime"
                label="下单时间"
                width="160"
              >
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="180"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    v-if="row.status !== 3 && row.status !== 2"
                    type="danger"
                    size="small"
                    @click="showRefundDialog(row)"
                  >
                    退款
                  </el-button>
                  <el-button
                    v-if="row.status === 3"
                    type="danger"
                    size="small"
                    @click="handleDeleteOrder(row)"
                  >
                    删除
                  </el-button>
                  <span
                    v-if="row.status === 2"
                    class="text-muted"
                  >已取消</span>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-if="ordersTotal > 0"
                :current-page="orderFilter.page"
                :page-size="10"
                :total="ordersTotal"
                layout="total, prev, pager, next"
                background
                @current-change="handleOrderPageChange"
              />
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'recharges'"
          key="recharges"
          class="recharges-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>充值订单</h2>
              <p>查看平台所有充值订单记录，支持搜索、筛选和导出</p>
            </div>
          </div>

          <div class="filter-bar animate-fadeInUp">
            <div class="filter-left">
              <el-input
                v-model="rechargeFilter.keyword"
                placeholder="搜索用户ID/用户名/订单号"
                clearable
                class="filter-input"
                @keyup.enter="loadRecharges(true)"
                @clear="loadRecharges(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select
                v-model="rechargeFilter.status"
                placeholder="订单状态"
                clearable
                class="filter-select"
                @change="loadRecharges(true)"
              >
                <el-option
                  label="待处理"
                  :value="0"
                />
                <el-option
                  label="已完成"
                  :value="1"
                />
                <el-option
                  label="已取消"
                  :value="2"
                />
              </el-select>
              <el-select
                v-model="rechargeFilter.sortBy"
                placeholder="排序字段"
                class="filter-select"
                @change="loadRecharges(true)"
              >
                <el-option
                  label="按时间排序"
                  value="createTime"
                />
                <el-option
                  label="按金额排序"
                  value="amount"
                />
              </el-select>
              <el-select
                v-model="rechargeFilter.sortOrder"
                placeholder="排序方向"
                class="filter-select"
                @change="loadRecharges(true)"
              >
                <el-option
                  label="升序"
                  value="asc"
                />
                <el-option
                  label="降序"
                  value="desc"
                />
              </el-select>
            </div>
            <div class="filter-right">
              <el-button
                type="success"
                :loading="exportLoading"
                @click="exportRecharges"
              >
                <el-icon><Download /></el-icon>
                导出Excel
              </el-button>
              <el-button
                type="primary"
                class="search-btn"
                :loading="rechargesLoading"
                @click="loadRecharges(true)"
              >
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
            </div>
          </div>

          <div class="stats-cards animate-fadeInUp">
            <div class="stat-card">
              <div class="stat-icon-wrapper recharge-icon">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">
                  总充值金额
                </div>
                <div class="stat-value">
                  ¥{{ rechargeStats.totalAmount }}
                </div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon-wrapper completed-icon">
                <el-icon><SuccessFilled /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">
                  已完成订单
                </div>
                <div class="stat-value">
                  {{ rechargeStats.completedCount }} 笔
                </div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon-wrapper pending-icon">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">
                  待处理订单
                </div>
                <div class="stat-value">
                  {{ rechargeStats.pendingCount }} 笔
                </div>
              </div>
            </div>
          </div>

          <div
            class="table-container animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-table
              v-loading="rechargesLoading"
              :data="recharges"
              style="width: 100%"
              class="modern-table"
            >
              <el-table-column
                prop="id"
                label="订单ID"
                width="100"
              />
              <el-table-column
                prop="userId"
                label="用户ID"
                width="100"
              />
              <el-table-column
                prop="username"
                label="用户名"
                width="120"
              />
              <el-table-column
                prop="orderNo"
                label="订单号"
                min-width="200"
                show-overflow-tooltip
              />
              <el-table-column
                prop="amount"
                label="充值金额"
                width="120"
              >
                <template #default="{ row }">
                  <span class="amount">¥{{ row.amount }}</span>
                </template>
              </el-table-column>
              <el-table-column
                prop="bonus"
                label="赠送金额"
                width="100"
              >
                <template #default="{ row }">
                  <span
                    v-if="row.bonus"
                    class="bonus-amount"
                  >+{{ row.bonus }}</span>
                  <span
                    v-else
                    class="text-muted"
                  >-</span>
                </template>
              </el-table-column>
              <el-table-column
                prop="statusText"
                label="状态"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getRechargeStatusType(row.status)"
                    size="small"
                  >
                    {{ row.statusText || (row.status === 1 ? '已完成' : row.status === 0 ? '待处理' : '已取消') }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="createTime"
                label="充值时间"
                width="160"
              >
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="120"
                fixed="right"
              >
                <template #default="{ row }">
                  <div class="action-buttons">
                    <el-button
                      type="primary"
                      size="small"
                      @click="viewRechargeDetail(row)"
                    >
                      详情
                    </el-button>
                    <el-button
                      v-if="row.status === 0"
                      type="danger"
                      size="small"
                      @click="handleCancelRecharge(row)"
                    >
                      取消
                    </el-button>
                    <el-button
                      v-if="row.status === 1"
                      type="warning"
                      size="small"
                      @click="handleRefundRecharge(row)"
                    >
                      退款
                    </el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-if="rechargesTotal > 0"
                :current-page="rechargeFilter.page"
                :page-size="rechargeFilter.pageSize"
                :total="rechargesTotal"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                background
                @current-change="handleRechargePageChange"
                @size-change="handleRechargeSizeChange"
              />
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'commentManage'"
          key="commentManage"
          class="comments-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>评论管理</h2>
              <p>管理平台所有小说评论，支持搜索、删除等操作</p>
            </div>
          </div>

          <div class="filter-bar animate-fadeInUp">
            <div class="filter-left">
              <el-button
                v-if="selectedComments.length > 0"
                type="danger"
                class="batch-delete-btn"
                :loading="batchDeleteLoading"
                @click="handleBatchDeleteComments"
              >
                <el-icon><Delete /></el-icon>
                批量删除 ({{ selectedComments.length }})
              </el-button>
              <el-input
                v-model="commentFilter.keyword"
                placeholder="搜索评论ID/小说名/用户名/内容"
                clearable
                class="filter-input"
                :prefix-icon="Search"
                @keyup.enter="loadComments(true)"
                @clear="loadComments(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <div class="filter-right">
              <el-select
                v-model="commentFilter.sortOrder"
                placeholder="排序"
                clearable
                class="filter-select"
                @change="loadComments(true)"
              >
                <el-option
                  label="按时间升序"
                  value="asc"
                />
                <el-option
                  label="按时间降序"
                  value="desc"
                />
              </el-select>
              <el-select
                v-model="commentFilter.status"
                placeholder="评论状态"
                clearable
                class="filter-select"
                @change="loadComments(true)"
              >
                <el-option
                  label="全部"
                  :value="0"
                />
                <el-option
                  label="正常"
                  :value="1"
                />
                <el-option
                  label="被举报"
                  :value="2"
                />
              </el-select>
              <el-select
                v-model="commentFilter.pageSize"
                placeholder="每页条数"
                class="filter-select"
                @change="loadComments(true)"
              >
                <el-option
                  label="10条/页"
                  :value="10"
                />
                <el-option
                  label="20条/页"
                  :value="20"
                />
                <el-option
                  label="50条/页"
                  :value="50"
                />
              </el-select>
              <el-button
                type="primary"
                class="search-btn"
                :loading="commentsLoading"
                @click="loadComments(true)"
              >
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
            </div>
          </div>

          <div
            v-if="commentSearchHistory.length > 0"
            class="search-history-section"
          >
            <div class="search-history-label">
              <el-icon><Clock /></el-icon>
              搜索历史
            </div>
            <el-tag
              v-for="(item, index) in commentSearchHistory"
              :key="index"
              closable
              size="small"
              class="search-history-tag"
              @click="applyCommentSearchHistory(item)"
              @close="removeCommentSearchHistory(index)"
            >
              {{ item }}
            </el-tag>
            <el-button
              v-if="commentSearchHistory.length > 1"
              text
              type="info"
              size="small"
              @click="clearCommentSearchHistory"
            >
              清除历史
            </el-button>
          </div>

          <div
            class="table-container animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-table
              v-loading="commentsLoading"
              :data="comments"
              style="width: 100%"
              class="modern-table"
              row-key="id"
              @selection-change="handleCommentSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
              />
              <el-table-column
                prop="id"
                label="评论ID"
                width="100"
                sortable
              />
              <el-table-column
                prop="novelTitle"
                label="关联小说"
                min-width="180"
                show-overflow-tooltip
              >
                <template #default="{ row }">
                  <div class="novel-cell">
                    <span
                      class="novel-title"
                      :title="row.novelTitle"
                    >{{ row.novelTitle || '-' }}</span>
                    <span class="novel-id">(ID: {{ row.novelId }})</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                prop="username"
                label="用户"
                width="120"
              >
                <template #default="{ row }">
                  <div class="user-cell">
                    <el-avatar
                      :size="28"
                      class="user-avatar-mini"
                      :src="getFileUrl(row.avatar)"
                    >
                      {{ row.username?.charAt(0)?.toUpperCase() }}
                    </el-avatar>
                    <span class="username-text">{{ row.username || '-' }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                prop="content"
                label="评论内容"
                min-width="250"
                show-overflow-tooltip
              >
                <template #default="{ row }">
                  <div class="content-cell">
                    <span
                      v-if="row.isReply"
                      class="reply-badge"
                    >回复</span>
                    <span
                      class="content-text"
                      :title="row.content"
                    >{{ row.content }}</span>
                    <span
                      v-if="row.parentContent"
                      class="parent-content"
                    >// {{ row.parentContent }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                prop="likeCount"
                label="点赞数"
                width="90"
                sortable
              >
                <template #default="{ row }">
                  <span class="like-count">
                    <el-icon><Star /></el-icon>
                    {{ row.likeCount || 0 }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column
                prop="createTime"
                label="评论时间"
                width="160"
                sortable
              >
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="180"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    type="info"
                    size="small"
                    @click="handleViewCommentDetail(row)"
                  >
                    <el-icon><View /></el-icon>
                    查看详细
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    :loading="row.deleting"
                    @click="handleDeleteComment(row)"
                  >
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-if="commentsTotal > 0"
                :current-page="commentFilter.page"
                :page-size="commentFilter.pageSize"
                :page-sizes="[10, 20, 50]"
                :total="commentsTotal"
                layout="total, sizes, prev, pager, next, jumper"
                background
                @current-change="handleCommentPageChange"
                @size-change="handleCommentSizeChange"
              />
            </div>
            <div
              v-if="comments.length === 0 && !commentsLoading"
              class="empty-state"
            >
              <el-empty description="暂无评论数据">
                <el-button
                  type="primary"
                  @click="loadComments"
                >
                  刷新
                </el-button>
              </el-empty>
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'aiConfig'"
          key="aiConfig"
          class="ai-config-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>AI服务配置</h2>
              <p>配置AI写作服务，支持阿里通义、DeepSeek等多种大模型</p>
            </div>
            <el-button
              type="primary"
              @click="openAddAiConfig"
            >
              <el-icon><Plus /></el-icon>
              添加配置
            </el-button>
          </div>

          <div
            class="table-container animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-table
              v-loading="aiConfigsLoading"
              :data="aiConfigs"
              style="width: 100%"
              class="modern-table"
            >
              <el-table-column
                prop="provider"
                label="服务商"
                width="150"
              >
                <template #default="{ row }">
                  <el-tag type="info">
                    {{ getProviderName(row.provider) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="model"
                label="模型"
                width="180"
              />
              <el-table-column
                prop="apiUrl"
                label="API地址"
                min-width="250"
                show-overflow-tooltip
              />
              <el-table-column
                prop="isDefault"
                label="默认"
                width="80"
              >
                <template #default="{ row }">
                  <el-tag
                    v-if="row.isDefault === 1"
                    type="success"
                    size="small"
                  >
                    默认
                  </el-tag>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column
                prop="status"
                label="状态"
                width="80"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="row.status === 1 ? 'success' : 'danger'"
                    size="small"
                  >
                    {{ row.status === 1 ? '启用' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="createTime"
                label="创建时间"
                width="160"
              >
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="200"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    size="small"
                    @click="editAiConfig(row)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    v-if="row.isDefault !== 1"
                    type="warning"
                    size="small"
                    @click="setAiDefault(row)"
                  >
                    设为默认
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="deleteAiConfig(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <div
            class="ai-config-tip animate-fadeInUp"
            style="animation-delay: 0.2s"
          >
            <el-alert
              type="info"
              :closable="false"
            >
              <template #title>
                <strong>配置说明</strong>
              </template>
              <ul>
                <li>阿里通义千问：需要阿里云百炼API密钥，模型推荐 qwen-turbo（免费额度大）</li>
                <li>DeepSeek：需要 DeepSeek API密钥，模型推荐 deepseek-chat</li>
                <li>硅基流动：提供多种免费模型，注册送额度</li>
                <li>配置完成后，作者在创作小说时即可使用AI扩写功能</li>
              </ul>
            </el-alert>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'newsManage'"
          key="newsManage"
          class="news-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>📢 新闻发布</h2>
              <p>管理平台新闻公告，支持新闻发布、编辑、删除和预览</p>
            </div>
            <el-button
              type="primary"
              @click="openAddNews"
            >
              <el-icon><Plus /></el-icon>
              发布新闻
            </el-button>
          </div>

          <div class="filter-bar animate-fadeInUp">
            <div class="filter-left">
              <el-button
                v-if="selectedNews.length > 0"
                type="danger"
                @click="handleBatchDeleteNews"
              >
                <el-icon><Delete /></el-icon>
                批量删除 ({{ selectedNews.length }})
              </el-button>
              <el-button
                v-if="selectedNews.length > 0"
                type="warning"
                @click="handleBatchUpdateStatus(1)"
              >
                <el-icon><VideoPlay /></el-icon>
                批量上架
              </el-button>
              <el-button
                v-if="selectedNews.length > 0"
                type="info"
                @click="handleBatchUpdateStatus(0)"
              >
                <el-icon><VideoPause /></el-icon>
                批量下架
              </el-button>
              <el-button
                v-if="selectedNews.length > 0"
                type="success"
                @click="handleBatchUpdateCarousel(1)"
              >
                <el-icon><Picture /></el-icon>
                批量设轮播
              </el-button>
              <el-button
                v-if="selectedNews.length > 0"
                type="info"
                @click="handleBatchUpdateCarousel(0)"
              >
                <el-icon><Close /></el-icon>
                批量取消轮播
              </el-button>
              <el-select
                v-model="newsFilter.category"
                placeholder="新闻分类"
                clearable
                style="width: 140px; margin-right: 10px;"
                @change="loadNews(true)"
              >
                <el-option
                  label="平台公告"
                  value="平台公告"
                />
                <el-option
                  label="活动公告"
                  value="活动公告"
                />
                <el-option
                  label="作者福利"
                  value="作者福利"
                />
                <el-option
                  label="其他"
                  value="其他"
                />
              </el-select>
              <el-select
                v-model="newsFilter.status"
                placeholder="发布状态"
                clearable
                style="width: 120px; margin-right: 10px;"
                @change="loadNews(true)"
              >
                <el-option
                  label="已发布"
                  :value="1"
                />
                <el-option
                  label="草稿"
                  :value="2"
                />
                <el-option
                  label="已下架"
                  :value="0"
                />
              </el-select>
              <el-select
                v-model="newsFilter.isCarousel"
                placeholder="轮播状态"
                clearable
                style="width: 120px; margin-right: 10px;"
                @change="loadNews(true)"
              >
                <el-option
                  label="轮播"
                  :value="1"
                />
                <el-option
                  label="非轮播"
                  :value="0"
                />
              </el-select>
              <el-input
                v-model="newsFilter.keyword"
                placeholder="搜索新闻标题"
                clearable
                style="width: 200px;"
                @keyup.enter="loadNews(true)"
                @clear="loadNews(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <el-button
              type="primary"
              @click="loadNews(true)"
            >
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <div
            class="table-container animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-table
              v-loading="newsLoading"
              :data="newsList"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleNewsSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
              />
              <el-table-column
                prop="id"
                label="ID"
                width="80"
              />
              <el-table-column
                label="轮播封面"
                width="120"
              >
                <template #default="{ row }">
                  <el-image
                    v-if="row.coverImage"
                    :src="getFileUrl(row.coverImage)"
                    class="news-cover"
                    fit="cover"
                    style="width: 80px; height: 45px;"
                  />
                  <div
                    v-else
                    class="news-cover-placeholder"
                    style="width: 80px; height: 45px;"
                  >
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                label="新闻标题"
                min-width="200"
              >
                <template #default="{ row }">
                  <div class="news-info">
                    <span class="news-title">{{ row.title }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                prop="isCarousel"
                label="轮播"
                width="80"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="row.isCarousel === 1 ? 'success' : 'info'"
                    size="small"
                  >
                    {{ row.isCarousel === 1 ? '是' : '否' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="carouselOrder"
                label="排序"
                width="80"
              >
                <template #default="{ row }">
                  <span>{{ row.carouselOrder || 99 }}</span>
                </template>
              </el-table-column>
              <el-table-column
                prop="status"
                label="状态"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="row.status === 1 ? 'success' : row.status === 2 ? 'warning' : 'danger'"
                    size="small"
                  >
                    {{ row.status === 1 ? '已发布' : row.status === 2 ? '草稿' : '已下架' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="publishTime"
                label="发布时间"
                width="160"
              >
                <template #default="{ row }">
                  {{ formatTime(row.publishTime) }}
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="280"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    size="small"
                    @click="previewNews(row)"
                  >
                    查看
                  </el-button>
                  <el-button
                    type="warning"
                    size="small"
                    @click="editNews(row)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    v-if="row.status !== 1"
                    type="success"
                    size="small"
                    @click="toggleStatus(row)"
                  >
                    上架
                  </el-button>
                  <el-button
                    v-else
                    type="danger"
                    size="small"
                    @click="toggleStatus(row)"
                  >
                    下架
                  </el-button>
                  <el-button
                    type="info"
                    size="small"
                    @click="deleteNews(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-if="newsTotal > 0"
                :current-page="newsFilter.page"
                :page-size="10"
                :total="newsTotal"
                layout="total, prev, pager, next"
                background
                @current-change="handleNewsPageChange"
              />
            </div>
          </div>
        </div>
        <div
          v-else-if="activeMenu === 'feedbacks'"
          key="feedbacks"
          class="feedbacks-page"
        >
          <div class="page-header animate-fadeIn">
            <div class="page-title-section">
              <h2>反馈管理</h2>
              <p>处理用户提交的反馈信息</p>
            </div>
          </div>

          <div class="filter-bar animate-fadeInUp">
            <div class="filter-left">
              <el-button
                v-if="selectedFeedbacks.length > 0"
                type="danger"
                @click="handleBatchDeleteFeedbacks"
              >
                <el-icon><Delete /></el-icon>
                批量删除 ({{ selectedFeedbacks.length }})
              </el-button>
              <el-select
                v-model="feedbackFilter.type"
                placeholder="反馈类型"
                clearable
                class="filter-select"
                @change="loadFeedbacks(true)"
              >
                <el-option
                  label="小说反馈"
                  value="NOVEL"
                />
                <el-option
                  label="章节反馈"
                  value="CHAPTER"
                />
                <el-option
                  label="评论反馈"
                  value="COMMENT"
                />
                <el-option
                  label="订单反馈"
                  value="ORDER"
                />
              </el-select>
              <el-select
                v-model="feedbackFilter.status"
                placeholder="处理状态"
                clearable
                class="filter-select"
                @change="loadFeedbacks(true)"
              >
                <el-option
                  label="待处理"
                  :value="0"
                />
                <el-option
                  label="处理中"
                  :value="1"
                />
                <el-option
                  label="已处理"
                  :value="2"
                />
                <el-option
                  label="已驳回"
                  :value="3"
                />
              </el-select>
              <el-select
                v-model="feedbackFilter.priority"
                placeholder="优先级"
                clearable
                class="filter-select"
                @change="loadFeedbacks(true)"
              >
                <el-option
                  label="紧急"
                  :value="1"
                />
                <el-option
                  label="普通"
                  :value="2"
                />
                <el-option
                  label="低"
                  :value="3"
                />
              </el-select>
              <el-input
                v-model="feedbackFilter.keyword"
                placeholder="搜索反馈内容"
                clearable
                class="filter-input"
                @keyup.enter="loadFeedbacks(true)"
                @clear="loadFeedbacks(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <el-button
              type="primary"
              @click="loadFeedbacks(true)"
            >
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <div
            class="table-container animate-fadeInUp"
            style="animation-delay: 0.1s"
          >
            <el-table
              v-loading="feedbacksLoading"
              :data="feedbacks"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleFeedbackSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
              />
              <el-table-column
                prop="id"
                label="ID"
                width="80"
              />
              <el-table-column
                label="反馈类型"
                width="120"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getFeedbackTypeTagType(row.type)"
                    size="small"
                  >
                    {{ row.typeDescription }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                label="反馈对象"
                min-width="180"
              >
                <template #default="{ row }">
                  <div class="feedback-target-cell">
                    <span
                      class="target-title"
                      @click="jumpToTarget(row)"
                    >{{ row.targetTitle }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column
                prop="userNickname"
                label="提交用户"
                width="120"
              />
              <el-table-column
                prop="priority"
                label="优先级"
                width="80"
              >
                <template #default="{ row }">
                  <el-tag
                    v-if="row.priority === 1"
                    type="danger"
                    size="small"
                    effect="dark"
                  >
                    紧急
                  </el-tag>
                  <el-tag
                    v-else
                    type="info"
                    size="small"
                  >
                    {{ row.priorityDescription }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="status"
                label="状态"
                width="100"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getFeedbackStatusTagType(row.status)"
                    size="small"
                  >
                    {{ row.statusDescription }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                prop="createdTime"
                label="提交时间"
                width="160"
              >
                <template #default="{ row }">
                  {{ formatTime(row.createdTime) }}
                </template>
              </el-table-column>
              <el-table-column
                label="操作"
                width="200"
                fixed="right"
              >
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    size="small"
                    @click="viewFeedbackDetail(row)"
                  >
                    查看
                  </el-button>
                  <el-button
                    v-if="row.status !== 2 && row.status !== 3"
                    type="success"
                    size="small"
                    @click="openHandleDialog(row)"
                  >
                    处理
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="handleDeleteFeedback(row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="feedbackFilter.page"
                :page-size="20"
                :total="feedbacksTotal"
                layout="total, prev, pager, next"
                @current-change="loadFeedbacks"
              />
            </div>
          </div>
        </div>

        <el-dialog
          v-model="showFeedbackDetail"
          title="反馈详情"
          width="650px"
        >
          <div
            v-if="currentFeedback"
            class="feedback-detail-content"
          >
            <div class="detail-section">
              <h4>基本信息</h4>
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="label">反馈ID：</span>
                  <span class="value">{{ currentFeedback.id }}</span>
                </div>
                <div class="detail-item">
                  <span class="label">反馈类型：</span>
                  <el-tag
                    :type="getFeedbackTypeTagType(currentFeedback.type)"
                    size="small"
                  >
                    {{ currentFeedback.typeDescription }}
                  </el-tag>
                </div>
                <div class="detail-item">
                  <span class="label">优先级：</span>
                  <el-tag
                    v-if="currentFeedback.priority === 1"
                    type="danger"
                    size="small"
                    effect="dark"
                  >
                    紧急
                  </el-tag>
                  <el-tag
                    v-else
                    type="info"
                    size="small"
                  >
                    {{ currentFeedback.priorityDescription }}
                  </el-tag>
                </div>
                <div class="detail-item">
                  <span class="label">状态：</span>
                  <el-tag
                    :type="getFeedbackStatusTagType(currentFeedback.status)"
                    size="small"
                  >
                    {{ currentFeedback.statusDescription }}
                  </el-tag>
                </div>
                <div class="detail-item">
                  <span class="label">提交用户：</span>
                  <span class="value">{{ currentFeedback.userNickname }}</span>
                </div>
                <div class="detail-item">
                  <span class="label">提交时间：</span>
                  <span class="value">{{ formatTime(currentFeedback.createdTime) }}</span>
                </div>
              </div>
            </div>
            <div class="detail-section">
              <h4>反馈对象</h4>
              <div class="target-info">
                <span
                  class="target-title-link"
                  @click="jumpToTarget(currentFeedback)"
                >
                  <el-icon><Link /></el-icon>
                  {{ currentFeedback.targetTitle }}（点击跳转管理页面）
                </span>
              </div>
            </div>
            <div class="detail-section">
              <h4>问题描述</h4>
              <div class="content-box">
                {{ currentFeedback.content }}
              </div>
            </div>
            <div
              v-if="currentFeedback.images"
              class="detail-section"
            >
              <h4>截图凭证</h4>
              <div class="image-list">
                <el-image
                  v-for="(img, idx) in currentFeedback.images.split(',')"
                  :key="idx"
                  :src="getFileUrl(img)"
                  :preview-src-list="currentFeedback.images.split(',').map(i => getFileUrl(i))"
                  fit="cover"
                  class="detail-image"
                />
              </div>
            </div>
            <div
              v-if="currentFeedback.handleResult"
              class="detail-section"
            >
              <h4>处理结果</h4>
              <div class="handle-result-box">
                <div class="result-header">
                  <span>处理人：{{ currentFeedback.handlerName }}</span>
                  <span>处理时间：{{ formatTime(currentFeedback.handleTime) }}</span>
                </div>
                <div class="result-content">
                  {{ currentFeedback.handleResult }}
                </div>
              </div>
            </div>
          </div>
        </el-dialog>

        <el-dialog
          v-model="showHandleFeedbackDialog"
          title="处理反馈"
          width="500px"
        >
          <el-form
            ref="handleFeedbackFormRef"
            :model="handleFeedbackForm"
            label-width="80px"
          >
            <el-form-item label="处理状态">
              <el-select
                v-model="handleFeedbackForm.status"
                placeholder="请选择处理状态"
              >
                <el-option
                  label="处理中"
                  :value="1"
                />
                <el-option
                  label="已处理"
                  :value="2"
                />
                <el-option
                  label="已驳回"
                  :value="3"
                />
              </el-select>
            </el-form-item>
            <el-form-item
              label="处理结果"
              prop="handleResult"
            >
              <el-input
                v-model="handleFeedbackForm.handleResult"
                type="textarea"
                :rows="4"
                placeholder="请输入处理结果说明..."
              />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showHandleFeedbackDialog = false">
              取消
            </el-button>
            <el-button
              type="primary"
              :loading="handleFeedbackLoading"
              @click="submitHandleFeedback"
            >
              确认处理
            </el-button>
          </template>
        </el-dialog>
      </div>
    </main>

    <el-dialog
      v-model="showRoleDialog"
      title="修改用户角色"
      width="420px"
      class="modern-dialog"
    >
      <div class="role-dialog-content">
        <div class="user-preview">
          <el-avatar
            :size="52"
            class="preview-avatar"
          >
            {{ editRoleForm.username?.charAt(0)?.toUpperCase() }}
          </el-avatar>
          <div class="user-detail">
            <span class="username">{{ editRoleForm.username }}</span>
            <span class="current-role">当前角色：{{ getRoleText(editRoleForm.currentRole) }}</span>
          </div>
        </div>
        <el-radio-group
          v-model="editRoleForm.role"
          class="role-radio-group"
        >
          <el-radio
            value="USER"
            class="role-radio"
          >
            <div class="role-option">
              <span class="role-name">普通用户</span>
              <span class="role-desc">可阅读、购买小说</span>
            </div>
          </el-radio>
          <el-radio
            value="AUTHOR"
            class="role-radio"
          >
            <div class="role-option">
              <span class="role-name">作者</span>
              <span class="role-desc">可创作、发布小说</span>
            </div>
          </el-radio>
          <el-radio
            value="ADMIN"
            class="role-radio"
          >
            <div class="role-option">
              <span class="role-name">管理员</span>
              <span class="role-desc">拥有全部权限</span>
            </div>
          </el-radio>
        </el-radio-group>
      </div>
      <template #footer>
        <el-button @click="showRoleDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="roleLoading"
          @click="submitRoleChange"
        >
          确认修改
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showRejectApplyDialog"
      title="拒绝申请"
      width="500px"
      class="modern-dialog"
    >
      <div class="reject-dialog-content">
        <div class="apply-preview">
          <el-avatar
            :size="52"
            class="preview-avatar"
          >
            {{ rejectApplyForm.username?.charAt(0)?.toUpperCase() }}
          </el-avatar>
          <div class="user-detail">
            <span class="username">{{ rejectApplyForm.username }}</span>
            <span class="apply-time">申请时间：{{ formatTime(rejectApplyForm.createTime) }}</span>
          </div>
        </div>
        <el-form
          :model="rejectApplyForm"
          label-position="top"
        >
          <el-form-item
            label="拒绝理由（最多500字）"
            required
          >
            <el-input
              v-model="rejectApplyForm.rejectReason"
              type="textarea"
              :rows="5"
              placeholder="请详细说明拒绝理由，帮助用户了解原因..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showRejectApplyDialog = false">
          取消
        </el-button>
        <el-button
          type="danger"
          :loading="rejectLoading"
          :disabled="!rejectApplyForm.rejectReason || rejectApplyForm.rejectReason.length > 500"
          @click="submitRejectApply"
        >
          确认拒绝
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showApplyDetailDialog"
      title="申请详情"
      width="500px"
      class="modern-dialog"
    >
      <div
        v-if="currentApplyDetail"
        class="apply-detail-content"
      >
        <div class="detail-item">
          <span class="label">申请人：</span>
          <div
            class="value"
            style="display: flex; align-items: center; gap: 8px;"
          >
            <el-avatar
              :size="32"
              :src="getUserAvatar(currentApplyDetail.avatar)"
            />
            <span>{{ currentApplyDetail.username }}</span>
          </div>
        </div>
        <div class="detail-item">
          <span class="label">申请状态：</span>
          <el-tag
            :type="getApplyStatusType(currentApplyDetail.status)"
            size="small"
          >
            {{ currentApplyDetail.statusText }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="label">笔名：</span>
          <span class="value">{{ currentApplyDetail.penName || '未设置' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">邮箱：</span>
          <span class="value">{{ currentApplyDetail.email || '未设置' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">申请时间：</span>
          <span class="value">{{ formatTime(currentApplyDetail.createTime) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">申请理由：</span>
          <p class="reason-content">
            {{ currentApplyDetail.reason || '无' }}
          </p>
        </div>
        <div
          v-if="currentApplyDetail.adminName"
          class="detail-item"
        >
          <span class="label">处理人：</span>
          <span class="value">{{ currentApplyDetail.adminName }}</span>
        </div>
        <div
          v-if="currentApplyDetail.handleTime"
          class="detail-item"
        >
          <span class="label">处理时间：</span>
          <span class="value">{{ formatTime(currentApplyDetail.handleTime) }}</span>
        </div>
        <div
          v-if="currentApplyDetail.status === 2 && currentApplyDetail.rejectReason"
          class="detail-item"
        >
          <span class="label">拒绝理由：</span>
          <p class="reason-content reject">
            {{ currentApplyDetail.rejectReason }}
          </p>
        </div>
      </div>
      <template #footer>
        <template v-if="currentApplyDetail?.status === 0">
          <el-button @click="showApplyDetailDialog = false">
            取消
          </el-button>
          <el-button
            type="danger"
            @click="showRejectDialog(currentApplyDetail); showApplyDetailDialog = false"
          >
            拒绝
          </el-button>
          <el-button
            type="primary"
            @click="handleApproveApply(currentApplyDetail, true)"
          >
            通过
          </el-button>
        </template>
        <template v-else-if="currentApplyDetail?.status === 1">
          <el-button
            type="primary"
            @click="viewAuthorNovels(currentApplyDetail.userId)"
          >
            查看作品列表
          </el-button>
          <el-button @click="showApplyDetailDialog = false">
            关闭
          </el-button>
        </template>
        <el-button
          v-else
          @click="showApplyDetailDialog = false"
        >
          关闭
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showNovelDetailDialog"
      title="小说详情"
      width="600px"
      class="modern-dialog"
    >
      <div
        v-if="currentNovelDetail"
        class="apply-detail-content"
      >
        <div class="novel-detail-header">
          <div class="cover-upload-wrapper">
            <img
              :src="getCoverUrl(currentNovelDetail.cover)"
              class="novel-cover-large"
              @error="handleImageErrorFallback"
            >
            <el-button
              v-if="currentNovelDetail.status === 0"
              size="small"
              class="change-cover-btn"
              @click="showCoverUploadDialog = true"
            >
              <el-icon><Edit /></el-icon>
              更换封面
            </el-button>
          </div>
          <div class="novel-info-large">
            <h3>{{ currentNovelDetail.title }}</h3>
            <p class="author-name">
              作者：{{ currentNovelDetail.authorName }}
            </p>
            <div class="novel-meta">
              <el-tag size="small">
                {{ currentNovelDetail.category }}
              </el-tag>
              <span class="price">{{ currentNovelDetail.price > 0 ? currentNovelDetail.price + '书币' : '免费' }}</span>
            </div>
            <div class="novel-stats">
              <span>阅读量：{{ currentNovelDetail.readCount || 0 }}</span>
            </div>
          </div>
        </div>
        <div class="detail-item">
          <span class="label">审核状态：</span>
          <el-tag
            :type="getStatusType(currentNovelDetail.status)"
            size="small"
          >
            {{ getStatusText(currentNovelDetail.status) }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="label">小说简介：</span>
          <p class="reason-content">
            {{ currentNovelDetail.intro || '暂无简介' }}
          </p>
        </div>
        <div
          v-if="currentNovelDetail.status === 2 && currentNovelDetail.reviewReason"
          class="detail-item"
        >
          <span class="label">审核备注：</span>
          <p class="reason-content">
            {{ currentNovelDetail.reviewReason }}
          </p>
        </div>
        <div class="detail-section">
          <h4>章节列表</h4>
          <div
            v-loading="chaptersLoading"
            class="chapter-list-container"
          >
            <el-table
              :data="novelChapters"
              style="width: 100%"
              size="small"
            >
              <el-table-column
                prop="chapterOrder"
                label="序号"
                width="80"
              />
              <el-table-column
                prop="title"
                label="章节标题"
                min-width="250"
              />
              <el-table-column
                prop="createTime"
                label="发布时间"
                width="180"
              />
              <el-table-column
                prop="status"
                label="状态"
                width="120"
              >
                <template #default="{ row }">
                  <el-tag
                    :type="getStatusType(row.status)"
                    size="small"
                  >
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div
              v-if="novelChapters.length === 0"
              class="empty-chapters"
            >
              暂无章节
            </div>
          </div>
        </div>
        <div
          v-if="currentNovelDetail.status === 0"
          class="reject-section"
        >
          <el-divider />
          <el-form-item label="拒绝理由（审核不通过时必填）">
            <el-input
              v-model="novelRejectReason"
              type="textarea"
              :rows="3"
              placeholder="请输入拒绝理由..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>
      </div>
      <template #footer>
        <template v-if="currentNovelDetail?.status === 0">
          <el-button @click="showNovelDetailDialog = false">
            取消
          </el-button>
          <el-button
            type="danger"
            :loading="novelRejectLoading"
            :disabled="!novelRejectReason"
            @click="submitNovelReject"
          >
            拒绝
          </el-button>
          <el-button
            type="primary"
            @click="reviewNovelPass(currentNovelDetail)"
          >
            通过
          </el-button>
        </template>
        <template v-else-if="currentNovelDetail?.status === 1 || currentNovelDetail?.status === 3">
          <el-button @click="showNovelDetailDialog = false">
            关闭
          </el-button>
          <el-button
            type="success"
            @click="onlineNovel(currentNovelDetail); showNovelDetailDialog = false"
          >
            上架
          </el-button>
        </template>
        <template v-else-if="currentNovelDetail?.status === 4">
          <el-button @click="showNovelDetailDialog = false">
            关闭
          </el-button>
          <el-button
            type="warning"
            @click="offlineNovel(currentNovelDetail); showNovelDetailDialog = false"
          >
            下架
          </el-button>
        </template>
        <el-button
          v-else
          @click="showNovelDetailDialog = false"
        >
          关闭
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showCoverUploadDialog"
      title="更换封面"
      width="400px"
      append-to-body
    >
      <div class="cover-upload-dialog-content">
        <CoverUpload
          v-model="tempCoverUrl"
          placeholder="上传新封面"
          @success="handleCoverUploadSuccess"
        />
      </div>
      <template #footer>
        <el-button @click="cancelCoverUpload">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="coverUploadLoading"
          :disabled="!tempCoverUrl"
          @click="handleUpdateCover"
        >
          确认更换
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showNewsCoverUploadDialog"
      title="上传新闻封面"
      width="400px"
      append-to-body
    >
      <div class="cover-upload-dialog-content">
        <CoverUpload
          v-model="tempNewsCoverUrl"
          placeholder="上传新闻封面"
          :aspect-ratio="4/3"
        />
      </div>
      <template #footer>
        <el-button @click="showNewsCoverUploadDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          @click="confirmNewsCoverUpload"
        >
          确认
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showNewsDialog"
      :title="isEditingNews ? '编辑新闻' : '发布新闻'"
      width="700px"
      class="modern-dialog"
    >
      <el-form
        ref="newsFormRef"
        :model="newsForm"
        label-width="100px"
        :rules="newsFormRules"
      >
        <el-form-item
          label="新闻标题"
          prop="title"
        >
          <el-input
            v-model="newsForm.title"
            placeholder="请输入新闻标题"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item
          label="新闻分类"
          prop="category"
        >
          <el-select
            v-model="newsForm.category"
            placeholder="请选择分类"
            style="width: 100%;"
          >
            <el-option
              label="平台公告"
              value="平台公告"
            />
            <el-option
              label="活动公告"
              value="活动公告"
            />
            <el-option
              label="作者福利"
              value="作者福利"
            />
            <el-option
              label="其他"
              value="其他"
            />
          </el-select>
        </el-form-item>
        <el-form-item
          label="封面图片"
          prop="coverImage"
        >
          <div class="cover-upload-wrapper">
            <img
              v-if="newsForm.coverImage"
              :src="getFileUrl(newsForm.coverImage)"
              class="news-cover-preview"
            >
            <div
              v-else
              class="cover-placeholder"
              @click="openNewsCoverUpload"
            >
              <el-icon><Plus /></el-icon>
              <span>点击上传封面</span>
            </div>
            <el-button
              v-if="newsForm.coverImage"
              type="danger"
              size="small"
              style="margin-left: 10px;"
              @click="newsForm.coverImage = ''"
            >
              删除
            </el-button>
          </div>
        </el-form-item>
        <el-form-item
          label="摘要"
          prop="summary"
        >
          <el-input
            v-model="newsForm.summary"
            type="textarea"
            :rows="2"
            placeholder="请输入新闻摘要"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item
          label="正文内容"
          prop="content"
        >
          <el-input
            v-model="newsForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入新闻正文内容"
          />
        </el-form-item>
        <el-form-item
          label="跳转链接"
          prop="redirectUrl"
        >
          <el-input
            v-model="newsForm.redirectUrl"
            placeholder="请输入跳转链接（可选，优先级高于新闻详情页）"
          />
        </el-form-item>
        <el-form-item
          label="排序序号"
          prop="carouselOrder"
        >
          <el-input-number
            v-model="newsForm.carouselOrder"
            :min="0"
            :max="999"
            :step="1"
            placeholder="数字越小越靠前"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item
          label="发布时间"
          prop="publishTime"
        >
          <el-date-picker
            v-model="newsForm.publishTime"
            type="datetime"
            placeholder="选择发布时间"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="轮播展示">
          <el-switch
            v-model="newsForm.isCarousel"
            :active-value="1"
            :inactive-value="0"
          />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">开启后将在前台首页轮播展示</span>
        </el-form-item>
        <el-form-item label="发布状态">
          <el-radio-group v-model="newsForm.status">
            <el-radio :value="2">
              草稿
            </el-radio>
            <el-radio :value="1">
              发布
            </el-radio>
            <el-radio :value="0">
              隐藏
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNewsDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="newsSaveLoading"
          @click="submitNews"
        >
          {{ isEditingNews ? '保存修改' : '确认发布' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showNewsPreview"
      title="新闻预览"
      width="600px"
      class="modern-dialog"
      destroy-on-close
    >
      <div
        v-if="currentPreviewNews"
        class="news-preview-content"
      >
        <div class="preview-header">
          <el-image
            v-if="currentPreviewNews.coverImage"
            :src="getFileUrl(currentPreviewNews.coverImage)"
            class="preview-cover"
            fit="cover"
          />
          <div class="preview-meta">
            <h1 class="preview-title">
              {{ currentPreviewNews.title }}
            </h1>
            <div class="preview-info">
              <el-tag size="small">
                {{ currentPreviewNews.category || '未分类' }}
              </el-tag>
              <span class="preview-time">{{ formatTime(currentPreviewNews.publishTime) }}</span>
              <span class="preview-views">浏览 {{ currentPreviewNews.viewCount || 0 }} 次</span>
            </div>
          </div>
        </div>
        <div
          v-if="currentPreviewNews.summary"
          class="preview-summary"
        >
          <strong>摘要：</strong>{{ currentPreviewNews.summary }}
        </div>
        <el-divider />
        <div class="preview-body">
          <p style="white-space: pre-wrap;">
            {{ currentPreviewNews.content }}
          </p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showNewsPreview = false">
          关闭
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showChapterDetailDialog"
      title="章节详情"
      width="700px"
      class="modern-dialog"
    >
      <div
        v-if="currentChapterDetail"
        class="apply-detail-content"
      >
        <el-alert
          title="审核操作提示"
          type="info"
          :closable="false"
          show-icon
          class="chapter-audit-tip"
        >
          <template #default>
            <div>• 点击「通过」后，该章节将立即发布，用户可阅读</div>
            <div>• 点击「拒绝」需填写拒绝理由，作者可修改后重新提交</div>
          </template>
        </el-alert>
        <el-divider />
        <div class="detail-item">
          <span class="label">所属小说：</span>
          <span class="value">{{ currentChapterDetail.novelTitle }}</span>
        </div>
        <div class="detail-item">
          <span class="label">作者笔名：</span>
          <span class="value">{{ currentChapterDetail.penName || currentChapterDetail.authorName || '未知' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">章节标题：</span>
          <span class="value">{{ currentChapterDetail.title }}</span>
        </div>
        <div class="detail-item">
          <span class="label">章节序号：</span>
          <span class="value">第{{ currentChapterDetail.chapterOrder }}章</span>
        </div>
        <div class="detail-item">
          <span class="label">提交时间：</span>
          <span class="value">{{ formatTime(currentChapterDetail.createTime) }}</span>
        </div>
        <el-divider />
        <div class="detail-item">
          <span class="label">章节内容：</span>
          <div class="chapter-content-preview">
            {{ currentChapterDetail.content || '暂无内容' }}
          </div>
        </div>
        <div class="reject-section">
          <el-divider />
          <el-form-item label="拒绝理由（审核不通过时必填）">
            <el-input
              v-model="rejectChapterForm.reason"
              type="textarea"
              :rows="3"
              placeholder="请输入拒绝理由..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>
      </div>
      <template #footer>
        <el-button @click="showChapterDetailDialog = false">
          取消
        </el-button>
        <el-button
          type="danger"
          :loading="rejectChapterLoading"
          :disabled="!rejectChapterForm.reason"
          @click="submitRejectChapter"
        >
          拒绝
        </el-button>
        <el-button
          type="primary"
          @click="reviewChapterPass(currentChapterDetail)"
        >
          通过
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showRefundDialogModal"
      title="订单退款"
      width="450px"
      class="modern-dialog"
    >
      <div
        v-if="currentRefundOrder"
        class="refund-dialog-content"
      >
        <div class="refund-order-info">
          <div class="info-row">
            <span class="label">订单编号：</span>
            <span class="value">{{ currentRefundOrder.id }}</span>
          </div>
          <div class="info-row">
            <span class="label">用户：</span>
            <span class="value">{{ currentRefundOrder.username }}</span>
          </div>
          <div class="info-row">
            <span class="label">小说：</span>
            <span class="value">{{ currentRefundOrder.novelTitle }}</span>
          </div>
          <div class="info-row">
            <span class="label">退款金额：</span>
            <span class="value amount">¥{{ currentRefundOrder.amount }}</span>
          </div>
        </div>
        <el-divider />
        <div class="refund-reason-section">
          <p class="warning-text">
            退款操作将把金额返还给用户，请谨慎操作！
          </p>
          <el-form
            :model="{}"
            label-position="top"
          >
            <el-form-item
              label="退款原因"
              required
            >
              <el-select
                v-model="refundReason"
                placeholder="请选择退款原因"
                style="width: 100%"
              >
                <el-option
                  label="重复购买"
                  value="重复购买"
                />
                <el-option
                  label="误购买"
                  value="误购买"
                />
                <el-option
                  label="小说内容问题"
                  value="小说内容问题"
                />
                <el-option
                  label="其他"
                  value="其他"
                />
              </el-select>
            </el-form-item>
            <el-form-item
              v-if="refundReason === '其他'"
              label="详细说明"
            >
              <el-input
                v-model="refundReason"
                type="textarea"
                :rows="3"
                placeholder="请详细说明退款原因..."
                maxlength="200"
              />
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button @click="showRefundDialogModal = false">
          取消
        </el-button>
        <el-button
          type="danger"
          :loading="refundLoading"
          @click="submitRefund"
        >
          确认退款
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showRechargeDetailDialog"
      title="充值详情"
      width="500px"
      class="modern-dialog"
    >
      <div
        v-if="currentRechargeDetail"
        class="refund-dialog-content"
      >
        <div class="refund-order-info">
          <div class="info-row">
            <span class="label">订单ID：</span>
            <span class="value">{{ currentRechargeDetail.id }}</span>
          </div>
          <div class="info-row">
            <span class="label">用户ID：</span>
            <span class="value">{{ currentRechargeDetail.userId }}</span>
          </div>
          <div class="info-row">
            <span class="label">用户名：</span>
            <span class="value">{{ currentRechargeDetail.username || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="label">订单号：</span>
            <span class="value">{{ currentRechargeDetail.orderNo }}</span>
          </div>
          <div class="info-row">
            <span class="label">充值金额：</span>
            <span class="value amount">¥{{ currentRechargeDetail.amount }}</span>
          </div>
          <div class="info-row">
            <span class="label">赠送金额：</span>
            <span class="value">{{ currentRechargeDetail.bonus ? '+' + currentRechargeDetail.bonus : '-' }}</span>
          </div>
          <div class="info-row">
            <span class="label">订单状态：</span>
            <el-tag
              :type="getRechargeStatusType(currentRechargeDetail.status)"
              size="small"
            >
              {{ currentRechargeDetail.status === 1 ? '已完成' : currentRechargeDetail.status === 0 ? '待处理' : '已取消' }}
            </el-tag>
          </div>
          <div class="info-row">
            <span class="label">充值时间：</span>
            <span class="value">{{ formatTime(currentRechargeDetail.createTime) }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showRechargeDetailDialog = false">
          关闭
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showAiConfigDialog"
      title="AI服务配置"
      width="600px"
      class="modern-dialog"
    >
      <el-form
        :model="aiConfigForm"
        label-position="top"
        class="ai-config-form"
      >
        <el-form-item label="服务提供商">
          <el-select
            v-model="aiConfigForm.provider"
            placeholder="请选择AI服务提供商"
            style="width: 100%"
          >
            <el-option
              label="阿里通义千问 (Qwen)"
              value="qwen"
            />
            <el-option
              label="DeepSeek"
              value="deepseek"
            />
            <el-option
              label="OpenAI"
              value="openai"
            />
            <el-option
              label="硅基流动 (SiliconFlow)"
              value="siliconflow"
            />
            <el-option
              label="智谱 GLM"
              value="zhipu"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="API密钥">
          <el-input
            v-model="aiConfigForm.apiKey"
            :placeholder="editingAiConfig ? '不修改请留空，将保留原密钥' : '请输入API密钥'"
            show-password
          />
          <div
            v-if="editingAiConfig"
            class="form-tip"
          >
            留空则保留原密钥，仅在需要更换时填写
          </div>
        </el-form-item>
        <el-form-item label="API地址（可选）">
          <el-input
            v-model="aiConfigForm.apiUrl"
            placeholder="留空则使用默认值"
          />
          <div class="form-tip">
            如使用代理或特殊接口，可在此处填写完整API地址
          </div>
        </el-form-item>
        <el-form-item label="模型名称">
          <el-input
            v-model="aiConfigForm.model"
            placeholder="如 qwen-turbo、gpt-3.5-turbo"
          />
          <div class="form-tip">
            不同提供商的默认模型：通义qwen-turbo、DeepSeek deepseek-chat、OpenAI gpt-3.5-turbo
          </div>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="aiConfigForm.isDefault">
            设为默认配置
          </el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAiConfigDialog = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="aiConfigLoading"
          @click="submitAiConfig"
        >
          保存配置
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showCommentDetailDialog"
      title="评论详情"
      width="600px"
      class="modern-dialog"
    >
      <div
        v-if="currentCommentDetail"
        class="apply-detail-content"
      >
        <div class="detail-item">
          <span class="label">关联小说：</span>
          <span class="value">{{ currentCommentDetail.novelTitle || '未知小说' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">小说ID：</span>
          <span class="value">{{ currentCommentDetail.novelId }}</span>
        </div>
        <div class="detail-item">
          <span class="label">用户名：</span>
          <span class="value">{{ currentCommentDetail.username || '未知用户' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">用户ID：</span>
          <span class="value">{{ currentCommentDetail.userId }}</span>
        </div>
        <div class="detail-item">
          <span class="label">点赞数：</span>
          <span class="value">{{ currentCommentDetail.likeCount || 0 }}</span>
        </div>
        <div class="detail-item">
          <span class="label">评论时间：</span>
          <span class="value">{{ formatTime(currentCommentDetail.createTime) }}</span>
        </div>
        <el-divider />
        <div class="detail-item">
          <span class="label">评论内容：</span>
          <div class="chapter-content-preview">
            {{ currentCommentDetail.content || '暂无内容' }}
          </div>
        </div>
        <div
          v-if="currentCommentDetail.isReply && currentCommentDetail.parentContent"
          class="detail-item"
        >
          <span class="label">原评论：</span>
          <div class="chapter-content-preview parent-comment">
            {{ currentCommentDetail.parentContent }}
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showCommentDetailDialog = false">
          关闭
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, reactive, nextTick, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, Notebook, Clock, Coin, Document, ShoppingCart, Monitor,
  Search, SwitchButton, Expand, Fold, Menu, Bell, HomeFilled,
  Top, Minus, ArrowRight, Operation, EditPen, Loading, Delete, Setting, TrendCharts, Download,
  Warning, ChatDotRound, Plus, View, Edit, Position, UserFilled, DocumentChecked, Promotion,
  RefreshRight, DocumentAdd, CircleCheck, Bottom, PieChart, SuccessFilled, Star,
  VideoPlay, VideoPause, Picture, Close, Link, Tickets, Service, Message
} from '@element-plus/icons-vue'
import * as echarts from 'echarts/core'
import { BarChart, LineChart, PieChart as PieChartType } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([
  BarChart, LineChart, PieChartType,
  TitleComponent, TooltipComponent, LegendComponent, GridComponent,
  CanvasRenderer
])
import request, { getFileUrl } from '@/utils/request'
import { API } from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { useMenuStore } from '@/stores/menu'
import AppLogo from '@/components/AppLogo.vue'
import CoverUpload from '@/components/CoverUpload.vue'
import UserManagement from '@/views/UserManagement.vue'
import { onAvatarUpdate } from '@/utils/eventBus'

const router = useRouter()
const userStore = useUserStore()
const menuStore = useMenuStore()

const showSuccess = (msg) => ElMessage.success({ message: msg, duration: 5000, showClose: false })
const showError = (msg) => ElMessage.error({ message: msg, duration: 0, showClose: true })
const showWarning = (msg) => ElMessage.warning({ message: msg, duration: 3000, showClose: true })

const sidebarCollapsed = ref(false)
const mobileMenuOpen = ref(false)
const expandedMenus = ref(['novelManage', 'userManage'])
const activeMenu = ref('dashboard')
const avatarLoading = ref(false)
const avatarError = ref(false)
const userAvatarLoading = reactive({})
const userAvatarError = reactive({})
let unsubscribe = null

const getMenuKey = (key) => {
  const keyMap = {
    novelReview: 'novelAudit',
    chapterReview: 'chapterAudit',
    commentManage: 'commentManage',
    authorApplies: 'authorApply',
    orders: 'orderManage',
    feedbacks: 'feedbackManage'
  }
  return keyMap[key] || key
}

const selectedNovels = ref([])

const aiMessages = ref([])
const aiInput = ref('')
const aiLoading = ref(false)
const aiMessagesRef = ref(null)

const trendChartRef = ref(null)
const incomeChartRef = ref(null)
const hotNovelChartRef = ref(null)
const purchaseRankChartRef = ref(null)
// 新增图表ref
const userTrendChartRef = ref(null)
const categoryPieChartRef = ref(null)
const incomeBarChartRef = ref(null)
const auditStatusChartRef = ref(null)
let trendChart = null
let incomeChart = null
let hotNovelChart = null
let purchaseRankChart = null
// 新增图表实例
let userTrendChart = null
let categoryPieChart = null
let incomeBarChart = null
let auditStatusChart = null

// 数据看板增强功能 - 实时刷新控制
const dashboardLoading = ref(false)
const autoRefresh = ref(false)
const lastUpdateTime = ref('')
let refreshTimer = null

// 图表数据
const chartsLoading = ref(false)
const userTrendRange = ref('7')
const userTrendData = ref([])
const categoryData = ref([])
const incomeData = ref([])
const auditStatusData = ref([])

// 快捷面板数据
const recentUsers = ref([])

const menuItems = reactive([
  { key: 'dashboard', label: '仪表盘', icon: HomeFilled, badge: null },
  {
    key: 'novelManage',
    label: '小说管理',
    icon: Notebook,
    badge: null,
    children: [
      { key: 'novelReview', label: '小说审核', icon: DocumentChecked, badge: null },
      { key: 'chapterReview', label: '章节审核', icon: Document, badge: null },
      { key: 'commentManage', label: '评论审核', icon: ChatDotRound, badge: null }
    ]
  },
  {
    key: 'userManage',
    label: '用户管理',
    icon: User,
    badge: null,
    children: [
      { key: 'userInfo', label: '用户信息', icon: UserFilled, badge: null },
      { key: 'authorApplies', label: '作者申请', icon: Tickets, badge: null },
      { key: 'orders', label: '消费订单', icon: ShoppingCart, badge: null },
      { key: 'recharges', label: '充值订单', icon: Coin, badge: null }
    ]
  },
  {
    key: 'platformManage',
    label: '系统管理',
    icon: Setting,
    badge: null,
    children: [
      { key: 'newsManage', label: '新闻管理', icon: Promotion, badge: null },
      { key: 'aiConfig', label: 'AI客服配置', icon: Service, badge: null },
      { key: 'feedbacks', label: '反馈管理', icon: Message, badge: null }
    ]
  }
])

const currentPageTitle = computed(() => {
  for (const item of menuItems) {
    if (item.children) {
      const child = item.children.find(c => c.key === activeMenu.value)
      if (child) return child.label
    }
    if (item.key === activeMenu.value) return item.label
  }
  return '仪表盘'
})

const currentDate = ref('')
const currentTime = ref('')

const showNotifications = ref(false)
const notifications = ref([])
const unreadCount = ref(0)
const notificationsLoading = ref(false)
let unreadLastFetchTime = 0
const CACHE_DURATION = 30000

const updateDateTime = () => {
  const now = new Date()
  currentDate.value = now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

const stats = ref({
  totalUsers: 0, authorCount: 0, todayNewUsers: 0,
  totalNovels: 0, onlineNovels: 0, pendingNovels: 0,
  pendingChaptersCount: 0, pendingAuthorAppliesCount: 0,
  pendingCommentsCount: 0, pendingFeedbacksCount: 0,
  totalRecharge: 0, totalPurchase: 0, platformIncome: 0, authorIncome: 0, todayRecharge: 0,
  // 新增字段
  todayNewNovels: 0, todayIncome: 0, totalIncome: 0,
  userGrowthRate: 0, incomeGrowthRate: 0,
  pendingTotal: 0
})
const animatedStats = ref({
  totalUsers: 0, authorCount: 0, todayNewUsers: 0,
  totalNovels: 0, onlineNovels: 0, pendingNovels: 0,
  pendingChaptersCount: 0, pendingAuthorAppliesCount: 0,
  pendingCommentsCount: 0, pendingFeedbacksCount: 0,
  totalRecharge: 0, totalPurchase: 0, platformIncome: 0, authorIncome: 0, todayRecharge: 0,
  // 新增字段
  todayNewNovels: 0, todayIncome: 0, totalIncome: 0,
  pendingTotal: 0
})
const recentOrders = ref([])
const hotNovels = ref([])
const purchaseRanking = ref([])
const hotNovelTimeRange = ref('7')
const purchaseTimeRange = ref('7')
const hotNovelLoading = ref(false)
const purchaseRankLoading = ref(false)

const novels = ref([])
const novelsTotal = ref(0)
const novelsLoading = ref(false)
const novelFilter = ref({ page: 1, status: null, category: null, keyword: '' })

const users = ref([])
const selectedUsers = ref([])
const usersTotal = ref(0)
const usersLoading = ref(false)
const userFilter = ref({ page: 1, role: null, keyword: '' })

const orders = ref([])
const selectedOrders = ref([])
const ordersTotal = ref(0)
const ordersLoading = ref(false)
const orderFilter = ref({ page: 1, keyword: '', status: null })

const comments = ref([])
const selectedComments = ref([])
const commentsTotal = ref(0)
const commentsLoading = ref(false)
const batchDeleteLoading = ref(false)
const commentFilter = ref({ page: 1, keyword: '', sortOrder: 'desc', pageSize: 10, status: 0 })
const commentSearchHistory = ref([])
const showCommentDetailDialog = ref(false)
const currentCommentDetail = ref(null)
const commentDetailLoading = ref(false)
const showRefundDialogModal = ref(false)
const currentRefundOrder = ref(null)
const refundReason = ref('')
const refundLoading = ref(false)

const pendingChapters = ref([])
const selectedChapters = ref([])
const chaptersTotal = ref(0)
const chaptersLoading = ref(false)
const chapterFilter = ref({ page: 1, keyword: '', status: null })
const currentChapterDetail = ref(null)
const showChapterDetailDialog = ref(false)
const rejectChapterForm = ref({ reason: '' })
const rejectChapterLoading = ref(false)

const authorApplies = ref([])
const selectedAuthorApplies = ref([])
const appliesTotal = ref(0)
const appliesLoading = ref(false)
const applyFilter = ref({ page: 1, status: null, keyword: '' })

const showRejectApplyDialog = ref(false)
const rejectLoading = ref(false)
const rejectApplyForm = ref({ id: null, username: '', createTime: null, rejectReason: '' })

const recharges = ref([])
const rechargesTotal = ref(0)
const rechargesLoading = ref(false)
const exportLoading = ref(false)
const rechargeFilter = ref({ page: 1, keyword: '', status: null, sortBy: 'createTime', sortOrder: 'desc', pageSize: 10 })
const rechargeStats = ref({ totalAmount: 0, completedCount: 0, pendingCount: 0 })
const showRechargeDetailDialog = ref(false)
const currentRechargeDetail = ref(null)

const showApplyDetailDialog = ref(false)
const currentApplyDetail = ref(null)

const showNovelDetailDialog = ref(false)
const currentNovelDetail = ref(null)
const novelRejectReason = ref('')
const novelRejectLoading = ref(false)
const novelChapters = ref([])
const showCoverUploadDialog = ref(false)
const tempCoverUrl = ref('')
const coverUploadLoading = ref(false)

const showNewsCoverUploadDialog = ref(false)
const tempNewsCoverUrl = ref('')

const showRoleDialog = ref(false)
const roleLoading = ref(false)
const editRoleForm = ref({ userId: null, username: '', currentRole: 'USER', role: 'USER' })

const aiConfigs = ref([])
const aiConfigsLoading = ref(false)
const showAiConfigDialog = ref(false)
const aiConfigForm = ref({ id: null, provider: '', apiKey: '', apiUrl: '', model: '', isDefault: false })
const aiConfigLoading = ref(false)
const editingAiConfig = ref(false)

const feedbacks = ref([])
const feedbacksLoading = ref(false)
const feedbacksTotal = ref(0)
const selectedFeedbacks = ref([])
const feedbackFilter = ref({ page: 1, type: '', status: null, priority: null, keyword: '' })
const showFeedbackDetail = ref(false)
const currentFeedback = ref(null)
const showHandleFeedbackDialog = ref(false)
const handleFeedbackForm = ref({ status: null, handleResult: '' })
const handleFeedbackFormRef = ref(null)
const handleFeedbackLoading = ref(false)

const newsList = ref([])
const newsTotal = ref(0)
const newsLoading = ref(false)
const selectedNews = ref([])
const newsFilter = ref({ page: 1, category: null, status: null, isCarousel: null, keyword: '' })
const showNewsDialog = ref(false)
const isEditingNews = ref(false)
const newsFormRef = ref(null)
const newsForm = ref({
  id: null,
  title: '',
  content: '',
  summary: '',
  coverImage: '',
  category: '',
  publishTime: null,
  viewCount: 0,
  status: 1,
  isCarousel: 0,
  carouselOrder: 99,
  redirectUrl: ''
})
const newsFormRules = {
  title: [{ required: true, message: '请输入新闻标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择新闻分类', trigger: 'change' }],
  coverImage: [{ required: true, message: '请上传封面图片', trigger: 'change' }],
  carouselOrder: [{ required: true, message: '请输入排序序号', trigger: 'blur' }]
}
const newsSaveLoading = ref(false)
const showNewsPreview = ref(false)
const currentPreviewNews = ref(null)

const loadNews = async (reset = false) => {
  if (reset) newsFilter.value.page = 1
  newsLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.adminNews.list.path,
      params: {
        page: newsFilter.value.page,
        size: 10,
        category: newsFilter.value.category || null,
        status: newsFilter.value.status,
        isCarousel: newsFilter.value.isCarousel,
        keyword: newsFilter.value.keyword || null
      }
    })
    if (res.code === 200) {
      newsList.value = res.data.records || []
      newsTotal.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error(error.message || '加载新闻列表失败')
  } finally {
    newsLoading.value = false
  }
}

const handleNewsSelectionChange = (selection) => {
  selectedNews.value = selection
}

const handleNewsPageChange = (page) => {
  newsFilter.value.page = page
  loadNews()
}

const openAddNews = () => {
  isEditingNews.value = false
  newsForm.value = {
    id: null,
    title: '',
    content: '',
    summary: '',
    coverImage: '',
    category: '',
    publishTime: null,
    viewCount: 0,
    status: 1,
    isCarousel: 0,
    carouselOrder: 99,
    redirectUrl: ''
  }
  showNewsDialog.value = true
}

const openNewsCoverUpload = () => {
  tempNewsCoverUrl.value = newsForm.value.coverImage || ''
  showNewsCoverUploadDialog.value = true
}

const confirmNewsCoverUpload = () => {
  newsForm.value.coverImage = tempNewsCoverUrl.value
  showNewsCoverUploadDialog.value = false
}

const editNews = (row) => {
  isEditingNews.value = true
  newsForm.value = {
    id: row.id,
    title: row.title,
    content: row.content,
    summary: row.summary,
    coverImage: row.coverImage,
    category: row.category,
    publishTime: row.publishTime,
    viewCount: row.viewCount,
    status: row.status,
    isCarousel: row.isCarousel,
    carouselOrder: row.carouselOrder || 99,
    redirectUrl: row.redirectUrl || ''
  }
  showNewsDialog.value = true
}

const previewNews = (row) => {
  currentPreviewNews.value = row
  showNewsPreview.value = true
}

const submitNews = async () => {
  try {
    await newsFormRef.value.validate()
  } catch (e) {
    return
  }
  newsSaveLoading.value = true
  try {
    const url = isEditingNews.value ? API.adminNews.update(newsForm.value.id).path : API.adminNews.create.path
    const method = isEditingNews.value ? 'PUT' : 'POST'
    const res = await request({
      method,
      url,
      data: newsForm.value
    })
    if (res.code === 200) {
      ElMessage.success(isEditingNews.value ? '新闻更新成功' : '新闻发布成功')
      showNewsDialog.value = false
      loadNews()
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    newsSaveLoading.value = false
  }
}

const handleDeleteNews = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条新闻吗？', '删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      method: 'DELETE',
      url: API.adminNews.delete(row.id).path
    })
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadNews()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const deleteNews = handleDeleteNews;

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1;
  try {
    await ElMessageBox.confirm(`确定要${newStatus === 1 ? '上架' : '下架'}这条新闻吗？`, '操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      method: 'PUT',
      url: API.adminNews.updateStatus(row.id).path,
      params: { status: newStatus }
    })
    if (res.code === 200) {
      ElMessage.success(newStatus === 1 ? '上架成功' : '下架成功')
      loadNews()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleBatchDeleteNews = async () => {
  if (selectedNews.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedNews.value.length} 条新闻吗？`, '批量删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      method: 'POST',
      url: API.adminNews.batchDelete.path,
      data: selectedNews.value.map(item => item.id)
    })
    if (res.code === 200) {
      ElMessage.success('批量删除成功')
      loadNews()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '批量删除失败')
    }
  }
}

const handleBatchUpdateStatus = async (status) => {
  if (selectedNews.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定要将选中的 ${selectedNews.value.length} 条新闻${status === 1 ? '上架' : '下架'}吗？`, '批量操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      method: 'POST',
      url: API.adminNews.batchUpdateStatus.path,
      params: { status },
      data: selectedNews.value.map(item => item.id)
    })
    if (res.code === 200) {
      ElMessage.success(status === 1 ? '批量上架成功' : '批量下架成功')
      loadNews()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '批量操作失败')
    }
  }
}

const handleBatchUpdateCarousel = async (isCarousel) => {
  if (selectedNews.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定要将选中的 ${selectedNews.value.length} 条新闻${isCarousel === 1 ? '设为轮播' : '取消轮播'}吗？`, '批量操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await request({
      method: 'POST',
      url: API.adminNews.batchUpdateCarousel.path,
      params: { isCarousel },
      data: selectedNews.value.map(item => item.id)
    })
    if (res.code === 200) {
      ElMessage.success(isCarousel === 1 ? '批量设为轮播成功' : '批量取消轮播成功')
      loadNews()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '批量操作失败')
    }
  }
}

const getFeedbackTypeTagType = (type) => {
  const map = { NOVEL: 'danger', CHAPTER: 'warning', COMMENT: 'info', ORDER: 'success' }
  return map[type] || 'info'
}

const getFeedbackStatusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const loadFeedbacks = async (reset = false) => {
  if (reset) feedbackFilter.value.page = 1
  feedbacksLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.admin.feedbacks.path,
      params: {
        page: feedbackFilter.value.page,
        size: 20,
        type: feedbackFilter.value.type || null,
        status: feedbackFilter.value.status,
        priority: feedbackFilter.value.priority,
        keyword: feedbackFilter.value.keyword || null
      }
    })
    if (res.code === 200) {
      feedbacks.value = res.data.records || []
      feedbacksTotal.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error(error.message || '加载反馈列表失败')
  } finally {
    feedbacksLoading.value = false
  }
}

const handleFeedbackSelectionChange = (selection) => {
  selectedFeedbacks.value = selection
}

const viewFeedbackDetail = (row) => {
  currentFeedback.value = row
  showFeedbackDetail.value = true
}

const openHandleDialog = (row) => {
  currentFeedback.value = row
  handleFeedbackForm.value = { status: 1, handleResult: '' }
  showHandleFeedbackDialog.value = true
}

const submitHandleFeedback = async () => {
  if (!handleFeedbackForm.value.status) {
    ElMessage.warning('请选择处理状态')
    return
  }
  handleFeedbackLoading.value = true
  try {
    await request({
      method: 'POST',
      url: API.admin.handleFeedback(currentFeedback.value.id).path,
      data: {
        status: handleFeedbackForm.value.status,
        handleResult: handleFeedbackForm.value.handleResult
      }
    })
    ElMessage.success('处理成功')
    showHandleFeedbackDialog.value = false
    loadFeedbacks()
  } catch (error) {
    ElMessage.error(error.message || '处理失败')
  } finally {
    handleFeedbackLoading.value = false
  }
}

const handleDeleteFeedback = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条反馈吗？', '提示', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.deleteFeedback(row.id).path
    })
    ElMessage.success('删除成功')
    loadFeedbacks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleBatchDeleteFeedbacks = async () => {
  if (selectedFeedbacks.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedFeedbacks.value.length} 条反馈吗？`, '提示', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.batchDeleteFeedbacks.path,
      data: selectedFeedbacks.value.map(f => f.id)
    })
    ElMessage.success('批量删除成功')
    selectedFeedbacks.value = []
    loadFeedbacks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '批量删除失败')
    }
  }
}

const jumpToTarget = (feedback) => {
  showFeedbackDetail.value = false
  if (feedback.type === 'NOVEL') {
    activeMenu.value = 'novelReview'
  } else if (feedback.type === 'CHAPTER') {
    activeMenu.value = 'chapterReview'
  } else if (feedback.type === 'COMMENT') {
    activeMenu.value = 'commentManage'
  } else if (feedback.type === 'ORDER') {
    activeMenu.value = 'orders'
  }
}

const animateValue = (target, key, end, duration = 1000) => {
  const start = target.value[key]
  const range = end - start
  const startTime = performance.now()
  const animate = (currentTime) => {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const easeProgress = 1 - Math.pow(1 - progress, 3)
    target.value[key] = Math.floor(start + range * easeProgress)
    if (progress < 1) requestAnimationFrame(animate)
  }
  requestAnimationFrame(animate)
}

const loadStats = async () => {
  dashboardLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.admin.stats.path
    })
    stats.value = {
      totalUsers: res.data.totalUsers || 0,
      authorCount: res.data.authorCount || 0,
      todayNewUsers: res.data.todayNewUsers || 0,
      totalNovels: res.data.totalNovels || 0,
      onlineNovels: res.data.onlineNovels || 0,
      pendingNovels: res.data.pendingNovels || 0,
      pendingChaptersCount: res.data.pendingChaptersCount || 0,
      pendingAuthorAppliesCount: res.data.pendingAuthorAppliesCount || 0,
      pendingCommentsCount: res.data.pendingCommentsCount || 0,
      pendingFeedbacksCount: res.data.pendingFeedbacksCount || 0,
      totalRecharge: res.data.totalRecharge || 0,
      totalPurchase: res.data.totalPurchase || 0,
      platformIncome: res.data.platformIncome || 0,
      authorIncome: res.data.authorIncome || 0,
      todayRecharge: res.data.todayRecharge || 0,
      // 新增字段
      todayNewNovels: res.data.todayNewNovels || 0,
      todayIncome: res.data.todayIncome || res.data.todayRecharge || 0,
      totalIncome: res.data.totalIncome || res.data.totalRecharge || 0,
      userGrowthRate: res.data.userGrowthRate || 0,
      incomeGrowthRate: res.data.incomeGrowthRate || 0,
      pendingTotal: (res.data.pendingNovels || 0) + (res.data.pendingChaptersCount || 0) +
                     (res.data.pendingCommentsCount || 0) + (res.data.pendingAuthorAppliesCount || 0)
    }
    animateValue(animatedStats, 'totalUsers', res.data.totalUsers || 0)
    animateValue(animatedStats, 'authorCount', res.data.authorCount || 0)
    animateValue(animatedStats, 'todayNewUsers', res.data.todayNewUsers || 0)
    animateValue(animatedStats, 'totalNovels', res.data.totalNovels || 0)
    animateValue(animatedStats, 'onlineNovels', res.data.onlineNovels || 0)
    animateValue(animatedStats, 'pendingNovels', res.data.pendingNovels || 0)
    animateValue(animatedStats, 'pendingChaptersCount', res.data.pendingChaptersCount || 0)
    animateValue(animatedStats, 'pendingAuthorAppliesCount', res.data.pendingAuthorAppliesCount || 0)
    animateValue(animatedStats, 'totalRecharge', res.data.totalRecharge || 0)
    animateValue(animatedStats, 'totalPurchase', res.data.totalPurchase || 0)
    animateValue(animatedStats, 'platformIncome', res.data.platformIncome || 0)
    animateValue(animatedStats, 'authorIncome', res.data.authorIncome || 0)
    animateValue(animatedStats, 'todayRecharge', res.data.todayRecharge || 0)
    // 新增字段动画
    animateValue(animatedStats, 'todayNewNovels', res.data.todayNewNovels || 0)
    animateValue(animatedStats, 'todayIncome', res.data.todayIncome || res.data.todayRecharge || 0)
    animateValue(animatedStats, 'totalIncome', res.data.totalIncome || res.data.totalRecharge || 0)
    animateValue(animatedStats, 'pendingTotal', stats.value.pendingTotal)

    recentOrders.value = res.data.recentOrders || []
    recentUsers.value = res.data.recentUsers || []

    menuStore.unreadCount.novelAudit = res.data.pendingNovels || 0
    menuStore.unreadCount.chapterAudit = res.data.pendingChaptersCount || 0
    menuStore.unreadCount.commentManage = res.data.pendingCommentsCount || 0
    menuStore.unreadCount.authorApply = res.data.pendingAuthorAppliesCount || 0
    menuStore.unreadCount.feedbackManage = res.data.pendingFeedbacksCount || 0

    // 更新最后刷新时间
    lastUpdateTime.value = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })

    // 加载图表数据
    await loadChartData()
  } catch (error) {
    console.error('加载统计失败', error)
  } finally {
    dashboardLoading.value = false
  }
}

// 手动刷新
const manualRefresh = async () => {
  await loadStats()
  showSuccess('数据已刷新')
}

// 自动刷新控制
const handleAutoRefreshChange = (val) => {
  if (val) {
    refreshTimer = setInterval(() => {
      loadStats()
    }, 30000) // 30秒自动刷新一次
    showInfo('已开启自动刷新（30秒/次）')
  } else {
    if (refreshTimer) {
      clearInterval(refreshTimer)
      refreshTimer = null
    }
    showInfo('已关闭自动刷新')
  }
}

const loadPendingCounts = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: '/admin/menu/unread-count'
    })
    if (res.code === 200) {
      menuStore.unreadCount = res.data
    }
  } catch (error) {
    console.error('加载待审核数量失败', error)
  }
}

const loadNovels = async (resetPage = false) => { if (resetPage) { novelFilter.value.page = 1 }
  novelsLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.admin.novels.path,
      params: { ...novelFilter.value, size: 10 }
    })
    novels.value = res.data.records || res.data
    novelsTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载小说失败', error)
  } finally {
    novelsLoading.value = false
  }
}

const loadUsers = async (resetPage = false) => { if (resetPage) { userFilter.value.page = 1 }
  usersLoading.value = true
  try {
    const params = {
      page: userFilter.value.page,
      size: 10
    }
    if (userFilter.value.keyword) {
      params.keyword = userFilter.value.keyword
    }
    if (userFilter.value.role) {
      params.roleFilter = userFilter.value.role
    }
    const currentUserId = userStore.user?.id
    const res = await request({
      method: 'GET',
      url: API.admin.users.path,
      params
    })
    const userList = res.data.records || res.data
    users.value = userList.map(u => ({
      ...u,
      isCurrentUser: u.id === currentUserId
    }))
    usersTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载用户失败', error)
  } finally {
    usersLoading.value = false
  }
}

const handleUserSelectionChange = (selection) => {
  selectedUsers.value = selection
}

const handleDeleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户「${user.username}」吗？删除后无法恢复！`, '删除警告', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.deleteUser(user.id).path
    })
    ElMessage.success('删除成功')
    selectedUsers.value = selectedUsers.value.filter(u => u.id !== user.id)
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleBatchDeleteUsers = async () => {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请先选择要删除的用户')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedUsers.value.length} 个用户吗？删除后无法恢复！`, '批量删除警告', { type: 'warning' })
    const ids = selectedUsers.value.map(user => user.id)
    await request({
      method: 'DELETE',
      url: API.admin.batchDeleteUsers.path,
      data: ids
    })
    ElMessage.success(`成功删除 ${selectedUsers.value.length} 个用户`)
    selectedUsers.value = []
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const loadOrders = async (resetPage = false) => {
  if (resetPage) {
    orderFilter.value.page = 1
  }
  ordersLoading.value = true
  try {
    const params = { page: orderFilter.value.page, size: 10 }
    if (orderFilter.value.keyword) {
      params.keyword = orderFilter.value.keyword
    }
    if (orderFilter.value.status !== null && orderFilter.value.status !== '') {
      params.status = orderFilter.value.status
    }
    const res = await request({
      method: 'GET',
      url: API.admin.searchPurchases.path,
      params
    })
    orders.value = res.data.records || res.data
    ordersTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载订单失败', error)
  } finally {
    ordersLoading.value = false
  }
}

const handleOrderSelectionChange = (selection) => {
  selectedOrders.value = selection
}

const handleDeleteOrder = async (order) => {
  try {
    await ElMessageBox.confirm(`确定要删除订单「${order.id}」吗？该订单为已退款状态，删除后无法恢复！`, '删除警告', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.deleteOrder(order.id).path
    })
    ElMessage.success('删除成功')
    selectedOrders.value = selectedOrders.value.filter(o => o.id !== order.id)
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleBatchDeleteOrders = async () => {
  if (selectedOrders.value.length === 0) {
    ElMessage.warning('请先选择要删除的订单')
    return
  }
  const refundOrders = selectedOrders.value.filter(o => o.status === 3)
  const nonRefundOrders = selectedOrders.value.filter(o => o.status !== 3)
  if (refundOrders.length === 0) {
    ElMessage.warning('选中的订单中没有已退款的订单，无法执行删除操作')
    return
  }
  try {
    const confirmMessage = nonRefundOrders.length > 0
      ? `选中的 ${selectedOrders.value.length} 个订单中，有 ${refundOrders.length} 个已退款订单将被删除，${nonRefundOrders.length} 个非退款订单将被忽略。确定继续吗？`
      : `确定要删除选中的 ${refundOrders.length} 个已退款订单吗？删除后无法恢复！`
    await ElMessageBox.confirm(confirmMessage, '批量删除警告', { type: 'warning' })
    const ids = refundOrders.map(order => order.id)
    await request({
      method: 'DELETE',
      url: API.admin.batchDeleteOrders.path,
      data: ids
    })
    const skippedCount = nonRefundOrders.length
    ElMessage.success(`成功删除 ${ids.length} 个订单${skippedCount > 0 ? `，${skippedCount} 个非退款订单已忽略` : ''}`)
    selectedOrders.value = []
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const loadRecharges = async (resetPage = false) => {
  if (resetPage) {
    rechargeFilter.value.page = 1
  }
  rechargesLoading.value = true
  try {
    const params = {
      page: rechargeFilter.value.page,
      size: rechargeFilter.value.pageSize
    }
    if (rechargeFilter.value.keyword) {
      params.username = rechargeFilter.value.keyword
    }
    if (rechargeFilter.value.status !== null && rechargeFilter.value.status !== '') {
      params.status = rechargeFilter.value.status
    }
    if (rechargeFilter.value.sortBy) {
      params.sortBy = rechargeFilter.value.sortBy
    }
    if (rechargeFilter.value.sortOrder) {
      params.sortOrder = rechargeFilter.value.sortOrder
    }
    const res = await request({
      method: API.admin.recharges.method,
      url: API.admin.recharges.path,
      params
    })
    recharges.value = res.data.records || res.data || []
    rechargesTotal.value = res.data.total || recharges.value.length

    rechargeStats.value = {
      totalAmount: res.data.totalAmount || recharges.value.reduce((sum, r) => sum + (r.amount || 0), 0),
      completedCount: res.data.completedCount || recharges.value.filter(r => r.status === 1).length,
      pendingCount: res.data.pendingCount || recharges.value.filter(r => r.status === 0).length
    }
  } catch (error) {
    console.error('加载充值记录失败', error)
    ElMessage.error('加载充值记录失败')
  } finally {
    rechargesLoading.value = false
  }
}

const handleRechargePageChange = (page) => {
  rechargeFilter.value.page = page
  loadRecharges()
}

const handleRechargeSizeChange = (size) => {
  rechargeFilter.value.pageSize = size
  rechargeFilter.value.page = 1
  loadRecharges()
}

const viewRechargeDetail = (recharge) => {
  currentRechargeDetail.value = recharge
  showRechargeDetailDialog.value = true
}

const handleRefundRecharge = async (recharge) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('确定要退款该充值订单吗？请输入退款原因', '退款确认', {
      confirmButtonText: '确认退款',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '退款原因不能为空'
    })
    await request({
      method: 'POST',
      url: API.admin.rechargeRefund(recharge.id).path,
      params: { reason }
    })
    ElMessage.success('退款成功')
    loadRecharges()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleCancelRecharge = async (recharge) => {
  try {
    await ElMessageBox.confirm(`确定要取消该充值订单吗？订单ID：${recharge.id}，用户：${recharge.username}，金额：¥${recharge.amount}`, '取消确认', { type: 'warning' })
    await request({
      method: 'POST',
      url: API.admin.rechargeCancel(recharge.id).path
    })
    ElMessage.success('取消成功')
    loadRecharges()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const getRechargeStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info' }
  return types[status] || 'info'
}

const exportRecharges = async () => {
  exportLoading.value = true
  try {
    const params = {}
    if (rechargeFilter.value.keyword) {
      params.username = rechargeFilter.value.keyword
    }
    if (rechargeFilter.value.status !== null && rechargeFilter.value.status !== '') {
      params.status = rechargeFilter.value.status
    }
    const res = await request({
      method: API.admin.recharges.method,
      url: API.admin.recharges.path,
      params: { ...params, page: 1, size: 10000 }
    })
    const data = res.data.records || res.data || []
    const csvContent = [
      ['订单ID', '用户ID', '用户名', '订单号', '充值金额', '赠送金额', '状态', '充值时间'].join(','),
      ...data.map(r => [
        r.id,
        r.userId,
        r.username || '',
        r.orderNo,
        r.amount,
        r.bonus || 0,
        r.status === 1 ? '已完成' : r.status === 0 ? '待处理' : '已取消',
        r.createTime ? new Date(r.createTime).toLocaleString() : ''
      ].join(','))
    ].join('\n')
    const BOM = '\uFEFF'
    const blob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `充值订单_${new Date().toISOString().slice(0, 10)}.csv`
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败', error)
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

const showRefundDialog = (order) => {
  currentRefundOrder.value = order
  refundReason.value = ''
  showRefundDialogModal.value = true
}

const loadComments = async (resetPage = false) => {
  if (resetPage) {
    if (commentFilter.value.keyword && !commentSearchHistory.value.includes(commentFilter.value.keyword)) {
      commentSearchHistory.value.unshift(commentFilter.value.keyword)
      if (commentSearchHistory.value.length > 10) {
        commentSearchHistory.value.pop()
      }
      try {
        localStorage.setItem('commentSearchHistory', JSON.stringify(commentSearchHistory.value))
      } catch (e) {
        console.error('保存搜索历史失败', e)
      }
    }
    commentFilter.value.page = 1
  }
  commentsLoading.value = true
  try {
    const params = {
      page: commentFilter.value.page,
      size: commentFilter.value.pageSize,
      sort: 'createTime',
      order: commentFilter.value.sortOrder || 'desc'
    }
    if (commentFilter.value.keyword) {
      params.keyword = commentFilter.value.keyword
    }
    if (commentFilter.value.status && commentFilter.value.status !== 0) {
      params.status = commentFilter.value.status
    }
    const res = await request({
      method: 'GET',
      url: API.admin.getComments.path,
      params
    })
    comments.value = (res.data.records || res.data.list || []).map(c => ({ ...c, deleting: false }))
    commentsTotal.value = res.data.total || res.data.list?.length || 0
  } catch (error) {
    console.error('加载评论失败', error)
    ElMessage.error(error.message || '加载评论失败')
  } finally {
    commentsLoading.value = false
  }
}

const handleViewCommentDetail = (comment) => {
  currentCommentDetail.value = { ...comment }
  showCommentDetailDialog.value = true
}

const handleCommentSelectionChange = (selection) => {
  selectedComments.value = selection
}

const handleDeleteComment = async (comment) => {
  let rowIndex = -1
  try {
    await ElMessageBox.confirm(
      `确定要删除这条评论吗？\n\n评论ID：${comment.id}\n小说：${comment.novelTitle}\n用户：${comment.username}\n内容：${comment.content?.substring(0, 50)}${comment.content?.length > 50 ? '...' : ''}\n\n删除后无法恢复，且该评论的所有回复也会被一并删除！`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    rowIndex = comments.value.findIndex(c => c.id === comment.id)
    if (rowIndex !== -1) {
      comments.value[rowIndex].deleting = true
    }
    await request({
      method: 'DELETE',
      url: API.admin.deleteComment(comment.id).path
    })
    ElMessage.success('删除成功')
    selectedComments.value = selectedComments.value.filter(c => c.id !== comment.id)
    loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
    if (rowIndex !== -1) {
      comments.value[rowIndex].deleting = false
    }
  }
}

const handleBatchDeleteComments = async () => {
  if (selectedComments.value.length === 0) {
    ElMessage.warning('请先选择要删除的评论')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedComments.value.length} 条评论吗？\n\n删除后无法恢复，且这些评论的所有回复也会被一并删除！`,
      '批量删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    batchDeleteLoading.value = true
    const ids = selectedComments.value.map(c => c.id)
    await request({
      method: 'DELETE',
      url: API.admin.batchDeleteComments.path,
      data: ids
    })
    ElMessage.success(`成功删除 ${ids.length} 条评论`)
    selectedComments.value = []
    loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '批量删除失败')
    }
  } finally {
    batchDeleteLoading.value = false
  }
}

const handleCommentPageChange = (page) => {
  commentFilter.value.page = page
  loadComments()
}

const handleCommentSizeChange = (size) => {
  commentFilter.value.pageSize = size
  commentFilter.value.page = 1
  loadComments()
}

const applyCommentSearchHistory = (keyword) => {
  commentFilter.value.keyword = keyword
  loadComments(true)
}

const removeCommentSearchHistory = (index) => {
  commentSearchHistory.value.splice(index, 1)
  try {
    localStorage.setItem('commentSearchHistory', JSON.stringify(commentSearchHistory.value))
  } catch (e) {
    console.error('保存搜索历史失败', e)
  }
}

const clearCommentSearchHistory = () => {
  commentSearchHistory.value = []
  try {
    localStorage.removeItem('commentSearchHistory')
  } catch (e) {
    console.error('清除搜索历史失败', e)
  }
}

const initCommentSearchHistory = () => {
  try {
    const saved = localStorage.getItem('commentSearchHistory')
    if (saved) {
      commentSearchHistory.value = JSON.parse(saved)
    }
  } catch (e) {
    console.error('加载搜索历史失败', e)
    commentSearchHistory.value = []
  }
}

const submitRefund = async () => {
  if (!refundReason.value || refundReason.value.trim().length === 0) {
    showWarning('请输入退款原因')
    return
  }
  refundLoading.value = true
  try {
    await request({
      method: 'POST',
      url: API.admin.purchaseRefund(currentRefundOrder.value.id).path,
      params: { reason: refundReason.value }
    })
    showSuccess('退款成功，金额已退回用户账户')
    showRefundDialogModal.value = false
    loadOrders()
    loadStats()
  } catch (error) {
    showError('退款失败：' + (error.message || '未知错误'))
  } finally {
    refundLoading.value = false
  }
}

const getOrderStatusType = (status) => {
  switch (status) {
    case 1: return 'success'
    case 0: return 'warning'
    case 2: return 'info'
    case 3: return 'danger'
    default: return 'info'
  }
}

const getProviderName = (provider) => {
  const names = {
    qwen: '阿里通义',
    deepseek: 'DeepSeek',
    openai: 'OpenAI',
    siliconflow: '硅基流动',
    zhipu: '智谱GLM'
  }
  return names[provider] || provider
}

const loadAiConfigs = async () => {
  aiConfigsLoading.value = true
  try {
    const res = await request({ method: 'GET', url: API.ai.config.path })
    aiConfigs.value = res.data || []
  } catch (error) {
    ElMessage.error('加载AI配置失败')
  } finally {
    aiConfigsLoading.value = false
  }
}

const openAddAiConfig = () => {
  editingAiConfig.value = false
  aiConfigForm.value = { id: null, provider: '', apiKey: '', apiUrl: '', model: '', isDefault: aiConfigs.value.length === 0 }
  showAiConfigDialog.value = true
}

const editAiConfig = (row) => {
  editingAiConfig.value = true
  aiConfigForm.value = { ...row, apiKey: '', originalApiKey: row.apiKey, isDefault: row.isDefault === 1 }
  showAiConfigDialog.value = true
}

const submitAiConfig = async () => {
  if (!aiConfigForm.value.provider) {
    ElMessage.warning('请选择服务提供商')
    return
  }
  if (!aiConfigForm.value.apiKey && !aiConfigForm.value.originalApiKey) {
    ElMessage.warning('请输入API密钥')
    return
  }
  aiConfigLoading.value = true
  try {
    const data = {
      provider: aiConfigForm.value.provider,
      apiKey: aiConfigForm.value.apiKey || aiConfigForm.value.originalApiKey,
      apiUrl: aiConfigForm.value.apiUrl || null,
      model: aiConfigForm.value.model || null,
      isDefault: aiConfigForm.value.isDefault ? 1 : 0,
      status: 1
    }
    if (editingAiConfig.value) {
      data.id = aiConfigForm.value.id
      await request({ method: 'PUT', url: API.ai.configUpdate.path, data })
      ElMessage.success('更新成功')
    } else {
      await request({ method: 'POST', url: API.ai.configSave.path, data })
      ElMessage.success('添加成功')
    }
    showAiConfigDialog.value = false
    loadAiConfigs()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    aiConfigLoading.value = false
  }
}

const setAiDefault = async (row) => {
  try {
    await request({ method: 'POST', url: API.ai.configSetDefault(row.id).path })
    ElMessage.success('已设为默认')
    loadAiConfigs()
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

const deleteAiConfig = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该配置吗？', '提示', { type: 'warning' })
    await request({ method: 'DELETE', url: API.ai.configDelete(row.id).path })
    ElMessage.success('删除成功')
    loadAiConfigs()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const reviewNovel = async (novel, status) => {
  try {
    const reason = status === 2 ? await ElMessageBox.prompt('请输入拒绝原因', '拒绝审核', { inputPattern: /.+/, inputErrorMessage: '请输入拒绝原因' }) : null
    await request({
      method: 'POST',
      url: API.admin.reviewNovel(novel.id).path,
      data: { result: status, reason: reason?.value }
    })
    if (status === 1) {
      ElMessage.success('审核通过')
    } else {
      ElMessage.success('已拒绝')
    }
    loadNovels()
    loadStats()
    loadPendingCounts()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const viewNovel = (novel) => {
  currentNovelDetail.value = novel
  novelRejectReason.value = ''
  showNovelDetailDialog.value = true
  loadNovelChapters(novel.id)
}

const loadNovelChapters = async (novelId) => {
  chaptersLoading.value = true
  try {
    const res = await request.get(`/novels/${novelId}/chapters`)
    if (res.data) {
      novelChapters.value = res.data.map(chapter => ({
        ...chapter,
        createTime: formatTime(chapter.createTime)
      }))
    }
  } catch (error) {
    ElMessage.error('加载章节列表失败')
  } finally {
    chaptersLoading.value = false
  }
}

const handleNovelSelectionChange = (selection) => {
  selectedNovels.value = selection
}

const handleOnlineNovel = async (novel) => {
  try {
    await ElMessageBox.confirm(`确定要将《${novel.title}》上架到前台吗？`, '确认上架', { type: 'warning' })
    await request({
      method: 'PATCH',
      url: API.admin.onlineNovel(novel.id).path
    })
    ElMessage.success('上架成功')
    loadNovels()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleOfflineNovel = async (novel) => {
  try {
    await ElMessageBox.confirm(`确定要将《${novel.title}》下架吗？下架后前台将不再展示。`, '确认下架', { type: 'warning' })
    await request({
      method: 'PATCH',
      url: API.admin.offlineNovel(novel.id).path
    })
    ElMessage.success('下架成功')
    loadNovels()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleDeleteNovel = async (novel) => {
  try {
    await ElMessageBox.confirm(`确定要删除小说《${novel.title}》吗？删除后无法恢复！`, '删除警告', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.deleteNovel(novel.id).path
    })
    ElMessage.success('删除成功')
    loadNovels()
    loadStats()
    loadPendingCounts()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleBatchDeleteNovels = async () => {
  if (selectedNovels.value.length === 0) {
    ElMessage.warning('请先选择要删除的小说')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedNovels.value.length} 部小说吗？删除后无法恢复！`, '批量删除警告', { type: 'warning' })
    const ids = selectedNovels.value.map(novel => novel.id)
    await request({
      method: 'DELETE',
      url: API.admin.batchDeleteNovels.path,
      data: ids
    })
    ElMessage.success(`成功删除 ${selectedNovels.value.length} 部小说`)
    selectedNovels.value = []
    loadNovels()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const reviewNovelPass = async (novel) => {
  try {
    await ElMessageBox.confirm('确定通过该小说审核吗？', '确认操作', { type: 'warning' })
    await request({
      method: 'POST',
      url: API.admin.reviewNovel(novel.id).path,
      data: { result: 1 }
    })
    ElMessage.success('审核通过')
    showNovelDetailDialog.value = false
    loadNovels()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const showNovelRejectDialog = () => {
  if (!novelRejectReason.value) {
    ElMessage.warning('请输入拒绝理由')
    return
  }
}

const submitNovelReject = async () => {
  if (!novelRejectReason.value) {
    ElMessage.warning('请输入拒绝理由')
    return
  }
  novelRejectLoading.value = true
  try {
    await request({
      method: 'POST',
      url: API.admin.reviewNovel(currentNovelDetail.value.id).path,
      data: {
        result: 2,
        reason: novelRejectReason.value
      }
    })
    ElMessage.success('已拒绝该小说')
    showNovelDetailDialog.value = false
    loadNovels()
    loadStats()
    loadPendingCounts()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    novelRejectLoading.value = false
  }
}

const offlineNovel = async (novel) => {
  try {
    await ElMessageBox.confirm('确定下架该小说吗？下架后前台将无法阅读', '警告', { type: 'warning' })
    await request({
      method: 'PATCH',
      url: API.admin.offlineNovel(novel.id).path
    })
    ElMessage.success('下架成功')
    loadNovels()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const onlineNovel = async (novel) => {
  try {
    await ElMessageBox.confirm('确定重新上架该小说吗？', '提示', { type: 'info' })
    await request({
      method: 'PATCH',
      url: API.admin.onlineNovel(novel.id).path
    })
    ElMessage.success('上架成功')
    loadNovels()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const deleteNovel = async (novel) => {
  try {
    await ElMessageBox.confirm('确定删除该小说吗？删除后将无法恢复，相关章节、评论、收藏等数据也将被删除！', '警告', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.deleteNovel(novel.id).path
    })
    ElMessage.success('删除成功')
    loadNovels()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleCoverUploadSuccess = async (coverUrl) => {
  if (!coverUrl || !currentNovelDetail.value?.id) return
  coverUploadLoading.value = true
  try {
    await request({
      method: 'PATCH',
      url: API.admin.updateNovelCover(currentNovelDetail.value.id).path,
      data: { cover: coverUrl }
    })
    ElMessage.success('封面更新成功')
    currentNovelDetail.value.cover = coverUrl
    showCoverUploadDialog.value = false
    tempCoverUrl.value = ''
    loadNovels()
  } catch (error) {
    ElMessage.error(error.message || '封面更新失败')
  } finally {
    coverUploadLoading.value = false
  }
}

const cancelCoverUpload = () => {
  showCoverUploadDialog.value = false
  tempCoverUrl.value = ''
}

const handleUpdateCover = async () => {
  if (!tempCoverUrl.value) {
    ElMessage.warning('请先上传新封面')
    return
  }
  coverUploadLoading.value = true
  try {
    await request({
      method: 'PATCH',
      url: API.admin.updateNovelCover(currentNovelDetail.value.id).path,
      data: { cover: tempCoverUrl.value }
    })
    ElMessage.success('封面更新成功')
    currentNovelDetail.value.cover = tempCoverUrl.value
    showCoverUploadDialog.value = false
    tempCoverUrl.value = ''
    loadNovels()
  } catch (error) {
    ElMessage.error(error.message || '封面更新失败')
  } finally {
    coverUploadLoading.value = false
  }
}

const editUserRole = (user) => {
  editRoleForm.value.userId = user.id
  editRoleForm.value.username = user.username
  editRoleForm.value.currentRole = user.role
  editRoleForm.value.role = user.role
  showRoleDialog.value = true
}

const submitRoleChange = async () => {
  roleLoading.value = true
  try {
    await request({
      method: 'PATCH',
      url: API.admin.updateUserRole(editRoleForm.value.userId).path,
      data: { role: editRoleForm.value.role }
    })
    ElMessage.success('修改成功')
    showRoleDialog.value = false
    loadUsers()
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  } finally {
    roleLoading.value = false
  }
}

const handleUserStatusChange = async (user, newStatus) => {
  const status = Number(newStatus)
  const oldStatus = user.status
  user.statusLoading = true
  try {
    await request({
      method: 'PATCH',
      url: API.admin.updateUserStatus(user.id).path + `?status=${status}`
    })
    user.status = status
    user.statusLoading = false
    ElMessage.success(status === 1 ? '已启用该账号' : '已禁用该账号')
  } catch (error) {
    user.status = oldStatus
    user.statusLoading = false
    ElMessage.error(error.message || '操作失败')
  }
}

const handleNovelPageChange = (page) => { novelFilter.value.page = page; loadNovels() }
const handleUserPageChange = (page) => { userFilter.value.page = page; loadUsers() }
const handleOrderPageChange = (page) => { orderFilter.value.page = page; loadOrders() }
const handleApplyPageChange = (page) => { applyFilter.value.page = page; loadAuthorApplies() }
const handleChapterPageChange = (page) => { chapterFilter.value.page = page; loadPendingChapters() }

const loadPendingChapters = async (resetPage = false) => {
  if (resetPage) {
    chapterFilter.value.page = 1
  }
  chaptersLoading.value = true
  try {
    const params = { ...chapterFilter.value, size: 10 }
    if (params.status === null) {
      delete params.status
    }
    const res = await request({
      method: 'GET',
      url: API.admin.pendingChapters.path,
      params: params
    })
    pendingChapters.value = res.data.records || res.data
    chaptersTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载章节失败', error)
  } finally {
    chaptersLoading.value = false
  }
}

const handleChapterSelectionChange = (selection) => {
  selectedChapters.value = selection
}

const getChapterAlertTitle = () => {
  const status = chapterFilter.value.status
  const statusText = status === null ? '个章节' :
                     status === 0 ? '个待审核章节' :
                     status === 1 ? '个已通过章节' :
                     '个已拒绝章节'
  return `共 ${chaptersTotal.value} ${statusText}`
}

const handleDeleteChapter = async (chapter) => {
  try {
    await ElMessageBox.confirm(`确定要删除章节《${chapter.title}》吗？删除后无法恢复！`, '删除警告', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.deleteChapter(chapter.id).path
    })
    ElMessage.success('删除成功')
    selectedChapters.value = selectedChapters.value.filter(c => c.id !== chapter.id)
    loadPendingChapters()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleBatchDeleteChapters = async () => {
  if (selectedChapters.value.length === 0) {
    ElMessage.warning('请先选择要删除的章节')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedChapters.value.length} 个章节吗？删除后无法恢复！`, '批量删除警告', { type: 'warning' })
    const ids = selectedChapters.value.map(chapter => chapter.id)
    await request({
      method: 'DELETE',
      url: API.admin.batchDeleteChapters.path,
      data: ids
    })
    ElMessage.success(`成功删除 ${selectedChapters.value.length} 个章节`)
    selectedChapters.value = []
    loadPendingChapters()
    loadStats()
    loadPendingCounts()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const viewChapterDetail = (chapter) => {
  currentChapterDetail.value = chapter
  rejectChapterForm.value.reason = ''
  showChapterDetailDialog.value = true
}

const reviewChapterPass = async (chapter) => {
  try {
    await ElMessageBox.confirm('确定通过该章节审核吗？', '确认操作', { type: 'warning' })
    await request({
      method: 'POST',
      url: API.admin.reviewChapter(chapter.id).path,
      data: { result: 1 }
    })
    ElMessage.success('审核通过')
    showChapterDetailDialog.value = false
    loadPendingChapters()
    loadStats()
    loadPendingCounts()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const submitRejectChapter = async () => {
  if (!rejectChapterForm.value.reason) {
    ElMessage.warning('请输入拒绝理由')
    return
  }
  rejectChapterLoading.value = true
  try {
    await request({
      method: 'POST',
      url: API.admin.reviewChapter(currentChapterDetail.value.id).path,
      data: {
        result: 2,
        reason: rejectChapterForm.value.reason
      }
    })
    ElMessage.success('已拒绝该章节')
    showChapterDetailDialog.value = false
    loadPendingChapters()
    loadStats()
    loadPendingCounts()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    rejectChapterLoading.value = false
  }
}

const loadAuthorApplies = async (resetPage = false) => { if (resetPage) { applyFilter.value.page = 1 }
  appliesLoading.value = true
  try {
    const params = { page: applyFilter.value.page, size: 10 }
    if (applyFilter.value.status !== null && applyFilter.value.status !== '') {
      params.status = applyFilter.value.status
    }
    if (applyFilter.value.keyword && applyFilter.value.keyword.trim()) {
      params.keyword = applyFilter.value.keyword.trim()
    }
    const res = await request({
      method: 'GET',
      url: API.admin.authorApplies.path,
      params: params
    })
    authorApplies.value = res.data.records || res.data
    appliesTotal.value = res.data.total || 0
  } catch (error) {
    console.error('加载作者申请失败', error)
  } finally {
    appliesLoading.value = false
  }
}

const handleAuthorApplySelectionChange = (selection) => {
  selectedAuthorApplies.value = selection
}

const handleDeleteAuthorApply = async (apply) => {
  try {
    await ElMessageBox.confirm(`确定要删除申请人「${apply.username}」的申请记录吗？删除后无法恢复！`, '删除警告', { type: 'warning' })
    await request({
      method: 'DELETE',
      url: API.admin.deleteAuthorApply(apply.id).path
    })
    ElMessage.success('删除成功')
    selectedAuthorApplies.value = selectedAuthorApplies.value.filter(a => a.id !== apply.id)
    const currentPage = applyFilter.value.page
    const totalAfterDelete = appliesTotal.value - 1
    const maxPage = Math.max(1, Math.ceil(totalAfterDelete / 10))
    if (currentPage > maxPage) {
      applyFilter.value.page = maxPage
    }
    loadAuthorApplies()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleBatchDeleteAuthorApplies = async () => {
  if (selectedAuthorApplies.value.length === 0) {
    ElMessage.warning('请先选择要删除的申请记录')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedAuthorApplies.value.length} 条申请记录吗？删除后无法恢复！`, '批量删除警告', { type: 'warning' })
    const ids = selectedAuthorApplies.value.map(apply => apply.id)
    await request({
      method: 'DELETE',
      url: API.admin.batchDeleteAuthorApplies.path,
      data: ids
    })
    ElMessage.success(`成功删除 ${selectedAuthorApplies.value.length} 条申请记录`)
    selectedAuthorApplies.value = []
    loadAuthorApplies()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '操作失败')
  }
}

const handleApproveApply = async (row, approved) => {
  if (approved) {
    if (!row || !row.id) {
      ElMessage.error('申请记录信息不完整，请刷新页面后重试')
      return
    }
    try {
      await ElMessageBox.confirm('确定通过该用户的作者申请吗？', '确认操作', { type: 'warning' })
      console.log('审核作者申请 - applyId:', row.id, 'row:', row)
      const res = await request({
        method: 'POST',
        url: API.admin.reviewApply(row.id).path,
        data: { approved: true }
      })
      console.log('审核作者申请响应:', res)
      if (res.data && typeof res.data === 'string' && res.data.startsWith('eyJ')) {
        localStorage.setItem('token', res.data)
      }
      ElMessage.success('已通过申请')
      showApplyDetailDialog.value = false
      const currentPage = applyFilter.value.page
      const totalAfterDelete = appliesTotal.value - 1
      const maxPage = Math.max(1, Math.ceil(totalAfterDelete / 10))
      if (currentPage > maxPage) {
        applyFilter.value.page = maxPage
      }
      loadAuthorApplies()
    } catch (error) {
      console.error('审核作者申请失败:', error)
      if (error !== 'cancel') {
        ElMessage.error(error.message || '操作失败')
        showApplyDetailDialog.value = false
        loadAuthorApplies()
      }
    }
  }
}

const showRejectDialog = (row) => {
  rejectApplyForm.value = {
    id: row.id,
    username: row.username,
    createTime: row.createTime,
    rejectReason: ''
  }
  showRejectApplyDialog.value = true
}

const submitRejectApply = async () => {
  if (!rejectApplyForm.value.rejectReason || rejectApplyForm.value.rejectReason.trim() === '') {
    ElMessage.warning('请填写拒绝理由')
    return
  }
  if (rejectApplyForm.value.rejectReason.length > 500) {
    ElMessage.warning('拒绝理由不能超过500字')
    return
  }
  rejectLoading.value = true
  try {
    await request({
      method: 'POST',
      url: `/admin/author-applies/${rejectApplyForm.value.id}/review`,
      data: { approved: false, rejectReason: rejectApplyForm.value.rejectReason }
    })
    ElMessage.success('已拒绝申请')
    showRejectApplyDialog.value = false
    const currentPage = applyFilter.value.page
    const totalAfterDelete = appliesTotal.value - 1
    const maxPage = Math.max(1, Math.ceil(totalAfterDelete / 10))
    if (currentPage > maxPage) {
      applyFilter.value.page = maxPage
    }
    loadAuthorApplies()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    rejectLoading.value = false
  }
}

const showApplyDetail = (row) => {
  currentApplyDetail.value = row
  showApplyDetailDialog.value = true
}

const viewAuthorNovels = (userId) => {
  showApplyDetailDialog.value = false
  activeMenu.value = 'novelReview'
  novelFilter.value = { status: null, category: null, keyword: '', page: 1, authorId: userId }
  loadNovels(true)
}

const getApplyStatusType = (status) => ({ 0: 'warning', 1: 'success', 2: 'danger' }[status] || 'info')

const getUserAvatar = (avatar) => {
  if (!avatar) return '/default-avatar.svg'
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/uploads')) return avatar.replace('/uploads', '/api/upload')
  if (avatar.startsWith('/upload')) return `/api${avatar}`
  const normalizedPath = avatar.startsWith('/') ? avatar.slice(1) : avatar
  return `/api/upload/${normalizedPath}`
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const toggleSubmenu = (key) => {
  const idx = expandedMenus.value.indexOf(key)
  if (idx >= 0) {
    expandedMenus.value.splice(idx, 1)
  } else {
    expandedMenus.value.push(key)
  }
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出')
  router.push('/admin/login')
}

const loadNotifications = async () => {
  notificationsLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.notification.list.path,
      params: { page: 1, size: 10 }
    })
    notifications.value = res.data.records || res.data || []
  } catch (error) {
    console.error('加载通知失败', error)
  } finally {
    notificationsLoading.value = false
  }
}

const loadUnreadCount = async () => {
  if (Date.now() - unreadLastFetchTime < CACHE_DURATION) return
  try {
    const res = await request({
      method: 'GET',
      url: API.notification.unreadCount.path
    })
    unreadCount.value = (res && res.data !== null && res.data !== undefined) ? (res.data.unreadCount ?? res.data ?? 0) : 0
    unreadLastFetchTime = Date.now()
  } catch (error) {
    console.error('获取未读数失败', error)
    unreadCount.value = 0
  }
}

const markAllAsRead = async () => {
  try {
    await request({
      method: 'PATCH',
      url: API.notification.markAllRead.path
    })
    unreadCount.value = 0
    loadNotifications()
  } catch (error) {
    console.error('标记已读失败', error)
  }
}

const handleNotificationClick = async (item) => {
  if (item.isRead === 0) {
    try {
      await request({
        method: 'PATCH',
        url: API.notification.markRead(item.id).path
      })
      item.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (error) {
      console.error('标记已读失败', error)
    }
  }

  showNotifications.value = false

  const relatedType = item.relatedType || item.type

  if (relatedType === 'AUTHOR_APPLY' || item.type === 'AUTHOR_APPLY' || item.type === 'AUTHOR_APPLICATION') {
    activeMenu.value = 'authorApplies'
  } else if (relatedType === 'NOVEL' || item.type === 'NOVEL' || item.type === 'NOVEL_REVIEW') {
    activeMenu.value = 'novelReview'
    if (item.relatedId) {
      try {
        const res = await request.get(`/novels/${item.relatedId}`)
        if (res.data) {
          currentNovelDetail.value = res.data
          novelRejectReason.value = ''
          showNovelDetailDialog.value = true
          if (res.data.chapters) {
            novelChapters.value = res.data.chapters.map(chapter => ({
              ...chapter,
              createTime: formatTime(chapter.createTime)
            }))
          }
        }
      } catch (error) {
        console.error('加载小说详情失败', error)
      }
    }
  } else if (relatedType === 'CHAPTER' || item.type === 'CHAPTER' || item.type === 'CHAPTER_REVIEW' || item.type === 'REVIEW') {
    activeMenu.value = 'chapterReview'
  } else if (item.type === 'SYSTEM' || item.type === 'INCOME' || item.type === 'COMMENT') {
  }
}

const getStatusType = (status) => ({ 0: 'warning', 1: 'success', 2: 'danger', 3: 'info', 4: 'primary' }[status] || 'info')
const getStatusText = (status) => ({ 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已下架', 4: '已上架' }[status] || '未知')
const getRoleType = (role) => ({ 'USER': 'primary', 'AUTHOR': 'warning', 'ADMIN': 'danger' }[role] || 'primary')
const getRoleText = (role) => ({ 'USER': '普通用户', 'AUTHOR': '作者', 'ADMIN': '管理员' }[role] || '未知')

const getCoverUrl = (cover) => {
  if (!cover) return '/default-cover.svg'
  if (cover.startsWith('http')) return cover
  if (cover.startsWith('/default-cover')) return cover
  if (cover.startsWith('/upload')) return `/api${cover}`
  const normalizedPath = cover.startsWith('/') ? cover.slice(1) : cover
  return `/api/upload/${normalizedPath}`
}

const handleImageErrorFallback = (e) => { e.target.src = '/default-cover.svg' }

watch(activeMenu, (val) => {
  if (val === 'novelReview') loadNovels()
  else if (val === 'userInfo') loadUsers()
  else if (val === 'orders') loadOrders()
  else if (val === 'authorApplies') loadAuthorApplies()
  else if (val === 'chapterReview') loadPendingChapters()
  else if (val === 'aiConfig') loadAiConfigs()
  else if (val === 'commentManage') loadComments()
  else if (val === 'feedbacks') loadFeedbacks()
  else if (val === 'newsManage') loadNews()
  else if (val === 'recharges') loadRecharges()
})

let timeInterval = null

const handleUserAvatarError = (userId) => {
  console.log('[Admin] 用户头像加载失败:', userId)
  userAvatarError[userId] = true
  userAvatarLoading[userId] = false
}

const sendAiMessage = async () => {
  const input = aiInput.value.trim()
  if (!input || aiLoading.value) return

  aiMessages.value.push({
    role: 'user',
    content: input
  })
  aiInput.value = ''

  const loadingMsg = {
    role: 'assistant',
    loading: true,
    content: ''
  }
  aiMessages.value.push(loadingMsg)
  aiLoading.value = true

  await nextTick()
  scrollAiMessages()

  try {
    let response = ''

    const question = input.toLowerCase()
    if (question.includes('运营报告') || question.includes('报告') || question.includes('日报')) {
      const now = new Date()
      const dateStr = `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日`
      response = `📊 墨韵阅读平台 - 运营日报 (${dateStr})\n\n━━━━━━━━━━━━━━━━━━━━━━\n\n【用户数据】\n• 总用户数：${stats.value.totalUsers}人\n• 作者总数：${stats.value.authorCount}人\n• 今日新增用户：${stats.value.todayNewUsers}人\n\n【内容数据】\n• 小说总数：${stats.value.totalNovels}本\n• 在线小说：${stats.value.onlineNovels}本\n• 待审核小说：${stats.value.pendingNovels}本\n• 待审核章节：${stats.value.pendingChaptersCount}章\n\n【财务数据】\n• 今日充值：¥${stats.value.todayRecharge}\n• 累计充值：¥${stats.value.totalRecharge}\n• 平台收益：¥${stats.value.platformIncome}\n• 作者收益：¥${stats.value.authorIncome}\n\n【待办事项】\n• 待审核小说：${stats.value.pendingNovels}本\n• 待审核章节：${stats.value.pendingChaptersCount}章\n• 作者申请：${stats.value.pendingAuthorAppliesCount}个\n\n━━━━━━━━━━━━━━━━━━━━━━\n\n📌 建议优先处理待审核事项！`
    } else if (question.includes('今天') || question.includes('今日') || question.includes('平台')) {
      response = `根据今日数据概览：\n\n📊 用户总数：${stats.value.totalUsers}\n📚 小说总数：${stats.value.totalNovels}\n💰 今日充值：¥${stats.value.todayRecharge}\n📋 待处理：${stats.value.pendingNovels + stats.value.pendingChaptersCount + stats.value.pendingAuthorAppliesCount}\n\n建议优先处理待审核事项！`
    } else if (question.includes('用户') || question.includes('统计') || question.includes('数据')) {
      response = `平台统计数据：\n\n👥 总用户：${stats.value.totalUsers}\n✍️ 作者数：${stats.value.authorCount}\n📈 今日新增：${stats.value.todayNewUsers}\n📖 在线小说：${stats.value.onlineNovels}\n💰 累计充值：¥${stats.value.totalRecharge}`
    } else if (question.includes('收益') || question.includes('收入') || question.includes('钱')) {
      response = `收益情况：\n\n💵 平台收益：¥${stats.value.platformIncome}\n🤝 作者收益：¥${stats.value.authorIncome}\n💰 今日充值：¥${stats.value.todayRecharge}\n📊 累计充值：¥${stats.value.totalRecharge}`
    } else if (question.includes('待审核') || question.includes('待处理')) {
      response = `待处理事项：\n\n📚 待审核小说：${stats.value.pendingNovels}\n📄 待审核章节：${stats.value.pendingChaptersCount}\n📝 作者申请：${stats.value.pendingAuthorAppliesCount}\n\n请及时审核！`
    } else if (question.includes('你好') || question.includes('hi') || question.includes('嗨')) {
      response = '你好！我是墨韵智能助手，很高兴为你服务！有什么可以帮助你的吗？'
    } else {
      response = '抱歉，我目前只能回答关于平台数据的问题。你可以问我：\n\n• 生成运营报告\n• 今天平台表现怎么样？\n• 用户统计数据\n• 收益情况\n• 待处理事项'
    }

    loadingMsg.content = response
    loadingMsg.loading = false
  } catch (error) {
    console.error('AI助手错误:', error)
    loadingMsg.content = '抱歉，发生了一些错误，请稍后再试。'
    loadingMsg.loading = false
  } finally {
    aiLoading.value = false
    await nextTick()
    scrollAiMessages()
  }
}

const scrollAiMessages = () => {
  if (aiMessagesRef.value) {
    aiMessagesRef.value.scrollTop = aiMessagesRef.value.scrollHeight
  }
}

const handleAvatarUpdate = (data) => {
  console.log('[Admin] 收到头像更新事件:', data)
  const newAvatar = data?.avatar || data
  console.log('[Admin] 提取到的头像 URL:', newAvatar)
  
  if (!newAvatar) {
    console.log('[Admin] 头像 URL 为空，跳过更新')
    return
  }

  // 先立即更新 userStore，确保响应
  if (userStore.user) {
    console.log('[Admin] 正在更新 userStore...')
    const updatedUser = { ...userStore.user, avatar: newAvatar }
    userStore.updateUser(updatedUser)
    console.log('[Admin] userStore 更新完成:', userStore.user.avatar)
    
    // 同时更新用户列表中的当前用户
    const currentUserIndex = users.value.findIndex(u => u.id === userStore.user.id)
    if (currentUserIndex !== -1) {
      console.log('[Admin] 正在更新用户列表中的头像...')
      userAvatarLoading[userStore.user.id] = true
      userAvatarError[userStore.user.id] = false
      const avatarWithTimestamp = `${newAvatar}${newAvatar.includes('?') ? '&' : '?'}_t=${Date.now()}`
      users.value[currentUserIndex].avatar = avatarWithTimestamp
      console.log('[Admin] 用户列表更新完成:', avatarWithTimestamp)
    }
  }
}

// ==================== 数据看板增强功能 - 工具函数 ====================

// 数字格式化（超过1万显示为 x.x万）
const formatNumber = (num) => {
  if (!num && num !== 0) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

// 时间格式化
const formatTimeAgo = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
}

// 图片加载错误处理
const handleImageErrorSvg = (e) => {
  e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNTAiIHZpZXdCb3g9IjAgMCA0MCA1MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAiIGhlaWdodD0iNTAiIGZpbGw9IiNGNUY3RkEiLz48cGF0aCBkPSJNMTUgMjBoMTBNNzUgMjBoMTAiIHN0cm9rZT0iI0NDQyIgc3Ryb2tlLXdpZHRoPSIxLjUiLz48Y2lyY2xlIGN4PSIyMCIgY3k9IjI4IiByPSI2IiBmaWxsPSIjRDFENUU5Ii8+PC9zdmc+'
}

// 显示提示信息
const showInfo = (msg) => ElMessage.info({ message: msg, duration: 2000 })

// ==================== 图表数据加载与初始化 ====================

// 加载所有图表数据
const loadChartData = async () => {
  chartsLoading.value = true
  try {
    // 并行加载图表数据
    await Promise.all([
      loadUserTrendData(),
      loadCategoryData(),
      loadIncomeData(),
      loadAuditStatusData()
    ])
    // 初始化或更新图表
    nextTick(() => {
      initEnhancedCharts()
    })
  } catch (error) {
    console.error('加载图表数据失败:', error)
  } finally {
    chartsLoading.value = false
  }
}

// 加载用户增长趋势数据
const loadUserTrendData = async () => {
  try {
    const days = userTrendRange.value
    const res = await request({
      method: 'GET',
      url: API.admin.stats.path,
      params: { type: 'userTrend', days }
    })
    // 如果后端没有返回趋势数据，则使用模拟数据
    if (res.data.userTrend && res.data.userTrend.length > 0) {
      userTrendData.value = res.data.userTrend
    } else {
      // 生成模拟数据
      const trend = []
      const baseValue = stats.value.totalUsers - (days === '7' ? 50 : 200)
      for (let i = parseInt(days); i >= 0; i--) {
        const date = new Date()
        date.setDate(date.getDate() - i)
        trend.push({
          date: `${date.getMonth() + 1}/${date.getDate()}`,
          users: Math.max(0, baseValue + Math.floor(Math.random() * 20)),
          novels: Math.max(0, stats.value.totalNovels - i + Math.floor(Math.random() * 5))
        })
      }
      userTrendData.value = trend
    }
  } catch (error) {
    console.error('加载用户趋势数据失败:', error)
    // 使用模拟数据作为降级方案
    generateMockUserTrendData()
  }
}

// 生成模拟用户趋势数据
const generateMockUserTrendData = () => {
  const days = parseInt(userTrendRange.value)
  const trend = []
  for (let i = days; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    trend.push({
      date: `${date.getMonth() + 1}/${date.getDate()}`,
      users: Math.max(0, stats.value.totalUsers - days + i + Math.floor(Math.random() * 10)),
      novels: Math.max(0, stats.value.totalNovels - Math.floor(days / 7) + Math.floor(Math.random() * 3))
    })
  }
  userTrendData.value = trend
}

// 加载小说分类分布数据
const loadCategoryData = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.admin.stats.path,
      params: { type: 'categoryDistribution' }
    })
    if (res.data.categoryDistribution && res.data.categoryDistribution.length > 0) {
      categoryData.value = res.data.categoryDistribution
    } else {
      // 使用模拟数据
      categoryData.value = [
        { name: '玄幻', value: Math.floor(stats.value.totalNovels * 0.25) || 25 },
        { name: '都市', value: Math.floor(stats.value.totalNovels * 0.20) || 20 },
        { name: '言情', value: Math.floor(stats.value.totalNovels * 0.18) || 18 },
        { name: '历史', value: Math.floor(stats.value.totalNovels * 0.15) || 15 },
        { name: '科幻', value: Math.floor(stats.value.totalNovels * 0.12) || 12 },
        { name: '其他', value: Math.floor(stats.value.totalNovels * 0.10) || 10 }
      ]
    }
  } catch (error) {
    console.error('加载分类数据失败:', error)
    // 使用默认分类数据
    categoryData.value = [
      { name: '玄幻', value: 25 }, { name: '都市', value: 20 },
      { name: '言情', value: 18 }, { name: '历史', value: 15 },
      { name: '科幻', value: 12 }, { name: '其他', value: 10 }
    ]
  }
}

// 加载收入趋势数据
const loadIncomeData = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.admin.stats.path,
      params: { type: 'incomeTrend', days: 30 }
    })
    if (res.data.incomeTrend && res.data.incomeTrend.length > 0) {
      incomeData.value = res.data.incomeTrend
    } else {
      // 生成近30天的模拟收入数据
      const income = []
      for (let i = 29; i >= 0; i--) {
        const date = new Date()
        date.setDate(date.getDate() - i)
        income.push({
          date: `${date.getMonth() + 1}/${date.getDate()}`,
          amount: Math.floor(Math.random() * 5000 + 500),
          orders: Math.floor(Math.random() * 50 + 10)
        })
      }
      incomeData.value = income
    }
  } catch (error) {
    console.error('加载收入数据失败:', error)
    generateMockIncomeData()
  }
}

// 生成模拟收入数据
const generateMockIncomeData = () => {
  const income = []
  for (let i = 29; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    income.push({
      date: `${date.getMonth() + 1}/${date.getDate()}`,
      amount: Math.floor(Math.random() * 5000 + 500),
      orders: Math.floor(Math.random() * 50 + 10)
    })
  }
  incomeData.value = income
}

// 加载审核状态分布数据
const loadAuditStatusData = async () => {
  try {
    // 直接从stats中获取审核状态数据
    auditStatusData.value = [
      { name: '待审小说', value: stats.value.pendingNovels || 0, color: '#f56c6c' },
      { name: '待审章节', value: stats.value.pendingChaptersCount || 0, color: '#e6a23c' },
      { name: '待审评论', value: stats.value.pendingCommentsCount || 0, color: '#409eff' },
      { name: '作者申请', value: stats.value.pendingAuthorAppliesCount || 0, color: '#67c23a' }
    ].filter(item => item.value > 0)

    // 如果没有待审核内容，显示空状态提示
    if (auditStatusData.value.length === 0) {
      auditStatusData.value = [
        { name: '已清空', value: 1, color: '#67c23a' }
      ]
    }
  } catch (error) {
    console.error('加载审核状态数据失败:', error)
  }
}

// 更新用户趋势图表（切换时间范围时调用）
const updateUserTrendChart = () => {
  loadChartData()
}

// ==================== 增强版图表初始化 ====================

const initEnhancedCharts = () => {
  // 初始化用户增长趋势图
  if (userTrendChartRef.value && !userTrendChart) {
    userTrendChart = echarts.init(userTrendChartRef.value)
  }

  // 初始化小说分类饼图
  if (categoryPieChartRef.value && !categoryPieChart) {
    categoryPieChart = echarts.init(categoryPieChartRef.value)
  }

  // 初始化收入趋势柱状图
  if (incomeBarChartRef.value && !incomeBarChart) {
    incomeBarChart = echarts.init(incomeBarChartRef.value)
  }

  // 初始化审核状态环形图
  if (auditStatusChartRef.value && !auditStatusChart) {
    auditStatusChart = echarts.init(auditStatusChartRef.value)
  }

  // 更新所有增强图表
  updateEnhancedCharts()
}

// 更新所有增强图表配置
const updateEnhancedCharts = () => {
  updateUserTrendChartOption()
  updateCategoryPieChartOption()
  updateIncomeBarChartOption()
  updateAuditStatusChartOption()
}

// 用户增长趋势图配置
const updateUserTrendChartOption = () => {
  if (!userTrendChart || !userTrendData.value.length) return

  const dates = userTrendData.value.map(d => d.date)
  const userData = userTrendData.value.map(d => d.users)
  const novelData = userTrendData.value.map(d => d.novels)

  userTrendChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' },
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['用户数', '小说数'],
      top: 0,
      textStyle: { color: '#6b7280' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6', type: 'dashed' } },
      axisLabel: { color: '#6b7280' }
    },
    series: [
      {
        name: '用户数',
        type: 'line',
        smooth: true,
        data: userData,
        symbol: 'circle',
        symbolSize: 6,
        itemStyle: { color: '#2d6a4f', borderWidth: 2, borderColor: '#fff' },
        lineStyle: { width: 3, color: '#2d6a4f' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(45, 106, 79, 0.35)' },
            { offset: 1, color: 'rgba(45, 106, 79, 0.05)' }
          ])
        }
      },
      {
        name: '小说数',
        type: 'line',
        smooth: true,
        data: novelData,
        symbol: 'circle',
        symbolSize: 6,
        itemStyle: { color: '#52b788', borderWidth: 2, borderColor: '#fff' },
        lineStyle: { width: 3, color: '#52b788' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(82, 183, 136, 0.35)' },
            { offset: 1, color: 'rgba(82, 183, 136, 0.05)' }
          ])
        }
      }
    ]
  }, true)
}

// 小说分类饼图配置
const updateCategoryPieChartOption = () => {
  if (!categoryPieChart || !categoryData.value.length) return

  categoryPieChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' },
      formatter: '{b}: {c}本 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#6b7280', fontSize: 12 }
    },
    series: [{
      name: '小说分类',
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['38%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 3
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 18,
          fontWeight: 'bold',
          formatter: '{b}\n{d}%'
        }
      },
      labelLine: { show: false },
      data: categoryData.value.map((item, index) => ({
        ...item,
        itemStyle: {
          color: ['#2d6a4f', '#40916c', '#52b788', '#74c69d', '#95d5b2', '#b7e4c7'][index % 6]
        }
      }))
    }]
  }, true)
}

// 收入趋势柱状图配置
const updateIncomeBarChartOption = () => {
  if (!incomeBarChart || !incomeData.value.length) return

  const dates = incomeData.value.map(d => d.date)
  const amounts = incomeData.value.map(d => d.amount)

  incomeBarChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' },
      formatter: (params) => {
        const data = incomeData.value[params[0].dataIndex]
        return `<strong>${data.date}</strong><br/>收入: ¥${data.amount.toLocaleString()}<br/>订单数: ${data.orders}`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: {
        color: '#6b7280',
        fontSize: 10,
        interval: 4,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '金额(元)',
      nameTextStyle: { color: '#9ca3af', fontSize: 11 },
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6', type: 'dashed' } },
      axisLabel: { color: '#6b7280' }
    },
    series: [{
      name: '收入',
      type: 'bar',
      barWidth: '60%',
      data: amounts,
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#2d6a4f' },
          { offset: 1, color: '#74c69d' }
        ])
      },
      emphasis: {
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1b4332' },
            { offset: 1, color: '#40916c' }
          ])
        }
      }
    }]
  }, true)
}

// 审核状态环形图配置
const updateAuditStatusChartOption = () => {
  if (!auditStatusChart || !auditStatusData.value.length) return

  auditStatusChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' },
      formatter: '{b}: {c}项 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#6b7280', fontSize: 12 }
    },
    series: [{
      name: '审核状态',
      type: 'pie',
      radius: ['50%', '75%'],
      center: ['38%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#fff',
        borderWidth: 3
      },
      label: {
        show: true,
        position: 'center',
        formatter: () => {
          const total = auditStatusData.value.reduce((sum, item) => sum + item.value, 0)
          return `{total|${total}}\n{label|待审核}`
        },
        rich: {
          total: {
            fontSize: 28,
            fontWeight: 'bold',
            color: '#2d6a4f',
            lineHeight: 36
          },
          label: {
            fontSize: 13,
            color: '#9ca3af',
            lineHeight: 24
          }
        }
      },
      emphasis: {
        label: { show: true }
      },
      labelLine: { show: false },
      data: auditStatusData.value
    }]
  }, true)
}

const initCharts = () => {
  if (userTrendChartRef.value) {
    userTrendChart = echarts.init(userTrendChartRef.value)
  }
  if (categoryPieChartRef.value) {
    categoryPieChart = echarts.init(categoryPieChartRef.value)
  }
  if (incomeBarChartRef.value) {
    incomeBarChart = echarts.init(incomeBarChartRef.value)
  }
  if (auditStatusChartRef.value) {
    auditStatusChart = echarts.init(auditStatusChartRef.value)
  }

  updateUserTrendChart()
  updateCategoryPieChartOption()
  updateIncomeBarChartOption()
  updateAuditStatusChartOption()
  loadHotNovels()
  loadPurchaseRanking()

  window.addEventListener('resize', handleResize)
}

const updateCharts = () => {
  if (!trendChart || !incomeChart) return

  const last7Days = []
  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    last7Days.push(`${date.getMonth() + 1}/${date.getDate()}`)
  }

  const userTrend = [stats.value.totalUsers - 50, stats.value.totalUsers - 40, stats.value.totalUsers - 30, stats.value.totalUsers - 20, stats.value.totalUsers - 10, stats.value.totalUsers - 5, stats.value.totalUsers]
  const novelTrend = [stats.value.totalNovels - 10, stats.value.totalNovels - 8, stats.value.totalNovels - 6, stats.value.totalNovels - 4, stats.value.totalNovels - 3, stats.value.totalNovels - 2, stats.value.totalNovels]

  trendChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' }
    },
    legend: {
      data: ['用户数', '小说数'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: last7Days,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#6b7280' }
    },
    series: [
      {
        name: '用户数',
        type: 'line',
        smooth: true,
        data: userTrend,
        itemStyle: { color: '#3b82f6' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
          ])
        }
      },
      {
        name: '小说数',
        type: 'line',
        smooth: true,
        data: novelTrend,
        itemStyle: { color: '#10b981' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(16, 185, 129, 0.3)' },
            { offset: 1, color: 'rgba(16, 185, 129, 0.05)' }
          ])
        }
      }
    ]
  })

  incomeChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' }
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        name: '收益分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: stats.value.platformIncome, name: '平台收益', itemStyle: { color: '#3b82f6' } },
          { value: stats.value.authorIncome, name: '作者收益', itemStyle: { color: '#10b981' } }
        ]
      }
    ]
  })
}

const loadHotNovels = async () => {
  hotNovelLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.admin.getHotNovels.path,
      params: { days: parseInt(hotNovelTimeRange.value) }
    })
    hotNovels.value = res.data || []
    updateHotNovelChart()
  } catch (error) {
    console.error('加载小说热度榜失败', error)
  } finally {
    hotNovelLoading.value = false
  }
}

const updateHotNovelChart = () => {
  if (!hotNovelChart || hotNovels.value.length === 0) return

  const titles = hotNovels.value.map(item => item.novelTitle.length > 8 ? item.novelTitle.substring(0, 8) + '...' : item.novelTitle)
  const viewData = hotNovels.value.map(item => item.viewCount || 0)
  const likeData = hotNovels.value.map(item => item.likeCount || 0)
  const favoriteData = hotNovels.value.map(item => item.favoriteCount || 0)

  hotNovelChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' },
      formatter: (params) => {
        const idx = params[0].dataIndex
        const novel = hotNovels.value[idx]
        return `<strong>${novel.novelTitle}</strong><br/>作者: ${novel.author}<br/>阅读: ${novel.viewCount}<br/>点赞: ${novel.likeCount}<br/>收藏: ${novel.favoriteCount}`
      }
    },
    legend: {
      data: ['阅读', '点赞', '收藏'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '20%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: titles,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280', rotate: 15 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#6b7280' }
    },
    series: [
      {
        name: '阅读',
        type: 'bar',
        data: viewData,
        itemStyle: { color: '#3b82f6' },
        barMaxWidth: 40
      },
      {
        name: '点赞',
        type: 'bar',
        data: likeData,
        itemStyle: { color: '#10b981' },
        barMaxWidth: 40
      },
      {
        name: '收藏',
        type: 'bar',
        data: favoriteData,
        itemStyle: { color: '#f59e0b' },
        barMaxWidth: 40
      }
    ]
  })
}

const loadPurchaseRanking = async () => {
  purchaseRankLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.admin.getPurchaseRanking.path,
      params: { days: purchaseTimeRange.value }
    })
    purchaseRanking.value = res.data || []
    updatePurchaseRankChart()
  } catch (error) {
    console.error('加载小说购买榜失败', error)
  } finally {
    purchaseRankLoading.value = false
  }
}

const updatePurchaseRankChart = () => {
  if (!purchaseRankChart || purchaseRanking.value.length === 0) return

  const titles = purchaseRanking.value.map(item => item.novelTitle.length > 8 ? item.novelTitle.substring(0, 8) + '...' : item.novelTitle)
  const purchaseData = purchaseRanking.value.map(item => item.purchaseCount || 0)
  const amountData = purchaseRanking.value.map(item => item.totalAmount || 0)

  purchaseRankChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      textStyle: { color: '#374151' },
      formatter: (params) => {
        const idx = params[0].dataIndex
        const novel = purchaseRanking.value[idx]
        return `<strong>${novel.novelTitle}</strong><br/>作者: ${novel.author}<br/>购买次数: ${novel.purchaseCount}<br/>总金额: ¥${novel.totalAmount}`
      }
    },
    legend: {
      data: ['购买次数', '总金额'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '20%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: titles,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280', rotate: 15 }
    },
    yAxis: [
      {
        type: 'value',
        name: '购买次数',
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: '#f3f4f6' } },
        axisLabel: { color: '#6b7280' }
      },
      {
        type: 'value',
        name: '金额',
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { show: false },
        axisLabel: { color: '#6b7280' }
      }
    ],
    series: [
      {
        name: '购买次数',
        type: 'bar',
        data: purchaseData,
        itemStyle: { color: '#3b82f6' },
        barMaxWidth: 40
      },
      {
        name: '总金额',
        type: 'line',
        yAxisIndex: 1,
        data: amountData,
        itemStyle: { color: '#ef4444' },
        smooth: true
      }
    ]
  })
}

const exportHotNovels = () => {
  if (hotNovels.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  const headers = ['小说名称', '作者', '阅读量', '点赞量', '收藏量']
  const rows = hotNovels.value.map(item => [
    item.novelTitle,
    item.author,
    item.viewCount,
    item.likeCount,
    item.favoriteCount
  ])
  downloadCSV(headers, rows, `小说热度榜_近${hotNovelTimeRange.value}天.csv`)
}

const exportPurchaseRanking = () => {
  if (purchaseRanking.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  const headers = ['小说名称', '作者', '购买次数', '总金额']
  const rows = purchaseRanking.value.map(item => [
    item.novelTitle,
    item.author,
    item.purchaseCount,
    `¥${item.totalAmount}`
  ])
  downloadCSV(headers, rows, `小说购买榜_近${purchaseTimeRange.value}天.csv`)
}

const downloadCSV = (headers, rows, filename) => {
  const csvContent = [headers.join(','), ...rows.map(row => row.join(','))].join('\n')
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}

const handleResize = () => {
  trendChart?.resize()
  incomeChart?.resize()
  hotNovelChart?.resize()
  purchaseRankChart?.resize()
}

watch(showNotifications, (val) => {
  if (val) loadNotifications()
})

watch(stats, () => {
  updateCharts()
}, { deep: true })

onMounted(() => {
  loadStats()
  loadPendingCounts()
  loadUnreadCount()
  updateDateTime()
  initCommentSearchHistory()
  timeInterval = setInterval(updateDateTime, 1000)

  unsubscribe = onAvatarUpdate((data) => {
    if (data?.avatar) {
      handleAvatarUpdate(data.avatar)
    }
  })

  nextTick(() => {
    initCharts()
  })
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  // 销毁旧图表
  trendChart?.dispose()
  incomeChart?.dispose()
  hotNovelChart?.dispose()
  purchaseRankChart?.dispose()
  // 销毁增强图表
  userTrendChart?.dispose()
  categoryPieChart?.dispose()
  incomeBarChart?.dispose()
  auditStatusChart?.dispose()
  // 清除自动刷新定时器
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  if (unsubscribe) {
    unsubscribe()
  }
})
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-primary);
}

.sidebar {
  width: 280px;
  display: flex;
  flex-direction: column;
  background: var(--bg-secondary);
  border-right: 1px solid var(--border-color);
  transition: width var(--transition-normal);
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar.collapsed {
  width: 80px;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  border-bottom: 1px solid var(--border-color);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.brand:hover {
  transform: scale(1.02);
}

.brand-icon {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
}

.brand-icon svg {
  width: 100%;
  height: 100%;
}

.brand-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.brand-name {
  font-size: 18px;
  font-weight: var(--font-weight-bold);
}

.admin-badge {
  font-size: 11px;
  color: var(--text-muted);
  letter-spacing: 0.5px;
}

.collapse-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.collapse-btn:hover {
  background: var(--primary-color);
  border-color: var(--primary-color);
  color: white;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
}

.nav-section-title {
  font-size: 11px;
  font-weight: var(--font-weight-semibold);
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
  padding: 0 12px;
  margin-bottom: 12px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: var(--border-radius);
  cursor: pointer;
  color: var(--text-secondary);
  font-weight: var(--font-weight-medium);
  transition: all var(--transition-fast);
  margin-bottom: 4px;
  position: relative;
}

.nav-item:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.nav-item.active {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-dark));
  color: white;
  box-shadow: var(--shadow-glow);
}

.sidebar.collapsed .nav-item.active {
  position: relative;
}

.sidebar.collapsed .nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 24px;
  background: var(--primary-color);
  border-radius: 0 2px 2px 0;
}

.sidebar.collapsed .nav-item.active .nav-item-icon {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  border-radius: 8px;
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 60%;
  background: white;
  border-radius: 0 2px 2px 0;
}

.nav-item-icon {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.nav-item-text {
  flex: 1;
}

.nav-badge :deep(.el-badge__content) {
  background: var(--danger-color);
}

.nav-item-group {
  margin-bottom: 4px;
}

.nav-submenu {
  margin-left: 20px;
  border-left: 1px dashed var(--border-color);
  padding-left: 8px;
}

.nav-item-child {
  padding: 10px 12px;
  font-size: 13px;
}

.nav-item-child .nav-item-icon {
  width: 16px;
  height: 16px;
}

.submenu-arrow {
  transition: transform var(--transition-fast);
  font-size: 12px;
}

.submenu-arrow.expanded {
  transform: rotate(90deg);
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--border-color);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: var(--bg-tertiary);
  border-radius: var(--border-radius);
  margin-bottom: 12px;
  transition: all var(--transition-fast);
}

.user-card:hover {
  background: var(--bg-hover);
}

.user-card.compact {
  justify-content: center;
  padding: 8px;
}

.user-avatar-wrapper {
  position: relative;
}

.user-avatar-wrapper.loading .user-avatar {
  opacity: 0.6;
}

.user-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  font-weight: var(--font-weight-bold);
  flex-shrink: 0;
  transition: opacity 0.3s ease;
}

.avatar-loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 50%;
}

.loading-spinner {
  animation: spin 1s linear infinite;
  color: var(--primary-color);
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.avatar-status {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 10px;
  height: 10px;
  background: var(--success-color);
  border: 2px solid var(--bg-tertiary);
  border-radius: 50%;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.username {
  font-weight: var(--font-weight-semibold);
  font-size: var(--font-size-sm);
}

.role {
  font-size: 11px;
  color: var(--text-muted);
}

.logout-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px;
  background: transparent;
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  color: var(--text-muted);
  font-size: var(--font-size-sm);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.logout-btn:hover {
  border-color: var(--danger-color);
  color: var(--danger-color);
  background: rgba(239, 68, 68, 0.1);
}

.main-area {
  flex: 1;
  margin-left: 280px;
  display: flex;
  flex-direction: column;
  transition: margin-left var(--transition-normal);
}

.sidebar.collapsed + .main-area {
  margin-left: 80px;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 32px;
  border-bottom: 1px solid var(--border-color);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.mobile-menu-btn {
  display: none;
  width: 40px;
  height: 40px;
  align-items: center;
  justify-content: center;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  color: var(--text-primary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.mobile-menu-btn:hover {
  background: var(--bg-hover);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--text-muted);
  font-size: var(--font-size-sm);
}

.breadcrumb-icon {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-secondary);
  border-radius: var(--border-radius-sm);
}

.separator {
  color: var(--border-color);
}

.breadcrumb .current {
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.topbar-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  padding: 8px 12px;
  border-radius: var(--border-radius);
  transition: all var(--transition-fast);
}

.topbar-btn:hover {
  color: var(--primary-color);
  background: var(--bg-hover);
}

.topbar-btn.icon-btn {
  padding: 8px;
}

.topbar-divider {
  width: 1px;
  height: 24px;
  background: var(--border-color);
}

.notification-badge :deep(.el-badge__content) {
  background: var(--danger-color);
}

.notification-panel {
  max-height: 400px;
  display: flex;
  flex-direction: column;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-color);
}

.notification-header .title {
  font-weight: 600;
  font-size: 14px;
}

.notification-list {
  flex: 1;
  overflow-y: auto;
  max-height: 340px;
}

.empty-notification {
  text-align: center;
  padding: 40px 20px;
  color: var(--text-muted);
  font-size: 14px;
}

.notification-item {
  display: flex;
  gap: 12px;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid var(--border-color);
}

.notification-item:hover {
  background: var(--bg-hover);
}

.notification-item.unread {
  background: rgba(255, 77, 79, 0.05);
}

.notification-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: var(--primary-color);
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-weight: 500;
  font-size: 14px;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.notification-text {
  font-size: 13px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-time {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 4px;
}

.datetime {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
  padding: 8px 12px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
}

.datetime .time {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  font-variant-numeric: tabular-nums;
}

.datetime .date {
  font-size: 11px;
  color: var(--text-muted);
}

.content-wrapper {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
}

.welcome-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32px 40px;
  border-radius: var(--border-radius-xl);
  border: 1px solid var(--border-color);
  margin-bottom: 32px;
  background: linear-gradient(135deg, var(--primary-100), transparent);
  position: relative;
  overflow: hidden;
}

.banner-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-full);
  margin-bottom: 16px;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.badge-dot {
  width: 8px;
  height: 8px;
  background: var(--success-color);
  border-radius: 50%;
  animation: pulse 2s ease-in-out infinite;
}

.banner-content h1 {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  margin-bottom: 8px;
}

.banner-content p {
  color: var(--text-secondary);
  font-size: var(--font-size-base);
}

.banner-illustration {
  position: relative;
  width: 120px;
  height: 120px;
}

.illustration-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  border-radius: 50%;
  opacity: 0.15;
  animation: pulse 3s ease-in-out infinite;
}

.illustration-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 56px;
}

.banner-avatar {
  position: relative;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  font-size: 32px;
  font-weight: bold;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

/* 增强版统计卡片样式 */
.stat-card.enhanced {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  position: relative;
  overflow: hidden;
}

.stat-card.enhanced::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, var(--primary-color), #52b788);
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.stat-card.enhanced:hover::before {
  opacity: 1;
}

.stat-card.enhanced .stat-value,
.stat-card.enhanced .stat-label,
.stat-card.enhanced .stat-footer {
  color: var(--text-primary);
}

.stat-card.enhanced .stat-label {
  color: var(--text-secondary);
}

.stat-card.enhanced .stat-footer {
  color: var(--text-muted);
}

/* 趋势徽章 */
.trend-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: var(--border-radius-full);
  font-weight: var(--font-weight-semibold);
  transition: all var(--transition-fast);
}

.trend-badge.up {
  background: rgba(16, 185, 129, 0.12);
  color: #059669;
}

.trend-badge.down {
  background: rgba(239, 68, 68, 0.12);
  color: #dc2626;
}

.trend-badge.neutral {
  background: var(--bg-tertiary);
  color: var(--text-muted);
}

/* 特殊卡片样式 */
.stat-card.income-card {
  border-left: 4px solid #f59e0b;
}

.stat-card.pending-card {
  cursor: pointer;
  border-left: 4px solid #ef4444;
}

.stat-card.pending-card:hover {
  border-color: #ef4444;
  box-shadow: 0 0 0 2px rgba(239, 68, 68, 0.1);
}

.click-hint {
  color: var(--primary-color) !important;
  font-weight: var(--font-weight-medium);
}

/* 待审核徽章 */
.pending-badge {
  position: absolute;
  top: 16px;
  right: 16px;
}

/* 新图标颜色 - 红黄蓝三色 */
.stat-icon.today-users { background: rgba(59, 130, 246, 0.35); color: #2563eb; }
.stat-icon.today-novels { background: rgba(245, 158, 11, 0.35); color: #d97706; }
.stat-icon.pending { background: rgba(16, 185, 129, 0.35); color: #047857; }
.stat-icon.today { background: rgba(245, 158, 11, 0.35); color: #d97706; }

/* 骨架屏样式 */
.stat-card-skeleton {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius-lg);
  padding: 24px;
}

.skeleton-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.skeleton-text {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 刷新控制区域 */
.banner-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.refresh-control {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: var(--bg-tertiary);
  border-radius: var(--border-radius);
  border: 1px solid var(--border-color);
}

.refresh-btn {
  --el-button-bg-color: var(--primary-color);
  --el-button-border-color: var(--primary-color);
  --el-button-text-color: white;
  --el-button-hover-bg-color: var(--primary-dark);
  --el-button-hover-border-color: var(--primary-dark);
}

.last-update-time {
  font-size: 12px;
  color: var(--text-muted);
  white-space: nowrap;
}

/* 图表容器增强 */
.chart-canvas {
  width: 100%;
  height: 100%;
  min-height: 280px;
}

.time-range-select-mini {
  width: 70px;
}

/* 快捷面板布局 */
.quick-panel-left,
.quick-panel-right {
  display: flex;
  flex-direction: column;
  gap: 24px;
  flex: 1;
}

.quick-panel-left {
  min-width: 0;
}

.quick-panel-right {
  min-width: 0;
}

/* 快捷卡片 */
.quick-card {
  padding: 20px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  backdrop-filter: blur(var(--blur-lg));
}

/* 待审核快捷入口 */
.pending-quick-card {
  border-left: 4px solid #f59e0b;
}

.pending-total-badge {
  margin-left: auto;
}

.pending-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-top: 16px;
}

.pending-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: var(--border-radius);
  background: var(--bg-tertiary);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 1px solid transparent;
}

.pending-item:hover {
  background: var(--bg-hover);
  border-color: var(--primary-color);
  transform: translateX(4px);
}

.pending-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius);
  font-size: 18px;
  flex-shrink: 0;
}

.pending-icon.novels { background: rgba(239, 68, 68, 0.12); color: #ef4444; }
.pending-icon.chapters { background: rgba(245, 158, 11, 0.12); color: #f59e0b; }
.pending-icon.comments { background: rgba(59, 130, 246, 0.12); color: #3b82f6; }
.pending-icon.authors { background: rgba(16, 185, 129, 0.12); color: #10b981; }

.pending-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.pending-count {
  font-size: 20px;
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  line-height: 1.2;
}

.pending-label {
  font-size: 12px;
  color: var(--text-muted);
}

.pending-arrow {
  color: var(--text-muted);
  transition: transform var(--transition-fast);
}

.pending-item:hover .pending-arrow {
  transform: translateX(4px);
  color: var(--primary-color);
}

/* 列表内容通用样式 */
.list-content {
  max-height: 320px;
  overflow-y: auto;
  margin-top: 12px;
}

.list-content::-webkit-scrollbar {
  width: 6px;
}

.list-content::-webkit-scrollbar-track {
  background: transparent;
}

.list-content::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: 3px;
}

.list-content::-webkit-scrollbar-thumb:hover {
  background: var(--text-muted);
}

.list-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
  transition: background var(--transition-fast);
}

.list-item:last-child {
  border-bottom: none;
}

.list-item:hover {
  background: var(--bg-hover);
  margin: 0 -12px;
  padding: 12px;
  border-radius: var(--border-radius);
  border-bottom-color: transparent;
}

.item-rank {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius);
  background: var(--bg-tertiary);
  font-size: 13px;
  font-weight: var(--font-weight-bold);
  color: var(--text-muted);
  flex-shrink: 0;
}

.item-rank.top3 {
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  color: white;
}

.item-avatar {
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-desc {
  font-size: 12px;
  color: var(--text-muted);
}

/* 小说排行特殊样式 */
.novel-item {
  cursor: pointer;
}

.novel-cover-wrapper {
  width: 40px;
  height: 54px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.novel-cover-mini {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.novel-title {
  max-width: 140px;
}

.novel-stats {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-muted);
}

/* 增强版快捷操作面板 */
.quick-actions-enhanced {
  padding: 24px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  backdrop-filter: blur(var(--blur-lg));
}

.action-grid-enhanced {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 16px;
}

.action-item-enhanced {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 20px 16px;
  border-radius: var(--border-radius-lg);
  background: var(--bg-tertiary);
  cursor: pointer;
  transition: all var(--transition-normal);
  border: 2px solid transparent;
}

.action-item-enhanced:hover {
  background: var(--bg-hover);
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--primary-color);
}

.action-item-enhanced .action-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-lg);
  font-size: 26px;
  transition: all var(--transition-fast);
}

.action-item-enhanced:hover .action-icon {
  transform: scale(1.1);
}

.action-item-enhanced .action-icon.novels { background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.25)); color: #ef4444; }
.action-item-enhanced .action-icon.users { background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.25)); color: #3b82f6; }
.action-item-enhanced .action-icon.orders { background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.25)); color: #10b981; }
.action-item-enhanced .action-icon.site { background: linear-gradient(135deg, rgba(139, 92, 246, 0.15), rgba(139, 92, 246, 0.25)); color: #8b5cf6; }

.action-text {
  text-align: center;
}

.action-title {
  display: block;
  font-size: 14px;
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: 4px;
}

.action-desc {
  display: block;
  font-size: 12px;
  color: var(--text-muted);
}

/* 章节图标颜色增强 */
.section-icon.trend { background: rgba(45, 106, 79, 0.12); color: #2d6a4f; }
.section-icon.pie { background: rgba(82, 183, 136, 0.12); color: #52b788; }
.section-icon.income-chart { background: rgba(245, 158, 11, 0.12); color: #f59e0b; }
.section-icon.audit { background: rgba(239, 68, 68, 0.12); color: #ef4444; }
.section-icon.warning { background: rgba(245, 158, 11, 0.12); color: #f59e0b; }
.section-icon.hot { background: rgba(239, 68, 68, 0.12); color: #ef4444; }
.section-icon.orders { background: rgba(16, 185, 129, 0.12); color: #10b981; }
.section-icon.operation { background: rgba(59, 130, 246, 0.12); color: #3b82f6; }

.stat-card {
  padding: 24px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--color-ink-light);
  background: linear-gradient(135deg, var(--color-ink-light), var(--color-ink));
  transition: all var(--transition-normal);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.stat-card .stat-value,
.stat-card .stat-label,
.stat-card .stat-footer,
.stat-card .action-link {
  color: white;
}

.stat-card .stat-trend {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.stat-card .stat-icon {
  background: rgba(255, 255, 255, 0.25);
  color: white;
}

.stat-card .action-link:hover {
  color: var(--color-paper);
}

.stat-card.highlight {
  background: linear-gradient(135deg, var(--color-ink), var(--color-ink-dark));
  border: 2px solid var(--color-ink);
  box-shadow: var(--shadow-glow);
}

.stat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius);
  font-size: 28px;
}

.stat-icon.users { background: rgba(59, 130, 246, 0.35); color: #1d4ed8; }
.stat-icon.novels { background: rgba(16, 185, 129, 0.35); color: #047857; }
.stat-icon.income { background: rgba(236, 72, 153, 0.35); color: #be185d; }

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  padding: 4px 10px;
  border-radius: var(--border-radius-full);
  background: var(--bg-tertiary);
  color: var(--text-muted);
  font-weight: var(--font-weight-medium);
}

.stat-trend.up {
  background: rgba(16, 185, 129, 0.15);
  color: var(--success-color);
}

.stat-trend.neutral {
  background: var(--bg-tertiary);
}

.stat-body {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 12px;
}

.stat-value {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-extrabold);
  font-variant-numeric: tabular-nums;
}

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--text-muted);
}

.stat-footer {
  font-size: var(--font-size-sm);
  color: var(--text-muted);
}

.action-link {
  color: white;
  cursor: pointer;
  text-decoration: underline;
  transition: opacity var(--transition-fast);
}

.action-link:hover {
  opacity: 0.8;
}

.dashboard-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
}

.chart-section {
  padding: 24px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  backdrop-filter: blur(var(--blur-lg));
}

.chart-container {
  width: 100%;
  height: 300px;
}

.chart-container-with-actions {
  position: relative;
}

.time-range-select {
  width: 100px;
}

.export-btn-wrapper {
  position: absolute;
  top: 0;
  right: 0;
  z-index: 10;
}

.recent-section,
.quick-actions {
  padding: 24px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  backdrop-filter: blur(var(--blur-lg));
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-title-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--primary-100);
  color: var(--primary-color);
  border-radius: var(--border-radius);
  font-size: 18px;
}

.section-header h3 {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
}

.view-all-btn {
  gap: 4px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  transition: all var(--transition-fast);
}

.order-item:hover {
  background: var(--bg-hover);
}

.order-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.order-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  font-weight: var(--font-weight-bold);
}

.user-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-detail .name {
  font-weight: var(--font-weight-medium);
  font-size: var(--font-size-sm);
}

.user-detail .novel {
  font-size: 12px;
  color: var(--text-muted);
}

.order-info {
  text-align: right;
}

.order-amount {
  font-weight: var(--font-weight-semibold);
  color: var(--success-color);
  font-size: var(--font-size-sm);
}

.order-time {
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 2px;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 1px solid transparent;
}

.action-item:hover {
  background: var(--bg-hover);
  border-color: var(--border-color);
  transform: translateY(-2px);
}

.action-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius);
  font-size: 24px;
}

.action-icon.novels { background: var(--primary-100); color: var(--primary-color); }
.action-icon.users { background: rgba(16, 185, 129, 0.15); color: var(--success-color); }
.action-icon.orders { background: rgba(236, 72, 153, 0.15); color: var(--secondary-color); }
.action-icon.site { background: rgba(245, 158, 11, 0.15); color: var(--warning-color); }

.action-item span {
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--text-secondary);
}

.page-header {
  margin-bottom: 24px;
}

.page-title-section h2 {
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  margin-bottom: 8px;
}

.page-title-section p {
  color: var(--text-muted);
  font-size: var(--font-size-sm);
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-color);
  margin-bottom: 24px;
  background: var(--bg-card);
  backdrop-filter: blur(var(--blur-lg));
  gap: 16px;
}

.filter-left {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.filter-select {
  width: 160px;
}

.filter-input {
  width: 280px;
}

.search-btn {
  flex-shrink: 0;
  gap: 6px;
  height: 40px;
  padding: 0 20px;
  font-size: 14px;
  font-weight: 500;
}

.refund-dialog-content {
  padding: 8px 0;
}

.refund-order-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-row .label {
  color: var(--text-muted);
  font-size: var(--font-size-sm);
  min-width: 70px;
}

.info-row .value {
  font-weight: var(--font-weight-medium);
}

.info-row .amount {
  color: var(--success-color);
  font-weight: var(--font-weight-semibold);
}

.warning-text {
  color: var(--danger-color);
  font-size: var(--font-size-sm);
  margin-bottom: 16px;
  padding: 10px;
  background: rgba(239, 68, 68, 0.1);
  border-radius: var(--border-radius);
}

.table-container {
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-color);
  overflow: hidden;
  background: var(--bg-card);
  backdrop-filter: blur(var(--blur-lg));
}

.modern-table :deep(.el-table__header-wrapper) {
  background: var(--bg-secondary);
}

.modern-table :deep(.el-table__header th) {
  background: transparent;
  font-weight: var(--font-weight-semibold);
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
}

.modern-table :deep(.el-table__body tr:hover > td) {
  background: var(--bg-hover);
}

.novel-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.novel-cover {
  width: 48px;
  height: 64px;
  object-fit: cover;
  border-radius: var(--border-radius-sm);
}

.novel-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.novel-title {
  font-weight: var(--font-weight-medium);
}

.novel-author {
  font-size: 12px;
  color: var(--text-muted);
}

.category-tag {
  background: var(--primary-100);
  color: var(--primary-color);
  border: none;
}

.price.free {
  color: var(--success-color);
  font-weight: var(--font-weight-medium);
}

.status-tag {
  border-radius: var(--border-radius-full);
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.action-btn {
  border-radius: var(--border-radius-sm);
}

.action-btn.approve {
  background: linear-gradient(135deg, var(--success-color), var(--success-dark));
  border: none;
}

.action-btn.reject {
  background: linear-gradient(135deg, var(--danger-color), var(--danger-dark));
  border: none;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-cell .user-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  font-weight: var(--font-weight-bold);
  overflow: hidden;
}

.user-cell .user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-cell .user-avatar-wrapper {
  position: relative;
  display: inline-flex;
}

.user-cell .user-avatar-wrapper.loading .user-avatar {
  opacity: 0.5;
}

.user-cell .avatar-loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 50%;
}

.user-cell .loading-spinner {
  font-size: 20px;
  color: white;
  animation: spin 1s linear infinite;
}

.user-cell .user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-cell .username {
  font-weight: var(--font-weight-medium);
}

.user-cell .email {
  font-size: 12px;
  color: var(--text-muted);
}

.balance {
  font-weight: var(--font-weight-medium);
  color: var(--accent-color);
}

.role-tag {
  border-radius: var(--border-radius-full);
}

.amount {
  font-weight: var(--font-weight-semibold);
  color: var(--success-color);
}

.pagination-wrapper {
  padding: 16px 20px;
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: flex-end;
}

.modern-dialog :deep(.el-dialog) {
  border-radius: var(--border-radius-xl);
}

.reject-dialog-content,
.apply-detail-content {
  padding: 8px 0;
}

.apply-detail-content .parent-comment {
  background: var(--bg-secondary);
  padding: 12px;
  border-radius: var(--border-radius);
  color: var(--text-secondary);
  font-size: 13px;
}

.apply-preview {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  margin-bottom: 20px;
}

.apply-preview .user-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.apply-preview .username {
  font-weight: var(--font-weight-semibold);
  font-size: var(--font-size-base);
}

.apply-time {
  font-size: var(--font-size-sm);
  color: var(--text-muted);
}

.detail-item {
  display: flex;
  margin-bottom: 16px;
}

.detail-item .label {
  width: 80px;
  flex-shrink: 0;
  color: var(--text-muted);
  font-size: var(--font-size-sm);
}

.detail-item .value {
  flex: 1;
  font-size: var(--font-size-sm);
}

.reason-content {
  flex: 1;
  margin: 0;
  padding: 12px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  font-size: var(--font-size-sm);
  line-height: 1.6;
}

.reason-content.reject {
  background: rgba(245, 108, 108, 0.1);
  color: var(--danger-color);
}

.novel-detail-header {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
}

.novel-cover-large {
  width: 120px;
  height: 160px;
  object-fit: cover;
  border-radius: var(--border-radius);
}

.cover-upload-wrapper {
  position: relative;
  display: inline-block;
}

.cover-upload-wrapper .novel-cover-large {
  transition: opacity 0.3s;
}

.cover-upload-wrapper:hover .novel-cover-large {
  opacity: 0.7;
}

.cover-upload-wrapper .change-cover-btn {
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  opacity: 0;
  transition: opacity 0.3s;
}

.cover-upload-wrapper:hover .change-cover-btn {
  opacity: 1;
}

.cover-upload-dialog-content {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

.novel-info-large {
  flex: 1;
}

.novel-info-large h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
}

.novel-info-large .author-name {
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.novel-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.novel-meta .price {
  color: var(--primary-color);
  font-weight: 500;
}

.novel-stats {
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
}

.chapter-content-preview {
  max-height: 300px;
  overflow-y: auto;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  font-size: var(--font-size-sm);
  line-height: 1.8;
  white-space: pre-wrap;
}

.reject-section {
  margin-top: 16px;
}

.audit-tip {
  margin-bottom: 16px;
}

.chapter-audit-tip {
  margin-bottom: 0;
}

.reason-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
  max-width: 250px;
}

.role-dialog-content {
  padding: 8px 0;
}

.user-preview {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  margin-bottom: 20px;
}

.preview-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  font-weight: var(--font-weight-bold);
}

.user-preview .user-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-preview .username {
  font-weight: var(--font-weight-semibold);
  font-size: var(--font-size-base);
}

.current-role {
  font-size: var(--font-size-sm);
  color: var(--text-muted);
}

.role-radio-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.role-radio {
  width: 100%;
  padding: 14px 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  margin: 0;
  transition: all var(--transition-fast);
}

.role-radio:hover {
  background: var(--bg-hover);
}

.role-radio :deep(.el-radio__input.is-checked + .el-radio__label) {
  color: var(--primary-color);
}

.role-option {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.role-name {
  font-weight: var(--font-weight-medium);
}

.role-desc {
  font-size: 12px;
  color: var(--text-muted);
}

.fade-enter-active, .fade-leave-active {
  transition: opacity var(--transition-fast);
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

.slide-enter-active, .slide-leave-active {
  transition: all var(--transition-fast);
  overflow: hidden;
}

.slide-enter-from, .slide-leave-to {
  opacity: 0;
  max-height: 0;
}

.slide-enter-to, .slide-leave-from {
  max-height: 500px;
}

.page-fade-enter-active, .page-fade-leave-active {
  transition: all var(--transition-normal);
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .dashboard-row {
    grid-template-columns: 1fr;
  }

  /* 增强版响应式 - 1200px以下 */
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .quick-panel-left,
  .quick-panel-right {
    flex: none;
  }

  .action-grid-enhanced {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1024px) {
  .sidebar {
    transform: translateX(-100%);
  }

  .sidebar.collapsed {
    transform: translateX(-100%);
  }

  .main-area {
    margin-left: 0;
  }

  .sidebar.collapsed + .main-area {
    margin-left: 0;
  }

  .mobile-menu-btn {
    display: flex;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  /* 增强版响应式 - 1024px以下 */
  .banner-right {
    flex-direction: column;
    align-items: flex-end;
    gap: 12px;
  }

  .refresh-control {
    width: 100%;
    justify-content: space-between;
  }
}

@media (max-width: 768px) {
  .topbar {
    padding: 12px 20px;
  }

  .content-wrapper {
    padding: 20px;
  }

  .filter-bar {
    flex-direction: column;
    gap: 16px;
  }

  .filter-left {
    flex-wrap: wrap;
  }

  /* 增强版响应式 - 768px以下 */
  .stats-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .dashboard-row {
    gap: 16px;
  }

  .pending-grid {
    grid-template-columns: 1fr;
  }

  .action-grid-enhanced {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .action-item-enhanced {
    padding: 16px 12px;
  }

  .chart-container,
  .chart-canvas {
    min-height: 240px !important;
    height: 250px !important;
  }

  .welcome-banner {
    flex-direction: column;
    text-align: center;
  }

  .banner-right {
    align-items: center;
    width: 100%;
  }

  .refresh-control {
    justify-content: center;
  }

  .list-content {
    max-height: 280px;
  }

  .novel-title {
    max-width: 100px;
  }
}

@media (max-width: 767px) {
  .admin-layout {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    height: auto;
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: auto;
    z-index: 200;
    transform: translateY(-100%);
    transition: transform 0.3s ease;
    border-right: none;
    border-bottom: 1px solid var(--border-color);
  }
  
  .sidebar.mobile-open {
    transform: translateY(0);
    height: auto;
    max-height: 70vh;
    overflow-y: auto;
  }
  
  .sidebar-header {
    padding: 12px 16px;
  }
  
  .brand-icon {
    width: 32px;
    height: 32px;
  }
  
  .brand-name {
    font-size: 16px;
  }
  
  .collapse-btn {
    display: none;
  }
  
  .sidebar-nav {
    padding: 12px;
  }
  
  .nav-section-title {
    font-size: 11px;
    padding: 8px 12px;
  }
  
  .nav-item {
    padding: 10px 12px;
    font-size: 13px;
  }
  
  .nav-item .el-icon {
    font-size: 18px;
  }
  
  .main-area {
    margin-left: 0;
    margin-top: 0;
    padding-top: 56px;
  }
  
  .topbar {
    padding: 10px 12px;
    height: 56px;
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    z-index: 100;
    background: var(--bg-secondary);
    border-bottom: 1px solid var(--border-color);
  }
  
  .mobile-menu-btn {
    display: flex;
    width: 36px;
    height: 36px;
  }
  
  .topbar-title {
    font-size: 15px;
  }
  
  .topbar-actions .user-name {
    display: none;
  }
  
  .content-wrapper {
    padding: 12px;
  }
  
  .page-title {
    font-size: 18px;
    margin-bottom: 16px;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
  
  .stat-card {
    padding: 14px;
  }
  
  .stat-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .stat-label {
    font-size: 11px;
  }
  
  .dashboard-row {
    gap: 12px;
  }
  
  .chart-card {
    padding: 14px;
  }
  
  .chart-card h3 {
    font-size: 14px;
  }
  
  .filter-bar {
    flex-direction: column;
    gap: 16px;
    padding: 12px;
  }
  
  .filter-left {
    flex-direction: column;
    width: 100%;
    gap: 12px;
  }
  
  .filter-left .el-input,
  .filter-left .el-select {
    width: 100%;
  }
  
  .filter-right {
    width: 100%;
    justify-content: flex-end;
  }
  
  .data-table {
    font-size: 12px;
  }
  
  .data-table :deep(.el-table__header th) {
    padding: 8px 0;
    font-size: 12px;
  }
  
  .data-table :deep(.el-table__body td) {
    padding: 10px 0;
  }
  
  .data-table :deep(.cell) {
    padding: 0 8px;
  }
  
  .pagination-wrapper {
    padding: 12px;
    flex-direction: column;
    gap: 10px;
  }
  
  .pagination-wrapper .el-pagination {
    justify-content: center;
  }
  
  .modern-dialog {
    width: 95% !important;
    max-width: 95% !important;
    margin: 5vh auto !important;
  }
  
  .modern-dialog .el-dialog__body {
    padding: 16px;
    max-height: 50vh;
    overflow-y: auto;
  }
  
  .apply-detail-content {
    padding: 0;
  }
  
  .detail-item {
    padding: 10px 0;
    flex-direction: column;
    gap: 4px;
  }
  
  .detail-item .label {
    font-size: 12px;
  }
  
  .detail-item .value {
    font-size: 13px;
  }
  
  .novel-detail-header {
    flex-direction: column;
    gap: 16px;
  }
  
  .novel-detail-cover {
    width: 100px;
    height: 140px;
    margin: 0 auto;
  }
  
  .chapter-content-preview {
    max-height: 200px;
    font-size: 13px;
  }
  
  .reject-section {
    padding: 12px 0;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    flex-direction: row;
    justify-content: flex-start;
    gap: 12px;
  }
  
  .filter-right .el-button {
    padding: 6px 12px;
    font-size: 12px;
  }
  
  .data-table :deep(.el-button) {
    padding: 4px 8px;
    font-size: 11px;
  }
  
  .modern-dialog .el-dialog__footer {
    padding: 12px;
  }
  
  .modern-dialog .el-dialog__footer .el-button {
    padding: 8px 16px;
    font-size: 13px;
  }
}

.sidebar-overlay {
  display: none;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 150;
}

@media (max-width: 767px) {
  .sidebar-overlay.show {
    display: block;
  }
}

.stat-icon.authors { background: rgba(139, 92, 246, 0.2); color: #7c3aed; }
.stat-icon.today { background: rgba(245, 158, 11, 0.2); color: #d97706; }

.ai-assistant-section {
  margin-top: 24px;
  padding: 24px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  backdrop-filter: blur(var(--blur-lg));
}

.section-icon.ai {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.ai-assistant-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.ai-messages {
  max-height: 400px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-right: 8px;
}

.ai-messages::-webkit-scrollbar {
  width: 6px;
}

.ai-messages::-webkit-scrollbar-track {
  background: var(--bg-tertiary);
  border-radius: 3px;
}

.ai-messages::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: 3px;
}

.ai-message {
  display: flex;
  gap: 12px;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.ai-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 18px;
  flex-shrink: 0;
}

.ai-content {
  flex: 1;
  padding: 12px 16px;
  border-radius: 12px;
  max-width: 80%;
}

.ai-message-assistant .ai-content {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-top-left-radius: 4px;
}

.ai-message-user .ai-content {
  background: var(--primary-color);
  color: white;
  margin-left: auto;
  border-top-right-radius: 4px;
}

.ai-message-user {
  flex-direction: row-reverse;
}

.ai-content p {
  margin: 0 0 8px 0;
  line-height: 1.6;
  white-space: pre-wrap;
}

.ai-content p:last-child {
  margin-bottom: 0;
}

.ai-content ul {
  margin: 8px 0;
  padding-left: 20px;
}

.ai-content li {
  margin: 4px 0;
}

.ai-typing {
  display: flex;
  gap: 4px;
  align-items: center;
}

.ai-typing span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-muted);
  animation: typing 1.4s infinite;
}

.ai-typing span:nth-child(2) {
  animation-delay: 0.2s;
}

.ai-typing span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.7;
  }
  30% {
    transform: translateY(-6px);
    opacity: 1;
  }
}

.ai-input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.ai-input {
  flex: 1;
}

.ai-input :deep(.el-textarea__inner) {
  resize: none;
  border-radius: 12px;
  padding: 12px 16px;
  font-size: 14px;
}

.ai-send-btn {
  height: 48px;
  width: 48px;
  border-radius: 50%;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.status-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-indicator {
  min-width: 42px;
  text-align: center;
}

.comments-page {
  padding: 0;
}

.filter-right {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  align-items: center;
}

.novel-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.novel-cell .novel-title {
  font-weight: var(--font-weight-medium);
  max-width: 160px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.novel-cell .novel-id {
  font-size: 12px;
  color: var(--text-muted);
}

.user-avatar-mini {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  font-size: 12px;
  flex-shrink: 0;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-cell .username-text {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.content-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.content-cell .reply-badge {
  display: inline-block;
  font-size: 10px;
  padding: 1px 6px;
  background: var(--info-bg);
  color: var(--info-color);
  border-radius: 2px;
  width: fit-content;
}

.content-cell .content-text {
  max-width: 220px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.content-cell .parent-content {
  font-size: 12px;
  color: var(--text-muted);
  font-style: italic;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.like-count {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--warning-color);
}

.search-history-section {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius);
  border: 1px solid var(--border-color);
}

.search-history-label {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-muted);
  font-size: 13px;
}

.search-history-tag {
  cursor: pointer;
}

.batch-delete-btn {
  gap: 6px;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

.news-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.news-cover {
  width: 60px;
  height: 80px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}

.news-cover-placeholder {
  width: 60px;
  height: 80px;
  border-radius: 6px;
  background: var(--bg-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
  flex-shrink: 0;
}

.news-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.news-title {
  font-weight: 500;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.news-summary {
  font-size: 12px;
  color: var(--text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.news-preview-content {
  padding: 8px 0;
}

.preview-header {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.preview-cover {
  width: 120px;
  height: 160px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.preview-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.preview-title {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
}

.preview-info {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--text-muted);
  font-size: 14px;
}

.preview-summary {
  padding: 12px;
  background: var(--bg-tertiary);
  border-radius: 8px;
  margin-bottom: 16px;
}

.preview-body {
  line-height: 1.8;
  color: var(--text-primary);
}

.news-cover-preview {
  width: 100px;
  height: 133px;
  border-radius: 6px;
  object-fit: cover;
}
</style>





