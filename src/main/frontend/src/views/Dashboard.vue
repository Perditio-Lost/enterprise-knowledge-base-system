<template>
  <div class="dashboard-wrapper">
    <div class="stats-grid">
      <div class="stat-item" v-for="(stat, index) in statsData" :key="index">
        <div class="stat-icon-box" :style="{ color: stat.color, backgroundColor: stat.color + '12' }">
          <el-icon :size="20"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-label">{{ stat.label }}</span>
          <span class="stat-value">{{ stat.value }}</span>
        </div>
      </div>
    </div>

    <div class="main-charts-grid">
      <div class="chart-card trend-area">
        <div class="card-header">
          <div class="title-group">
            <h4>上传趋势</h4>
            <p>近 7 天知识库更新动态</p>
          </div>
        </div>
        <div ref="trendChartRef" class="chart-box"></div>
      </div>

      <div class="chart-card tag-area">
        <div class="card-header">
          <div class="title-group">
            <h4>标签分布</h4>
            <p>热门分类占比</p>
          </div>
        </div>
        <div ref="tagChartRef" class="chart-box"></div>
      </div>
    </div>

    <div class="ranking-grid">
      <div class="rank-card">
        <div class="card-header">
          <h4>浏览量排行榜</h4>
        </div>
        <div class="rank-list">
          <div v-for="(item, idx) in viewRankData" :key="idx" class="rank-item">
            <span class="rank-num" :class="{ 'top-three': idx < 3 }">{{ idx + 1 }}</span>
            <span class="rank-name">{{ item.title }}</span>
            <span class="rank-val">{{ item.views }}</span>
          </div>
        </div>
      </div>

      <div class="rank-card">
        <div class="card-header">
          <h4>收藏量排行榜</h4>
        </div>
        <div class="rank-list">
          <div v-for="(item, idx) in favoriteRankData" :key="idx" class="rank-item">
            <span class="rank-num" :class="{ 'top-three': idx < 3 }">{{ idx + 1 }}</span>
            <span class="rank-name">{{ item.title }}</span>
            <span class="rank-val">{{ item.favorites }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Document, View, Star, Upload } from '@element-plus/icons-vue'
import axios from 'axios'

const tagChartRef = ref(null)
const trendChartRef = ref(null)
const viewRankData = ref([])
const favoriteRankData = ref([])

let tagChart = null
let trendChart = null
let refreshInterval = null // 定时刷新

const statsData = ref([
  { label: '知识总量', value: '0', icon: Document, color: '#2563eb' },
  { label: '总浏览量', value: '0', icon: View, color: '#8b5cf6' },
  { label: '总收藏量', value: '0', icon: Star, color: '#f59e0b' },
  { label: '待审核', value: '0', icon: Upload, color: '#10b981' }
])

const fetchData = async () => {
  try {
    const res = await axios.get('/api/knowledge/list')
    const list = res.data.data || []

    // 更新统计（使用数字格式化）
    statsData.value[0].value = formatNumber(list.length)
    statsData.value[1].value = formatNumber(list.reduce((s, k) => s + (k.views || 0), 0))
    statsData.value[2].value = formatNumber(list.reduce((s, k) => s + (k.favorites || 0), 0))
    
    // 获取待审核数量
    try {
      const pendingRes = await axios.get('/api/file/pending/detailed')
      if (pendingRes.data && pendingRes.data.code === 200) {
        const pendingCount = (pendingRes.data.data || []).length
        statsData.value[3].value = formatNumber(pendingCount)
        console.log('[Dashboard] 待审核数量:', pendingCount)
      } else {
        console.warn('[Dashboard] 获取待审核数据失败:', pendingRes.data)
        statsData.value[3].value = '0'
      }
    } catch (e) {
      console.error('[Dashboard] 获取待审核数据失败:', e)
      statsData.value[3].value = '-'
    }

    // 排行榜数据处理（取前5名）
    viewRankData.value = [...list]
      .filter(item => item.views > 0) // 过滤掉浏览量为0的
      .sort((a, b) => (b.views || 0) - (a.views || 0))
      .slice(0, 5)
      .map(item => ({
        ...item,
        title: item.title?.length > 20 ? item.title.substring(0, 20) + '...' : item.title,
        views: item.views || 0
      }))
    
    // 如果没有数据，显示空状态
    if (viewRankData.value.length === 0) {
      viewRankData.value = [{ title: '暂无数据', views: 0 }]
    }
      
    favoriteRankData.value = [...list]
      .filter(item => item.favorites > 0) // 过滤掉收藏量为0的
      .sort((a, b) => (b.favorites || 0) - (a.favorites || 0))
      .slice(0, 5)
      .map(item => ({
        ...item,
        title: item.title?.length > 20 ? item.title.substring(0, 20) + '...' : item.title,
        favorites: item.favorites || 0
      }))
      
    if (favoriteRankData.value.length === 0) {
      favoriteRankData.value = [{ title: '暂无数据', favorites: 0 }]
    }

    // 处理标签数据（优先使用 tags 数组，其次使用 keywords）
    const tagMap = new Map()
    list.forEach(kb => {
      // 优先使用 tags 数组
      if (kb.tags && Array.isArray(kb.tags) && kb.tags.length > 0) {
        kb.tags.forEach(tag => {
          if (tag && tag.trim()) {
            tagMap.set(tag.trim(), (tagMap.get(tag.trim()) || 0) + 1)
          }
        })
      }
      // 如果没有 tags，则使用 keywords 作为后备
      else if (kb.keywords) {
        const tags = kb.keywords.split(/[,，、]/).map(t => t.trim()).filter(t => t)
        tags.forEach(tag => {
          tagMap.set(tag, (tagMap.get(tag) || 0) + 1)
        })
      }
    })
    
    const tagData = Array.from(tagMap.entries())
      .map(([name, value]) => ({ name, value }))
      .sort((a, b) => b.value - a.value)
      .slice(0, 8) // 取前8个标签
    
    // 处理上传趋势数据（近7天）
    const trendData = getLast7DaysTrend(list)

    await nextTick()
    initCharts(tagData, trendData)
  } catch (e) {
    console.error('获取仪表盘数据失败:', e)
    // 显示错误提示
    statsData.value.forEach(stat => {
      if (stat.value === '0') stat.value = '-'
    })
  }
}

// 数字格式化（千位分隔符）
const formatNumber = (num) => {
  if (typeof num !== 'number') return num
  return num.toLocaleString('zh-CN')
}

// 获取近7天上传趋势
const getLast7DaysTrend = (list) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  const weekDays = ['日', '一', '二', '三', '四', '五', '六']
  const last7Days = []
  
  for (let i = 6; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    const dayLabel = `周${weekDays[date.getDay()]}`
    last7Days.push({ label: dayLabel, count: 0, date: new Date(date) })
  }
  
  list.forEach(kb => {
    if (kb.uploadedAt) {
      const uploadDate = new Date(kb.uploadedAt)
      uploadDate.setHours(0, 0, 0, 0)
      
      const diffTime = today - uploadDate
      const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
      
      if (diffDays >= 0 && diffDays < 7) {
        last7Days[6 - diffDays].count++
      }
    }
  })
  
  return last7Days
}

const initCharts = (tagData = [], trendData = []) => {
  const isDark = document.documentElement.classList.contains('dark')
  const textColor = isDark ? '#9ca3af' : '#6b7280'
  const lineColor = isDark ? 'rgba(255,255,255,0.1)' : 'rgba(0,0,0,0.05)'

  // 趋势图 - 使用真实数据
  if (trendChart) trendChart.dispose()
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    grid: { left: '20', right: '20', bottom: '10', top: '40', containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#ddd',
      borderWidth: 1,
      textStyle: { color: '#333' },
      formatter: (params) => {
        const data = params[0]
        return `${data.name}<br/>上传量: <strong>${data.value}</strong>`
      }
    },
    xAxis: {
      type: 'category',
      data: trendData.map(d => d.label),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: textColor }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: lineColor, type: 'dashed' } },
      axisLabel: { color: textColor }
    },
    series: [{
      data: trendData.map(d => d.count),
      type: 'line',
      smooth: true,
      showSymbol: true,
      symbolSize: 6,
      lineStyle: { width: 3, color: '#2563eb' },
      itemStyle: { color: '#2563eb' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(37,99,235,0.2)' },
          { offset: 1, color: 'transparent' }
        ])
      }
    }]
  })

  // 饼图 - 使用真实标签数据
  if (tagChart) tagChart.dispose()
  tagChart = echarts.init(tagChartRef.value)
  
  // 如果没有标签数据，显示空状态
  if (tagData.length === 0) {
    tagData = [{ name: '暂无数据', value: 1 }]
  }
  
  tagChart.setOption({
    tooltip: { 
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#ddd',
      borderWidth: 1,
      textStyle: { color: '#333' },
      formatter: (params) => {
        if (params.name === '暂无数据') return '暂无标签数据'
        return `${params.name}<br/>数量: <strong>${params.value}</strong> (${params.percent}%)`
      }
    },
    legend: {
      orient: 'vertical',
      right: '10',
      top: 'center',
      textStyle: { color: textColor, fontSize: 12 },
      formatter: (name) => {
        if (name.length > 8) return name.substring(0, 8) + '...'
        return name
      }
    },
    series: [{
      type: 'pie',
      radius: ['50%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { 
        borderRadius: 8, 
        borderColor: isDark ? '#1e1e1e' : '#fff', 
        borderWidth: 2 
      },
      label: { show: false },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: 'bold',
          color: textColor
        }
      },
      data: tagData
    }],
    color: ['#2563eb', '#60a5fa', '#93c5fd', '#3b82f6', '#1d4ed8', '#1e40af', '#bfdbfe', '#dbeafe']
  })
}

onMounted(() => {
  // 首次加载数据
  fetchData()
  
  // 设置定时刷新（每10秒刷新一次，提高实时性）
  refreshInterval = setInterval(() => {
    fetchData()
  }, 10000)  // 从30秒改为10秒
  
  // 监听窗口大小变化
  const handleResize = () => {
    trendChart?.resize()
    tagChart?.resize()
  }
  window.addEventListener('resize', handleResize)
  
  // 监听主题切换
  const observer = new MutationObserver(() => {
    // 主题切换时重新初始化图表
    if (trendChart || tagChart) {
      setTimeout(() => {
        fetchData() // 重新获取数据并渲染图表
      }, 100)
    }
  })
  observer.observe(document.documentElement, {
    attributes: true,
    attributeFilter: ['class']
  })
  
  // 监听页面可见性变化（页面重新可见时刷新数据）
  const handleVisibilityChange = () => {
    if (document.visibilityState === 'visible') {
      fetchData()
    }
  }
  document.addEventListener('visibilitychange', handleVisibilityChange)
  
  // 监听自定义事件：文件上传成功或审核完成时刷新
  const handleDataUpdate = () => {
    console.log('[Dashboard] 收到数据更新事件，刷新仪表盘...')
    fetchData()
  }
  window.addEventListener('dashboard-refresh', handleDataUpdate)
  
  // 清理
  onUnmounted(() => {
    clearInterval(refreshInterval) // 清除定时器
    window.removeEventListener('resize', handleResize)
    document.removeEventListener('visibilitychange', handleVisibilityChange)
    window.removeEventListener('dashboard-refresh', handleDataUpdate)
    observer.disconnect()
    trendChart?.dispose()
    tagChart?.dispose()
  })
})
</script>

<style scoped>
.dashboard-wrapper {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  padding: 2px; /* 给阴影留出微小空间 */
}

/* 统一卡片样式：亮色模式增强 */
.stat-item, .chart-card, .rank-card {
  background: var(--glass-bg);
  /* 解决边框不明显：亮色模式下使用深色边框 + 内阴影 */
  border: 1px solid rgba(0, 0, 0, 0.12) !important;
  box-shadow:
      0 1px 3px rgba(0, 0, 0, 0.05),
      inset 0 0 0 1px rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  transition: all 0.3s ease;
}

/* 暗色模式下切回标准变量 */
:deep(html.dark) .stat-item,
:deep(html.dark) .chart-card,
:deep(html.dark) .rank-card {
  border: 1px solid var(--glass-border) !important;
  box-shadow: var(--glass-shadow);
}

.stat-item:hover, .chart-card:hover, .rank-card:hover {
  transform: translateY(-2px);
  border-color: var(--primary) !important;
  box-shadow: 0 10px 15px -3px rgba(37, 99, 235, 0.1);
}

/* 1. 统计格栅 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}

.stat-item {
  padding: 1.25rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.stat-icon-box {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-label {
  display: block;
  font-size: 0.8rem;
  color: var(--text-sub);
  font-family: 'LXGW WenKai', sans-serif;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-main);
  line-height: 1.2;
}

/* 2. 图表布局 */
.main-charts-grid {
  display: grid;
  grid-template-columns: 2fr 1.2fr;
  gap: 1rem;
}

.chart-card {
  padding: 1.25rem;
  height: 320px;
  display: flex;
  flex-direction: column;
}

.card-header h4 {
  margin: 0;
  font-size: 1rem;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.card-header p {
  margin: 4px 0 0;
  font-size: 0.75rem;
  color: var(--text-sub);
}

.chart-box {
  flex: 1;
  width: 100%;
}

/* 3. 排行榜样式 */
.ranking-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.rank-card {
  padding: 1.25rem;
}

.rank-list {
  margin-top: 1rem;
}

.rank-item {
  display: flex;
  align-items: center;
  padding: 0.75rem 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

:deep(html.dark) .rank-item {
  border-bottom-color: rgba(255, 255, 255, 0.05);
}

.rank-item:last-child { border-bottom: none; }

.rank-num {
  width: 20px;
  height: 20px;
  font-size: 0.7rem;
  font-weight: bold;
  background: rgba(0,0,0,0.05);
  color: var(--text-sub);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  margin-right: 12px;
}

:deep(html.dark) .rank-num { background: rgba(255,255,255,0.1); }

.rank-num.top-three {
  background: var(--primary);
  color: white;
}

.rank-name {
  flex: 1;
  font-size: 0.9rem;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-val {
  font-weight: 600;
  color: var(--primary);
  font-size: 0.9rem;
}

/* 响应式适配 */
@media (max-width: 1024px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .main-charts-grid { grid-template-columns: 1fr; }
  .ranking-grid { grid-template-columns: 1fr; }
}
</style>