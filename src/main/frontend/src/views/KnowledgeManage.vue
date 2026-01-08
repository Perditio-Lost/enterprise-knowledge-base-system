<template>
  <div class="knowledge-manage-wrapper">
    <!-- 头部 -->
    <div class="manage-header">
      <div class="header-content">
        <h2>知识管理</h2>
        <p class="desc">管理系统所有知识内容</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="fetchAllKnowledge" :loading="loading">
        刷新列表
      </el-button>
    </div>

    <!-- 知识列表表格 -->
    <div class="table-card glass-card">
      <div class="table-title">
        <h3>知识列表 ({{ knowledgeList.length }})</h3>
      </div>
      <el-table
        :data="knowledgeList"
        v-loading="loading"
        :header-cell-style="{
          background: 'transparent',
          color: 'var(--text-main)',
          fontWeight: '600',
          fontSize: '14px',
          borderBottom: '1px solid var(--glass-border)'
        }"
        style="width: 100%"
        :empty-text="loading ? '加载中...' : '暂无知识'"
        @row-click="handleRowClick"
        :row-style="{ cursor: 'pointer' }"
      >
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <span class="title-link">
              {{ row.title }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="标签" width="200">
          <template #default="{ row }">
            <el-tag 
              v-for="(tag, index) in getTags(row)" 
              :key="index" 
              size="small" 
              style="margin-right: 4px"
            >
              {{ tag }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="keywords" label="关键词" width="150" />
        <el-table-column label="上传者" width="120">
          <template #default="{ row }">
            {{ row.uploader || '未知' }}
          </template>
        </el-table-column>
        <el-table-column label="文件数" width="80" align="center">
          <template #default="{ row }">
            {{ (row.fileUrls || []).length }}
          </template>
        </el-table-column>
        <el-table-column label="浏览/收藏" width="100" align="center">
          <template #default="{ row }">
            {{ row.views || 0 }} / {{ row.favorites || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="primary"
              :icon="Edit"
              @click.stop="handleEdit(row)"
              link
            >
              修改
            </el-button>
            <el-button
              size="small"
              type="danger"
              :icon="Delete"
              @click.stop="handleDelete(row)"
              link
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="修改知识"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="editForm" label-width="80px" v-loading="editLoading">
        <el-form-item label="标题">
          <el-input v-model="editForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="editForm.tags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="请选择或输入标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in availableTags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="editForm.keywords" placeholder="请输入关键词，用逗号分隔" />
        </el-form-item>
        <el-form-item label="关联文件">
          <div class="file-list">
            <div v-for="(fileUrl, index) in editForm.fileUrls" :key="index" class="file-item">
              <span class="file-name">{{ getFileName(fileUrl) }}</span>
              <div class="file-actions">
                <el-button size="small" type="primary" @click="handleUpdateFile(fileUrl)" link>
                  更新文件
                </el-button>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleAddFile" :icon="Plus">添加文件</el-button>
          <el-button type="success" @click="confirmEdit" :loading="editLoading">确认修改</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 文件上传输入（隐藏） -->
    <input 
      ref="fileInputRef" 
      type="file" 
      style="display: none" 
      @change="handleFileSelected"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Edit, Delete, Plus } from '@element-plus/icons-vue'
import { 
  getAllKnowledgeApi, 
  updateKnowledgeApi, 
  updateFileApi, 
  addFileApi, 
  deleteKnowledgeApi 
} from '@/api/knowledgeManage'

// ==================== 路由 ====================
const router = useRouter()

// ==================== 响应式数据 ====================
const knowledgeList = ref([])
const loading = ref(false)
const editDialogVisible = ref(false)
const editLoading = ref(false)
const editForm = ref({
  id: null,
  title: '',
  tags: [],
  keywords: '',
  fileUrls: []
})
const availableTags = ref([])
const fileInputRef = ref(null)
const currentFileAction = ref(null) // 'add' 或 { action: 'update', fileUrl: '...' }

// ==================== 工具函数 ====================
/**
 * 获取标签数组
 */
const getTags = (knowledge) => {
  if (knowledge.tags) {
    if (Array.isArray(knowledge.tags)) {
      return knowledge.tags
    } else if (typeof knowledge.tags === 'string') {
      return knowledge.tags.split(',').map(tag => tag.trim()).filter(tag => tag)
    }
  }
  return []
}

/**
 * 从 URL 中提取文件名
 */
const getFileName = (url) => {
  if (!url) return ''
  const parts = url.split('/')
  return parts[parts.length - 1]
}

/**
 * 跳转到知识详情页
 */
const goToDetail = (id) => {
  router.push(`/app/knowledge-detail/${id}`)
}

/**
 * 处理表格行点击
 */
const handleRowClick = (row) => {
  goToDetail(row.id)
}

// ==================== API 调用 ====================
/**
 * 获取所有知识
 */
const fetchAllKnowledge = async () => {
  loading.value = true
  try {
    const response = await getAllKnowledgeApi()
    if (response.code === 200) {
      knowledgeList.value = response.data || []
      
      // 收集所有标签
      const tagSet = new Set()
      knowledgeList.value.forEach(kb => {
        getTags(kb).forEach(tag => tagSet.add(tag))
      })
      availableTags.value = Array.from(tagSet)
    } else {
      ElMessage.error(response.message || '获取知识列表失败')
    }
  } catch (error) {
    console.error('获取知识列表失败:', error)
    ElMessage.error(error.message || '获取知识列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 处理编辑
 */
const handleEdit = (knowledge) => {
  editForm.value = {
    id: knowledge.id,
    title: knowledge.title,
    tags: getTags(knowledge),
    keywords: knowledge.keywords || '',
    fileUrls: knowledge.fileUrls || []
  }
  editDialogVisible.value = true
}

/**
 * 确认编辑
 */
const confirmEdit = async () => {
  if (!editForm.value.title) {
    ElMessage.warning('请输入标题')
    return
  }
  
  editLoading.value = true
  try {
    const response = await updateKnowledgeApi({
      id: editForm.value.id,
      title: editForm.value.title,
      tags: editForm.value.tags,
      keywords: editForm.value.keywords
    })
    
    if (response.code === 200) {
      ElMessage.success('修改成功')
      editDialogVisible.value = false
      await fetchAllKnowledge()
    } else {
      ElMessage.error(response.message || '修改失败')
    }
  } catch (error) {
    console.error('修改失败:', error)
    ElMessage.error(error.message || '修改失败')
  } finally {
    editLoading.value = false
  }
}

/**
 * 处理更新文件
 */
const handleUpdateFile = (fileUrl) => {
  currentFileAction.value = { action: 'update', fileUrl }
  fileInputRef.value.click()
}

/**
 * 处理添加文件
 */
const handleAddFile = () => {
  currentFileAction.value = { action: 'add' }
  fileInputRef.value.click()
}

/**
 * 文件选择后的处理
 */
const handleFileSelected = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  editLoading.value = true
  try {
    if (currentFileAction.value.action === 'update') {
      // 更新文件
      const response = await updateFileApi(editForm.value.id, currentFileAction.value.fileUrl, file)
      if (response.code === 200) {
        ElMessage.success('文件更新成功')
        // 更新文件URL列表
        const index = editForm.value.fileUrls.indexOf(currentFileAction.value.fileUrl)
        if (index !== -1) {
          editForm.value.fileUrls[index] = response.data
        }
      } else {
        ElMessage.error(response.message || '文件更新失败')
      }
    } else {
      // 添加文件
      const response = await addFileApi(editForm.value.id, file)
      if (response.code === 200) {
        ElMessage.success('文件添加成功')
        editForm.value.fileUrls.push(response.data)
      } else {
        ElMessage.error(response.message || '文件添加失败')
      }
    }
  } catch (error) {
    console.error('文件操作失败:', error)
    ElMessage.error(error.message || '文件操作失败')
  } finally {
    editLoading.value = false
    event.target.value = ''
  }
}

/**
 * 处理删除
 */
const handleDelete = async (knowledge) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除知识 "${knowledge.title}" 吗？此操作将删除所有相关文件和数据，不可恢复！`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error',
      }
    )

    loading.value = true
    const response = await deleteKnowledgeApi(knowledge.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      await fetchAllKnowledge()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
  } finally {
    loading.value = false
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchAllKnowledge()
})
</script>

<style scoped>
.knowledge-manage-wrapper {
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

/* 表格卡片 */
.table-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.table-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.table-title h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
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

.table-card :deep(.el-button.is-link) {
  padding: 4px 8px;
  font-family: 'LXGW WenKai', sans-serif;
}

/* 标题链接样式 */
.title-link {
  color: #409eff;
  cursor: pointer;
  font-family: 'LXGW WenKai', sans-serif;
  transition: all 0.3s ease;
}

.title-link:hover {
  color: #66b1ff;
  text-decoration: underline;
}

:root.dark .title-link {
  color: #79bbff;
}

:root.dark .title-link:hover {
  color: #a0cfff;
}

/* 文件列表 */
.file-list {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.file-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.02);
  border-radius: 8px;
  border: 1px solid var(--glass-border);
}

:root.dark .file-item {
  background: rgba(255, 255, 255, 0.02);
}

.file-name {
  flex: 1;
  font-size: 14px;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-actions {
  display: flex;
  gap: 8px;
}

/* 响应式 */
@media (max-width: 768px) {
  .manage-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .table-card {
    padding: 12px;
  }
}
</style>
