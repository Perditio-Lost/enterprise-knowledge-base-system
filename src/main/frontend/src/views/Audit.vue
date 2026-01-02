<template>
  <div class="audit-container">
    <div class="audit-header">
      <h2>知识审核</h2>
      <p class="header-desc">审核待处理的上传文件</p>
    </div>

    <div class="audit-content">
      <!-- 表格 -->
      <el-table
        :data="fileList"
        style="width: 100%"
        :header-cell-style="{ background: 'var(--el-fill-color-light)', color: 'var(--el-text-color-primary)' }"
        v-loading="loading"
      >
        <el-table-column prop="num" label="编号" width="150" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="keywords" label="关键字" width="200" show-overflow-tooltip />
        <el-table-column prop="uploader" label="上传者" width="120" />
        <el-table-column prop="uploadedAt" label="上传时间" width="180" />
        <el-table-column prop="originalFilename" label="原始文件名" width="180" show-overflow-tooltip />
        <el-table-column prop="tags" label="标签" width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewContent(row)">查看内容</el-button>
            <el-button size="small" type="success" @click="approveFile(row)">通过</el-button>
            <el-button size="small" type="danger" @click="rejectFile(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 查看内容的对话框 -->
      <el-dialog v-model="dialogVisible" title="文件内容" width="80%" :before-close="handleClose">
        <div class="content-preview">
          <h4>标题: {{ currentFile.title }}</h4>
          <h5>编号: {{ currentFile.num }}</h5>
          <h5>上传者: {{ currentFile.uploader }}</h5>
          <h5>上传时间: {{ currentFile.uploadedAt }}</h5>
          <h5>原始文件名: {{ currentFile.originalFilename }}</h5>
          <h5>标签: {{ currentFile.tags }}</h5>
          <h5>关键字: {{ currentFile.keywords }}</h5>
          <div class="content-text">
            <h5>内容:</h5>
            <pre>{{ currentFile.content }}</pre>
          </div>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">关闭</el-button>
            <el-button type="success" @click="approveFile(currentFile)">通过</el-button>
            <el-button type="danger" @click="rejectFile(currentFile)">拒绝</el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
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

// 页面加载时获取数据
onMounted(() => {
  fetchPendingFiles()
})
</script>

<style scoped>
.audit-container {
  padding: 24px;
  background-color: var(--el-bg-color-page);
  min-height: calc(100vh - 60px);
}

.audit-header {
  margin-bottom: 24px;
}

.audit-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.header-desc {
  margin: 8px 0 0 0;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.audit-content {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 20px;
  box-shadow: var(--el-box-shadow-light);
}

.content-preview {
  max-height: 60vh;
  overflow-y: auto;
}

.content-preview h4 {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: var(--el-text-color-primary);
}

.content-preview h5 {
  margin: 8px 0;
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.content-text {
  margin-top: 15px;
  border-top: 1px solid var(--el-border-color-light);
  padding-top: 15px;
}

.content-text h5 {
  font-weight: 600;
}

.content-text pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  background: var(--el-bg-color-page);
  padding: 12px;
  border-radius: 4px;
  max-height: 300px;
  overflow-y: auto;
  font-size: 13px;
  line-height: 1.5;
  color: var(--el-text-color-secondary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>