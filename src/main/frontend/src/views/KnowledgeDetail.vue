<template>
  <div class="knowledge-detail-wrapper">
    <div class="main-content">
      <div class="knowledge-info-card glass-card">
        <div class="kb-header">
          <div class="kb-title-section">
            <h1 class="kb-title">{{ knowledgeBase.title || '加载中...' }}</h1>
            <div class="kb-meta">
              <el-tag v-if="knowledgeBase.num" type="primary" effect="dark" size="small">编号: {{ knowledgeBase.num }}</el-tag>
              <span class="meta-item">
                <el-icon><View /></el-icon>
                {{ knowledgeBase.views || 0 }}
              </span>
              <span class="meta-item">
                <el-icon><Star /></el-icon>
                {{ knowledgeBase.favorites || 0 }}
              </span>
              <span class="meta-item">上传者: {{ knowledgeBase.uploader || '未知' }}</span>
              <span class="meta-item">{{ formatDate(knowledgeBase.uploadedAt) }}</span>
            </div>
          </div>
        </div>

        <div class="kb-tags" v-if="knowledgeBase.tags && knowledgeBase.tags.length > 0">
          <span class="tags-label">标签</span>
          <el-tag v-for="(tag, index) in knowledgeBase.tags" :key="index" type="primary" effect="plain" size="small">
            {{ tag }}
          </el-tag>
        </div>

        <div class="kb-keywords" v-if="knowledgeBase.keywords">
          <span class="keywords-label">关键词</span>
          <span class="keywords-text">{{ knowledgeBase.keywords }}</span>
        </div>
      </div>

      <div class="preview-section glass-card">
        <div class="preview-header">
          <h3>内容预览</h3>
        </div>
        <el-divider style="margin: 12px 0" />
        <div class="preview-content">
          <el-empty description="预览功能即将上线" :image-size="100" />
        </div>
      </div>

      <div class="comments-section glass-card">
        <div class="comments-header">
          <h3>评论区 ({{ comments.length }})</h3>
          <el-select v-model="sortOrder" size="small" style="width: 110px" @change="sortComments">
            <el-option label="最新" value="desc" />
            <el-option label="最早" value="asc" />
          </el-select>
        </div>

        <el-divider />

        <div class="comments-list" v-loading="loadingComments">
          <div v-if="comments.length === 0" class="empty-comments">
            <el-empty description="还没有评论，快来发表第一条吧~" />
          </div>

          <div v-else class="comment-items">
            <div v-for="comment in sortedComments" :key="comment.id" class="comment-item">
              <div class="comment-avatar">
                <el-avatar :size="40" :src="comment.avatarUrl || ''">{{ getCommentAuthorInitial(comment) }}</el-avatar>
              </div>

              <div class="comment-body">
                <div class="comment-header-row">
                  <span class="comment-author">{{ getCommentAuthorName(comment) }}</span>
                  <div class="comment-right-info">
                    <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                    <span v-if="canEditComment(comment) && editingCommentId !== comment.id" class="comment-actions">
                      <span class="action-btn" @click="startEdit(comment)">编辑</span>
                      <span class="action-divider">|</span>
                      <span class="action-btn danger" @click="deleteComment(comment.id)">删除</span>
                    </span>
                  </div>
                </div>

                <div v-if="editingCommentId !== comment.id" class="comment-text">
                  {{ comment.content || comment.context }}
                </div>

                <div v-else class="comment-edit-box">
                  <el-input v-model="editingContent" type="textarea" :rows="3" placeholder="修改评论内容" maxlength="500" show-word-limit />
                  <div class="edit-actions">
                    <el-button size="small" @click="cancelEdit">取消</el-button>
                    <el-button size="small" type="primary" @click="submitEdit(comment.id)" :loading="submittingComment">保存</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="comment-input-section">
          <h4>发表评论</h4>
          <div class="current-user-info">
            <el-avatar :size="32" :src="currentAvatarUrl || ''">{{ getCurrentUserInitial() }}</el-avatar>
            <span class="current-user-name">{{ currentFullName || currentUsername }}</span>
          </div>
          <el-input
              v-model="commentForm.content"
              type="textarea"
              :rows="4"
              placeholder="发一条友善的评论吧~"
              maxlength="500"
              show-word-limit
              style="margin-top: 12px"
              @keydown.enter.exact.prevent="submitComment"
          />
          <div class="input-actions">
            <div class="input-actions-left">
              <el-popover
                  placement="top-start"
                  :width="300"
                  trigger="click"
                  v-model:visible="showEmojiPicker"
              >
                <template #reference>
                  <el-button text :icon="MagicStick" circle />
                </template>

                <div class="emoji-picker">
                  <span
                      v-for="emoji in emojiList"
                      :key="emoji"
                      class="emoji-item"
                      @click="insertEmoji(emoji)"
                  >
                    {{ emoji }}
                  </span>
                </div>
              </el-popover>
            </div>
            <div class="input-actions-right">
              <el-button @click="clearCommentForm" :disabled="submittingComment">取消</el-button>
              <el-button type="primary" @click="submitComment" :loading="submittingComment" :disabled="!commentForm.content.trim()">发送</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="ai-chat-sidebar glass-card desktop-only">
      <div class="chat-header">
        <h3>AI 助手</h3>
      </div>

      <el-divider style="margin: 8px 0" />

      <div class="chat-messages" ref="chatMessagesRef">
        <div v-if="chatMessages.length === 0" class="empty-chat">
          <el-empty description="开始提问吧" :image-size="60" />
        </div>
        <div v-for="(msg, index) in chatMessages" :key="index" :class="['chat-message', msg.role]">
          <div class="message-bubble">
            <div v-if="msg.role === 'assistant'" class="markdown-body" v-html="renderMarkdown(msg.content)"></div>
            <div v-else>{{ msg.content }}</div>
          </div>
        </div>
        <div v-if="loadingChat" class="chat-message assistant">
          <div class="message-bubble loading-dots">
            <span>正在思考</span><span class="dot">.</span><span class="dot">.</span><span class="dot">.</span>
          </div>
        </div>
      </div>

      <div class="chat-input-area">
        <el-input
            v-model="chatQuestion"
            type="textarea"
            :rows="3"
            placeholder="Enter 发送..."
            @keydown.enter.exact.prevent="sendChatMessage"
        />
        <div class="chat-input-actions">
          <div class="feature-buttons">
            <el-button :type="enableWebSearch ? 'primary' : 'info'" :plain="!enableWebSearch" size="small" round @click="enableWebSearch = !enableWebSearch">联网搜索</el-button>
            <el-button :type="enableThinking ? 'primary' : 'info'" :plain="!enableThinking" size="small" round @click="enableThinking = !enableThinking">深度思考</el-button>
          </div>
          <div class="chat-action-buttons">
            <el-button size="small" @click="clearChatHistory">清空</el-button>
            <el-button type="primary" size="small" @click="sendChatMessage" :loading="loadingChat" :disabled="!chatQuestion.trim()">发送</el-button>
          </div>
        </div>
      </div>
    </div>

    <div
        class="mobile-ai-fab mobile-only"
        @mousedown="startDrag"
        @touchstart="startDrag"
        :style="{ left: fabPosition.x + 'px', top: fabPosition.y + 'px' }"
    >
      <el-icon :size="24"><ChatDotRound /></el-icon>
    </div>

    <el-dialog
        v-model="mobileChatVisible"
        title="AI 助手"
        :width="dialogWidth"
        :close-on-click-modal="false"
        :draggable="true"
        :modal="true"
        :lock-scroll="true"
        :append-to-body="true"
        class="mobile-chat-dialog"
        @open="handleDialogOpen"
    >
      <div class="mobile-chat-content">
        <div class="chat-messages" ref="mobileChatMessagesRef">
          <div v-if="chatMessages.length === 0" class="empty-chat">
            <el-empty description="开始提问吧" :image-size="60" />
          </div>
          <div v-for="(msg, index) in chatMessages" :key="index" :class="['chat-message', msg.role]">
            <div class="message-bubble">
              <div v-if="msg.role === 'assistant'" class="markdown-body" v-html="renderMarkdown(msg.content)"></div>
              <div v-else>{{ msg.content }}</div>
            </div>
          </div>
          <div v-if="loadingChat" class="chat-message assistant">
            <div class="message-bubble loading-dots">
              <span>正在思考</span><span class="dot">.</span><span class="dot">.</span><span class="dot">.</span>
            </div>
          </div>
        </div>
        <div class="chat-input-area">
          <el-input v-model="chatQuestion" type="textarea" :rows="2" placeholder="Enter 发送..." @keydown.enter.exact.prevent="sendChatMessage" />
          <div class="chat-input-actions">
            <div class="feature-buttons">
              <el-button :type="enableWebSearch ? 'primary' : 'info'" :plain="!enableWebSearch" size="small" round @click="enableWebSearch = !enableWebSearch">联网搜索</el-button>
              <el-button :type="enableThinking ? 'primary' : 'info'" :plain="!enableThinking" size="small" round @click="enableThinking = !enableThinking">深度思考</el-button>
            </div>
            <div class="chat-action-buttons">
              <el-button size="small" @click="clearChatHistory">清空</el-button>
              <el-button type="primary" size="small" @click="sendChatMessage" :loading="loadingChat" :disabled="!chatQuestion.trim()">发送</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Star, Edit, Delete, ChatDotRound, Operation, MagicStick } from '@element-plus/icons-vue'
import { getKnowledgeDetailApi } from '@/api/knowledge'
import { getKnowledgeWithCommentsApi, addCommentApi, updateCommentApi, deleteCommentApi } from '@/api/knowledgeComment'
import { chatApi } from '@/api/aichat'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()

// 用户信息
const currentUserId = computed(() => userStore.userId)
const currentUsername = computed(() => userStore.username)
const currentFullName = computed(() => userStore.fullName)
const currentAvatarUrl = computed(() => userStore.avatarUrl)

// 核心数据
const knowledgeBase = ref({})
const comments = ref([])
const loadingComments = ref(false)
const sortOrder = ref('desc')
const commentForm = ref({ content: '' })
const submittingComment = ref(false)
const editingCommentId = ref(null)
const editingContent = ref('')

// AI 聊天
const chatMessages = ref([])
const chatQuestion = ref('')
const loadingChat = ref(false)
const chatMessagesRef = ref(null)
const mobileChatMessagesRef = ref(null)
const enableWebSearch = ref(false)
const enableThinking = ref(false)
const mobileChatVisible = ref(false)
const showEmojiPicker = ref(false)
const emojiList = ['😀', '😄', '😊', '😍', '👍', '👏', '🙌', '✨', '🔥', '💡']
const dialogWidth = ref('90%')

// 悬浮球位置
const fabPosition = ref({ x: window.innerWidth - 76, y: window.innerHeight - 160 })
const isDragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })

// 悬浮球拖动
const startDrag = (e) => {
  isDragging.value = true
  const touch = e.type === 'touchstart' ? e.touches[0] : e
  dragStart.value = {
    x: touch.clientX - fabPosition.value.x,
    y: touch.clientY - fabPosition.value.y
  }

  const onMove = (moveEvent) => {
    if (!isDragging.value) return
    const moveTouch = moveEvent.type === 'touchmove' ? moveEvent.touches[0] : moveEvent
    fabPosition.value = {
      x: Math.max(0, Math.min(window.innerWidth - 56, moveTouch.clientX - dragStart.value.x)),
      y: Math.max(0, Math.min(window.innerHeight - 56, moveTouch.clientY - dragStart.value.y))
    }
  }

  const onEnd = (endEvent) => {
    if (isDragging.value) {
      isDragging.value = false
      // 如果没有移动，视为点击
      const touch = endEvent.type === 'touchend' ? endEvent.changedTouches[0] : endEvent
      const moved = Math.abs(touch.clientX - (dragStart.value.x + fabPosition.value.x)) > 5 ||
          Math.abs(touch.clientY - (dragStart.value.y + fabPosition.value.y)) > 5
      if (!moved) {
        toggleMobileChat()
      }
    }
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onEnd)
    document.removeEventListener('touchmove', onMove)
    document.removeEventListener('touchend', onEnd)
  }

  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onEnd)
  document.addEventListener('touchmove', onMove)
  document.addEventListener('touchend', onEnd)

  e.preventDefault()
}

// Dialog 打开时设置固定宽高
const handleDialogOpen = () => {
  nextTick(() => {
    const dialog = document.querySelector('.mobile-chat-dialog .el-dialog')
    if (dialog) {
      dialog.style.width = '90vw'
      dialog.style.height = '80vh'
      dialog.style.maxHeight = '80vh'
      dialog.style.maxWidth = '90vw'
    }
    // 锁定背景滚动
    document.body.style.overflow = 'hidden'
  })
}

const toggleMobileChat = () => {
  const newValue = !mobileChatVisible.value
  mobileChatVisible.value = newValue
  // 关闭时恢复背景滚动
  if (!newValue) {
    document.body.style.overflow = ''
  }
}

// 排序
const sortedComments = computed(() => {
  return [...comments.value].sort((a, b) => {
    const d1 = new Date(a.createdAt); const d2 = new Date(b.createdAt)
    return sortOrder.value === 'asc' ? d1 - d2 : d2 - d1
  })
})

// 方法
const formatDate = (d) => d ? new Date(d).toLocaleDateString() : ''
const formatTime = (d) => d ? new Date(d).toLocaleString() : ''
const getCommentAuthorName = (c) => c.fullName || c.username || '匿名'
const getCommentAuthorInitial = (c) => getCommentAuthorName(c).charAt(0)
const getCurrentUserInitial = () => (currentFullName.value || currentUsername.value || '?').charAt(0)
const canEditComment = (c) => c.accountId === currentUserId.value
const clearCommentForm = () => { commentForm.value.content = '' }
const sortComments = () => { /* computed 会自动处理 */ }

const loadKnowledgeDetail = async () => {
  const id = route.params.id || route.query.id
  if (!id) return
  const res = await getKnowledgeDetailApi(id)
  knowledgeBase.value = res.data || {}
}

const loadComments = async () => {
  const id = route.params.id || route.query.id
  if (!id) return
  loadingComments.value = true
  try {
    const res = await getKnowledgeWithCommentsApi(id)
    comments.value = res.data.comments || []
  } finally { loadingComments.value = false }
}

const submitComment = async () => {
  if (!commentForm.value.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submittingComment.value = true
  try {
    const kbId = parseInt(route.params.id || route.query.id)
    if (!kbId) {
      ElMessage.error('知识库ID不存在')
      return
    }
    await addCommentApi({ kbId, content: commentForm.value.content })
    ElMessage.success('评论发送成功')
    commentForm.value.content = ''
    await loadComments()
  } catch (error) {
    console.error('发送评论失败:', error)
    ElMessage.error(error.message || '发送评论失败')
  } finally {
    submittingComment.value = false
  }
}

const startEdit = (c) => { editingCommentId.value = c.id; editingContent.value = c.content || c.context }
const cancelEdit = () => { editingCommentId.value = null; editingContent.value = '' }
const submitEdit = async (id) => {
  if (!editingContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submittingComment.value = true
  try {
    await updateCommentApi({ id, content: editingContent.value })
    ElMessage.success('修改成功')
    cancelEdit()
    await loadComments()
  } catch (error) {
    console.error('修改评论失败:', error)
    ElMessage.error(error.message || '修改失败')
  } finally {
    submittingComment.value = false
  }
}

const deleteComment = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCommentApi(id)
    ElMessage.success('删除成功')
    await loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const sendChatMessage = async () => {
  if (!chatQuestion.value.trim() || loadingChat.value) return
  const q = chatQuestion.value
  chatMessages.value.push({ role: 'user', content: q })
  chatQuestion.value = ''
  loadingChat.value = true
  try {
    const res = await chatApi({ question: q, kbId: route.params.id, enableWebSearch: enableWebSearch.value, enableThinking: enableThinking.value })
    chatMessages.value.push({ role: 'assistant', content: res.data.answer })
    nextTick(() => { chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight })
  } finally { loadingChat.value = false }
}

const clearChatHistory = () => { chatMessages.value = [] }
const insertEmoji = (e) => { commentForm.value.content += e; showEmojiPicker.value = false }

const renderMarkdown = (text) => {
  if (!text) return ''
  return text.replace(/\n/g, '<br>').replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}

onMounted(() => {
  userStore.loadFromStorage()
  loadKnowledgeDetail()
  loadComments()
})
</script>

<style scoped>
/* 根容器：绝对定位，占据父容器全高 */
.knowledge-detail-wrapper {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  gap: 1.5rem;
  padding: 1rem;
  overflow: hidden;
}

/* 主内容区域：可滚动 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  min-width: 0;
  overflow-y: auto;
  padding-right: 8px;
}

/* 统一卡片样式：参考 Dashboard */
.glass-card {
  background: var(--glass-bg);
  border: 1px solid rgba(0, 0, 0, 0.12);
  box-shadow:
      0 1px 3px rgba(0, 0, 0, 0.05),
      inset 0 0 0 1px rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  padding: 1.5rem;
  transition: all 0.3s ease;
}

:deep(html.dark) .glass-card {
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
}

/* 知识库信息卡片 */
.kb-title {
  font-size: 1.75rem;
  font-weight: 700;
  margin: 0 0 1rem 0;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  line-height: 1.4;
}

.kb-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  align-items: center;
  font-size: 0.875rem;
  color: var(--text-sub);
  margin-bottom: 1.25rem;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-family: 'LXGW WenKai', sans-serif;
}

.kb-tags,
.kb-keywords {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.kb-tags {
  margin-top: 1rem;
}

.kb-keywords {
  margin-top: 0.5rem;
}

.tags-label,
.keywords-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  min-width: 48px;
}

.keywords-text {
  font-size: 0.875rem;
  color: var(--text-sub);
  font-family: 'LXGW WenKai', sans-serif;
}

/* 预览区域 */
.preview-section {
  min-height: 200px;
}

.preview-header h3 {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.preview-content {
  min-height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 评论区域 */
.comments-section {
  display: flex;
  flex-direction: column;
}

.comments-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.comments-header h3 {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.comments-list {
  margin: 0.75rem 0;
}

.comment-items {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.comment-item {
  display: flex;
  gap: 0.75rem;
  padding: 1rem;
  background: var(--glass-bg);
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 10px;
  transition: all 0.2s ease;
}

:deep(html.dark) .comment-item {
  border-color: rgba(255, 255, 255, 0.08);
}

.comment-item:hover {
  border-color: var(--primary);
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.1);
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.comment-right-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.comment-author {
  font-size: 0.875rem;
  font-weight: 700;
  color: var(--primary);
  font-family: 'LXGW WenKai', sans-serif;
}

.comment-time {
  font-size: 0.75rem;
  color: var(--text-sub);
}

.comment-text {
  font-size: 0.875rem;
  line-height: 1.6;
  color: var(--text-main);
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'LXGW WenKai', sans-serif;
}

.comment-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.75rem;
  color: var(--text-sub);
  font-family: 'LXGW WenKai', sans-serif;
}

.action-btn {
  cursor: pointer;
  transition: color 0.2s ease;
}

.action-btn:hover {
  color: var(--primary);
}

.action-btn.danger:hover {
  color: var(--el-color-danger);
}

.action-divider {
  color: var(--text-sub);
  opacity: 0.5;
}

/* 评论输入区域 */
.comment-input-section h4 {
  margin: 0 0 1rem 0;
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.current-user-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
}

.current-user-name {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.75rem;
}

.input-actions-left,
.input-actions-right {
  display: flex;
  gap: 0.5rem;
}

/* Emoji 选择器 */
.emoji-picker {
  display: grid;
  grid-template-columns: repeat(10, 1fr);
  gap: 6px;
  max-height: 180px;
  overflow-y: auto;
}

.emoji-item {
  cursor: pointer;
  font-size: 1.5rem;
  text-align: center;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.emoji-item:hover {
  background: var(--el-color-primary-light-9);
  transform: scale(1.15);
}

/* AI 聊天侧边栏：固定宽度，占据全高，不可滚动 */
.ai-chat-sidebar {
  box-sizing: border-box;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 360px;
  overflow: hidden; /* ✅ 关键修复 */
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0 0 1rem;
}

.chat-header h3 {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

/* 聊天消息区域：占据剩余空间，内部滚动 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem;
  min-height: 0;
}

.empty-chat {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 200px;
}

.chat-message {
  display: flex;
  margin-bottom: 1rem;
}

.chat-message.user {
  justify-content: flex-end;
}

.chat-message.assistant {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 85%;
  padding: 0.75rem 1rem;
  border-radius: 12px;
  font-size: 0.875rem;
  line-height: 1.6;
  word-wrap: break-word;
}

.chat-message.user .message-bubble {
  background: linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%);
  color: white;
  border-radius: 12px 12px 2px 12px;
}

.chat-message.assistant .message-bubble {
  background: var(--el-bg-color);
  color: var(--text-main);
  border: 1px solid rgba(0, 0, 0, 0.12);
  border-radius: 12px 12px 12px 2px;
}

:deep(html.dark) .chat-message.assistant .message-bubble {
  border-color: rgba(255, 255, 255, 0.2);
}

/* Markdown 样式 */
.markdown-body {
  font-family: 'LXGW WenKai', sans-serif;
}

.markdown-body strong {
  font-weight: 700;
}

/* 加载动画 */
.loading-dots {
  display: flex;
  align-items: center;
  gap: 2px;
  font-family: 'LXGW WenKai', sans-serif;
}

.loading-dots .dot {
  animation: blink 1.4s infinite;
}

.loading-dots .dot:nth-child(2) { animation-delay: 0.2s; }
.loading-dots .dot:nth-child(3) { animation-delay: 0.4s; }
.loading-dots .dot:nth-child(4) { animation-delay: 0.6s; }

@keyframes blink {
  0%, 60%, 100% { opacity: 1; }
  30% { opacity: 0.3; }
}

/* AI 输入区域：固定在底部 */
.chat-input-area {
  flex-shrink: 0;
  padding-top: 0.75rem;
  border-top: 1px solid rgba(0, 0, 0, 0.08);
}

:deep(html.dark) .chat-input-area {
  border-top-color: rgba(255, 255, 255, 0.08);
}

.chat-input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.75rem;
}

.feature-buttons {
  display: flex;
  gap: 0.5rem;
}

.chat-action-buttons {
  display: flex;
  gap: 0.5rem;
}

.feature-buttons .el-button.is-plain {
  background: var(--el-color-info-light-9);
  border-color: var(--el-color-info-light-5);
}

/* 移动端悬浮球 - 可拖动 */
.mobile-ai-fab {
  position: fixed;
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.4);
  cursor: grab;
  z-index: 1000;
  transition: box-shadow 0.3s ease;
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  touch-action: none;
}

.mobile-ai-fab:active {
  cursor: grabbing;
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.6);
}

/* 移动端 Dialog - 固定宽高，内部滚动，可拖动 */
.mobile-chat-dialog :deep(.el-dialog) {
  border-radius: 16px;
  background: var(--glass-bg);
  display: flex !important;
  flex-direction: column !important;
  /* 宽高由 JS 设置，确保固定 */
}

.mobile-chat-dialog :deep(.el-dialog__header) {
  padding: 1rem;
  border-bottom: 1px solid rgba(0, 0, 0, 0.08);
  flex-shrink: 0 !important;
  cursor: move;
}

:deep(html.dark) .mobile-chat-dialog :deep(.el-dialog__header) {
  border-bottom-color: rgba(255, 255, 255, 0.08);
}

.mobile-chat-dialog :deep(.el-dialog__body) {
  flex: 1 !important;
  padding: 0 !important;
  overflow: hidden !important;
  min-height: 0 !important;
  display: flex !important;
  flex-direction: column !important;
  height: auto !important;
}

.mobile-chat-dialog .mobile-chat-content {
  flex: 1 !important;
  display: flex !important;
  flex-direction: column !important;
  padding: 1rem !important;
  min-height: 0 !important;
  overflow: hidden !important;
  height: 100% !important;
}

.mobile-chat-dialog .chat-messages {
  flex: 1 !important;
  overflow-y: auto !important;
  overflow-x: hidden !important;
  margin-bottom: 1rem !important;
  min-height: 0 !important;
  padding: 0.5rem !important;
}

.mobile-chat-dialog .chat-input-area {
  flex-shrink: 0 !important;
}

/* 滚动条样式 */
.main-content::-webkit-scrollbar,
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.main-content::-webkit-scrollbar-track,
.chat-messages::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 3px;
}

.main-content::-webkit-scrollbar-thumb,
.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

.main-content::-webkit-scrollbar-thumb:hover,
.chat-messages::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.3);
}

/* 响应式适配 */
.mobile-only {
  display: none !important;
}

.desktop-only {
  display: flex !important;
}

@media (max-width: 992px) {
  .knowledge-detail-wrapper {
    flex-direction: column;
    height: auto;
    overflow: visible;
  }

  .main-content {
    overflow: visible;
  }

  .desktop-only {
    display: none !important;
  }

  .mobile-only {
    display: flex !important;
  }
}
</style>