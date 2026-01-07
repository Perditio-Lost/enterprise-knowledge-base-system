<template>
  <div class="search-page">
    <!-- 顶部搜索区域 -->
    <div class="search-header">
      <h1>全库知识检索</h1>
      <div class="search-box">
        <el-input
          v-model="searchQuery"
          placeholder="请输入搜索关键词..."
          size="large"
          @keyup.enter="performSearch"
          :prefix-icon="Search"
        >
          <template #append>
            <el-button type="primary" @click="performSearch" :icon="Search" :loading="loading">搜索</el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 主体内容区域 -->
    <div class="search-main">
      <!-- 左侧筛选栏 -->
      <div class="filter-panel">
        <el-card class="filter-card">
          <template #header>
            <div class="filter-header">
              <span>筛选条件</span>
            </div>
          </template>
          
          <div class="filter-section">
            <h4>标签</h4>
            <el-select
              v-model="selectedTag"
              placeholder="选择标签"
              clearable
              filterable
              @change="handleTagChange"
              style="width: 100%"
            >
              <el-option
                v-for="tag in allTags"
                :key="tag"
                :label="tag"
                :value="tag"
              />
            </el-select>
            <div class="selected-tags-display" v-if="filters.tags.length > 0">
              <el-tag
                v-for="(tag, index) in filters.tags"
                :key="index"
                closable
                @close="removeTag(index)"
                style="margin: 4px;"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
          
          <div class="filter-section">
            <h4>时间范围</h4>
            <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 100%"
            />
          </div>
          
          <div class="filter-actions">
            <el-button type="primary" @click="performSearch" style="width: 100%" :loading="loading">应用筛选</el-button>
            <el-button @click="resetFilters" style="width: 100%; margin-top: 10px">重置筛选</el-button>
          </div>
        </el-card>
      </div>

      <!-- 右侧结果区 -->
      <div class="results-panel">
        <div class="results-header">
          <div class="results-header-left">
            <span class="results-label">全部结果</span>
          </div>
          <div class="results-header-right">
            <el-radio-group v-model="sortBy" size="small" @change="handleSortChange">
              <el-radio-button label="views">浏览量</el-radio-button>
              <el-radio-button label="favorites">收藏量</el-radio-button>
            </el-radio-group>
            <el-radio-group v-model="sortOrder" size="small" @change="handleSortChange" style="margin-left: 10px;">
              <el-radio-button label="desc">降序</el-radio-button>
              <el-radio-button label="asc">升序</el-radio-button>
            </el-radio-group>
          </div>
        </div>

        <div class="results-content">
          <div v-if="loading" class="loading">
            <el-spin size="large" />
          </div>
          
          <div v-else-if="searchResults.length === 0 && (searchQuery || filters.tags.length > 0)" class="no-results">
            <el-empty description="未找到相关搜索结果" />
          </div>
          
          <div v-else-if="!searchQuery && filters.tags.length === 0" class="no-search">
            <el-empty description="请输入搜索关键词或标签" />
          </div>
          
          <div v-else class="results-list">
            <el-card 
              v-for="result in sortedResults" 
              :key="result.kbId" 
              class="result-card"
            >
              <div class="result-header">
                <h3 class="result-title">{{ result.title }}</h3>
              </div>
              
              <div class="result-meta">
                <span class="result-uploader">上传者: {{ result.uploader || '未知' }}</span>
                <span class="result-date">上传时间: {{ formatDateTime(result.uploadedAt) }}</span>
                <span class="result-views">浏览: {{ result.views || 0 }}</span>
                <span class="result-favorites">收藏: {{ result.favorites || 0 }}</span>
              </div>
              
              <div class="result-content">
                <p v-if="result.keywords">{{ result.keywords }}</p>
                <p v-else>暂无关键词信息</p>
              </div>
              
              <div class="result-tags">
                <el-tag 
                  v-for="tag in getTags(result)" 
                  :key="tag" 
                  size="small" 
                  style="margin-right: 5px; margin-bottom: 5px"
                >
                  {{ tag }}
                </el-tag>
              </div>
              
              <div class="result-actions">
                <el-button size="small" type="primary" @click="viewResult(result)">查看</el-button>
                <el-button size="small" @click="downloadResult(result)">下载</el-button>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { search as searchAPI, advancedSearch, getAllTags } from '@/api/search'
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
  dateRange: null
})

// 标签选择相关
const allTags = ref([])
const selectedTag = ref('')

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

const handleTagChange = (value) => {
  if (value && !filters.value.tags.includes(value)) {
    filters.value.tags.push(value)
    selectedTag.value = '' // 清空选择框
    performSearch() // 自动执行搜索
  }
}

const removeTag = (index) => {
  if (Array.isArray(filters.value.tags)) {
    filters.value.tags.splice(index, 1)
    
    // 删除标签后自动执行搜索
    performSearch()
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
    default:
      return results
  }
})

// 监听筛选条件变化，自动执行搜索
watch(() => filters.value, () => {
  // 只有在有筛选条件时才自动搜索
  if (filters.value.tags.length > 0 || filters.value.dateRange) {
    performSearch()
  }
}, { deep: true })

// 执行搜索
const performSearch = async () => {
  console.log('执行搜索，查询:', searchQuery.value, '标签:', filters.value.tags);
  
  // 修改判断逻辑：如果查询关键词和标签都为空，则不执行搜索
  // 如果有标签筛选条件，则即使没有搜索词也要执行搜索
  if (!searchQuery.value.trim() && (!filters.value.tags || filters.value.tags.length === 0)) {
    searchResults.value = []
    return
  }
  
  loading.value = true
  try {
    console.log('发送搜索请求:', searchQuery.value, '标签:', filters.value.tags);
    
    // 修改逻辑：如果标签或日期范围不为空，则始终使用高级搜索
    let response;
    if (filters.value.tags && filters.value.tags.length > 0 || filters.value.dateRange) {
      console.log('使用高级搜索，筛选条件:', filters.value);
      const searchFilters = {
        tags: Array.isArray(filters.value.tags) ? filters.value.tags : [], // 确保是数组
        dateRange: filters.value.dateRange ? filters.value.dateRange.map(date => date.toISOString()) : null
      };
      response = await advancedSearch(searchQuery.value, searchFilters);
    } else {
      // 只有关键词没有筛选条件时才使用基础搜索
      console.log('使用基础搜索');
      response = await searchAPI(searchQuery.value);
    }
    
    console.log('搜索响应:', response);
    searchResults.value = response.data
    console.log('搜索结果:', searchResults.value);
    
    // 显示搜索结果数量
    if (searchResults.value && searchResults.value.length > 0) {
      ElNotification({
        title: '搜索完成',
        message: `找到 ${searchResults.value.length} 条相关结果`,
        type: 'success',
        duration: 2000
      });
    } else {
      ElNotification({
        title: '搜索完成',
        message: '未找到相关结果',
        type: 'info',
        duration: 2000
      });
    }
  } catch (error) {
    console.error('搜索失败:', error)
    let errorMessage = '搜索失败';
    if (error.response) {
      errorMessage = `搜索失败: ${error.response.status} ${error.response.statusText}`;
    } else if (error.request) {
      errorMessage = '网络连接失败，请检查网络连接';
    } else {
      errorMessage = error.message || '搜索过程中发生未知错误';
    }
    
    if (typeof ElMessage !== 'undefined') {
      ElMessage.error(errorMessage);
    } else {
      console.error(errorMessage);
    }
  } finally {
    loading.value = false
  }
}

// 重置筛选条件
const resetFilters = () => {
  filters.value = {
    tags: [],
    dateRange: null
  }
  selectedTag.value = ''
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
  router.push(`/app/knowledge-detail/${result.kbId}`)
}

// 下载结果
const downloadResult = (result) => {
  console.log('下载结果:', result)
  // 这里可以实现下载逻辑
  ElMessage.success('下载文档: ' + result.title)
  // 实际项目中可以实现文件下载
  // window.open(`/api/file/download/${result.kbId}`)
}

// 格式化日期时间
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '未知时间'
  try {
    const date = new Date(dateTimeStr)
    return date.toLocaleString('zh-CN')
  } catch (error) {
    console.warn('日期格式化失败:', error)
    return dateTimeStr
  }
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
    performSearch()
  }
})
</script>

<style scoped>
.search-page {
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.search-header {
  text-align: center;
  margin-bottom: 30px;
}

.search-header h1 {
  margin-bottom: 20px;
  color: #303133;
}

.search-box {
  max-width: 800px;
  margin: 0 auto;
}

.search-main {
  display: flex;
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.filter-panel {
  flex: 0 0 280px;
}

.results-panel {
  flex: 1;
}

.filter-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.filter-header {
  font-weight: bold;
}

.filter-section {
  margin-bottom: 20px;
}

.filter-section h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #606266;
}

.filter-actions {
  margin-top: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.results-header-left {
  flex: 1;
}

.results-label {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.results-header-right {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 10px;
}

.result-card {
  margin-bottom: 15px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.result-title {
  margin: 0;
  color: #303133;
  font-size: 16px;
  flex: 1;
}

.result-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 12px;
  color: #909399;
}

.result-content {
  margin-bottom: 10px;
  color: #606266;
  line-height: 1.6;
  font-style: italic; /* 使关键词显示为斜体以区别于标题 */
  background-color: #f9f9f9; /* 添加浅色背景 */
  padding: 8px; /* 添加内边距 */
  border-radius: 4px; /* 添加圆角 */
}

.result-content p {
  margin: 0;
}

.result-tags {
  margin-bottom: 15px;
}

.result-actions {
  text-align: right;
}

/* 标签输入框样式 */
.selected-tags-display {
  margin-top: 10px;
  min-height: 32px;
}

.selected-tags-display .el-tag {
  margin: 2px 4px 2px 0;
}

.loading {
  text-align: center;
  padding: 40px 0;
}

.no-results, .no-search {
  text-align: center;
  padding: 60px 0;
}
</style>