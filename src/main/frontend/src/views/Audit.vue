<template>
  <div class="audit-wrapper">
    <!-- 头部 -->
    <div class="audit-header">
      <div class="header-content">
        <h2>知识审核</h2>
        <p class="desc">审核待处理的上传文件</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="fetchPendingFiles" :loading="loading">
        刷新列表
      </el-button>
    </div>

    <!-- 表格卡片 -->
    <div class="table-card glass-card">
      <el-table
        :data="fileList"
        v-loading="loading"
        :header-cell-style="{
          background: 'transparent',
          color: 'var(--text-main)',
          fontWeight: '600',
          fontSize: '14px',
          borderBottom: '1px solid var(--glass-border)'
        }"
        :row-style="{ cursor: 'pointer' }"
        @row-click="viewContent"
        style="width: 100%"
        :empty-text="loading ? '加载中...' : '暂无待审核文件'"
      >
        <el-table-column prop="num" label="编号" width="150"/>
        <el-table-column prop="title" label="标题" width="120" show-overflow-tooltip />
        <el-table-column label="标签" width="160">
          <template #default="{ row }">
            <div class="tags-cell">
              <el-tag 
                v-for="(tag, index) in parseTags(row.tags)" 
                :key="index" 
                size="small"
                style="margin-right: 4px; margin-bottom: 4px;"
              >
                {{ tag }}
              </el-tag>
              <span v-if="!row.tags || parseTags(row.tags).length === 0" class="no-tags">-</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="keywords" label="关键字" width="160" show-overflow-tooltip align="center"/>
        <el-table-column prop="uploader" label="上传者" width="100" align="center" />
        <el-table-column label="上传时间" width="150" align="center">
          <template #default="{ row }">
            {{ formatDate(row.uploadedAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="originalFilename" label="文件名" width="180" align="center" show-overflow-tooltip />
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button
              size="small"
              type="success"
              :icon="Select"
              @click.stop="approveFile(row)"
              link
            >
              通过
            </el-button>
            <el-button
              size="small"
              type="danger"
              :icon="Close"
              @click.stop="rejectFile(row)"
              link
            >
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 内容预览对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="currentFile.title || '文件详情'"
      width="70%"
      :before-close="handleClose"
      class="preview-dialog"
    >
      <div class="preview-content">
        <div class="info-grid">
          <div class="info-item">
            <span class="label">编号:</span>
            <span class="value">{{ currentFile.num }}</span>
          </div>
          <div class="info-item">
            <span class="label">上传者:</span>
            <span class="value">{{ currentFile.uploader }}</span>
          </div>
          <div class="info-item">
            <span class="label">上传时间:</span>
            <span class="value">{{ formatDate(currentFile.uploadedAt) }}</span>
          </div>
          <div class="info-item">
            <span class="label">文件名:</span>
            <span class="value">{{ currentFile.originalFilename }}</span>
          </div>
          <div class="info-item full-width">
            <span class="label">标签:</span>
            <div class="tags-display">
              <el-tag 
                v-for="(tag, index) in parseTags(currentFile.tags)" 
                :key="index" 
                size="small"
                style="margin-right: 6px; margin-bottom: 6px;"
              >
                {{ tag }}
              </el-tag>
              <span v-if="!currentFile.tags || parseTags(currentFile.tags).length === 0">无</span>
            </div>
          </div>
          <div class="info-item full-width">
            <span class="label">关键字:</span>
            <span class="value">{{ currentFile.keywords }}</span>
          </div>
        </div>

        <div class="content-section">
          <h4>文件内容</h4>
          <div class="content-box">
            <pre>{{ currentFile.content }}</pre>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="success" :icon="Select" @click="approveFile(currentFile)">
            通过审核
          </el-button>
          <el-button type="danger" :icon="Close" @click="rejectFile(currentFile)">
            拒绝审核
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Select, Close } from '@element-plus/icons-vue'
import { getPendingFilesDetailedApi, auditApi } from '@/api/file'

// 数据
const fileList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentFile = ref({})

// 获取待审核文件列表
const fetchPendingFiles = async () => {
  loading.value = true
  try {
    const response = await getPendingFilesDetailedApi()
    if (response.code === 200) {
      fileList.value = response.data
    } else {
      ElMessage.error(response.message || '获取待审核文件失败')
    }
  } catch (error) {
    console.error('获取待审核文件失败:', error)
    ElMessage.error('获取待审核文件失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 查看文件内容
const viewContent = (row) => {
  currentFile.value = row
  dialogVisible.value = true
}

// 关闭对话框
const handleClose = () => {
  dialogVisible.value = false
}

// 审核文件（通过或拒绝）
const handleAudit = async (file, status) => {
  try {
    await ElMessageBox.confirm(
      `确定要将文件 "${file.title}" ${status === 'approved' ? '通过' : '拒绝'} 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: status === 'approved' ? 'success' : 'warning',
      }
    )

    const response = await auditApi(file.id, status)
    if (response.code === 200) {
      ElMessage.success(status === 'approved' ? '审核通过' : '审核拒绝')
      // 从列表中移除该文件
      fileList.value = fileList.value.filter(item => item.id !== file.id)
      // 如果在对话框中，也关闭对话框
      if (currentFile.value.id === file.id) {
        dialogVisible.value = false
      }
      // 触发 Dashboard 刷新事件
      window.dispatchEvent(new CustomEvent('dashboard-refresh'))
    } else {
      ElMessage.error(response.message || '审核操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核操作失败:', error)
      ElMessage.error('审核操作失败: ' + error.message)
    }
  }
}

// 通过文件
const approveFile = (file) => {
  handleAudit(file, 'approved')
}

// 拒绝文件
const rejectFile = (file) => {
  handleAudit(file, 'rejected')
}

// 格式化日期（只显示日期部分）
const formatDate = (dateString) => {
  if (!dateString) return '-'
  try {
    const date = new Date(dateString)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  } catch (e) {
    return dateString
  }
}

// 解析 tags 字符串为数组
const parseTags = (tagsString) => {
  if (!tagsString) return []
  if (typeof tagsString === 'string') {
    return tagsString.split(',').map(tag => tag.trim()).filter(tag => tag)
  }
  return []
}

// 页面加载时获取数据
onMounted(() => {
  fetchPendingFiles()
})
</script>

<style scoped>
.audit-wrapper {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow: hidden;
  padding: 5px;
}

/* 头部 */
.audit-header {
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

/* 表格卡片 */
.table-card {
  flex: 1;
  padding: 20px;
  overflow: hidden;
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
  border-bottom: 1px solid var(--glass-border);
}

/* 亮色模式下加强边框 */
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

/* 标签单元格 */
.tags-cell {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px;
  min-height: 24px;
}

.no-tags {
  color: var(--text-sub);
  font-size: 13px;
}

/* 对话框样式 */
.preview-dialog :deep(.el-dialog) {
  background: var(--glass-bg);
  backdrop-filter: blur(20px);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
  border-radius: 16px;
  margin: 0 auto;

  height: 90vh;        /* 对话框高度 90% 视口 */
  max-height: 90vh;    /* 防止超出 */
  display: flex;
  flex-direction: column;
}

.preview-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid var(--glass-border);
  padding: 20px;
}

.preview-dialog :deep(.el-dialog__title) {
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  font-weight: 600;
  font-size: 18px;
}

.preview-dialog :deep(.el-dialog__body) {
  padding: 20px;
  color: var(--text-main);
}

.preview-dialog :deep(.el-dialog__footer) {
  border-top: 1px solid var(--glass-border);
  padding: 16px 20px;
}

/* 预览内容 */
.preview-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.02);
  border-radius: 8px;
  align-items: center;
}

:root.dark .info-item {
  background: rgba(255, 255, 255, 0.03);
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-item .label {
  font-weight: 600;
  color: var(--text-sub);
  font-size: 13px;
  min-width: 70px;
  font-family: 'LXGW WenKai', sans-serif;
}

.info-item .value {
  color: var(--text-main);
  font-size: 14px;
  word-break: break-all;
}

/* 标签显示区域 */
.tags-display {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px;
  flex: 1;
}

/* 内容区域 */
.content-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.content-section h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.content-box {
  background: rgba(0, 0, 0, 0.02);
  border: 1px solid var(--glass-border);
  border-radius: 8px;
  padding: 16px;
  max-height: 400px;
  overflow-y: auto;
}

:root.dark .content-box {
  background: rgba(255, 255, 255, 0.03);
}

.content-box pre {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-size: 13px;
  line-height: 1.6;
  color: var(--text-main);
  font-family: 'Consolas', 'Monaco', monospace;
}

/* 对话框底部 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.dialog-footer .el-button {
  font-family: 'LXGW WenKai', sans-serif;
}

/* 响应式 */
@media (max-width: 768px) {
  .audit-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .table-card {
    padding: 12px;
  }

  .preview-dialog :deep(.el-dialog) {
    width: 95% !important;
    margin: 0 auto;
  }
}

/* 强制隐藏 Element Plus 自动产生的微小溢出 */
.table-card :deep(.el-table__body-wrapper),
.table-card :deep(.el-table__header-wrapper) {
  width: 100% !important;
}

/* 如果是底部出现了白边导致的滚动条，这是因为 el-table 默认有高度计算 */
.table-card :deep(.el-table__inner-wrapper::before) {
  display: none !important; /* 移除表格底部的细线 */
}
</style>