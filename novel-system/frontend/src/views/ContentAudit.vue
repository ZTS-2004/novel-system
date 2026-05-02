<template>
  <div class="content-audit-page">
    <!-- 页面头部 -->
    <div class="page-header animate-fadeIn">
      <div class="page-title-section">
        <h2>内容审核管理</h2>
        <p>管理小说与章节的审核工作，确保平台内容质量</p>
      </div>
    </div>

    <!-- 审核统计卡片 -->
    <div class="stats-cards animate-fadeInUp">
      <div class="stat-card">
        <div class="stat-icon pending">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ auditStats.pendingNovels + auditStats.pendingChapters }}</span>
          <span class="stat-label">待审核总数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon today">
          <el-icon><Calendar /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ auditStats.todayCount }}</span>
          <span class="stat-label">今日审核</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon week">
          <el-icon><DataLine /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ auditStats.weekCount }}</span>
          <span class="stat-label">本周审核</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon rate">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ auditStats.passRate }}%</span>
          <span class="stat-label">通过率</span>
        </div>
      </div>
    </div>

    <!-- 主内容区 - Tabs切换 -->
    <div class="audit-content animate-fadeInUp" style="animation-delay: 0.1s">
      <el-tabs v-model="activeTab" type="border-card" class="audit-tabs">
        <!-- 小说审核 Tab -->
        <el-tab-pane name="novels">
          <template #label>
            <span class="tab-label">
              小说审核
              <el-badge
                :value="auditStats.pendingNovels"
                :hidden="auditStats.pendingNovels === 0"
                :max="99"
                class="tab-badge"
              />
            </span>
          </template>

          <!-- 筛选栏 -->
          <div class="filter-bar">
            <div class="filter-left">
              <el-button
                v-if="selectedNovels.length > 0"
                type="success"
                class="batch-btn"
                @click="handleBatchPass('novel')"
              >
                <el-icon><Select /></el-icon>
                批量通过 ({{ selectedNovels.length }})
              </el-button>
              <el-button
                v-if="selectedNovels.length > 0"
                type="danger"
                class="batch-btn"
                @click="handleBatchReject('novel')"
              >
                <el-icon><CloseBold /></el-icon>
                批量驳回 ({{ selectedNovels.length }})
              </el-button>
              <el-select
                v-model="novelFilter.status"
                placeholder="审核状态"
                clearable
                class="filter-select"
                @change="loadNovelList(true)"
              >
                <el-option label="全部" value="" />
                <el-option label="待审核" :value="0" />
                <el-option label="已通过" :value="1" />
                <el-option label="已驳回" :value="2" />
                <el-option label="已下架" :value="3" />
                <el-option label="已上架" :value="4" />
              </el-select>
              <el-select
                v-model="novelFilter.category"
                placeholder="分类"
                clearable
                class="filter-select"
                @change="loadNovelList(true)"
              >
                <el-option label="全部" value="" />
                <el-option v-for="cat in categoryList" :key="cat.name" :label="cat.name" :value="cat.name" />
              </el-select>
              <el-select
                v-model="novelFilter.sort"
                placeholder="排序方式"
                clearable
                class="filter-select"
                @change="loadNovelList(true)"
              >
                <el-option label="ID降序" value="id_desc" />
                <el-option label="ID升序" value="id_asc" />
              </el-select>
              <el-date-picker
                v-model="novelFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                class="filter-date"
                @change="loadNovelList(true)"
              />
              <el-input
                v-model="novelFilter.keyword"
                placeholder="搜索标题或作者"
                clearable
                class="filter-input"
                @keyup.enter="loadNovelList(true)"
                @clear="loadNovelList(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <el-button type="primary" class="search-btn" @click="loadNovelList(true)">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <!-- 小说列表表格 -->
          <div class="table-container">
            <el-table
              v-loading="novelLoading"
              :data="novelList"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleNovelSelectionChange"
            >
              <el-table-column type="selection" width="55" />
              <el-table-column prop="id" label="ID" width="80" sortable="custom" />
              <el-table-column label="小说信息" min-width="240">
                <template #default="{ row }">
                  <div class="novel-cell">
                    <img :src="getCoverUrl(row.cover)" class="novel-cover" loading="lazy" @error="handleImageError" />
                    <div class="novel-info">
                      <span class="novel-title">{{ row.title }}</span>
                      <span class="novel-author">作者：{{ row.authorName || '未知' }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="分类" width="100">
                <template #default="{ row }">
                  <el-tag size="small" type="info">
                    {{ row.category || '-' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="提交时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getReviewStatusType(row.status)" size="small" effect="dark">
                    {{ getReviewStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="320" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" size="small" link @click="viewNovelDetail(row)">查看详情</el-button>
                  <el-button v-if="row.status === 0" type="success" size="small" link @click="handlePass('novel', row)">
                    通过
                  </el-button>
                  <el-button
                    v-if="row.status === 0"
                    type="danger"
                    size="small"
                    link
                    @click="showRejectDialog('novel', row)"
                  >
                    驳回
                  </el-button>
                  <el-button
                    v-if="row.status === 1 || row.status === 3"
                    type="primary"
                    size="small"
                    link
                    @click="handleOnlineNovel(row)"
                  >
                    上架
                  </el-button>
                  <el-button v-if="row.status === 4" type="warning" size="small" link @click="handleOfflineNovel(row)">
                    下架
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="novelFilter.page"
                v-model:page-size="novelFilter.pageSize"
                :total="novelTotal"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                background
                @size-change="loadNovelList(true)"
                @current-change="loadNovelList(false)"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 章节审核 Tab -->
        <el-tab-pane name="chapters">
          <template #label>
            <span class="tab-label">
              章节审核
              <el-badge
                :value="auditStats.pendingChapters"
                :hidden="auditStats.pendingChapters === 0"
                :max="99"
                class="tab-badge"
              />
            </span>
          </template>

          <!-- 筛选栏 -->
          <div class="filter-bar">
            <div class="filter-left">
              <el-button
                v-if="selectedChapters.length > 0"
                type="success"
                class="batch-btn"
                @click="handleBatchPass('chapter')"
              >
                <el-icon><Select /></el-icon>
                批量通过 ({{ selectedChapters.length }})
              </el-button>
              <el-button
                v-if="selectedChapters.length > 0"
                type="danger"
                class="batch-btn"
                @click="handleBatchReject('chapter')"
              >
                <el-icon><CloseBold /></el-icon>
                批量驳回 ({{ selectedChapters.length }})
              </el-button>
              <el-select
                v-model="chapterFilter.status"
                placeholder="审核状态"
                clearable
                class="filter-select"
                @change="loadChapterList(true)"
              >
                <el-option label="全部" value="" />
                <el-option label="待审核" :value="0" />
                <el-option label="已通过" :value="1" />
                <el-option label="已驳回" :value="2" />
                <el-option label="已下架" :value="3" />
              </el-select>
              <el-select
                v-model="chapterFilter.sort"
                placeholder="排序方式"
                clearable
                class="filter-select"
                @change="loadChapterList(true)"
              >
                <el-option label="ID降序" value="id_desc" />
                <el-option label="ID升序" value="id_asc" />
              </el-select>
              <el-date-picker
                v-model="chapterFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                class="filter-date"
                @change="loadChapterList(true)"
              />
              <el-input
                v-model="chapterFilter.keyword"
                placeholder="搜索章节标题或作者"
                clearable
                class="filter-input"
                @keyup.enter="loadChapterList(true)"
                @clear="loadChapterList(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <el-button type="primary" class="search-btn" @click="loadChapterList(true)">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <!-- 章节列表表格 -->
          <div class="table-container">
            <el-table
              v-loading="chapterLoading"
              :data="chapterList"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleChapterSelectionChange"
            >
              <el-table-column type="selection" width="55" />
              <el-table-column prop="id" label="ID" width="80" sortable="custom" />
              <el-table-column prop="chapterOrder" label="章节序号" width="100">
                <template #default="{ row }">第{{ row.chapterOrder || 0 }}章</template>
              </el-table-column>
              <el-table-column label="章节信息" min-width="240">
                <template #default="{ row }">
                  <div class="chapter-cell">
                    <div class="chapter-info">
                      <span class="chapter-title">{{ row.title }}</span>
                      <span class="chapter-novel">所属小说：{{ row.novelTitle || '-' }}</span>
                      <span class="chapter-author">作者：{{ row.authorName || '未知' }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="wordCount" label="字数" width="90">
                <template #default="{ row }">{{ row.wordCount || 0 }}字</template>
              </el-table-column>
              <el-table-column prop="createTime" label="提交时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getChapterStatusType(row.status)" size="small" effect="dark">
                    {{ getChapterStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="320" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" size="small" link @click="viewChapterDetail(row)">查看详情</el-button>
                  <el-button
                    v-if="row.status === 0"
                    type="success"
                    size="small"
                    link
                    @click="handlePass('chapter', row)"
                  >
                    通过
                  </el-button>
                  <el-button
                    v-if="row.status === 0"
                    type="danger"
                    size="small"
                    link
                    @click="showRejectDialog('chapter', row)"
                  >
                    驳回
                  </el-button>
                  <el-button v-if="row.status === 2" type="danger" size="small" link @click="handleDeleteChapter(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="chapterFilter.page"
                v-model:page-size="chapterFilter.pageSize"
                :total="chapterTotal"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                background
                @size-change="loadChapterList(true)"
                @current-change="loadChapterList(false)"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 评论审核 Tab -->
        <el-tab-pane name="comments">
          <template #label>
            <span class="tab-label">
              评论管理
              <el-badge
                :value="auditStats.pendingComments"
                :hidden="auditStats.pendingComments === 0"
                :max="99"
                class="tab-badge"
              />
            </span>
          </template>

          <!-- 筛选栏 -->
          <div class="filter-bar">
            <div class="filter-left">
              <el-button
                v-if="selectedComments.length > 0"
                type="danger"
                class="batch-btn"
                @click="handleBatchDeleteComment"
              >
                <el-icon><CloseBold /></el-icon>
                批量删除 ({{ selectedComments.length }})
              </el-button>
              <el-select
                v-model="commentFilter.status"
                placeholder="审核状态"
                clearable
                class="filter-select"
                @change="loadCommentList(true)"
              >
                <el-option label="全部" value="" />
                <el-option label="待审核" :value="0" />
                <el-option label="已通过" :value="1" />
                <el-option label="已驳回" :value="2" />
                <el-option label="已删除" :value="3" />
              </el-select>
              <el-select
                v-model="commentFilter.sort"
                placeholder="排序方式"
                clearable
                class="filter-select"
                @change="loadCommentList(true)"
              >
                <el-option label="ID降序" value="id_desc" />
                <el-option label="ID升序" value="id_asc" />
                <el-option label="最新" value="createTime_desc" />
                <el-option label="最早" value="createTime_asc" />
                <el-option label="最多点赞" value="likeCount_desc" />
              </el-select>
              <el-date-picker
                v-model="commentFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                class="filter-date"
                @change="loadCommentList(true)"
              />
              <el-input
                v-model="commentFilter.keyword"
                placeholder="搜索评论内容或用户名"
                clearable
                class="filter-input"
                @input="handleCommentSearchInput"
                @keyup.enter="loadCommentList(true)"
                @clear="loadCommentList(true)"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <el-button type="primary" class="search-btn" @click="loadCommentList(true)">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </div>

          <!-- 评论列表表格 -->
          <div class="table-container">
            <el-table
              v-loading="commentLoading"
              :data="commentList"
              style="width: 100%"
              class="modern-table"
              @selection-change="handleCommentSelectionChange"
            >
              <el-table-column type="selection" width="55" />
              <el-table-column prop="id" label="ID" width="80" sortable="custom" />
              <el-table-column label="评论信息" min-width="240">
                <template #default="{ row }">
                  <div class="comment-cell">
                    <span class="comment-user">用户：{{ row.userName || '未知' }}</span>
                    <span class="comment-novel">小说：{{ row.novelTitle || '-' }}</span>
                    <span class="comment-content">{{ row.content || '' }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="likeCount" label="点赞数" width="90">
                <template #default="{ row }">{{ row.likeCount || 0 }}</template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="170">
                <template #default="{ row }">
                  {{ formatTime(row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getCommentStatusType(row.status)" size="small" effect="dark">
                    {{ getCommentStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="260" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" size="small" link @click="viewCommentDetail(row)">查看详情</el-button>
                  <el-button v-if="row.status !== 3" type="danger" size="small" link @click="handleDeleteComment(row)">
                    删除
                  </el-button>
                  <el-button v-if="row.status === 0" type="success" size="small" link @click="handlePassComment(row)">
                    通过
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="commentFilter.page"
                v-model:page-size="commentFilter.pageSize"
                :total="commentTotal"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                background
                @size-change="loadCommentList(true)"
                @current-change="loadCommentList(false)"
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 详情弹窗 - 小说 -->
    <el-dialog v-model="novelDetailVisible" title="小说审核详情" width="700px" class="detail-dialog" destroy-on-close>
      <div v-loading="detailLoading" class="detail-content">
        <div v-if="currentNovel" class="novel-detail">
          <div class="detail-header">
            <img :src="getCoverUrl(currentNovel.cover)" class="detail-cover" @error="handleImageError" />
            <div class="detail-meta">
              <h3>{{ currentNovel.title }}</h3>
              <div class="meta-row">
                <span>作者：{{ currentNovel.authorName || '未知' }}</span>
                <span>分类：{{ currentNovel.category || '-' }}</span>
              </div>
              <div class="meta-row">
                <span>提交时间：{{ formatTime(currentNovel.createTime) }}</span>
                <el-tag :type="getReviewStatusType(currentNovel.status)" effect="dark">
                  {{ getReviewStatusText(currentNovel.status) }}
                </el-tag>
              </div>
            </div>
          </div>
          <el-divider />
          <div class="detail-body">
            <div class="detail-section">
              <h4>简介</h4>
              <p class="description">
                {{ currentNovel.description || '暂无简介' }}
              </p>
            </div>
            <div v-if="currentNovel.tags" class="detail-section">
              <h4>标签</h4>
              <div class="tags-list">
                <el-tag v-for="tag in currentNovel.tags.split(',')" :key="tag" size="small" class="tag-item">
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="novelDetailVisible = false">关闭</el-button>
        <el-button
          v-if="currentNovel && (currentNovel.status === 'PENDING' || currentNovel.status === 0)"
          type="success"
          @click="handlePass('novel', currentNovel); novelDetailVisible = false"
        >
          审核通过
        </el-button>
        <el-button
          v-if="currentNovel && (currentNovel.status === 'PENDING' || currentNovel.status === 0)"
          type="danger"
          @click="showRejectDialog('novel', currentNovel); novelDetailVisible = false"
        >
          驳回
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 - 章节 -->
    <el-dialog v-model="chapterDetailVisible" title="章节审核详情" width="750px" class="detail-dialog" destroy-on-close>
      <div v-loading="detailLoading" class="detail-content">
        <div v-if="currentChapter" class="chapter-detail">
          <div class="detail-header">
            <div class="detail-meta full-width">
              <h3>{{ currentChapter.title }}</h3>
              <div class="meta-row">
                <span>所属小说：{{ currentChapter.novelTitle || '-' }}</span>
                <span>作者：{{ currentChapter.authorName || '未知' }}</span>
              </div>
              <div class="meta-row">
                <span>字数：{{ currentChapter.wordCount || 0 }}字</span>
                <span>提交时间：{{ formatTime(currentChapter.createTime) }}</span>
                <el-tag :type="getReviewStatusType(currentChapter.status)" effect="dark">
                  {{ getReviewStatusText(currentChapter.status) }}
                </el-tag>
              </div>
              <div v-if="currentChapter.reviewReason" class="meta-row reject-reason">
                <span>驳回原因：{{ currentChapter.reviewReason }}</span>
              </div>
            </div>
          </div>
          <el-divider />
          <div class="detail-body chapter-content-preview">
            <h4>正文预览</h4>
            <div class="content-text">
              {{ currentChapter.content || '暂无内容' }}
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="chapterDetailVisible = false">关闭</el-button>
        <el-button
          v-if="currentChapter && (currentChapter.status === 'PENDING' || currentChapter.status === 0)"
          type="success"
          @click="handlePass('chapter', currentChapter); chapterDetailVisible = false"
        >
          审核通过
        </el-button>
        <el-button
          v-if="currentChapter && (currentChapter.status === 'PENDING' || currentChapter.status === 0)"
          type="danger"
          @click="showRejectDialog('chapter', currentChapter); chapterDetailVisible = false"
        >
          驳回
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 - 评论 -->
    <el-dialog v-model="commentDetailVisible" title="评论详情" width="650px" class="detail-dialog" destroy-on-close>
      <div v-loading="detailLoading" class="detail-content">
        <div v-if="currentComment" class="comment-detail">
          <div class="detail-header">
            <div class="detail-meta full-width">
              <h3>评论内容</h3>
              <div class="meta-row">
                <span>用户：{{ currentComment.username || '未知' }}</span>
                <span>小说：{{ currentComment.novelTitle || '-' }}</span>
              </div>
              <div class="meta-row">
                <span>点赞数：{{ currentComment.likeCount || 0 }}</span>
                <span>评论时间：{{ formatTime(currentComment.createTime) }}</span>
                <el-tag :type="getCommentStatusType(currentComment.status)" effect="dark">
                  {{ getCommentStatusText(currentComment.status) }}
                </el-tag>
              </div>
              <div v-if="currentComment.isReply" class="meta-row reply-info">
                <span>回复评论：{{ currentComment.parentContent || '-' }}</span>
              </div>
            </div>
          </div>
          <el-divider />
          <div class="detail-body comment-content-preview">
            <h4>评论正文</h4>
            <div class="content-text">
              {{ currentComment.content || '暂无内容' }}
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="commentDetailVisible = false">关闭</el-button>
        <el-button
          v-if="currentComment && currentComment.status === 0"
          type="success"
          @click="handlePassComment(currentComment); commentDetailVisible = false"
        >
          审核通过
        </el-button>
        <el-button
          v-if="currentComment && currentComment.status === 0"
          type="danger"
          @click="handleDeleteComment(currentComment); commentDetailVisible = false"
        >
          删除评论
        </el-button>
      </template>
    </el-dialog>

    <!-- 驳回原因弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="驳回审核" width="500px" class="reject-dialog" destroy-on-close>
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules" label-width="80px">
        <el-form-item label="驳回对象">
          <span class="reject-target">{{ rejectTargetName }}</span>
        </el-form-item>
        <el-form-item label="驳回原因" prop="reason">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入驳回原因（必填），将通知给作者"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="rejectLoading" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>

    <!-- 自定义确认对话框 -->
    <ConfirmDialog
      v-model="confirmDialog.visible"
      :title="confirmDialog.title"
      :type="confirmDialog.type"
      :confirm-button-text="confirmDialog.confirmText"
      :cancel-button-text="confirmDialog.cancelText"
      :loading="confirmDialog.loading"
      @confirm="handleConfirmDialog"
      @cancel="handleCancelDialog"
    >
      {{ confirmDialog.message }}
    </ConfirmDialog>
  </div>
</template>

<script setup>
  import { ref, reactive, computed, onMounted, watch } from 'vue'
  import { ElMessage } from 'element-plus'
  import { Clock, Calendar, DataLine, TrendCharts, Search, Select, CloseBold } from '@element-plus/icons-vue'
  import request from '@/utils/request'
  import { API } from '@/utils/request'
  import { useMenuStore } from '@/stores/menu'
  import ConfirmDialog from '@/components/ConfirmDialog.vue'

  const menuStore = useMenuStore()

  // ==================== 确认对话框状态 ====================
  const confirmDialog = ref({
    visible: false,
    title: '确认操作',
    message: '',
    type: 'warning',
    confirmText: '确认',
    cancelText: '取消',
    loading: false,
    callback: null,
  })

  /** 显示确认对话框 */
  const showConfirm = (options) => {
    confirmDialog.value = {
      visible: true,
      title: options.title || '确认操作',
      message: options.message || '',
      type: options.type || 'warning',
      confirmText: options.confirmText || '确认',
      cancelText: options.cancelText || '取消',
      loading: false,
      callback: options.callback || null,
    }
  }

  /** 确认对话框确认回调 */
  const handleConfirmDialog = async () => {
    if (confirmDialog.value.callback) {
      confirmDialog.value.loading = true
      try {
        await confirmDialog.value.callback()
        confirmDialog.value.visible = false
      } finally {
        confirmDialog.value.loading = false
      }
    } else {
      confirmDialog.value.visible = false
    }
  }

  /** 确认对话框取消回调 */
  const handleCancelDialog = () => {
    confirmDialog.value.visible = false
  }

  // ==================== Tab 切换 ====================
  const activeTab = ref('novels')

  // ==================== 审核统计数据 ====================
  const auditStats = reactive({
    pendingNovels: 0,
    pendingChapters: 0,
    pendingComments: 0,
    todayCount: 0,
    weekCount: 0,
    passRate: 0,
  })

  /** 加载审核统计数据 */
  const loadAuditStats = async () => {
    try {
      // 获取未读数量（含待审核数量）
      await menuStore.fetchUnreadCount()
      auditStats.pendingNovels = menuStore.unreadCount.novelAudit || 0
      auditStats.pendingChapters = menuStore.unreadCount.chapterAudit || 0
      auditStats.pendingComments = menuStore.unreadCount.commentManage || 0

      // 获取管理后台统计数据（今日/本周审核数、通过率等）
      const res = await request({
        method: API.admin.stats.method,
        url: API.admin.stats.path,
      })
      if (res.code === 200 && res.data) {
        auditStats.todayCount = res.data.todayReviewed || 0
        auditStats.weekCount = res.weekReviewed || 0
        // 计算通过率
        const total = (res.totalApproved || 0) + (res.totalRejected || 0)
        auditStats.passRate = total > 0 ? Math.round((res.totalApproved / total) * 100) : 0
      }
    } catch (error) {
      console.error('加载审核统计失败:', error)
      ElMessage.error('加载审核统计数据失败，请刷新重试')
    }
  }

  // ==================== 小说审核相关 ====================
  const novelList = ref([])
  const novelTotal = ref(0)
  const novelLoading = ref(false)
  const selectedNovels = ref([])
  const categoryList = ref([])

  const novelFilter = reactive({
    page: 1,
    pageSize: 10,
    status: '',
    keyword: '',
    category: '',
    dateRange: null,
    sort: 'id_desc',
  })

  /** 加载分类列表 */
  const loadCategoryList = async () => {
    try {
      const res = await request({
        method: API.reader.categories.method,
        url: API.reader.categories.path,
      })
      if (res.code === 200) {
        categoryList.value = res.data || []
      }
    } catch (error) {
      console.error('加载分类列表失败:', error)
    }
  }

  /** 加载小说审核列表 */
  const loadNovelList = async (resetPage = false) => {
    if (resetPage) novelFilter.page = 1
    novelLoading.value = true
    try {
      const params = {
        page: novelFilter.page,
        size: novelFilter.pageSize,
      }
      if (novelFilter.status !== '' && novelFilter.status !== null) params.status = novelFilter.status
      if (novelFilter.keyword) params.keyword = novelFilter.keyword
      if (novelFilter.category) params.category = novelFilter.category
      if (novelFilter.dateRange && novelFilter.dateRange.length === 2) {
        params.startDate = novelFilter.dateRange[0]
        params.endDate = novelFilter.dateRange[1]
      }
      // 解析排序方式
      if (novelFilter.sort) {
        const [sortField, sortOrder] = novelFilter.sort.split('_')
        params.sortField = sortField
        params.sortOrder = sortOrder
      }

      const res = await request({
        method: API.admin.novels.method,
        url: API.admin.novels.path,
        params,
      })
      if (res.code === 200) {
        novelList.value = res.data?.content || res.data?.records || []
        novelTotal.value = res.data?.totalElements || res.data?.total || 0
      }
    } catch (error) {
      console.error('加载小说审核列表失败:', error)
      ElMessage.error('加载小说审核列表失败，请刷新重试')
    } finally {
      novelLoading.value = false
    }
  }

  /** 小说多选变化 */
  const handleNovelSelectionChange = (selection) => {
    selectedNovels.value = selection
  }

  // ==================== 章节审核相关 ====================
  const chapterList = ref([])
  const chapterTotal = ref(0)
  const chapterLoading = ref(false)
  const selectedChapters = ref([])

  const chapterFilter = reactive({
    page: 1,
    pageSize: 10,
    status: '',
    keyword: '',
    dateRange: null,
    sort: 'id_desc',
  })

  /** 加载章节审核列表 */
  const loadChapterList = async (resetPage = false) => {
    if (resetPage) chapterFilter.page = 1
    chapterLoading.value = true
    try {
      const params = {
        page: chapterFilter.page,
        size: chapterFilter.pageSize,
      }
      if (chapterFilter.status !== '' && chapterFilter.status !== null) params.status = chapterFilter.status
      if (chapterFilter.keyword) params.keyword = chapterFilter.keyword
      if (chapterFilter.dateRange && chapterFilter.dateRange.length === 2) {
        params.startDate = chapterFilter.dateRange[0]
        params.endDate = chapterFilter.dateRange[1]
      }
      // 解析排序方式
      if (chapterFilter.sort) {
        const [sortField, sortOrder] = chapterFilter.sort.split('_')
        params.sortField = sortField
        params.sortOrder = sortOrder
      }

      const res = await request({
        method: API.admin.pendingChapters.method,
        url: API.admin.pendingChapters.path,
        params,
      })
      if (res.code === 200) {
        chapterList.value = res.data?.content || res.data?.records || []
        chapterTotal.value = res.data?.totalElements || res.data?.total || 0
      }
    } catch (error) {
      console.error('加载章节审核列表失败:', error)
      ElMessage.error('加载章节审核列表失败，请刷新重试')
    } finally {
      chapterLoading.value = false
    }
  }

  /** 章节多选变化 */
  const handleChapterSelectionChange = (selection) => {
    selectedChapters.value = selection
  }

  // ==================== 状态配置常量 ====================
  const COMMENT_STATUS_MAP = {
    type: { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' },
    text: { 0: '待审核', 1: '已通过', 2: '已驳回', 3: '已删除' },
  }

  const NOVEL_STATUS_MAP = {
    type: { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info', 4: 'primary' },
    text: { 0: '待审核', 1: '已通过', 2: '已驳回', 3: '已下架', 4: '已上架' },
  }

  const CHAPTER_STATUS_MAP = {
    type: { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' },
    text: { 0: '待审核', 1: '已通过', 2: '已驳回', 3: '已下架' },
  }

  // ==================== 评论管理相关 ====================
  const commentList = ref([])
  const commentTotal = ref(0)
  const commentLoading = ref(false)
  const selectedComments = ref([])
  let commentSearchTimer = null

  const commentFilter = reactive({
    page: 1,
    pageSize: 10,
    status: '',
    keyword: '',
    sort: 'createTime_desc',
    dateRange: null,
  })

  /** 评论搜索输入防抖处理 */
  const handleCommentSearchInput = () => {
    if (commentSearchTimer) {
      clearTimeout(commentSearchTimer)
    }
    commentSearchTimer = setTimeout(() => {
      loadCommentList(true)
    }, 300)
  }

  /** 加载评论列表 */
  const loadCommentList = async (resetPage = false) => {
    if (resetPage) commentFilter.page = 1
    commentLoading.value = true
    try {
      const params = {
        page: commentFilter.page,
        size: commentFilter.pageSize,
      }
      if (commentFilter.status !== '' && commentFilter.status !== null) params.status = commentFilter.status
      if (commentFilter.keyword) params.keyword = commentFilter.keyword
      if (commentFilter.dateRange && commentFilter.dateRange.length === 2) {
        params.startDate = commentFilter.dateRange[0]
        params.endDate = commentFilter.dateRange[1]
      }
      // 解析排序方式
      if (commentFilter.sort) {
        const [sortField, sortOrder] = commentFilter.sort.split('_')
        params.sort = sortField
        params.order = sortOrder
      }

      const res = await request({
        method: API.admin.getComments.method,
        url: API.admin.getComments.path,
        params,
      })
      if (res.code === 200) {
        commentList.value = res.data?.content || res.data?.records || []
        commentTotal.value = res.data?.totalElements || res.data?.total || 0
      }
    } catch (error) {
      console.error('加载评论列表失败:', error)
      ElMessage.error('加载评论列表失败，请刷新重试')
    } finally {
      commentLoading.value = false
    }
  }

  /** 评论多选变化 */
  const handleCommentSelectionChange = (selection) => {
    selectedComments.value = selection
  }

  /** 删除评论 */
  const handleDeleteComment = async (row) => {
    showConfirm({
      title: '确认删除',
      message: `确认删除该评论？此操作不可恢复。`,
      type: 'warning',
      confirmText: '确认删除',
      cancelText: '取消',
      callback: async () => {
        const res = await request({
          method: API.admin.deleteComment(row.id).method,
          url: API.admin.deleteComment(row.id).path,
        })
        if (res.code === 200 || res.code === 204) {
          ElMessage.success('评论已删除')
          loadCommentList(false)
          loadAuditStats()
        }
      },
    })
  }

  /** 通过评论审核 */
  const handlePassComment = async (row) => {
    showConfirm({
      title: '确认通过',
      message: `确认通过该评论的审核？`,
      type: 'success',
      confirmText: '确认通过',
      cancelText: '取消',
      callback: async () => {
        const res = await request({
          method: API.admin.reviewComment(row.id).method,
          url: API.admin.reviewComment(row.id).path,
          data: { result: 1 },
        })
        if (res.code === 200 || res.code === 204) {
          ElMessage.success('评论审核通过')
          loadCommentList(false)
          loadAuditStats()
        }
      },
    })
  }

  /** 批量删除评论 */
  const handleBatchDeleteComment = async () => {
    showConfirm({
      title: '确认批量删除',
      message: `确认批量删除选中的 ${selectedComments.value.length} 条评论？此操作不可恢复。`,
      type: 'error',
      confirmText: '确认删除',
      cancelText: '取消',
      callback: async () => {
        const ids = selectedComments.value.map((item) => item.id)
        const res = await request({
          method: API.admin.batchDeleteComments.method,
          url: API.admin.batchDeleteComments.path,
          data: ids,
        })
        if (res.code === 200 || res.code === 204) {
          ElMessage.success('批量删除评论成功')
          loadCommentList(false)
          selectedComments.value = []
          loadAuditStats()
        }
      },
    })
  }

  /** 获取评论状态对应的 Tag 类型 */
  const getCommentStatusType = (status) => {
    return COMMENT_STATUS_MAP.type[status] || 'info'
  }

  /** 获取评论状态文本 */
  const getCommentStatusText = (status) => {
    return COMMENT_STATUS_MAP.text[status] || '未知'
  }

  // ==================== 详情弹窗 ====================
  const novelDetailVisible = ref(false)
  const chapterDetailVisible = ref(false)
  const commentDetailVisible = ref(false)
  const detailLoading = ref(false)
  const currentNovel = ref(null)
  const currentChapter = ref(null)
  const currentComment = ref(null)

  /** 查看小说详情 */
  const viewNovelDetail = async (row) => {
    currentNovel.value = row
    detailLoading.value = true
    novelDetailVisible.value = true
    // 如果需要额外请求详情数据可在此处添加
    detailLoading.value = false
  }

  /** 查看章节详情 */
  const viewChapterDetail = async (row) => {
    currentChapter.value = row
    detailLoading.value = true
    chapterDetailVisible.value = true
    // 如果需要额外请求详情数据（如完整内容）可在此处添加
    detailLoading.value = false
  }

  /** 查看评论详情 */
  const viewCommentDetail = async (row) => {
    currentComment.value = row
    detailLoading.value = true
    commentDetailVisible.value = true
    detailLoading.value = false
  }

  // ==================== 审核操作 ====================

  /**
   * 通过审核
   * @param {'novel'|'chapter'} type 审核类型
   * @param {Object} item 待审核项
   */
  const handlePass = async (type, item) => {
    showConfirm({
      title: '确认通过',
      message: `确认通过该${type === 'novel' ? '小说' : '章节'}「${item.title || item.name}」的审核？`,
      type: 'success',
      confirmText: '确认通过',
      cancelText: '取消',
      callback: async () => {
        const apiConfig = type === 'novel' ? API.admin.reviewNovel(item.id) : API.admin.reviewChapter(item.id)

        const res = await request({
          method: apiConfig.method,
          url: apiConfig.path,
          data: { result: 1 },
        })

        if (res.code === 200 || res.code === 204) {
          ElMessage.success(`${type === 'novel' ? '小说' : '章节'}「${item.title || item.name}」已通过审核`)
          if (type === 'novel') {
            loadNovelList(false)
          } else {
            loadChapterList(false)
          }
          loadAuditStats()
        }
      },
    })
  }

  // ==================== 驳回操作 ====================
  const rejectDialogVisible = ref(false)
  const rejectFormRef = ref(null)
  const rejectLoading = ref(false)
  const rejectType = ref('') // 'novel' | 'chapter'
  const rejectItem = ref(null) // 当前驳回项
  const rejectTargetName = ref('')

  const rejectForm = reactive({
    reason: '',
  })

  const rejectRules = {
    reason: [
      { required: true, message: '请输入驳回原因', trigger: 'blur' },
      { min: 5, max: 500, message: '驳回原因长度在5-500个字符之间', trigger: 'blur' },
    ],
  }

  /** 显示驳回弹窗 */
  const showRejectDialog = (type, item) => {
    rejectType.value = type
    rejectItem.value = item
    rejectTargetName.value = item.title || item.name || '未知'
    rejectForm.reason = ''
    rejectDialogVisible.value = true
  }

  /** 确认驳回 */
  const confirmReject = async () => {
    if (!rejectFormRef.value) return

    try {
      await rejectFormRef.value.validate()
    } catch {
      return
    }

    rejectLoading.value = true
    try {
      const apiConfig =
        rejectType.value === 'novel'
          ? API.admin.reviewNovel(rejectItem.value.id)
          : API.admin.reviewChapter(rejectItem.value.id)

      const res = await request({
        method: apiConfig.method,
        url: apiConfig.path,
        data: {
          result: 2,
          reason: rejectForm.reason,
        },
      })

      if (res.code === 200 || res.code === 204) {
        ElMessage.success(`已驳回${rejectType.value === 'novel' ? '小说' : '章节'}「${rejectTargetName.value}」`)
        rejectDialogVisible.value = false
        // 刷新对应列表
        if (rejectType.value === 'novel') {
          loadNovelList(false)
        } else {
          loadChapterList(false)
        }
        // 刷新统计
        loadAuditStats()
      }
    } catch (error) {
      console.error('驳回失败:', error)
    } finally {
      rejectLoading.value = false
    }
  }

  // ==================== 批量操作 ====================

  /**
   * 批量通过
   * @param {'novel'|'channel'} type 类型
   */
  const handleBatchPass = async (type) => {
    const items = type === 'novel' ? selectedNovels.value : selectedChapters.value
    const typeName = type === 'novel' ? '小说' : '章节'

    try {
      await ElMessageBox.confirm(`确认批量通过选中的 ${items.length} 条${typeName}？`, '批量通过确认', {
        confirmButtonText: '确认通过',
        cancelButtonText: '取消',
        type: 'warning',
      })

      let successCount = 0
      let failCount = 0

      for (const item of items) {
        try {
          const apiConfig = type === 'novel' ? API.admin.reviewNovel(item.id) : API.admin.reviewChapter(item.id)

          await request({
            method: apiConfig.method,
            url: apiConfig.path,
            data: { result: 1 },
          })
          successCount++
        } catch {
          failCount++
        }
      }

      if (successCount > 0) {
        ElMessage.success(`成功通过 ${successCount} 条${typeName}${failCount > 0 ? `，${failCount} 条失败` : ''}`)
      }
      if (failCount > 0 && successCount === 0) {
        ElMessage.error(`批量通过失败，共 ${failCount} 条`)
      }

      // 刷新列表和统计
      if (type === 'novel') {
        loadNovelList(false)
        selectedNovels.value = []
      } else {
        loadChapterList(false)
        selectedChapters.value = []
      }
      loadAuditStats()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('批量通过失败:', error)
      }
    }
  }

  /**
   * 批量驳回
   * @param {'novel'|'chapter'} type 类型
   */
  const handleBatchReject = async (type) => {
    const items = type === 'novel' ? selectedNovels.value : selectedChapters.value
    const typeName = type === 'novel' ? '小说' : '章节'

    // 先让用户填写统一的驳回原因
    rejectType.value = type
    rejectItem.value = null // 标记为批量模式
    rejectTargetName.value = `选中的 ${items.length} 条${typeName}`
    rejectForm.reason = ''
    rejectDialogVisible.value = true
  }

  // ==================== 工具函数 ====================

  /** 获取封面URL */
  const getCoverUrl = (path) => {
    if (!path) return '/default-cover.svg'
    if (path.startsWith('http')) return path
    if (path.startsWith('/default-cover')) return path
    if (path.startsWith('/uploads')) return path.replace('/uploads', '/api/upload')
    if (path.startsWith('/upload')) return `/api${path}`
    const normalizedPath = path.startsWith('/') ? path.slice(1) : path
    return `/api/upload/${normalizedPath}`
  }

  /** 图片加载错误处理 */
  const handleImageError = (e) => {
    e.target.src = '/default-cover.svg'
  }

  /** 格式化时间 */
  const formatTime = (time) => {
    if (!time) return ''
    const date = new Date(time)
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    const h = String(date.getHours()).padStart(2, '0')
    const min = String(date.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${d} ${h}:${min}`
  }

  /** 获取审核状态对应的 Tag 类型 */
  const getReviewStatusType = (status) => {
    return NOVEL_STATUS_MAP.type[status] || 'info'
  }

  /** 获取审核状态文本 */
  const getReviewStatusText = (status) => {
    return NOVEL_STATUS_MAP.text[status] || '未知'
  }

  /** 上架小说 */
  const handleOnlineNovel = async (row) => {
    showConfirm({
      title: '确认上架',
      message: `确认上架小说「${row.title}」？上架后将在前台展示。`,
      type: 'info',
      confirmText: '确认上架',
      cancelText: '取消',
      callback: async () => {
        const res = await request({
          method: API.admin.onlineNovel(row.id).method,
          url: API.admin.onlineNovel(row.id).path,
        })
        if (res.code === 200 || res.code === 204) {
          ElMessage.success(`小说「${row.title}」已上架`)
          loadNovelList(false)
        }
      },
    })
  }

  /** 下架小说 */
  const handleOfflineNovel = async (row) => {
    showConfirm({
      title: '确认下架',
      message: `确认下架小说「${row.title}」？下架后将在前台隐藏。`,
      type: 'warning',
      confirmText: '确认下架',
      cancelText: '取消',
      callback: async () => {
        const res = await request({
          method: API.admin.offlineNovel(row.id).method,
          url: API.admin.offlineNovel(row.id).path,
        })
        if (res.code === 200 || res.code === 204) {
          ElMessage.success(`小说「${row.title}」已下架`)
          loadNovelList(false)
        }
      },
    })
  }

  /** 删除章节 */
  const handleDeleteChapter = async (row) => {
    showConfirm({
      title: '确认删除',
      message: `确认删除章节「${row.title}」？此操作不可恢复。`,
      type: 'error',
      confirmText: '确认删除',
      cancelText: '取消',
      callback: async () => {
        const res = await request({
          method: API.admin.deleteChapter(row.id).method,
          url: API.admin.deleteChapter(row.id).path,
        })
        if (res.code === 200 || res.code === 204) {
          ElMessage.success(`章节「${row.title}」已删除`)
          loadChapterList(false)
        }
      },
    })
  }

  /** 获取章节状态对应的 Tag 类型 */
  const getChapterStatusType = (status) => {
    return CHAPTER_STATUS_MAP.type[status] || 'info'
  }

  /** 获取章节状态文本 */
  const getChapterStatusText = (status) => {
    return CHAPTER_STATUS_MAP.text[status] || '未知'
  }

  // ==================== 生命周期 ====================
  onMounted(() => {
    loadAuditStats()
    loadCategoryList()
    loadNovelList(false)
    loadChapterList(false)
    loadCommentList(false)
  })

  // 监听 Tab 切换时刷新数据
  watch(activeTab, (val) => {
    if (val === 'novels') {
      loadNovelList(false)
    } else if (val === 'chapters') {
      loadChapterList(false)
    } else if (val === 'comments') {
      loadCommentList(false)
    }
  })
</script>

<style scoped>
  /* ==================== 页面布局 ==================== */
  .content-audit-page {
    padding: 0;
    min-height: 100%;
  }

  .page-header {
    margin-bottom: 20px;
  }

  .page-title-section h2 {
    font-size: 22px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin: 0 0 6px;
  }

  .page-title-section p {
    font-size: 14px;
    color: var(--el-text-color-secondary);
    margin: 0;
  }

  /* ==================== 统计卡片 ==================== */
  .stats-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    margin-bottom: 20px;
  }

  .stat-card {
    background: var(--el-bg-color);
    border-radius: 12px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
    border: 1px solid var(--el-border-color-lighter);
    transition:
      transform 0.2s,
      box-shadow 0.2s;
  }

  .stat-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    flex-shrink: 0;
  }

  .stat-icon.pending {
    background: linear-gradient(135deg, #fff7e6, #ffe7ba);
    color: #fa8c16;
  }

  .stat-icon.today {
    background: linear-gradient(135deg, #e6f7ff, #bae7ff);
    color: #1890ff;
  }

  .stat-icon.week {
    background: linear-gradient(135deg, #f6ffed, #d9f7be);
    color: #52c41a;
  }

  .stat-icon.rate {
    background: linear-gradient(135deg, #fff0f6, #ffadd2);
    color: #eb2f96;
  }

  .stat-info {
    display: flex;
    flex-direction: column;
  }

  .stat-value {
    font-size: 24px;
    font-weight: 700;
    color: var(--el-text-color-primary);
    line-height: 1.2;
  }

  .stat-label {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    margin-top: 2px;
  }

  /* ==================== Tabs 内容区 ==================== */
  .audit-content {
    background: var(--el-bg-color);
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
    border: 1px solid var(--el-border-color-lighter);
  }

  .audit-tabs :deep(.el-tabs__header) {
    background: var(--el-fill-color-light);
    margin: 0;
  }

  .audit-tabs :deep(.el-tabs__item) {
    font-size: 15px;
    font-weight: 500;
    height: 50px;
    line-height: 50px;
    padding: 0 24px;
  }

  .tab-label {
    display: inline-flex;
    align-items: center;
    gap: 8px;
  }

  .tab-badge {
    margin-left: 4px;
  }

  .audit-tabs :deep(.el-tabs__content) {
    padding: 0;
  }

  /* ==================== 筛选栏 ==================== */
  .filter-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 20px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    gap: 12px;
    flex-wrap: wrap;
  }

  .filter-left {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
    flex: 1;
  }

  .batch-btn {
    flex-shrink: 0;
  }

  .filter-select {
    width: 140px !important;
  }

  .filter-date {
    width: 260px !important;
  }

  .filter-input {
    width: 220px !important;
  }

  .search-btn {
    flex-shrink: 0;
  }

  /* ==================== 表格区域 ==================== */
  .table-container {
    padding: 16px 20px;
  }

  .modern-table {
    border-radius: 8px;
    overflow: hidden;
  }

  .modern-table :deep(th) {
    background: var(--el-fill-color-light) !important;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  /* 小说单元格 */
  .novel-cell {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .novel-cover {
    width: 44px;
    height: 58px;
    object-fit: cover;
    border-radius: 4px;
    flex-shrink: 0;
    border: 1px solid var(--el-border-color-lighter);
  }

  .novel-info {
    display: flex;
    flex-direction: column;
    gap: 2px;
    min-width: 0;
  }

  .novel-title {
    font-weight: 600;
    color: var(--el-text-color-primary);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .novel-author {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  /* 章节单元格 */
  .chapter-cell {
    width: 100%;
  }

  .chapter-info {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .chapter-title {
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  .chapter-novel,
  .chapter-author {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  /* 评论单元格 */
  .comment-cell {
    display: flex;
    flex-direction: column;
    gap: 4px;
    min-width: 0;
  }

  .comment-user {
    font-size: 13px;
    color: var(--el-text-color-regular);
  }

  .comment-novel {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  .comment-content {
    font-size: 13px;
    color: var(--el-text-color-primary);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  /* ==================== 分页 ==================== */
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    padding: 16px 0 0;
  }

  /* ==================== 详情弹窗 ==================== */
  .detail-dialog :deep(.el-dialog__body) {
    padding: 20px 24px;
  }

  .detail-content {
    min-height: 100px;
  }

  .detail-header {
    display: flex;
    gap: 20px;
    align-items: flex-start;
  }

  .detail-cover {
    width: 120px;
    height: 160px;
    object-fit: cover;
    border-radius: 8px;
    flex-shrink: 0;
    border: 1px solid var(--el-border-color-lighter);
  }

  .detail-meta {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .detail-meta.full-width {
    width: 100%;
  }

  .detail-meta h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  .meta-row {
    display: flex;
    align-items: center;
    gap: 16px;
    font-size: 13px;
    color: var(--el-text-color-regular);
    flex-wrap: wrap;
  }

  .meta-row.reject-reason {
    color: #f56c6c;
    font-weight: 500;
  }

  .detail-body {
    padding-top: 4px;
  }

  .detail-section {
    margin-bottom: 16px;
  }

  .detail-section:last-child {
    margin-bottom: 0;
  }

  .detail-section h4 {
    font-size: 14px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin: 0 0 8px;
  }

  .description {
    font-size: 14px;
    color: var(--el-text-color-regular);
    line-height: 1.7;
    margin: 0;
    white-space: pre-wrap;
    word-break: break-all;
  }

  .tags-list {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
  }

  .tag-item {
    margin: 0;
  }

  /* 章节内容预览 */
  .chapter-content-preview .content-text {
    max-height: 400px;
    overflow-y: auto;
    padding: 16px;
    background: var(--el-fill-color-lighter);
    border-radius: 8px;
    font-size: 14px;
    line-height: 1.8;
    color: var(--el-text-color-regular);
    white-space: pre-wrap;
    word-break: break-all;
  }

  /* 评论内容预览 */
  .comment-content-preview .content-text {
    max-height: 300px;
    overflow-y: auto;
    padding: 16px;
    background: var(--el-fill-color-lighter);
    border-radius: 8px;
    font-size: 14px;
    line-height: 1.8;
    color: var(--el-text-color-regular);
    white-space: pre-wrap;
    word-break: break-all;
  }

  .reply-info {
    color: #409eff;
    font-weight: 500;
  }

  /* ==================== 驳回弹窗 ==================== */
  .reject-target {
    font-weight: 500;
    color: var(--el-text-color-primary);
  }

  /* ==================== 响应式适配 ==================== */
  @media (max-width: 1200px) {
    .stats-cards {
      grid-template-columns: repeat(2, 1fr);
    }
  }

  @media (max-width: 768px) {
    .stats-cards {
      grid-template-columns: 1fr;
    }

    .filter-bar {
      flex-direction: column;
      align-items: stretch;
    }

    .filter-left {
      flex-direction: column;
    }

    .filter-select,
    .filter-date,
    .filter-input {
      width: 100% !important;
    }

    .search-btn {
      width: 100%;
    }

    .detail-header {
      flex-direction: column;
      align-items: center;
      text-align: center;
    }

    .meta-row {
      justify-content: center;
    }
  }

  /* ==================== 动画 ==================== */
  @keyframes fadeIn {
    from {
      opacity: 0;
    }
    to {
      opacity: 1;
    }
  }

  @keyframes fadeInUp {
    from {
      opacity: 0;
      transform: translateY(16px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .animate-fadeIn {
    animation: fadeIn 0.4s ease-out;
  }

  .animate-fadeInUp {
    animation: fadeInUp 0.4s ease-out;
  }
</style>
