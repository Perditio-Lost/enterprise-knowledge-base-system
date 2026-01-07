<template>
  <div class="review-manage-wrapper">
    <!-- 头部 -->
    <div class="manage-header">
      <div class="header-content">
        <h2>评论管理</h2>
        <p class="desc">管理系统所有评论</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="fetchAllReviews" :loading="loading">
        刷新列表
      </el-button>
    </div>

    <!-- 筛选和搜索区域 -->
    <div class="filter-card glass-card">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="评论人">
          <el-input 
            v-model="filters.person" 
            placeholder="输入评论人" 
            clearable 
            @clear="fetchAllReviews"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-select 
            v-model="filters.timeRange" 
            placeholder="选择时间范围" 
            @change="handleTimeRangeChange"
            style="width: 150px"
          >
            <el-option label="全部" value="all" />
            <el-option label="本周" value="week" />
            <el-option label="本月" value="month" />
            <el-option label="本年" value="year" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索关键字">
          <el-input 
            v-model="filters.keyword" 
            placeholder="搜索评论内容" 
            clearable
            @clear="fetchAllReviews"
            style="width: 250px"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button @click="resetFilters">重置筛选</el-button>
        </el-form-item>
        <el-form-item>
          <!-- 统计信息 -->
          <div class="stats-info">
            <el-tag type="info" effect="plain">共有 {{ filteredReviews.length }} 条评论</el-tag>
          </div>
        </el-form-item>
      </el-form>
    </div>

    <!-- 评论列表 -->
    <div class="table-card glass-card">
      <el-table
        :data="filteredReviews"
        v-loading="loading"
        :header-cell-style="{
          background: 'transparent',
          color: 'var(--text-main)',
          fontWeight: '600',
          fontSize: '14px',
          borderBottom: '1px solid var(--glass-border)'
        }"
        style="width: 100%"
        :empty-text="loading ? '加载中...' : '暂无评论数据'"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="num" label="业务编号" width="200" />
        <el-table-column prop="person" label="评论人" width="120" />
        <el-table-column prop="reviewDate" label="评论日期" width="120" />
        <el-table-column prop="context" label="评论内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="kbId" label="知识库ID" width="100" align="center" />
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="danger"
              :icon="Delete"
              @click="handleDelete(row)"
              link
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

// ==================== 响应式数据 ====================
const allReviews = ref([])
const loading = ref(false)

const filters = ref({
  person: '',
  timeRange: 'all',
  keyword: ''
})

// ==================== 工具函数 ====================
/**
 * 格式化日期时间
 */
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

/**
 * 计算时间范围的开始日期
 */
const getTimeRangeStart = (range) => {
  const now = new Date()
  switch (range) {
    case 'week': {
      const weekStart = new Date(now)
      weekStart.setDate(now.getDate() - now.getDay())
      weekStart.setHours(0, 0, 0, 0)
      return weekStart
    }
    case 'month': {
      const monthStart = new Date(now.getFullYear(), now.getMonth(), 1)
      return monthStart
    }
    case 'year': {
      const yearStart = new Date(now.getFullYear(), 0, 1)
      return yearStart
    }
    default:
      return null
  }
}

// ==================== 计算属性 ====================
/**
 * 过滤后的评论列表
 */
const filteredReviews = computed(() => {
  let result = [...allReviews.value]
  
  // 按评论人筛选
  if (filters.value.person) {
    result = result.filter(review => 
      review.person && review.person.includes(filters.value.person)
    )
  }
  
  // 按时间范围筛选
  if (filters.value.timeRange !== 'all') {
    const startDate = getTimeRangeStart(filters.value.timeRange)
    if (startDate) {
      result = result.filter(review => {
        if (!review.createdAt) return false
        const reviewDate = new Date(review.createdAt)
        return reviewDate >= startDate
      })
    }
  }
  
  // 按关键字搜索
  if (filters.value.keyword) {
    const keyword = filters.value.keyword.toLowerCase()
    result = result.filter(review => 
      (review.context && review.context.toLowerCase().includes(keyword)) ||
      (review.person && review.person.toLowerCase().includes(keyword)) ||
      (review.num && review.num.toLowerCase().includes(keyword))
    )
  }
  
  return result
})

// ==================== API 调用 ====================
/**
 * 获取所有评论
 */
const fetchAllReviews = async () => {
  loading.value = true
  try {
    const response = await request.get('/review-manage/all')
    const data = response.data || []
    // 按创建时间降序排列（最新的在前面）
    allReviews.value = Array.isArray(data) 
      ? data.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      : []
    ElMessage.success('加载成功')
  } catch (error) {
    console.error('获取评论列表失败:', error)
    ElMessage.error(error.message || '获取评论列表失败')
    allReviews.value = []
  } finally {
    loading.value = false
  }
}

/**
 * 删除评论
 */
const handleDelete = async (review) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除评论 "${review.num}" 吗？此操作不可恢复！`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error',
      }
    )

    await request.delete('/review-manage/delete', { params: { id: review.id } })
    ElMessage.success('删除成功')
    await fetchAllReviews()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除操作失败:', error)
      ElMessage.error(error.message || '删除操作失败')
    }
  }
}

/**
 * 处理时间范围变化
 */
const handleTimeRangeChange = () => {
  // 时间范围变化时，计算属性会自动重新计算
}

/**
 * 处理搜索
 */
const handleSearch = () => {
  // 搜索关键字变化时，计算属性会自动重新计算
}

/**
 * 重置筛选条件
 */
const resetFilters = () => {
  filters.value = {
    person: '',
    timeRange: 'all',
    keyword: ''
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchAllReviews()
})
</script>

<style scoped>
.review-manage-wrapper {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow-y: auto;
  padding: 5px;
}

/* 头部 */
.manage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.header-content h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.header-content .desc {
  margin: 4px 0 0 0;
  font-size: 14px;
  color: var(--text-sub);
  font-family: 'LXGW WenKai', sans-serif;
}

/* 玻璃卡片 */
.glass-card {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
  border-radius: 16px;
  transition: all 0.3s ease;
}

/* 筛选卡片 */
.filter-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-form {
  margin: 0;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.filter-form :deep(.el-form-item__label) {
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.stats-info {
  align-items: center;
  gap: 12px;
}

/* 表格卡片 */
.table-card {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

/* Element Plus 表格样式覆盖 */
.table-card :deep(.el-table) {
  background: transparent;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.table-card :deep(.el-table__inner-wrapper::before),
.table-card :deep(.el-table__inner-wrapper::after) {
  display: none;
}

.table-card :deep(.el-table tr) {
  background: transparent;
}

.table-card :deep(.el-table td.el-table__cell),
.table-card :deep(.el-table th.el-table__cell.is-leaf) {
  border-bottom: 1px solid rgba(0, 0, 0, 0.12);
}

/* 暗色模式下恢复默认边框 */
:root.dark .table-card :deep(.el-table td.el-table__cell),
:root.dark .table-card :deep(.el-table th.el-table__cell.is-leaf) {
  border-bottom: 1px solid var(--glass-border);
}

.table-card :deep(.el-table__body tr:hover > td) {
  background: rgba(37, 99, 235, 0.08) !important;
}

.table-card :deep(.el-table__empty-block) {
  background: transparent;
}

.table-card :deep(.el-table__empty-text) {
  color: var(--text-sub);
}

/* 链接按钮样式 */
.table-card :deep(.el-button.is-link) {
  padding: 4px 8px;
  font-family: 'LXGW WenKai', sans-serif;
}

/* 响应式 */
@media (max-width: 768px) {
  .manage-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .filter-card,
  .table-card {
    padding: 12px;
  }
  
  .filter-form {
    flex-direction: column;
  }
  
  .filter-form :deep(.el-form-item) {
    margin-right: 0;
    margin-bottom: 12px;
  }
}
</style>
