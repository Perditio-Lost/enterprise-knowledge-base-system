<template>
  <div class="comment-page">
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <h2>🔍 知识库搜索</h2>
        </div>
      </template>
      
      <el-input
        v-model="searchKeyword"
        placeholder="搜索知识库标题或关键词..."
        clearable
        @keyup.enter="searchKnowledge"
      >
        <template #append>
          <el-button @click="searchKnowledge" :loading="searching">
            搜索
          </el-button>
        </template>
      </el-input>
      
      <div v-if="searchResults.length > 0" class="search-results">
        <h3>搜索结果（{{ searchResults.length }}条）</h3>
        <div class="knowledge-list">
          <div 
            v-for="kb in searchResults" 
            :key="kb.id" 
            class="knowledge-item"
            :class="{ active: currentKnowledge && currentKnowledge.knowledgeBase.id === kb.id }"
            @click="selectKnowledge(kb.id)"
          >
            <h4>{{ kb.title }}</h4>
            <div class="kb-meta">
              <el-tag size="small" v-if="kb.keywords">{{ kb.keywords }}</el-tag>
              <span class="uploader">上传者: {{ kb.uploader }}</span>
              <span class="views">👁 {{ kb.views }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card v-if="currentKnowledge" class="knowledge-detail-card">
      <template #header>
        <div class="kb-header">
          <h2>{{ currentKnowledge.knowledgeBase.title }}</h2>
          <el-tag>{{ currentKnowledge.commentCount }} 条评论</el-tag>
        </div>
      </template>

      <div class="knowledge-content">
        <div class="content-box" v-if="currentKnowledge.content">
          {{ currentKnowledge.content }}
        </div>
        <el-empty v-else description="暂无内容" />
      </div>

      <el-divider />

      <div class="comment-section">
        <h3>💬 评论区</h3>
        
        <div class="comment-input">
          <el-input
            v-model="commentForm.username"
            placeholder="请输入昵称"
            style="margin-bottom: 12px"
          />
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="4"
            placeholder="发一条友善的评论吧~"
            maxlength="500"
            show-word-limit
          />
          <div class="input-actions">
            <el-button type="primary" @click="submitComment" :loading="submitting">
              发表评论
            </el-button>
          </div>
        </div>

        <el-divider />

        <div class="comment-list">
          <div v-if="currentKnowledge.comments.length === 0" class="empty">
            <el-empty description="还没有评论，快来发表第一条吧~" />
          </div>

          <div v-else class="comment-items">
            <div 
              v-for="comment in currentKnowledge.comments" 
              :key="comment.id" 
              class="comment-item"
            >
              <div class="comment-avatar">
                <el-avatar :size="40">{{ comment.username.charAt(0) }}</el-avatar>
              </div>
              
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-author">{{ comment.username }}</span>
                  <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                </div>
                
                <div v-if="editingId !== comment.id" class="comment-text">
                  {{ comment.content }}
                </div>
                
                <div v-if="editingId === comment.id" class="edit-box">
                  <el-input
                    v-model="editContent"
                    type="textarea"
                    :rows="3"
                    placeholder="修改评论内容"
                    maxlength="500"
                    show-word-limit
                  />
                  <div class="edit-actions">
                    <el-button size="small" @click="cancelEdit">取消</el-button>
                    <el-button size="small" type="primary" @click="submitEdit(comment.id)" :loading="submitting">
                      保存
                    </el-button>
                  </div>
                </div>
                
                <div class="comment-actions">
                  <el-button 
                    v-if="comment.canEdit && editingId !== comment.id" 
                    size="small" 
                    text
                    @click="startEdit(comment)"
                  >
                    编辑 ({{ formatRemaining(comment.remainingSeconds) }})
                  </el-button>
                  <el-button 
                    size="small" 
                    text 
                    type="danger" 
                    @click="deleteComment(comment.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addCommentApi,
  updateCommentApi,
  deleteCommentApi,
  getKnowledgeWithCommentsApi
} from '@/api/knowledgeComment'
import { 
  searchKnowledgeApi 
} from '@/api/knowledge'

const searchKeyword = ref('')
const searching = ref(false)
const searchResults = ref([])
const currentKnowledge = ref(null)
const submitting = ref(false)
const editingId = ref(null)
const editContent = ref('')

const commentForm = reactive({
  username: '',
  content: ''
})

const searchKnowledge = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  searching.value = true
  try {
    const res = await searchKnowledgeApi(searchKeyword.value)
    searchResults.value = res.data
    ElMessage.success(`找到 ${res.data.length} 条结果`)
  } catch (error) {
    ElMessage.error(error.message || '搜索失败')
  } finally {
    searching.value = false
  }
}

const selectKnowledge = async (kbId) => {
  try {
    const res = await getKnowledgeWithCommentsApi(kbId)
    currentKnowledge.value = res.data
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  }
}

const submitComment = async () => {
  if (!commentForm.username.trim() || !commentForm.content.trim()) {
    ElMessage.warning('请填写昵称和评论内容')
    return
  }

  if (!currentKnowledge.value) {
    ElMessage.warning('请先选择知识库')
    return
  }

  submitting.value = true
  try {
    await addCommentApi({
      kbId: currentKnowledge.value.knowledgeBase.id,
      person: commentForm.username,
      context: commentForm.content
    })
    ElMessage.success('评论发表成功')
    commentForm.content = ''
    await selectKnowledge(currentKnowledge.value.knowledgeBase.id)
  } catch (error) {
    ElMessage.error(error.message || '发表失败')
  } finally {
    submitting.value = false
  }
}

const startEdit = (comment) => {
  editingId.value = comment.id
  editContent.value = comment.content
}

const cancelEdit = () => {
  editingId.value = null
  editContent.value = ''
}

const submitEdit = async (commentId) => {
  if (!editContent.value.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }

  submitting.value = true
  try {
    await updateCommentApi({
      id: commentId,
      context: editContent.value
    })
    ElMessage.success('修改成功')
    cancelEdit()
    await selectKnowledge(currentKnowledge.value.knowledgeBase.id)
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  } finally {
    submitting.value = false
  }
}

const deleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteCommentApi(commentId)
    ElMessage.success('删除成功')
    await selectKnowledge(currentKnowledge.value.knowledgeBase.id)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const formatTime = (dateTime) => {
  if (!dateTime) return ''
  
  const now = new Date()
  const time = new Date(dateTime)
  const diff = now - time
  
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  
  return time.toLocaleDateString('zh-CN')
}

const formatRemaining = (seconds) => {
  if (seconds <= 0) return ''
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}
</script>

<style scoped>
.comment-page {
  min-height: 100vh;
  padding: 20px;
  background: #f4f5f7;
}

.search-card,
.knowledge-detail-card {
  max-width: 900px;
  margin: 0 auto 20px;
}

.card-header,
.kb-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2,
.kb-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.search-results {
  margin-top: 20px;
}

.search-results h3 {
  font-size: 16px;
  color: #666;
  margin-bottom: 16px;
}

.knowledge-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.knowledge-item {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
}

.knowledge-item:hover {
  background: #f0f0f0;
  transform: translateX(4px);
}

.knowledge-item.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.knowledge-item h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333;
}

.kb-meta {
  display: flex;
  gap: 12px;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.knowledge-content {
  padding: 20px 0;
}

.content-box {
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
  word-wrap: break-word;
  max-height: 400px;
  overflow-y: auto;
}

.comment-section h3 {
  margin-bottom: 16px;
  color: #333;
}

.comment-input {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.input-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

.comment-items {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-size: 14px;
  font-weight: 500;
  color: #18191c;
}

.comment-time {
  font-size: 12px;
  color: #9499a0;
}

.comment-text {
  font-size: 14px;
  line-height: 1.6;
  color: #18191c;
  margin-bottom: 8px;
  word-wrap: break-word;
}

.comment-actions {
  display: flex;
  gap: 16px;
}

.comment-actions .el-button {
  padding: 4px 8px;
  color: #9499a0;
}

.comment-actions .el-button:hover {
  color: #00a1d6;
}

.edit-box {
  margin-bottom: 12px;
}

.edit-actions {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

:deep(.el-avatar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

:deep(.el-input-group__append) {
  background: #fff;
}
</style>
