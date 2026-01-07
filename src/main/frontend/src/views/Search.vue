<template>
  <div class="search-page">
    <!-- 页面头部 -->
    <div class="search-header">
      <div class="header-content">
        <h2>全文检索</h2>
        <p class="desc">搜索并筛选知识库内容</p>
      </div>
    </div>
    
    <!-- 主体内容区域 -->
    <div class="search-main">
      <!-- 左侧筛选栏 -->
      <div class="filter-panel" :class="{ 'mobile-show': isMobileFilterVisible }">
        <div class="filter-card">
          <div class="filter-header">
            <h4>筛选条件</h4>
            <el-button 
              class="mobile-close-btn"
              text
              @click="isMobileFilterVisible = false"
              :icon="Close"
            />
          </div>
          
          <!-- 排序方式 -->
          <div class="filter-section">
            <h4>排序方式</h4>
            <el-select v-model="sortBy" placeholder="选择排序" style="width: 100%; margin-bottom: 8px">
              <el-option label="按浏览量" value="views" />
              <el-option label="按收藏量" value="favorites" />
              <el-option label="按上传时间" value="uploadedAt" />
            </el-select>
            <div class="sort-order-group">
              <el-button 
                :type="sortOrder === 'desc' ? 'primary' : ''"
                @click="sortOrder = 'desc'"
                size="small"
                class="sort-btn"
              >
                降序
              </el-button>
              <el-button 
                :type="sortOrder === 'asc' ? 'primary' : ''"
                @click="sortOrder = 'asc'"
                size="small"
                class="sort-btn"
              >
                升序
              </el-button>
            </div>
          </div>
          
          <!-- 标签筛选 -->
          <div class="filter-section">
            <h4>标签筛选</h4>
            <el-select
              v-model="tempSelectedTag"
              placeholder="选择标签"
              style="width: 100%"
              @change="handleTagSelect"
              clearable
            >
              <el-option
                v-for="tag in availableTags"
                :key="tag"
                :label="tag"
                :value="tag"
              />
            </el-select>
            
            <!-- 已选择的标签列表 -->
            <div class="selected-tags" v-if="filters.tags.length > 0">
              <el-tag
                v-for="tag in filters.tags"
                :key="tag"
                closable
                @close="removeTag(tag)"
                type="primary"
                effect="dark"
                style="margin: 4px 4px 0 0"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
          
          <!-- 时间范围 -->
          <div class="filter-section">
            <h4>时间范围</h4>
            <el-select v-model="filters.timeRange" placeholder="选择时间" style="width: 100%" @change="handleTimeRangeChange">
              <el-option label="全部" value="all" />
              <el-option label="本周" value="week" />
              <el-option label="本月" value="month" />
              <el-option label="本年" value="year" />
            </el-select>
          </div>
          
          <div class="filter-actions">
            <el-button type="primary" @click="performSearch" style="width: 100%" :loading="loading">应用筛选</el-button>
            <el-button @click="resetFilters" style="width: 100%;">重置筛选</el-button>
          </div>
        </div>
      </div>

      <!-- 移动端筛选遮罩 -->
      <div 
        class="mobile-filter-overlay" 
        :class="{ 'active': isMobileFilterVisible }"
        @click="isMobileFilterVisible = false"
      />

      <!-- 移动端筛选按钮 -->
      <button class="mobile-filter-toggle" @click="isMobileFilterVisible = true">
        <el-icon :size="24"><Filter /></el-icon>
      </button>

      <!-- 右侧结果区 -->
      <div class="results-panel glass-card">
        <div class="results-card">
          <!-- 顶部搜索栏 -->
          <div class="search-box">
            <el-input
              v-model="searchQuery"
              placeholder="请输入搜索关键词..."
              size="large"
              @keyup.enter="performSearch"
              :prefix-icon="Search"
              clearable
            >
              <template #append>
                <el-button type="primary" @click="performSearch" :icon="Search" :loading="loading">搜索</el-button>
              </template>
            </el-input>
          </div>
          
          <div class="results-header">
            <div class="results-header-left">
              <span class="results-label">{{ searchQuery ? '搜索结果' : '全部知识' }}</span>
              <span class="results-count">共 {{ searchResults.length }} 条</span>
            </div>
          </div>

          <div class="results-content">
            <div v-if="loading" class="loading">
              <el-icon class="is-loading" :size="40"><Loading /></el-icon>
              <p>加载中...</p>
            </div>
            
            <div v-else-if="searchResults.length === 0" class="no-results">
              <el-empty description="未找到相关知识" />
            </div>
            
            <div v-else class="results-list">
              <div 
                v-for="result in sortedResults" 
                :key="result.kbId" 
                class="result-card"
                @click="viewResult(result)"
              >
                <!-- 左侧图标 -->
                <div class="result-icon">
                  <el-icon :size="32" :color="getFileIconColor(result)">
                    <component :is="getFileIcon(result)" />
                  </el-icon>
                </div>
                
                <!-- 中间内容 -->
                <div class="result-content-wrapper">
                  <div class="result-title-row">
                    <h3 class="result-title">{{ result.title }}</h3>
                    <div class="result-tags">
                      <el-tag 
                        v-for="tag in getTags(result).slice(0, 3)" 
                        :key="tag" 
                        size="small"
                        type="primary"
                        effect="dark"
                      >
                        {{ tag }}
                      </el-tag>
                    </div>
                  </div>
                </div>
                
                <!-- 右侧信息 -->
                <div class="result-meta-wrapper">
                  <div class="result-meta-item">
                    <el-icon :size="14"><User /></el-icon>
                    <span>{{ result.uploader || '未知' }}</span>
                  </div>
                  <div class="result-meta-item">
                    <el-icon :size="14"><Clock /></el-icon>
                    <span>{{ formatDate(result.uploadedAt) }}</span>
                  </div>
                  <div class="result-meta-item">
                    <el-icon :size="14"><View /></el-icon>
                    <span>{{ formatNumber(result.views || 0) }}</span>
                  </div>
                  <div class="result-meta-item">
                    <el-icon :size="14"><Star /></el-icon>
                    <span>{{ formatNumber(result.favorites || 0) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Search, View, Star, User, Clock, Loading, Document, Files, Tickets, Filter, Close } from '@element-plus/icons-vue'
import { search as searchAPI, advancedSearch, getAllTags } from '@/api/search'
import request from '@/api/request'
import { ElMessage, ElNotification } from 'element-plus'

// 路由
const router = useRouter()

// 搜索相关数据
const searchQuery = ref('')
const searchResults = ref([])
const loading = ref(false)
const sortBy = ref('views') // 默认按浏览量排序
const sortOrder = ref('desc') // 默认降序

// 筛选条件
const filters = ref({
  tags: [], // 确保这是一个数组
  timeRange: 'all' // 默认全部时间
})

// 标签选择相关
const allTags = ref([])
const tempSelectedTag = ref('') // 临时选中的标签

// 计算可用的标签（排除已选择的）
const availableTags = computed(() => {
  return allTags.value.filter(tag => !filters.value.tags.includes(tag))
})

// 移动端筛选折叠状态
const isMobileFilterVisible = ref(false)

// 加载所有标签
const loadAllTags = async () => {
  try {
    const response = await getAllTags()
    if (response.code === 200) {
      allTags.value = response.data
    } else {
      console.error('获取标签失败:', response.message)
    }
  } catch (error) {
    console.error('获取标签失败:', error)
    ElMessage.error('获取标签失败')
  }
}

// 处理标签选择
const handleTagSelect = (tag) => {
  if (tag && !filters.value.tags.includes(tag)) {
    filters.value.tags.push(tag)
    performSearch()
  }
  // 清空临时选择
  tempSelectedTag.value = ''
}

// 移除标签
const removeTag = (tag) => {
  const index = filters.value.tags.indexOf(tag)
  if (index > -1) {
    filters.value.tags.splice(index, 1)
    performSearch()
  }
}

// 处理时间范围变化
const handleTimeRangeChange = () => {
  performSearch()
}

// 计算时间范围的日期
const getDateRange = () => {
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  
  switch (filters.value.timeRange) {
    case 'week': {
      const weekAgo = new Date(today)
      weekAgo.setDate(weekAgo.getDate() - 7)
      return [weekAgo, now]
    }
    case 'month': {
      const monthAgo = new Date(today)
      monthAgo.setMonth(monthAgo.getMonth() - 1)
      return [monthAgo, now]
    }
    case 'year': {
      const yearAgo = new Date(today)
      yearAgo.setFullYear(yearAgo.getFullYear() - 1)
      return [yearAgo, now]
    }
    default:
      return null
  }
}

// 计算属性：根据排序选项对结果进行排序
const sortedResults = computed(() => {
  const results = [...searchResults.value]
  
  switch (sortBy.value) {
    case 'views':
      if (sortOrder.value === 'asc') {
        return results.sort((a, b) => (a.views || 0) - (b.views || 0))
      } else {
        return results.sort((a, b) => (b.views || 0) - (a.views || 0))
      }
    case 'favorites':
      if (sortOrder.value === 'asc') {
        return results.sort((a, b) => (a.favorites || 0) - (b.favorites || 0))
      } else {
        return results.sort((a, b) => (b.favorites || 0) - (a.favorites || 0))
      }
    case 'uploadedAt':
      if (sortOrder.value === 'asc') {
        return results.sort((a, b) => new Date(a.uploadedAt) - new Date(b.uploadedAt))
      } else {
        return results.sort((a, b) => new Date(b.uploadedAt) - new Date(a.uploadedAt))
      }
    default:
      return results
  }
})

// 不再需要监听筛选条件，改为手动触发

// 加载所有知识
const loadAllKnowledge = async () => {
  loading.value = true
  try {
    const response = await request.get('/knowledge/list')
    if (response.code === 200) {
      let allKnowledge = response.data || []
      
      // 获取每个知识的上传者信息
      const uploaderPromises = allKnowledge.map(async (kb) => {
        if (kb.uploaderId) {
          try {
            const accountRes = await request.get(`/account/list`)
            if (accountRes.code === 200) {
              const uploader = accountRes.data.find(acc => acc.id === kb.uploaderId)
              if (uploader) {
                kb.uploader = uploader.username
              }
            }
          } catch (err) {
            console.warn('获取上传者信息失败:', err)
          }
        }
        return kb
      })
      
      allKnowledge = await Promise.all(uploaderPromises)
      
      // 应用筛选条件
      searchResults.value = applyFilters(allKnowledge)
    }
  } catch (error) {
    console.error('加载知识失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 应用筛选条件
const applyFilters = (knowledgeList) => {
  let filtered = [...knowledgeList]
  
  // 标签筛选
  if (filters.value.tags && filters.value.tags.length > 0) {
    filtered = filtered.filter(kb => {
      const kbTags = getTags(kb)
      return filters.value.tags.some(tag => kbTags.includes(tag))
    })
  }
  
  // 时间范围筛选
  const dateRange = getDateRange()
  if (dateRange) {
    const [startDate, endDate] = dateRange
    filtered = filtered.filter(kb => {
      if (!kb.uploadedAt) return false
      const uploadDate = new Date(kb.uploadedAt)
      return uploadDate >= startDate && uploadDate <= endDate
    })
  }
  
  return filtered
}

// 执行搜索
const performSearch = async () => {
  console.log('执行搜索，查询:', searchQuery.value, '标签:', filters.value.tags);
  
  // 如果没有搜索词，加载全部知识并应用筛选
  if (!searchQuery.value.trim()) {
    await loadAllKnowledge()
    return
  }
  
  loading.value = true
  try {
    console.log('发送搜索请求:', searchQuery.value, '标签:', filters.value.tags);
    
    let response;
    const dateRange = getDateRange()
    
    // 如果有标签或时间范围，使用高级搜索
    if (filters.value.tags && filters.value.tags.length > 0 || dateRange) {
      console.log('使用高级搜索，筛选条件:', filters.value);
      const searchFilters = {
        tags: Array.isArray(filters.value.tags) ? filters.value.tags : [],
        dateRange: dateRange ? dateRange.map(date => date.toISOString()) : null
      };
      response = await advancedSearch(searchQuery.value, searchFilters);
    } else {
      // 只有关键词没有筛选条件时才使用基础搜索
      console.log('使用基础搜索');
      response = await searchAPI(searchQuery.value);
    }
    
    console.log('搜索响应:', response);
    searchResults.value = response.data || []
    console.log('搜索结果:', searchResults.value);
    
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败，请重试')
  } finally {
    loading.value = false
  }
}

// 重置筛选条件
const resetFilters = () => {
  filters.value = {
    tags: [],
    timeRange: 'all'
  }
  tempSelectedTag.value = ''
  searchQuery.value = ''
  sortBy.value = 'views'
  sortOrder.value = 'desc'
  performSearch()
}

// 处理排序变化
const handleSortChange = () => {
  console.log('排序方式改变为:', sortBy.value, '排序顺序:', sortOrder.value)
}

// 获取标签列表
const getTags = (result) => {
  if (result.tags) {
    // 如果有专门的tags字段，优先使用
    if (Array.isArray(result.tags)) {
      return result.tags;
    } else if (typeof result.tags === 'string') {
      return result.tags.split(',').map(tag => tag.trim()).filter(tag => tag);
    }
  }
  // 否则尝试从keywords字段获取
  if (result.keywords) {
    return result.keywords.split(',').map(tag => tag.trim()).filter(tag => tag);
  }
  return [];
}

// 查看结果
const viewResult = (result) => {
  console.log('查看结果:', result)
  // 跳转到知识库详情页
  // 兼容两种ID字段：kbId (搜索结果) 和 id (列表数据)
  const knowledgeId = result.kbId || result.id
  if (!knowledgeId) {
    ElMessage.error('无法获取知识ID')
    return
  }
  router.push(`/app/knowledge-detail/${knowledgeId}`)
}

// 格式化日期
const formatDate = (dateTimeStr) => {
  if (!dateTimeStr) return '未知时间'
  try {
    const date = new Date(dateTimeStr)
    const now = new Date()
    const diff = now - date
    const days = Math.floor(diff / (1000 * 60 * 60 * 24))
    
    if (days === 0) return '今天'
    if (days === 1) return '昨天'
    if (days < 7) return `${days}天前`
    if (days < 30) return `${Math.floor(days / 7)}周前`
    if (days < 365) return `${Math.floor(days / 30)}个月前`
    return `${Math.floor(days / 365)}年前`
  } catch (error) {
    return dateTimeStr
  }
}

// 格式化数字
const formatNumber = (num) => {
  if (typeof num !== 'number') return num
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num.toString()
}

// 截断文本
const truncateText = (text, maxLength) => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

// 获取文件图标
const getFileIcon = (result) => {
  const title = result.title || ''
  const ext = title.split('.').pop()?.toLowerCase()
  
  if (['pdf'].includes(ext)) return Document
  if (['doc', 'docx', 'txt', 'md'].includes(ext)) return Tickets
  if (['xls', 'xlsx', 'ppt', 'pptx'].includes(ext)) return Files
  return Document // 默认图标
}

// 获取文件图标颜色
const getFileIconColor = (result) => {
  const title = result.title || ''
  const ext = title.split('.').pop()?.toLowerCase()
  
  if (['pdf'].includes(ext)) return '#f56c6c'
  if (['doc', 'docx', 'txt', 'md'].includes(ext)) return '#409eff'
  if (['xls', 'xlsx'].includes(ext)) return '#67c23a'
  if (['ppt', 'pptx'].includes(ext)) return '#e6a23c'
  return '#909399'
}

// 页面加载时执行
onMounted(() => {
  // 加载所有标签
  loadAllTags()
  
  // 可以从URL参数中获取初始搜索查询
  const urlParams = new URLSearchParams(window.location.search)
  const query = urlParams.get('q')
  if (query) {
    searchQuery.value = query
  }
  
  // 默认加载所有知识
  performSearch()
})
</script>

<style scoped>
.search-page {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow: hidden;
  padding: 5px;
}

/* 页面头部 */
.search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

:deep(html.dark) .search-header {
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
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

.search-box {
  margin-bottom: 1.25rem;
}

.search-main {
  flex: 1;
  display: flex;
  gap: 1.5rem;
  max-width: 1600px;
  width: 100%;
  margin: 0 auto;
  align-items: flex-start;
  position: relative;
  min-height: 0;
}

/* 左侧筛选面板 - 固定宽度不滚动 */
.filter-panel {
  flex: 0 0 300px;
  position: sticky;
  top: 0;
  align-self: flex-start;
  max-height: calc(100vh - 3rem);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.filter-card {
  background: var(--glass-bg);
  border: 1px solid rgba(0, 0, 0, 0.12) !important;
  box-shadow:
    0 1px 3px rgba(0, 0, 0, 0.05),
    inset 0 0 0 1px rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  padding: 1.5rem;
  transition: all 0.3s ease;
  overflow: visible;
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(html.dark) .filter-card {
  border: 1px solid var(--glass-border) !important;
  box-shadow: var(--glass-shadow);
}

.filter-header {
  flex-shrink: 0;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mobile-close-btn {
  display: none;
}

:deep(html.dark) .filter-header {
  border-bottom-color: rgba(255, 255, 255, 0.06);
}

.filter-header h4 {
  margin: 0;
  font-size: 1.125rem;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  font-weight: 600;
}

.filter-section {
  margin-bottom: 1.5rem;
  flex-shrink: 0;
}

.filter-section h4 {
  margin: 0 0 0.875rem 0;
  font-size: 0.9375rem;
  color: var(--text-sub);
  font-weight: 500;
}

/* 排序按钮组 */
.sort-order-group {
  display: flex;
  gap: 0;
}

.sort-btn {
  flex: 1;
  border-radius: 0;
}

.sort-btn:first-child {
  border-top-left-radius: 4px;
  border-bottom-left-radius: 4px;
}

.sort-btn:last-child {
  border-top-right-radius: 4px;
  border-bottom-right-radius: 4px;
  margin-left: -1px;
}

/* 已选择的标签列表 */
.selected-tags {
  margin-top: 0.75rem;
  padding: 0.75rem;
  background: rgba(0, 0, 0, 0.02);
  border-radius: 8px;
  min-height: 40px;
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
}

:deep(html.dark) .selected-tags {
  background: rgba(255, 255, 255, 0.02);
}

.filter-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1.5rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

:deep(html.dark) .filter-actions {
  border-top-color: rgba(255, 255, 255, 0.06);
}

/* 右侧结果面板 */
.results-panel {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 结果卡片容器 */
.results-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.results-card .search-box {
  flex: 0 0 auto;
}

.results-header {
  flex: 0 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
  padding: 0.5rem;
}

.results-header-left {
  display: flex;
  align-items: baseline;
  gap: 0.875rem;
}

.results-label {
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.results-count {
  font-size: 0.875rem;
  color: var(--text-sub);
}

.results-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding-right: 4px;
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
}

.results-content::-webkit-scrollbar {
  width: 6px;
}

.results-content::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

.results-content::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.3);
}

:deep(html.dark) .results-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
}

:deep(html.dark) .results-content::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

.results-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding-right: 4px;
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
}

.results-content::-webkit-scrollbar {
  width: 6px;
}

.results-content::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

.results-content::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.3);
}

:deep(html.dark) .results-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
}

:deep(html.dark) .results-content::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 0;
  color: var(--text-sub);
}

.loading p {
  margin-top: 1rem;
  font-size: 0.875rem;
}

.no-results {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4rem 0;
}

/* 结果卡片 - 长条形状 */
.results-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.result-card {
  background: var(--glass-bg);
  border: 1px solid rgba(0, 0, 0, 0.12) !important;
  box-shadow:
    0 1px 3px rgba(0, 0, 0, 0.05),
    inset 0 0 0 1px rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  padding: 1.125rem 1.5rem;
  transition: all 0.3s ease;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 1.25rem;
  min-height: 76px;
}

:deep(html.dark) .result-card {
  border: 1px solid var(--glass-border) !important;
  box-shadow: var(--glass-shadow);
}

.result-card:hover {
  transform: translateX(4px);
  border-color: var(--primary) !important;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.15);
}

/* 左侧图标 */
.result-icon {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  background: rgba(0, 0, 0, 0.02);
  border-radius: 10px;
}

:deep(html.dark) .result-icon {
  background: rgba(255, 255, 255, 0.02);
}

/* 中间内容 */
.result-content-wrapper {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.result-title-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.result-title {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 400px;
}

.result-tags {
  display: flex;
  gap: 0.375rem;
  flex-wrap: nowrap;
  overflow: hidden;
}

.result-tags .el-tag {
  flex-shrink: 0;
}

/* 右侧元信息 */
.result-meta-wrapper {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.result-meta-item {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  font-size: 0.8125rem;
  color: var(--text-sub);
  white-space: nowrap;
}

.result-meta-item .el-icon {
  color: var(--text-sub);
  flex-shrink: 0;
}

/* 移动端筛选按钮（仅移动端显示） */
.mobile-filter-toggle {
  display: none;
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--primary);
  color: white;
  border: none;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
  z-index: 100;
  cursor: pointer;
  transition: all 0.3s ease;
}

.mobile-filter-toggle:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.5);
}

/* 移动端筛选抽屉遮罩 */
.mobile-filter-overlay {
  display: none;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 998;
}

.mobile-filter-overlay.active {
  display: block;
}

/* 响应式适配 */
@media (max-width: 1200px) {
  .result-title {
    max-width: 300px;
  }
  
  .result-meta-wrapper {
    gap: 1rem;
  }
}

@media (max-width: 1024px) {
  .search-page {
    padding: 1rem;
    gap: 1rem;
  }
  
  .search-header {
    padding: 1rem 0;
  }
  
  .header-content h2 {
    font-size: 1.5rem;
  }

  .search-main {
    flex-direction: row;
  }
  
  /* 移动端筛选面板改为抽屉式 */
  .filter-panel {
    position: fixed;
    left: -100%;
    top: 0;
    width: 280px;
    height: 100vh;
    z-index: 999;
    transition: left 0.3s ease;
    overflow-y: auto;
    padding: 1rem;
    box-shadow: 4px 0 12px rgba(0, 0, 0, 0.15);
    background: var(--bg-color) !important;
    backdrop-filter: blur(20px);
    border-left: 1px solid var(--glass-border);
  }
  
  :deep(html.dark) .filter-panel {
    background: var(--bg-color) !important;
  }
  
  .filter-panel.mobile-show {
    left: 0;
    background: var(--bg-color) !important;
  }
  
  .filter-card {
    padding: 0;
    background: transparent;
    border: none !important;
    box-shadow: none !important;
  }
  
  .filter-header .mobile-close-btn {
    display: block;
  }
  
  /* 显示移动端筛选按钮 */
  .mobile-filter-toggle {
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .results-panel {
    width: 100%;
  }
  
  .results-card {
    height: calc(100vh - 2rem - 40px);
  }
  
  .selected-tags {
    padding: 0.5rem;
  }
  
  .result-card {
    flex-wrap: wrap;
    max-height: none;
    padding: 0.875rem 1rem;
  }
  
  .result-icon {
    width: 40px;
    height: 40px;
  }
  
  .result-icon .el-icon {
    font-size: 24px !important;
  }
  
  .result-title {
    font-size: 0.9375rem;
    max-width: 100%;
  }
  
  .result-meta-wrapper {
    width: 100%;
    justify-content: space-between;
    margin-top: 0.5rem;
  }
}

@media (max-width: 768px) {
  .search-page {
    padding: 0.75rem;
  }
  
  .filter-panel {
    width: 85%;
    max-width: 320px;
  }
  
  .results-card {
    height: calc(100vh - 1.5rem - 40px);
  }
  
  .search-box {
    margin-bottom: 1rem;
  }
  
  .search-box .el-input {
    font-size: 0.875rem;
  }
  
  .filter-section {
    margin-bottom: 1rem;
  }
  
  .filter-section h4 {
    font-size: 0.8125rem;
  }
  
  .results-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
    margin-bottom: 1rem;
  }
  
  .results-label {
    font-size: 1.125rem;
  }
  
  .result-card {
    padding: 0.75rem;
    gap: 0.75rem;
  }
  
  .result-content-wrapper {
    width: 100%;
  }
  
  .result-title-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .result-tags {
    width: 100%;
  }
  
  .result-meta-wrapper {
    flex-wrap: wrap;
    gap: 0.75rem;
  }
  
  .result-meta-item {
    font-size: 0.75rem;
  }
}

@media (max-width: 480px) {
  .search-page {
    padding: 0.5rem;
  }
  
  .filter-panel {
    width: 90%;
  }
  
  .results-card {
    height: calc(100vh - 1rem - 40px);
  }
  
  .filter-panel {
    width: 90%;
  }
  
  .results-card {
    height: calc(100vh - 1rem - 40px);
  }
  
  .filter-card {
    padding: 0;
  }
  
  .filter-header h4 {
    font-size: 0.9375rem;
  }
  
  .result-card {
    padding: 0.625rem;
  }
  
  .result-icon {
    width: 36px;
    height: 36px;
  }
  
  .result-icon .el-icon {
    font-size: 20px !important;
  }
  
  .result-title {
    font-size: 0.875rem;
  }
  
  .result-tags .el-tag {
    font-size: 0.75rem;
    height: 20px;
    line-height: 18px;
    padding: 0 6px;
  }
  
  .result-meta-item {
    font-size: 0.6875rem;
  }
  
  .result-meta-item .el-icon {
    font-size: 12px !important;
  }
}
</style>