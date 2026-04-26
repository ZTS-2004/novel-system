<template>
  <div class="user-center-container">
    <header class="header">
      <div class="header-inner">
        <div
          class="logo"
          @click="$router.push('/home')"
        >
          <AppLogo
            title="墨韵"
            subtitle="书阁"
          />
        </div>
        <div class="header-actions">
          <el-button
            text
            class="nav-btn"
            @click="$router.push('/home')"
          >
            <el-icon><HomeFilled /></el-icon>
            首页
          </el-button>
          <el-button
            v-if="userStore.isAuthor || userStore.isAdmin"
            text
            class="nav-btn"
            @click="$router.push('/author')"
          >
            <el-icon><Edit /></el-icon>
            作者中心
          </el-button>
          <el-button
            v-if="userStore.isAdmin"
            text
            class="nav-btn"
            @click="goToAdmin"
          >
            <el-icon><Setting /></el-icon>
            管理后台
          </el-button>
          <NotificationBell />
          <el-button
            text
            class="nav-btn logout-btn"
            @click="handleLogout"
          >
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </div>
    </header>

    <main class="main-content">
      <section class="profile-section">
        <div class="profile-card">
          <div class="profile-header">
            <div class="profile-avatar">
              <input
                ref="avatarInputRef"
                type="file"
                accept="image/jpeg,image/png,image/jpg"
                style="display: none"
                @change="handleAvatarChange"
              >
              <div
                class="avatar-uploader"
                @click="triggerAvatarUpload"
              >
                <el-avatar
                  :size="64"
                  class="avatar"
                  :src="getFileUrl(userStore.user?.avatar)"
                >
                  <template v-if="!userStore.user?.avatar">
                    {{ userStore.user?.username?.charAt(0)?.toUpperCase() }}
                  </template>
                </el-avatar>
                <div class="avatar-overlay">
                  <el-icon><Edit /></el-icon>
                  <span>更换</span>
                </div>
              </div>
            </div>
            <div class="profile-info">
              <h1 class="username">
                {{ userStore.user?.username }}
              </h1>
              <div class="user-role">
                <el-tag
                  v-if="userStore.isAdmin"
                  type="danger"
                  size="small"
                >
                  管理员
                </el-tag>
                <el-tag
                  v-else-if="userStore.isAuthor"
                  type="warning"
                  size="small"
                >
                  作者
                </el-tag>
                <el-tag
                  v-else
                  type="primary"
                  size="small"
                >
                  读者
                </el-tag>
                <el-button 
                  v-if="!userStore.isAdmin && !userStore.isAuthor && !authorApplyStatus" 
                  type="primary" 
                  size="small" 
                  plain
                  @click="showAuthorApply = true"
                >
                  申请成为作者
                </el-button>
                <el-tag 
                  v-if="authorApplyStatus && authorApplyStatus.status === 0" 
                  type="warning" 
                  size="small"
                >
                  作者申请审核中
                </el-tag>
                <el-button 
                  v-if="authorApplyStatus && authorApplyStatus.status === 2" 
                  type="primary" 
                  size="small" 
                  plain
                  @click="showApplyResult = true"
                >
                  申请被拒绝（查看原因）
                </el-button>
              </div>
            </div>
          </div>
          
          <div class="wallet-card">
            <div class="wallet-info">
              <span class="wallet-label">我的钱包</span>
              <div class="wallet-balance">
                <span class="balance-value">{{ balance }}</span>
                <span class="balance-unit">书币</span>
              </div>
              <div class="wallet-balance-detail">
                <span class="balance-recharge">充值余额: {{ rechargeBalance }}</span>
                <span class="balance-gift">赠送余额: {{ giftBalance }}</span>
              </div>
            </div>
            <el-button
              type="primary"
              class="recharge-btn"
              @click="showRecharge = true"
            >
              <el-icon><Plus /></el-icon>
              充值
            </el-button>
            <el-button
              type="warning"
              class="vip-btn"
              @click="$router.push('/user/vip')"
            >
              <el-icon><Star /></el-icon>
              VIP
            </el-button>
          </div>
        </div>
      </section>

      <section class="stats-section">
        <div
          class="stat-card"
          @click="activeTab = 'favorites'"
        >
          <div class="stat-icon">
            <el-icon><Star /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ favorites.length }}</span>
            <span class="stat-label">我的书架</span>
          </div>
        </div>
        <div
          class="stat-card"
          @click="activeTab = 'purchased'"
        >
          <div class="stat-icon">
            <el-icon><ShoppingBag /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ purchased.length }}</span>
            <span class="stat-label">已购小说</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">
            <el-icon><Reading /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ readingDays }}</span>
            <span class="stat-label">阅读天数</span>
          </div>
        </div>
      </section>

      <section class="content-section">
        <div class="tabs-header">
          <div
            :class="['tab-item', { active: activeTab === 'favorites' }]"
            @click="activeTab = 'favorites'"
          >
            <el-icon><Star /></el-icon>
            <span>我的书架</span>
          </div>
          <div
            :class="['tab-item', { active: activeTab === 'purchased' }]"
            @click="activeTab = 'purchased'"
          >
            <el-icon><ShoppingBag /></el-icon>
            <span>已购小说</span>
          </div>
          <div
            :class="['tab-item', { active: activeTab === 'history' }]"
            @click="activeTab = 'history'"
          >
            <el-icon><Clock /></el-icon>
            <span>阅读历史</span>
          </div>
          <div
            :class="['tab-item', { active: activeTab === 'recommendations' }]"
            @click="activeTab = 'recommendations'"
          >
            <el-icon><Star /></el-icon>
            <span>猜你喜欢</span>
          </div>
          <div
            :class="['tab-item', { active: activeTab === 'orders' }]"
            @click="activeTab = 'orders'"
          >
            <el-icon><Tickets /></el-icon>
            <span>订单记录</span>
          </div>
          <div
            :class="['tab-item', { active: activeTab === 'settings' }]"
            @click="activeTab = 'settings'"
          >
            <el-icon><Setting /></el-icon>
            <span>账户设置</span>
          </div>
          <div
            :class="['tab-item', { active: activeTab === 'feedback' }]"
            @click="activeTab = 'feedback'"
          >
            <el-icon><Warning /></el-icon>
            <span>意见反馈</span>
          </div>
          <div
            :class="['tab-item', { active: activeTab === 'notifications' }]"
            @click="activeTab = 'notifications'"
          >
            <el-icon><Bell /></el-icon>
            <span>消息通知</span>
            <el-badge
              v-if="notificationUnreadCount > 0"
              :value="notificationUnreadCount"
              :max="99"
              class="tab-badge"
            />
          </div>
        </div>

        <div class="tab-content">
          <div
            v-show="activeTab === 'favorites'"
            class="panel"
          >
            <div
              v-if="favoritesLoading"
              class="loading-state"
            >
              <el-icon class="loading-icon">
                <Loading />
              </el-icon>
              <span>加载中...</span>
            </div>
            <el-empty
              v-else-if="favorites.length === 0"
              description="书架空空如也"
            >
              <el-button
                type="primary"
                @click="$router.push('/home')"
              >
                去发现好书
              </el-button>
            </el-empty>
            <div
              v-else
              class="novel-list"
            >
              <div
                v-for="novel in favorites"
                :key="novel.id"
                class="novel-item"
                @click="goNovelDetail(novel.id)"
              >
                <div class="novel-cover">
                  <img
                    v-if="novel.cover && !novel._coverError"
                    :src="getFileUrl(novel.cover)"
                    :alt="novel.title"
                    class="cover-img"
                    loading="lazy"
                    @error="novel._coverError = true"
                  >
                  <img
                    v-else
                    src="/default-cover.jpg"
                    :alt="novel.title"
                    class="cover-img"
                    loading="lazy"
                  >
                </div>
                <div class="novel-info">
                  <h3 class="novel-title">
                    {{ novel.title }}
                  </h3>
                  <p class="novel-author">
                    {{ novel.authorName }}
                  </p>
                </div>
                <el-button
                  type="danger"
                  size="small"
                  text
                  @click.stop="removeFavorite(novel.id)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>

          <div
            v-show="activeTab === 'purchased'"
            class="panel"
          >
            <div
              v-if="purchasedLoading"
              class="loading-state"
            >
              <el-icon class="loading-icon">
                <Loading />
              </el-icon>
              <span>加载中...</span>
            </div>
            <el-empty
              v-else-if="purchased.length === 0"
              description="还没有购买任何小说"
            >
              <el-button
                type="primary"
                @click="$router.push('/home')"
              >
                去发现好书
              </el-button>
            </el-empty>
            <div
              v-else
              class="novel-list"
            >
              <div
                v-for="novel in purchased"
                :key="novel.id"
                class="novel-item"
                @click="goNovelDetail(novel.id)"
              >
                <div class="novel-cover">
                  <img
                    v-if="novel.cover && !novel._coverError"
                    :src="getFileUrl(novel.cover)"
                    :alt="novel.title"
                    class="cover-img"
                    loading="lazy"
                    @error="novel._coverError = true"
                  >
                  <img
                    v-else
                    src="/default-cover.jpg"
                    :alt="novel.title"
                    class="cover-img"
                    loading="lazy"
                  >
                  <span class="purchased-badge">已购</span>
                </div>
                <div class="novel-info">
                  <h3 class="novel-title">
                    {{ novel.title }}
                  </h3>
                  <p class="novel-author">
                    {{ novel.authorName }}
                  </p>
                </div>
              </div>
            </div>
          </div>

          <div
            v-show="activeTab === 'history'"
            class="panel"
          >
            <div
              v-if="historyLoading"
              class="loading-state"
            >
              <el-icon class="loading-icon">
                <Loading />
              </el-icon>
              <span>加载中...</span>
            </div>
            <el-empty
              v-else-if="readingHistory.length === 0"
              description="还没有阅读历史"
            >
              <el-button
                type="primary"
                @click="$router.push('/home')"
              >
                去发现好书
              </el-button>
            </el-empty>
            <div
              v-else
              class="novel-list"
            >
              <div
                v-for="item in readingHistory"
                :key="item.id"
                class="novel-item"
                @click="goReadHistory(item)"
              >
                <div class="novel-cover">
                  <img
                    v-if="item.cover && !item._coverError"
                    :src="getFileUrl(item.cover)"
                    :alt="item.novelTitle"
                    class="cover-img"
                    loading="lazy"
                    @error="item._coverError = true"
                  >
                  <img
                    v-else
                    src="/default-cover.jpg"
                    :alt="item.novelTitle"
                    class="cover-img"
                    loading="lazy"
                  >
                  <div class="reading-progress-bar">
                    <div
                      class="reading-progress-fill"
                      :style="{ width: item.progress + '%' }"
                    />
                  </div>
                </div>
                <div class="novel-info">
                  <h3 class="novel-title">
                    {{ item.novelTitle }}
                  </h3>
                  <p class="novel-author">
                    {{ item.authorName }}
                  </p>
                  <p class="novel-meta">
                    读到：第{{ item.chapterOrder }}章 {{ item.chapterTitle }}
                  </p>
                  <p class="novel-meta">
                    进度：{{ item.progress }}%
                  </p>
                </div>
              </div>
            </div>
          </div>

          <div
            v-show="activeTab === 'recommendations'"
            class="panel"
          >
            <div
              v-if="recommendationsLoading"
              class="loading-state"
            >
              <el-icon class="loading-icon">
                <Loading />
              </el-icon>
              <span>加载中...</span>
            </div>
            <el-empty
              v-else-if="recommendations.length === 0"
              description="暂无推荐，看看热门小说吧"
            >
              <el-button
                type="primary"
                @click="$router.push('/home')"
              >
                去发现好书
              </el-button>
            </el-empty>
            <div
              v-else
              class="novel-list"
            >
              <div
                v-for="novel in recommendations"
                :key="novel.id"
                class="novel-item"
                @click="goNovelDetail(novel.id)"
              >
                <div class="novel-cover">
                  <img
                    v-if="novel.cover && !novel._coverError"
                    :src="getFileUrl(novel.cover)"
                    :alt="novel.title"
                    class="cover-img"
                    loading="lazy"
                    @error="novel._coverError = true"
                  >
                  <img
                    v-else
                    src="/default-cover.jpg"
                    :alt="novel.title"
                    class="cover-img"
                    loading="lazy"
                  >
                </div>
                <div class="novel-info">
                  <h3 class="novel-title">
                    {{ novel.title }}
                  </h3>
                  <p class="novel-author">
                    {{ novel.authorName }}
                  </p>
                  <p class="novel-meta">
                    {{ novel.category }} | {{ novel.readCount }}阅读
                  </p>
                </div>
              </div>
            </div>
          </div>

          <div
            v-show="activeTab === 'orders'"
            class="panel"
          >
            <div class="orders-header">
              <div class="status-filters">
                <button
                  v-for="item in orderStatusOptions"
                  :key="item.value"
                  :class="['filter-btn', { active: orderStatusFilter === item.value }]"
                  @click="changeOrderStatus(item.value)"
                >
                  {{ item.label }}
                </button>
              </div>
            </div>
            <div
              v-if="ordersLoading"
              class="loading-state"
            >
              <el-icon class="loading-icon">
                <Loading />
              </el-icon>
              <span>加载中...</span>
            </div>
            <el-empty
              v-else-if="orders.length === 0"
              description="暂无订单记录"
            >
              <el-button
                type="primary"
                @click="$router.push('/home')"
              >
                去发现好书
              </el-button>
            </el-empty>
            <div
              v-else
              class="order-list"
            >
              <div
                v-for="order in orders"
                :key="order.id + '-' + order.orderType"
                class="order-item"
                @click="viewOrderDetail(order)"
              >
                <div class="order-header">
                  <span class="order-no">{{ order.orderNo }}</span>
                  <span :class="['order-status', 'status-' + order.status]">{{ order.statusText }}</span>
                </div>
                <div class="order-body">
                  <div class="order-info">
                    <span class="order-type">{{ order.orderType === 1 ? '充值订单' : '购买订单' }}</span>
                    <span
                      v-if="order.novelTitle"
                      class="order-novel"
                    >{{ order.novelTitle }}</span>
                    <span class="order-time">{{ formatTime(order.createTime) }}</span>
                  </div>
                  <div class="order-amount">
                    <span class="amount-value">{{ order.amount }}</span>
                    <span class="amount-unit">书币</span>
                    <span
                      v-if="order.bonus"
                      class="amount-bonus"
                    >+{{ order.bonus }}赠送</span>
                  </div>
                </div>
              </div>
            </div>
            <div
              v-if="ordersTotal > pageSize"
              class="pagination"
            >
              <el-pagination
                v-model:current-page="orderPage"
                :page-size="pageSize"
                :total="ordersTotal"
                layout="prev, pager, next"
                @current-change="loadOrders"
              />
            </div>
          </div>

          <div
            v-show="activeTab === 'settings'"
            class="panel"
          >
            <div class="settings-card">
              <div class="settings-section">
                <div class="section-header">
                  <h3 class="section-title">
                    个人信息
                  </h3>
                  <el-button
                    type="primary"
                    plain
                    size="small"
                    @click="openEditProfile"
                  >
                    <el-icon><Edit /></el-icon>
                    编辑个人信息
                  </el-button>
                </div>
                <div class="profile-info-grid">
                  <div class="info-item">
                    <span class="info-label">头像</span>
                    <el-avatar
                      :size="48"
                      :src="getFileUrl(userStore.user?.avatar)"
                      @error="(e) => { e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDgiIGhlaWdodD0iNDgiIHZpZXdCb3g9IjAgMCA0OCA0OCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDgiIGhlaWdodD0iNDgiIHJ4PSIyNCIgZmlsbD0iIzQwOUVmZiIvPjx0ZXh0IHg9IjI0IiB5PSIzMCIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZmlsbD0id2hpdGUiIGZvbnQtc2l6ZT0iMjAiIGZvbnQtZmFtaWx5PSJBcmlhbCI+e3t1c2VyU3RvcmUudXNlcj8udXNlcm5hbWU/LmNoYXJBdCgwKT8udG9VcHBlckNhc2UoKSB8fCAnUSf9fTwvdGV4dD48L3N2Zz4='; }"
                    >
                      <template v-if="!userStore.user?.avatar">
                        {{ userStore.user?.username?.charAt(0)?.toUpperCase() || '用户' }}
                      </template>
                    </el-avatar>
                  </div>
                  <div class="info-item">
                    <span class="info-label">昵称</span>
                    <span class="info-value">{{ userStore.user?.username || '-' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">性别</span>
                    <span class="info-value">
                      {{ genderText(userStore.user?.gender) }}
                    </span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">邮箱</span>
                    <span class="info-value">{{ userStore.user?.email || '-' }}</span>
                  </div>
                </div>
              </div>

              <div class="settings-divider" />

              <h3 class="settings-title">
                修改密码
              </h3>
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-position="top"
              >
                <el-form-item
                  label="原密码"
                  prop="oldPassword"
                >
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    show-password
                    placeholder="请输入原密码"
                  />
                </el-form-item>
                <el-form-item
                  label="新密码"
                  prop="newPassword"
                >
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    show-password
                    placeholder="请输入新密码"
                  />
                </el-form-item>
                <el-form-item
                  label="确认密码"
                  prop="confirmPassword"
                >
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    show-password
                    placeholder="请确认新密码"
                  />
                </el-form-item>
                <el-button
                  type="primary"
                  :loading="passwordLoading"
                  @click="handleChangePassword"
                >
                  确认修改
                </el-button>
              </el-form>
            </div>
          </div>

          <div
            v-show="activeTab === 'feedback'"
            class="panel"
          >
            <div class="feedback-panel">
              <div class="feedback-header">
                <h3>意见反馈</h3>
                <el-button
                  type="primary"
                  @click="openFeedbackDialog"
                >
                  <el-icon><Plus /></el-icon>
                  提交反馈
                </el-button>
              </div>
              <div
                v-loading="feedbackLoading"
                class="feedback-list-container"
              >
                <div
                  v-if="userFeedbacks.length === 0 && !feedbackLoading"
                  class="empty-state"
                >
                  <el-empty description="暂无反馈记录">
                    <el-button
                      type="primary"
                      @click="openFeedbackDialog"
                    >
                      提交第一条反馈
                    </el-button>
                  </el-empty>
                </div>
                <div
                  v-else
                  class="feedback-list"
                >
                  <div
                    v-for="item in userFeedbacks"
                    :key="item.id"
                    class="feedback-item"
                    @click="viewFeedbackDetail(item)"
                  >
                    <div class="feedback-item-header">
                      <el-tag
                        :type="getFeedbackTypeTagType(item.type)"
                        size="small"
                      >
                        {{ item.typeDescription }}
                      </el-tag>
                      <el-tag
                        :type="getFeedbackStatusTagType(item.status)"
                        size="small"
                      >
                        {{ item.statusDescription }}
                      </el-tag>
                    </div>
                    <div class="feedback-item-content">
                      {{ item.content }}
                    </div>
                    <div class="feedback-item-footer">
                      <span class="feedback-time">{{ formatTime(item.createdTime) }}</span>
                      <span
                        v-if="item.handleTime"
                        class="feedback-time"
                      >处理时间：{{ formatTime(item.handleTime) }}</span>
                    </div>
                    <div
                      v-if="item.handleResult"
                      class="feedback-result"
                    >
                      <span class="result-label">处理结果：</span>{{ item.handleResult }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div
            v-show="activeTab === 'notifications'"
            class="panel"
          >
            <div class="notifications-panel">
              <div class="notifications-header">
                <h3>消息通知</h3>
                <div class="notifications-actions">
                  <el-select
                    v-model="notificationTypeFilter"
                    placeholder="全部类型"
                    clearable
                    size="small"
                    style="width: 140px"
                    @change="loadNotifications"
                  >
                    <el-option
                      label="全部类型"
                      value=""
                    />
                    <el-option
                      label="系统通知"
                      value="SYSTEM"
                    />
                    <el-option
                      label="审核通知"
                      value="REVIEW"
                    />
                    <el-option
                      label="购买通知"
                      value="PURCHASE"
                    />
                    <el-option
                      label="作者申请"
                      value="AUTHOR_APPLY"
                    />
                    <el-option
                      label="其他"
                      value="OTHER"
                    />
                  </el-select>
                  <el-button
                    v-if="notificationUnreadCount > 0"
                    type="primary"
                    size="small"
                    @click="markAllNotificationsRead"
                  >
                    全部已读
                  </el-button>
                </div>
              </div>
              <div
                v-loading="notificationsLoading"
                class="notifications-list-container"
              >
                <div
                  v-if="notifications.length === 0 && !notificationsLoading"
                  class="empty-state"
                >
                  <el-empty description="暂无通知消息">
                    <el-button
                      type="primary"
                      @click="$router.push('/home')"
                    >
                      去逛逛
                    </el-button>
                  </el-empty>
                </div>
                <div
                  v-else
                  class="notifications-list"
                >
                  <div
                    v-for="item in notifications"
                    :key="item.id"
                    :class="['notification-item', { unread: item.isRead === 0 }]"
                    @click="handleNotificationClick(item)"
                  >
                    <div class="notification-item-icon">
                      <el-icon :class="getNotificationTypeClass(item.type)">
                        <component :is="getNotificationTypeIcon(item.type)" />
                      </el-icon>
                    </div>
                    <div class="notification-item-content">
                      <div class="notification-item-title">
                        {{ item.title }}
                        <el-tag
                          v-if="item.isRead === 0"
                          type="danger"
                          size="small"
                          effect="dark"
                          round
                        >
                          未读
                        </el-tag>
                      </div>
                      <div class="notification-item-text">
                        {{ item.content }}
                      </div>
                      <div class="notification-item-time">
                        {{ formatTime(item.createTime) }}
                      </div>
                    </div>
                    <div class="notification-item-actions">
                      <el-button
                        v-if="item.isRead === 0"
                        type="primary"
                        link
                        size="small"
                        @click.stop="markNotificationRead(item)"
                      >
                        标记已读
                      </el-button>
                      <el-button
                        type="danger"
                        link
                        size="small"
                        @click.stop="deleteNotification(item)"
                      >
                        删除
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
              <div
                v-if="notificationsTotal > notificationPageSize"
                class="pagination"
              >
                <el-pagination
                  v-model:current-page="notificationPage"
                  :page-size="notificationPageSize"
                  :total="notificationsTotal"
                  layout="prev, pager, next"
                  @current-change="loadNotifications"
                />
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <el-dialog
      v-model="showEditProfile"
      title="编辑个人信息"
      width="500px"
      class="edit-profile-dialog"
      :close-on-click-modal="false"
    >
      <div class="edit-profile-form">
        <div class="avatar-edit-section">
          <div
            class="avatar-preview"
            @click="triggerAvatarUpload"
          >
            <el-avatar
              :size="100"
              :src="getFileUrl(editForm.avatar)"
            >
              <template v-if="!editForm.avatar">
                {{ editForm.username?.charAt(0)?.toUpperCase() || '用户' }}
              </template>
            </el-avatar>
            <div class="avatar-edit-overlay">
              <el-icon><Edit /></el-icon>
              <span>更换头像</span>
            </div>
          </div>
          <input
            ref="avatarInputRef"
            type="file"
            accept="image/jpeg,image/png,image/jpg"
            style="display: none"
            @change="handleAvatarChange"
          >
          <div class="avatar-tips">
            <p>支持 JPG、PNG 格式</p>
            <p>文件大小不超过 5MB</p>
          </div>
          <el-dialog
            v-model="showAvatarCropper"
            title="裁剪头像"
            width="400px"
            append-to-body
          >
            <div class="cropper-wrapper">
              <div class="cropper-container">
                <img
                  v-if="cropperImage"
                  ref="cropperImgRef"
                  :src="cropperImage"
                  class="cropper-image"
                >
                <div class="cropper-circle-mask" />
              </div>
              <div class="cropper-guide">
                <p>拖动图片调整位置，圆形区域为最终头像</p>
              </div>
            </div>
            <template #footer>
              <el-button @click="showAvatarCropper = false">
                取消
              </el-button>
              <el-button
                type="primary"
                :loading="avatarUploading"
                @click="confirmCrop"
              >
                确认裁剪并上传
              </el-button>
            </template>
          </el-dialog>
        </div>

        <el-form
          ref="editFormRef"
          :model="editForm"
          :rules="editRules"
          label-position="top"
        >
          <el-form-item
            label="昵称"
            prop="username"
          >
            <el-input
              v-model="editForm.username"
              placeholder="请输入昵称，2-20个字符"
              maxlength="20"
              show-word-limit
              clearable
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item
            label="性别"
            prop="gender"
          >
            <el-radio-group
              v-model="editForm.gender"
              class="gender-radio-group"
            >
              <el-radio value="1">
                <span class="gender-option">
                  <el-icon><Male /></el-icon> 男
                </span>
              </el-radio>
              <el-radio value="2">
                <span class="gender-option">
                  <el-icon><Female /></el-icon> 女
                </span>
              </el-radio>
              <el-radio value="0">
                <span class="gender-option">
                  <el-icon><Hide /></el-icon> 保密
                </span>
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item
            label="邮箱"
            prop="email"
          >
            <el-input
              v-model="editForm.email"
              placeholder="请输入常用邮箱"
              clearable
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item
            v-if="userStore.isAuthor || userStore.isAdmin"
            label="笔名"
          >
            <el-input
              v-model="editForm.penName"
              placeholder="请输入作者笔名（2-20个字符）"
              maxlength="20"
              show-word-limit
              clearable
            >
              <template #prefix>
                <el-icon><Edit /></el-icon>
              </template>
            </el-input>
            <div class="form-tip">
              笔名用于在作品中显示，修改后需同步更新
            </div>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="cancelEdit">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="saveLoading"
          @click="handleSaveProfile"
        >
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showRecharge"
      title="充值书币"
      width="400px"
      class="recharge-dialog"
    >
      <div class="recharge-options">
        <div
          v-for="option in rechargeOptions"
          :key="option.amount"
          :class="['recharge-option', { selected: rechargeForm.amount === option.amount }]"
          @click="rechargeForm.amount = option.amount"
        >
          <div class="option-amount">
            {{ option.amount }}
          </div>
          <div class="option-unit">
            书币
          </div>
          <div
            v-if="option.bonus"
            class="option-bonus"
          >
            +{{ option.bonus }} 赠送
          </div>
        </div>
      </div>
      <div class="custom-amount">
        <span>自定义金额：</span>
        <el-input
          v-model="rechargeForm.amount"
          type="number"
          placeholder="输入金额"
          style="width: 140px"
        >
          <template #append>
            书币
          </template>
        </el-input>
      </div>
      <template #footer>
        <el-button @click="showRecharge = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="rechargeLoading"
          @click="handleRecharge"
        >
          确认充值
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showAuthorApply"
      title="申请成为作者"
      width="450px"
    >
      <el-form
        :model="authorApplyForm"
        label-position="top"
      >
        <el-form-item
          label="笔名"
          required
        >
          <el-input
            v-model="authorApplyForm.penName"
            placeholder="请输入您的作者笔名（2-20个字符）"
            maxlength="20"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="申请理由">
          <el-input
            v-model="authorApplyForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请简述您的写作经历或创作计划..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAuthorApply = false">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="authorApplyLoading"
          @click="handleAuthorApply"
        >
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showApplyResult"
      title="申请结果"
      width="450px"
    >
      <div
        v-if="authorApplyStatus"
        class="apply-result-content"
      >
        <div class="result-icon rejected">
          <el-icon><Close /></el-icon>
        </div>
        <h3 class="result-title">
          申请被拒绝
        </h3>
        <div class="result-info">
          <p><strong>申请时间：</strong>{{ formatTime(authorApplyStatus.createTime) }}</p>
          <p><strong>拒绝理由：</strong></p>
          <div class="reject-reason">
            {{ authorApplyStatus.rejectReason || '未说明原因' }}
          </div>
        </div>
        <div class="result-actions">
          <el-button
            type="primary"
            @click="reApply"
          >
            重新申请
          </el-button>
        </div>
      </div>
    </el-dialog>

    <FeedbackDialog
      ref="feedbackDialogRef"
      @success="loadUserFeedbacks"
    />

    <el-dialog
      v-model="showFeedbackDetailDialog"
      title="反馈详情"
      width="550px"
    >
      <div
        v-if="currentFeedbackDetail"
        class="feedback-detail-content"
      >
        <div class="detail-row">
          <span class="label">反馈类型：</span>
          <el-tag
            :type="getFeedbackTypeTagType(currentFeedbackDetail.type)"
            size="small"
          >
            {{ currentFeedbackDetail.typeDescription }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="label">反馈对象：</span>
          <span class="value">{{ currentFeedbackDetail.targetTitle }}</span>
        </div>
        <div class="detail-row">
          <span class="label">状态：</span>
          <el-tag
            :type="getFeedbackStatusTagType(currentFeedbackDetail.status)"
            size="small"
          >
            {{ currentFeedbackDetail.statusDescription }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="label">提交时间：</span>
          <span class="value">{{ formatTime(currentFeedbackDetail.createdTime) }}</span>
        </div>
        <div class="detail-section">
          <span class="label">问题描述：</span>
          <div class="content-box">
            {{ currentFeedbackDetail.content }}
          </div>
        </div>
        <div
          v-if="currentFeedbackDetail.images"
          class="detail-section"
        >
          <span class="label">截图凭证：</span>
          <div class="image-list">
            <el-image
              v-for="(img, idx) in currentFeedbackDetail.images.split(',')"
              :key="idx"
              :src="getFileUrl(img)"
              :preview-src-list="currentFeedbackDetail.images.split(',').map(i => getFileUrl(i))"
              fit="cover"
              class="detail-image"
            />
          </div>
        </div>
        <div
          v-if="currentFeedbackDetail.handleResult"
          class="detail-section result-section"
        >
          <span class="label">处理结果：</span>
          <div class="result-box">
            <div class="result-header">
              <span>处理人：{{ currentFeedbackDetail.handlerName }}</span>
              <span>处理时间：{{ formatTime(currentFeedbackDetail.handleTime) }}</span>
            </div>
            <div class="result-content">
              {{ currentFeedbackDetail.handleResult }}
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled, Edit, Setting, SwitchButton,
  Star, ShoppingBag, Reading, Delete, Plus, Lock, Check, Loading, Clock, Tickets,
  User, Male, Female, Hide, Message, Warning, Bell, Document, Wallet, Promotion, Close
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { API, getFileUrl } from '@/utils/request'
import { useUserStore } from '@/stores/user'
import AppLogo from '@/components/AppLogo.vue'
import FeedbackDialog from '@/components/FeedbackDialog.vue'
import NotificationBell from '@/components/NotificationBell.vue'
import { emitAvatarUpdate } from '@/utils/eventBus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('favorites')
const balance = ref(0)
const rechargeBalance = ref(0)
const giftBalance = ref(0)
const favorites = ref([])
const purchased = ref([])
const recommendations = ref([])
const favoritesLoading = ref(false)
const purchasedLoading = ref(false)
const recommendationsLoading = ref(false)
const historyLoading = ref(false)
const readingHistory = ref([])
const ordersLoading = ref(false)
const orders = ref([])
const orderStatusFilter = ref(0)
const orderPage = ref(1)
const pageSize = ref(10)
const ordersTotal = ref(0)
const orderStatusOptions = [
  { value: 0, label: '全部' },
  { value: 1, label: '充值' },
  { value: 2, label: '购买' }
]
const showRecharge = ref(false)
const rechargeLoading = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref(null)
const readingDays = ref(0)

const loadReadingStats = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.reader.stats.path
    })
    readingDays.value = res.data?.readingDays || 0
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      return
    }
    console.error('加载阅读统计失败', error)
  }
}

const uploadUrl = import.meta.env.VITE_API_BASE_URL + '/upload/avatar'
const uploadHeaders = { Authorization: `Bearer ${localStorage.getItem('token')}` }

const rechargeOptions = [
  { amount: 50, bonus: 0 },
  { amount: 100, bonus: 10 },
  { amount: 200, bonus: 30 },
  { amount: 500, bonus: 100 }
]

const rechargeForm = reactive({ amount: 100 })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const showAuthorApply = ref(false)
const showApplyResult = ref(false)
const authorApplyLoading = ref(false)
const authorApplyForm = reactive({ penName: '', reason: '' })
const authorApplyStatus = ref(null)

const notifications = ref([])
const notificationsLoading = ref(false)
const notificationUnreadCount = ref(0)
const notificationTypeFilter = ref('')
const notificationPage = ref(1)
const notificationPageSize = ref(10)
const notificationsTotal = ref(0)

const showEditProfile = ref(false)
const showAvatarCropper = ref(false)
const avatarUploading = ref(false)
const saveLoading = ref(false)
const avatarInputRef = ref(null)
const cropperImage = ref('')
const editFormRef = ref(null)
const editForm = reactive({
  username: '',
  gender: '0',
  email: '',
  avatar: '',
  penName: ''
})

const feedbackLoading = ref(false)
const userFeedbacks = ref([])
const feedbackDialogRef = ref(null)
const currentFeedbackDetail = ref(null)
const showFeedbackDetailDialog = ref(false)

const getFeedbackTypeTagType = (type) => {
  const map = { NOVEL: 'danger', CHAPTER: 'warning', COMMENT: 'info', ORDER: 'success' }
  return map[type] || 'info'
}

const getFeedbackStatusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const loadUserFeedbacks = async () => {
  if (activeTab.value !== 'feedback') return
  feedbackLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.feedback.myList.path,
      params: { page: 1, size: 50 }
    })
    if (res.code === 200) {
      userFeedbacks.value = res.data.records || []
    }
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      userFeedbacks.value = []
      return
    }
    ElMessage.error(error.message || '加载反馈列表失败')
  } finally {
    feedbackLoading.value = false
  }
}

const openFeedbackDialog = () => {
  if (feedbackDialogRef.value) {
    feedbackDialogRef.value.open({ type: 'NOVEL', targetId: null, targetTitle: '' })
  }
}

const viewFeedbackDetail = (item) => {
  currentFeedbackDetail.value = item
  showFeedbackDetailDialog.value = true
}

watch(activeTab, (newTab) => {
  if (newTab === 'feedback') {
    loadUserFeedbacks()
  }
})

const validateUsername = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入昵称'))
  } else if (value.length < 2 || value.length > 20) {
    callback(new Error('昵称长度需在2-20个字符之间'))
  } else if (!/^[\u4e00-\u9fa5a-zA-Z0-9_-]+$/.test(value)) {
    callback(new Error('昵称只能包含中英文、数字、下划线和连字符'))
  } else {
    callback()
  }
}

const validateEmail = (rule, value, callback) => {
  if (!value) {
    callback()
  } else if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
    callback(new Error('请输入正确的邮箱格式'))
  } else {
    callback()
  }
}

const editRules = {
  username: [{ validator: validateUsername, trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) callback(new Error('请确认密码'))
  else if (value !== passwordForm.newPassword) callback(new Error('两次密码不一致'))
  else callback()
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 5, max: 20, message: '密码长度5-20位', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }]
}

const loadBalance = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.wallet.balanceDetail.path
    })
    if (res.data) {
      balance.value = res.data.totalBalance || 0
      rechargeBalance.value = res.data.rechargeBalance || 0
      giftBalance.value = res.data.giftBalance || 0
    }
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      balance.value = 0
      rechargeBalance.value = 0
      giftBalance.value = 0
      return
    }
    console.error('加载余额失败', error)
  }
}

const loadFavorites = async () => {
  favoritesLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.favorites.list.path
    })
    favorites.value = res.data?.records || res.data || []
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      favorites.value = []
      return
    }
    console.error('加载书架失败', error)
  } finally {
    favoritesLoading.value = false
  }
}

const loadPurchased = async () => {
  purchasedLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.purchases.list.path
    })
    purchased.value = res.data || []
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      purchased.value = []
      return
    }
    console.error('加载已购小说失败', error)
  } finally {
    purchasedLoading.value = false
  }
}

const loadHistory = async () => {
  historyLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.reader.history.path
    })
    readingHistory.value = res.data?.records || res.data || []
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      readingHistory.value = []
      return
    }
    console.error('加载阅读历史失败', error)
  } finally {
    historyLoading.value = false
  }
}

const goReadHistory = (item) => {
  router.push(`/novel/${item.novelId}/chapter/${item.chapterId}`)
}

const loadOrders = async () => {
  ordersLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.orders.list.path,
      params: {
        status: orderStatusFilter.value,
        page: orderPage.value,
        size: pageSize.value
      }
    })
    orders.value = res.data?.records || res.data || []
    ordersTotal.value = res.data?.total || orders.value.length
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      orders.value = []
      ordersTotal.value = 0
      return
    }
    console.error('加载订单失败', error)
  } finally {
    ordersLoading.value = false
  }
}

const changeOrderStatus = (status) => {
  orderStatusFilter.value = status
  orderPage.value = 1
  loadOrders()
}

const viewOrderDetail = (order) => {
  ElMessageBox.confirm(
    `<div style="text-align:left">
      <p><strong>订单号：</strong>${order.orderNo}</p>
      <p><strong>订单类型：</strong>${order.orderType === 1 ? '充值订单' : '购买订单'}</p>
      <p><strong>金额：</strong>${order.amount} 书币${order.bonus ? ' + ' + order.bonus + ' 赠送' : ''}</p>
      <p><strong>状态：</strong>${order.statusText}</p>
      <p><strong>时间：</strong>${formatTime(order.createTime)}</p>
      ${order.novelTitle ? '<p><strong>小说：</strong>' + order.novelTitle + '</p>' : ''}
    </div>`,
    '订单详情',
    { dangerouslyUseHTMLString: true }
  )
}

const loadRecommendations = async () => {
  recommendationsLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.reader.recommendations.path
    })
    recommendations.value = res.data?.records || res.data || []
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      recommendations.value = []
      return
    }
    console.error('加载推荐失败', error)
  } finally {
    recommendationsLoading.value = false
  }
}

const removeFavorite = async (novelId) => {
  try {
    await request({
      method: 'DELETE',
      url: API.favorites.remove(novelId).path
    })
    favorites.value = favorites.value.filter(f => f.id !== novelId)
    ElMessage.success('已移出书架')
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const handleRecharge = async () => {
  if (!rechargeForm.amount || rechargeForm.amount <= 0) {
    ElMessage.warning('请输入有效金额')
    return
  }
  rechargeLoading.value = true
  try {
    await request({
      method: 'POST',
      url: API.wallet.recharge.path,
      data: { amount: rechargeForm.amount }
    })
    ElMessage.success('充值成功')
    showRecharge.value = false
    loadBalance()
    
    const pendingNovelId = sessionStorage.getItem('pendingPurchaseNovelId')
    const redirectPath = sessionStorage.getItem('redirectAfterRecharge')
    if (pendingNovelId && redirectPath) {
      sessionStorage.removeItem('pendingPurchaseNovelId')
      sessionStorage.removeItem('redirectAfterRecharge')
      setTimeout(() => {
        ElMessageBox.confirm('充值成功，是否继续购买该小说？', '提示', {
          confirmButtonText: '继续购买',
          cancelButtonText: '稍后再说',
          type: 'success'
        }).then(() => {
          router.push(redirectPath)
        }).catch(() => {})
      }, 500)
    }
  } catch (error) {
    ElMessage.error(error.message || '充值失败')
  } finally {
    rechargeLoading.value = false
  }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    passwordLoading.value = true
    try {
      await request({
        method: 'PUT',
        url: API.auth.updatePassword.path,
        data: {
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        }
      })
      ElMessage.success('密码修改成功，请重新登录')
      userStore.logout()
      router.push('/login')
    } catch (error) {
      ElMessage.error(error.message || '修改失败')
    } finally {
      passwordLoading.value = false
    }
  })
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出')
  router.push('/login')
}

const goToAdmin = () => {
  console.log('点击管理后台按钮', { isAdmin: userStore.isAdmin, user: userStore.user })
  if (!userStore.isAdmin) {
    ElMessage.warning('您没有管理员权限')
    return
  }
  router.push('/admin/dashboard')
}

const beforeAvatarUpload = (rawFile) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'image/jpg']
  const isImage = allowedTypes.includes(rawFile.type)
  const isLt2M = rawFile.size / 1024 / 1024 < 2
  const isLtMinSize = rawFile.size > 0

  if (!isLtMinSize) {
    ElMessage.error('不能上传空文件!')
    return false
  }
  
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF/WEBP 格式的图片!')
    return false
  }
  
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }

  const fileName = rawFile.name.toLowerCase()
  if (!fileName.match(/\.(jpg|jpeg|png|gif|webp)$/)) {
    ElMessage.error('文件扩展名不正确，仅支持 jpg/png/gif/webp 格式!')
    return false
  }
  
  return true
}

const handleAvatarSuccess = (response) => {
  if (response.code === 200 && response.data) {
    userStore.updateUser({ ...userStore.user, avatar: response.data })
    emitAvatarUpdate(response.data)
    ElMessage.success('头像更新成功')
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

const handleAvatarError = () => {
  ElMessage.error('头像上传失败，请检查网络后重试')
}

const openEditProfile = () => {
  editForm.username = userStore.user?.username || ''
  editForm.gender = String(userStore.user?.gender ?? '0')
  editForm.email = userStore.user?.email || ''
  editForm.avatar = userStore.user?.avatar || ''
  editForm.penName = userStore.user?.penName || ''
  showEditProfile.value = true
}

const cancelEdit = () => {
  showEditProfile.value = false
  if (editFormRef.value) {
    editFormRef.value.resetFields()
  }
}

const triggerAvatarUpload = () => {
  avatarInputRef.value?.click()
}

const handleAvatarChange = (event) => {
  const target = event.target
  const file = target.files?.[0] || (event.raw ? event.raw : event)
  if (!file) return

  const isImage = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('头像只能是 JPG/PNG 格式!')
    return
  }
  if (!isLt5M) {
    ElMessage.error('头像大小不能超过 5MB!')
    return
  }

  const reader = new FileReader()
  reader.onload = (e) => {
    cropperImage.value = e.target?.result || ''
    showAvatarCropper.value = true
  }
  reader.readAsDataURL(file)

  event.target.value = ''
}

const confirmCrop = async () => {
  if (!cropperImage.value) return

  avatarUploading.value = true
  try {
    const blob = await dataURLtoBlob(cropperImage.value)
    const formData = new FormData()
    formData.append('file', blob, 'avatar.jpg')

    const res = await request({
      method: 'POST',
      url: API.upload.avatar.path,
      data: formData
    })

    if (res.code === 200 || res.code === 0 || res.code === 201) {
      editForm.avatar = res.data
      userStore.user.avatar = res.data
      emitAvatarUpdate(res.data)
      showAvatarCropper.value = false
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res.message || '头像上传失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '头像上传失败')
  } finally {
    avatarUploading.value = false
  }
}

const dataURLtoBlob = (dataURL) => {
  return new Promise((resolve) => {
    const img = new Image()
    img.onload = () => {
      const canvas = document.createElement('canvas')
      const size = 200
      canvas.width = size
      canvas.height = size
      const ctx = canvas.getContext('2d')

      const minSize = Math.min(img.width, img.height)
      const sx = (img.width - minSize) / 2
      const sy = (img.height - minSize) / 2

      ctx.clearRect(0, 0, size, size)
      ctx.fillStyle = '#ffffff'
      ctx.fillRect(0, 0, size, size)

      ctx.beginPath()
      ctx.arc(size / 2, size / 2, size / 2, 0, Math.PI * 2)
      ctx.closePath()
      ctx.clip()

      ctx.drawImage(img, sx, sy, minSize, minSize, 0, 0, size, size)

      canvas.toBlob((blob) => {
        resolve(blob)
      }, 'image/jpeg', 0.9)
    }
    img.src = dataURL
  })
}

const handleSaveProfile = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (!valid) return

    if (!editForm.username?.trim()) {
      ElMessage.warning('请输入昵称')
      return
    }

    if (editForm.username.length < 2 || editForm.username.length > 20) {
      ElMessage.warning('昵称长度需在2-20个字符之间')
      return
    }

    if (editForm.email && !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(editForm.email)) {
      ElMessage.warning('请输入正确的邮箱格式')
      return
    }

    if ((userStore.isAuthor || userStore.isAdmin) && editForm.penName && editForm.penName !== userStore.user?.penName) {
      if (editForm.penName.length < 2 || editForm.penName.length > 20) {
        ElMessage.warning('笔名长度必须在2-20个字符之间')
        return
      }
    }

    saveLoading.value = true
    try {
      const res = await request({
        method: 'PUT',
        url: API.auth.updateProfile.path,
        data: {
          username: editForm.username,
          gender: Number(editForm.gender),
          email: editForm.email,
          avatar: editForm.avatar
        }
      })

      if (res.code === 200 || res.code === 0 || res.code === 204) {
        userStore.user.username = editForm.username
        userStore.user.gender = Number(editForm.gender)
        userStore.user.email = editForm.email
        if (editForm.avatar) {
          userStore.user.avatar = editForm.avatar
          emitAvatarUpdate(editForm.avatar)
        }
        showEditProfile.value = false
        ElMessage.success('保存成功')
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      ElMessage.error(error.message || '保存失败')
    } finally {
      saveLoading.value = false
    }
  })
}

const genderText = (gender) => {
  switch (gender) {
    case 1: return '男'
    case 2: return '女'
    default: return '保密'
  }
}

const handleAuthorApply = async () => {
  if (!authorApplyForm.penName.trim()) {
    ElMessage.warning('请填写笔名')
    return
  }
  if (authorApplyForm.penName.trim().length < 2 || authorApplyForm.penName.trim().length > 20) {
    ElMessage.warning('笔名长度必须在2-20个字符之间')
    return
  }
  if (!authorApplyForm.reason.trim()) {
    ElMessage.warning('请填写申请理由')
    return
  }
  authorApplyLoading.value = true
  try {
    await request({
      method: 'POST',
      url: API.author.apply.path,
      data: { penName: authorApplyForm.penName, reason: authorApplyForm.reason }
    })
    ElMessage.success('申请已提交，请等待管理员审核')
    showAuthorApply.value = false
    authorApplyForm.penName = ''
    authorApplyForm.reason = ''
    loadAuthorApplyStatus()
  } catch (error) {
    ElMessage.error(error.message || '申请失败')
  } finally {
    authorApplyLoading.value = false
  }
}

const loadAuthorApplyStatus = async () => {
  if (userStore.isAdmin || userStore.isAuthor) return
  try {
    const res = await request({
      method: 'GET',
      url: API.author.applyStatus.path
    })
    if (res.data && res.data.status !== -1) {
      authorApplyStatus.value = res.data
    } else {
      authorApplyStatus.value = null
    }
  } catch (error) {
    console.error('获取申请状态失败', error)
  }
}

const reApply = () => {
  showApplyResult.value = false
  authorApplyStatus.value = null
  showAuthorApply.value = true
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const refreshUserInfo = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.auth.currentUser.path
    })
    if (res.data) {
      userStore.updateUser(res.data)
      return res.data
    }
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      userStore.logout()
      router.push('/login')
      return null
    }
    console.error('刷新用户信息失败', error)
  }
  return null
}

const goNovelDetail = (id) => router.push(`/novel/${id}`)

const loadNotifications = async () => {
  notificationsLoading.value = true
  try {
    const res = await request({
      method: 'GET',
      url: API.notification.list.path,
      params: {
        page: notificationPage.value,
        size: notificationPageSize.value,
        type: notificationTypeFilter.value || undefined
      }
    })
    notifications.value = res.data?.records || []
    notificationsTotal.value = res.data?.total || 0
  } catch (error) {
    if (error.code === 401 || error.message?.includes('未登录') || error.message?.includes('Token已过期')) {
      notifications.value = []
      notificationsTotal.value = 0
      notificationUnreadCount.value = 0
      return
    }
    console.error('加载通知失败', error)
  } finally {
    notificationsLoading.value = false
  }
}

const loadNotificationUnreadCount = async () => {
  try {
    const res = await request({
      method: 'GET',
      url: API.notification.unreadCount.path
    })
    notificationUnreadCount.value = res.data?.unreadCount ?? res.data ?? 0
  } catch (error) {
    console.error('加载未读通知数失败', error)
  }
}

const markNotificationRead = async (item) => {
  try {
    await request({
      method: 'PATCH',
      url: API.notification.markRead(item.id).path
    })
    item.isRead = 1
    notificationUnreadCount.value = Math.max(0, notificationUnreadCount.value - 1)
    ElMessage.success('已标记为已读')
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const markAllNotificationsRead = async () => {
  try {
    await request({
      method: 'PATCH',
      url: API.notification.markAllRead.path
    })
    notificationUnreadCount.value = 0
    notifications.value.forEach(n => { n.isRead = 1 })
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const deleteNotification = async (item) => {
  try {
    await ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({
      method: 'DELETE',
      url: API.notification.delete(item.id).path
    })
    notifications.value = notifications.value.filter(n => n.id !== item.id)
    if (item.isRead === 0) {
      notificationUnreadCount.value = Math.max(0, notificationUnreadCount.value - 1)
    }
    notificationsTotal.value = Math.max(0, notificationsTotal.value - 1)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleNotificationClick = async (item) => {
  if (item.isRead === 0) {
    await markNotificationRead(item)
  }
}

const getNotificationTypeClass = (type) => {
  const map = {
    SYSTEM: 'type-system',
    REVIEW: 'type-review',
    PURCHASE: 'type-purchase',
    AUTHOR_APPLY: 'type-author',
    OTHER: 'type-other'
  }
  return map[type] || 'type-other'
}

const getNotificationTypeIcon = (type) => {
  const map = {
    SYSTEM: Document,
    REVIEW: Promotion,
    PURCHASE: Wallet,
    AUTHOR_APPLY: Edit,
    OTHER: Message
  }
  return map[type] || Message
}

onMounted(async () => {
  // 检查是否已登录
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  const freshUser = await refreshUserInfo()
  if (freshUser && (freshUser.role === 'AUTHOR' || freshUser.role === 'ADMIN')) {
    userStore.updateUser(freshUser)
  }
  loadBalance()
  loadFavorites()
  loadPurchased()
  loadAuthorApplyStatus().then(() => {
    if (route.query.showAuthorReject === '1' && authorApplyStatus.value && authorApplyStatus.value.status === 2) {
      showApplyResult.value = true
    }
  })
  loadReadingStats()
})

watch(activeTab, (newTab) => {
  if (newTab === 'recommendations' && recommendations.value.length === 0) {
    loadRecommendations()
  }
  if (newTab === 'history' && readingHistory.value.length === 0) {
    loadHistory()
  }
  if (newTab === 'orders' && orders.value.length === 0) {
    loadOrders()
  }
  if (newTab === 'notifications') {
    loadNotifications()
    loadNotificationUnreadCount()
  }
})
</script>

<style scoped>
.user-center-container {
  min-height: 100vh;
  background: var(--bg-primary);
}

.header {
  background: var(--bg-header);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--primary-color);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-btn {
  color: var(--text-secondary);
  font-weight: 500;
  font-size: 13px;
  gap: 4px;
}

.nav-btn:hover {
  color: var(--primary-color);
}

.logout-btn {
  color: var(--text-tertiary);
}

.main-content {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.profile-section {
  margin-bottom: 16px;
}

.profile-card {
  background: var(--bg-secondary);
  border-radius: 8px;
  padding: 20px;
  border: 1px solid var(--border-color);
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
}

.avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-dark)) !important;
  color: white !important;
  font-size: 26px;
  font-weight: 700;
}

.profile-avatar {
  position: relative;
}

.avatar-uploader {
  position: relative;
  display: inline-block;
  cursor: pointer;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: white;
  font-size: 12px;
}

.avatar-uploader:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay .el-icon {
  font-size: 16px;
  margin-bottom: 2px;
}

.username {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 6px;
}

.user-role {
  display: flex;
  gap: 6px;
}

.wallet-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  background: linear-gradient(135deg, var(--color-vermilion), var(--color-vermilion-dark)) !important;
  border-radius: var(--radius-lg);
  color: white;
}

.wallet-label {
  font-size: 12px;
  opacity: 0.9;
}

.wallet-balance {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin-top: 2px;
}

.balance-value {
  font-size: 24px;
  font-weight: 700;
}

.balance-unit {
  font-size: 12px;
  opacity: 0.9;
}

.wallet-balance-detail {
  display: flex;
  gap: 12px;
  margin-top: 4px;
  font-size: 11px;
  opacity: 0.8;
}

.balance-recharge,
.balance-gift {
  color: rgba(255, 255, 255, 0.9);
}

.recharge-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  border-radius: 16px;
  font-size: 12px;
}

.recharge-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.4);
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.stat-card {
  background: var(--bg-secondary);
  border-radius: 8px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid var(--border-color);
}

.stat-card:hover {
  border-color: var(--primary-color);
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: var(--primary-50);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-color);
  font-size: 20px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
}

.stat-label {
  font-size: 11px;
  color: var(--text-tertiary);
}

.content-section {
  background: var(--bg-secondary);
  border-radius: 8px;
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.tabs-header {
  display: flex;
  border-bottom: 1px solid var(--border-color);
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding: 14px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}

.tab-item:hover {
  color: var(--primary-color);
}

.tab-item.active {
  color: var(--primary-color);
  border-bottom-color: var(--primary-color);
}

.tab-content {
  padding: 16px;
}

.panel {
  min-height: 180px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px;
  color: var(--text-tertiary);
  gap: 10px;
}

.loading-icon {
  font-size: 28px;
  animation: rotate 1s linear infinite;
  color: var(--primary-color);
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.novel-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.novel-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  background: var(--bg-primary);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.novel-item:hover {
  border-color: var(--primary-color);
}

.novel-cover {
  position: relative;
  width: 52px;
  height: 72px;
  border-radius: 4px;
  overflow: hidden;
  background: linear-gradient(135deg, #FFE8EA, #FFF1F2);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: var(--radius-md);
}

.cover-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-color);
  opacity: 0.4;
}

.purchased-badge {
  position: absolute;
  bottom: 3px;
  right: 3px;
  background: var(--success-color);
  color: white;
  font-size: 9px;
  padding: 1px 4px;
  border-radius: 2px;
}

.reading-progress-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: rgba(255, 255, 255, 0.3);
}

.reading-progress-fill {
  height: 100%;
  background: var(--primary-color);
  transition: width 0.3s ease;
}

.orders-header {
  margin-bottom: 16px;
}

.status-filters {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-btn {
  padding: 6px 16px;
  border: 1px solid var(--border-color);
  border-radius: 16px;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
}

.filter-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.filter-btn.active {
  background: var(--primary-color);
  border-color: var(--primary-color);
  color: white;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.order-item:hover {
  border-color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-no {
  font-size: 13px;
  color: var(--text-secondary);
  font-family: monospace;
}

.order-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
}

.order-status.status-0 {
  background: #fff7e6;
  color: #fa8c16;
}

.order-status.status-1 {
  background: #e6f7e6;
  color: #52c41a;
}

.order-status.status-2 {
  background: #f5f5f5;
  color: #999;
}

.order-body {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-type {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.order-novel {
  font-size: 13px;
  color: var(--text-secondary);
}

.order-time {
  font-size: 12px;
  color: var(--text-light);
}

.order-amount {
  text-align: right;
}

.amount-value {
  font-size: 18px;
  font-weight: 700;
  color: var(--primary-color);
}

.amount-unit {
  font-size: 12px;
  color: var(--text-secondary);
  margin-left: 2px;
}

.amount-bonus {
  display: block;
  font-size: 12px;
  color: var(--success-color);
}

.novel-info {
  flex: 1;
  min-width: 0;
}

.novel-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.novel-author {
  font-size: 12px;
  color: var(--text-tertiary);
  margin: 0;
}

.settings-card {
  max-width: 600px;
}

.settings-section {
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.profile-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.info-label {
  font-size: 13px;
  color: var(--text-tertiary);
  min-width: 50px;
}

.info-value {
  font-size: 14px;
  color: var(--text-primary);
}

.settings-divider {
  height: 1px;
  background: var(--border-color);
  margin: 24px 0;
}

.settings-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 16px;
}

.edit-profile-form {
  padding: 10px 0;
}

.avatar-edit-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.avatar-preview {
  position: relative;
  cursor: pointer;
}

.avatar-preview .el-avatar {
  border: 2px solid var(--border-color);
  transition: all 0.3s;
}

.avatar-preview:hover .el-avatar {
  border-color: var(--primary-color);
}

.avatar-edit-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-preview:hover .avatar-edit-overlay {
  opacity: 1;
}

.avatar-edit-overlay .el-icon {
  font-size: 24px;
}

.avatar-edit-overlay span {
  font-size: 12px;
  margin-top: 4px;
}

.avatar-tips {
  margin-top: 12px;
  text-align: center;
}

.avatar-tips p {
  font-size: 12px;
  color: var(--text-tertiary);
  margin: 2px 0;
}

.cropper-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.cropper-container {
  width: 200px;
  height: 200px;
  position: relative;
  border-radius: 50%;
  overflow: hidden;
  background: var(--bg-secondary);
}

.cropper-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cropper-circle-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  box-shadow: 0 0 0 2000px rgba(0, 0, 0, 0.5);
  pointer-events: none;
}

.cropper-circle-mask::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border: 2px dashed rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  box-sizing: border-box;
}

.cropper-guide {
  margin-top: 16px;
  text-align: center;
}

.cropper-guide p {
  font-size: 13px;
  color: var(--text-tertiary);
  margin: 0;
}

.gender-radio-group {
  display: flex;
  gap: 20px;
}

.gender-option {
  display: flex;
  align-items: center;
  gap: 4px;
}

.gender-option .el-icon {
  font-size: 16px;
}

@media (max-width: 768px) {
  .profile-info-grid {
    grid-template-columns: 1fr;
  }

  .gender-radio-group {
    flex-direction: column;
    gap: 10px;
  }

  .settings-card {
    max-width: 100%;
  }
}

.recharge-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 16px;
}

.recharge-option {
  padding: 14px;
  border: 2px solid var(--border-color);
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.recharge-option:hover {
  border-color: var(--primary-color);
}

.recharge-option.selected {
  border-color: var(--primary-color);
  background: var(--primary-50);
}

.option-amount {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
}

.option-unit {
  font-size: 11px;
  color: var(--text-tertiary);
}

.option-bonus {
  margin-top: 3px;
  font-size: 11px;
  color: var(--primary-color);
  font-weight: 500;
}

.custom-amount {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 14px;
  border-top: 1px solid var(--border-color);
  font-size: 13px;
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .stats-section {
    grid-template-columns: 1fr;
  }

  .tabs-header {
    overflow-x: auto;
  }

  .tab-item {
    padding: 12px 14px;
    white-space: nowrap;
  }
}

@media (max-width: 767px) {
  .header-inner {
    padding: 0 12px;
  }
  
  .logo-text {
    display: none;
  }
  
  .user-info {
    gap: 6px;
  }
  
  .username {
    display: none;
  }
  
  .main-content {
    padding: 12px;
  }
  
  .welcome-section {
    padding: 16px;
    margin-bottom: 12px;
  }
  
  .welcome-title {
    font-size: 16px;
  }
  
  .stats-section {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
    margin-bottom: 12px;
  }
  
  .stat-card {
    padding: 12px;
    flex-direction: column;
    text-align: center;
    gap: 6px;
  }
  
  .stat-icon {
    width: 32px;
    height: 32px;
    font-size: 16px;
  }
  
  .stat-value {
    font-size: 18px;
  }
  
  .content-section {
    padding: 12px;
    margin-bottom: 12px;
  }
  
  .order-item {
    padding: 12px;
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .order-book {
    flex-direction: row;
    width: 100%;
  }
  
  .order-cover {
    width: 50px;
    height: 67px;
  }
  
  .order-info {
    flex: 1;
  }
  
  .order-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .apply-btn {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .stats-section {
    grid-template-columns: 1fr 1fr;
  }
  
  .stat-card {
    padding: 10px;
  }
  
  .stat-value {
    font-size: 16px;
  }
}

.apply-result-content {
  text-align: center;
  padding: 20px 0;
}

.result-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 32px;
}

.result-icon.rejected {
  background: rgba(245, 108, 108, 0.1);
  color: var(--danger-color);
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 20px;
}

.result-info {
  text-align: left;
  background: var(--bg-secondary);
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.result-info p {
  margin: 0 0 12px;
  font-size: 14px;
  color: var(--text-secondary);
}

.reject-reason {
  background: rgba(245, 108, 108, 0.1);
  padding: 12px;
  border-radius: 6px;
  color: var(--danger-color);
  font-size: 14px;
  line-height: 1.6;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.feedback-panel {
  padding: 16px;
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.feedback-header h3 {
  margin: 0;
  font-size: 16px;
  color: var(--text-primary);
}

.feedback-list-container {
  min-height: 200px;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feedback-item {
  background: var(--bg-primary);
  border-radius: 8px;
  padding: 14px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid var(--border-color);
}

.feedback-item:hover {
  border-color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.feedback-item-header {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.feedback-item-content {
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.feedback-item-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-secondary);
}

.feedback-result {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed var(--border-color);
  font-size: 13px;
  color: var(--text-secondary);
}

.result-label {
  font-weight: 500;
  color: var(--success-color);
}

.feedback-detail-content {
  padding: 8px 0;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 14px;
}

.detail-row .label {
  color: var(--text-secondary);
  min-width: 80px;
}

.detail-row .value {
  color: var(--text-primary);
}

.detail-section {
  margin-bottom: 14px;
}

.detail-section .label {
  display: block;
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 6px;
}

.content-box {
  background: var(--bg-secondary);
  padding: 12px;
  border-radius: 6px;
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-primary);
  white-space: pre-wrap;
}

.image-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.detail-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
}

.result-section {
  margin-top: 16px;
}

.result-box {
  background: #f0f9eb;
  padding: 12px;
  border-radius: 6px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--success-color);
  margin-bottom: 8px;
}

.result-content {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.5;
  white-space: pre-wrap;
}

.tab-badge {
  margin-left: 4px;
}

.tab-badge :deep(.el-badge__content) {
  font-size: 10px;
  transform: scale(0.85);
}

.notifications-panel {
  width: 100%;
}

.notifications-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.notifications-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.notifications-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.notifications-list-container {
  min-height: 200px;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  background: var(--bg-secondary);
  border-radius: 8px;
  border: 1px solid var(--border-color);
  cursor: pointer;
  transition: all 0.2s ease;
}

.notification-item:hover {
  border-color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.notification-item.unread {
  background: linear-gradient(135deg, #fff7e6, #ffffff);
  border-left: 3px solid var(--primary-color);
}

.notification-item-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 18px;
  background: #f0f2f5;
  color: #909399;
}

.notification-item-icon.type-system { background: #e6f7ff; color: #1890ff; }
.notification-item-icon.type-review { background: #f6ffed; color: #52c41a; }
.notification-item-icon.type-purchase { background: #fff7e6; color: #fa8c16; }
.notification-item-icon.type-author { background: #fff0f6; color: #eb2f96; }
.notification-item-icon.type-other { background: #f0f2f5; color: #909399; }

.notification-item-content {
  flex: 1;
  min-width: 0;
}

.notification-item-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.notification-item-text {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  margin-bottom: 6px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notification-item-time {
  font-size: 12px;
  color: var(--text-tertiary);
}

.notification-item-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
}
</style>
