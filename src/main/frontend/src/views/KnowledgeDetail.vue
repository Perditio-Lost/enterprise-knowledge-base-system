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

          <div class="kb-actions">
            <el-button
                :type="isFavorited ? 'warning' : 'default'"
                :icon="isFavorited ? StarFilled : Star"
                @click="toggleFavorite"
                :loading="favoriteLoading"
                size="large"
            >
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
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
          <el-button-group v-if="fileUrls && fileUrls.length > 0">
            <el-dropdown v-if="fileUrls.length > 1" trigger="click" @command="switchFile">
              <el-button size="small" type="primary" effect="dark" style="margin: 0 8px" >
                文件 {{ currentFileIndex + 1 }}/{{ fileUrls.length }} <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="(url, index) in fileUrls" :key="index" :command="index">
                    文件 {{ index + 1 }}: {{ getFileName(url) }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button @click="downloadFile" size="small" type="primary" effect="dark" style="margin: 0 8px">
              <el-icon><Download /></el-icon>
              下载
            </el-button>
          </el-button-group>
        </div>
        <el-divider style="margin: 12px 0" />
        <div class="preview-content">
          <div v-if="!currentFileUrl" class="empty-preview">
            <el-empty description="暂无文件预览" :image-size="100" />
          </div>

          <div v-else class="file-preview">
            <el-image
                v-if="fileType === 'image'"
                :src="currentFileUrl"
                fit="contain"
                class="preview-image"
                :preview-src-list="[currentFileUrl]"
            />

            <iframe
                v-else-if="fileType === 'pdf'"
                :src="currentFileUrl"
                class="preview-iframe"
            />

            <iframe
                v-else-if="fileType === 'office'"
                :src="officePreviewUrl"
                class="preview-iframe"
            />

            <div v-else-if="fileType === 'text'" class="preview-text">
              <pre>{{ textContent }}</pre>
            </div>

            <div v-else-if="fileType === 'code'" class="preview-code">
              <pre><code ref="codeRef" class="hljs"></code></pre>
            </div>

            <div v-else-if="fileType === 'audio'" class="preview-audio">
              <audio :src="currentFileUrl" controls class="audio-player" />
            </div>

            <div v-else-if="fileType === 'video'" class="preview-video">
              <video :src="currentFileUrl" controls class="video-player" />
            </div>

            <div v-else class="download-only">
              <el-empty description="该文件类型不支持在线预览" :image-size="80">
                <el-button type="primary" @click="downloadFile">
                  <el-icon><Download /></el-icon>
                  下载文件
                </el-button>
              </el-empty>
            </div>
          </div>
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

            <div v-if="msg.type === 'recommendation' && showingRecommendations" class="recommendation-cards">
              <div
                  v-for="rec in recommendedKnowledge"
                  :key="rec.kbId"
                  class="recommendation-card"
                  @click="viewRecommendedKnowledge(rec.kbId)"
              >
                <div class="rec-header">
                  <h4 class="rec-title">{{ rec.title }}</h4>
                </div>
                <div class="rec-meta">
                  <span class="rec-meta-item">
                    <el-icon :size="12"><User /></el-icon>
                    {{ rec.uploader || '未知' }}
                  </span>
                  <span class="rec-meta-item">
                    <el-icon :size="12"><View /></el-icon>
                    {{ rec.views || 0 }}
                  </span>
                </div>
              </div>
            </div>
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

              <div v-if="msg.type === 'recommendation' && showingRecommendations" class="recommendation-cards">
                <div
                    v-for="rec in recommendedKnowledge"
                    :key="rec.kbId"
                    class="recommendation-card"
                    @click="viewRecommendedKnowledge(rec.kbId)"
                >
                  <div class="rec-header">
                    <h4 class="rec-title">{{ rec.title }}</h4>
                  </div>
                  <div class="rec-meta">
                  <span class="rec-meta-item">
                    <el-icon :size="12"><User /></el-icon>
                    {{ rec.uploader || '未知' }}
                  </span>
                    <span class="rec-meta-item">
                    <el-icon :size="12"><View /></el-icon>
                    {{ rec.views || 0 }}
                  </span>
                  </div>
                </div>
              </div>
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
import {computed, nextTick, onMounted, ref, watch} from 'vue'
import {useRoute} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import {ArrowDown, ChatDotRound, Download, MagicStick, Star, StarFilled, View, User} from '@element-plus/icons-vue'
import {getKnowledgeDetailApi} from '@/api/knowledge'
import {addCommentApi, deleteCommentApi, getKnowledgeWithCommentsApi, updateCommentApi} from '@/api/knowledgeComment'
import {chatApi, recommendApi} from '@/api/aichat'
import {useUserStore} from '@/store/user'
import hljs from 'highlight.js'
import 'highlight.js/styles/github-dark.css'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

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

// 文件预览相关
const fileUrls = ref([])
const currentFileIndex = ref(0)
const currentFileUrl = computed(() => fileUrls.value[currentFileIndex.value] || '')
const fileType = ref('unknown')
const textContent = ref('')
const codeRef = ref(null)
const officePreviewUrl = computed(() => {
  if (fileType.value === 'office' && currentFileUrl.value) {
    return `https://view.officeapps.live.com/op/view.aspx?src=${encodeURIComponent(currentFileUrl.value)}`
  }
  return ''
})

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

// 知识推荐相关
const recommendedKnowledge = ref([])
const showingRecommendations = ref(false)

// 悬浮球位置
const fabPosition = ref({ x: window.innerWidth - 76, y: window.innerHeight - 160 })
const isDragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })

// 收藏相关
const isFavorited = ref(false)
const favoriteCount = ref(0)
const favoriteLoading = ref(false)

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

  try {
    // 重置状态
    knowledgeBase.value = {}
    fileUrls.value = []
    currentFileIndex.value = 0
    fileType.value = 'unknown'
    textContent.value = ''

    const res = await getKnowledgeDetailApi(id)
    knowledgeBase.value = res.data || {}

    // 加载文件URL列表并判断第一个文件类型
    if (res.data.fileUrls && res.data.fileUrls.length > 0) {
      fileUrls.value = res.data.fileUrls
      currentFileIndex.value = 0
      fileType.value = getFileType(currentFileUrl.value)

      // 如果是文本文件，尝试加载内容
      if (fileType.value === 'text') {
        await loadTextContent()
      } else if (fileType.value === 'code') {
        await loadCodeContent()
      }
    }

    // 加载收藏状态
    await loadFavoriteStatus()
  } catch (error) {
    console.error('加载知识库详情失败:', error)
    ElMessage.error('加载失败，请重试')
  }
}

const getFileType = (url) => {
  const ext = url.split('.').pop()?.toLowerCase()
  if (!ext) return 'unknown'

  if (['jpg', 'png', 'jpeg', 'gif', 'webp', 'svg', 'bmp'].includes(ext)) return 'image'
  if (ext === 'pdf') return 'pdf'
  if (['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'].includes(ext)) return 'office'
  if (['txt', 'md', 'log', 'csv'].includes(ext)) return 'text'
  if (['mp3', 'wav', 'ogg', 'flac'].includes(ext)) return 'audio'
  if (['mp4', 'webm', 'avi', 'mov'].includes(ext)) return 'video'

  // 代码文件类型
  if ([
    'js', 'ts', 'jsx', 'tsx', 'vue', 'java', 'py', 'go', 'rs', 'c', 'cpp', 'h', 'hpp',
    'css', 'scss', 'less', 'html', 'xml', 'json', 'yaml', 'yml', 'toml', 'ini',
    'sh', 'bash', 'zsh', 'fish', 'ps1', 'bat', 'cmd',
    'sql', 'php', 'rb', 'swift', 'kt', 'scala', 'r', 'dart', 'lua'
  ].includes(ext)) return 'code'

  return 'download'
}

const loadTextContent = async () => {
  try {
    // 使用后端代理获取文件内容，解决 CORS 问题
    const response = await fetch(`/api/file-proxy/fetch?fileUrl=${encodeURIComponent(currentFileUrl.value)}`)
    if (!response.ok) {
      throw new Error('获取文件失败')
    }
    textContent.value = await response.text()
  } catch (error) {
    console.error('加载文本内容失败:', error)
    textContent.value = '加载失败，请下载文件查看'
  }
}

// 加载代码文件并高亮
const loadCodeContent = async () => {
  try {
    // 使用后端代理获取文件内容，解决 CORS 问题
    const response = await fetch(`/api/file-proxy/fetch?fileUrl=${encodeURIComponent(currentFileUrl.value)}`)
    if (!response.ok) {
      throw new Error('获取文件失败')
    }
    const code = await response.text()
    textContent.value = code

    // 使用 nextTick 确保 DOM 已更新
    await nextTick(() => {
      if (codeRef.value) {
        codeRef.value.textContent = code
        hljs.highlightElement(codeRef.value)
      }
    })
  } catch (error) {
    console.error('加载代码内容失败:', error)
    textContent.value = '加载失败，请下载文件查看'
  }
}

// 切换文件
const switchFile = (index) => {
  currentFileIndex.value = index
  fileType.value = getFileType(currentFileUrl.value)
  textContent.value = ''

  // 如果是文本文件，重新加载内容
  if (fileType.value === 'text') {
    loadTextContent()
  } else if (fileType.value === 'code') {
    loadCodeContent()
  }
}

// 获取文件名
const getFileName = (url) => {
  if (!url) return '未知文件'
  const parts = url.split('/')
  const fileName = parts[parts.length - 1]
  // 去除URL参数
  return fileName.split('?')[0] || '未知文件'
}

// 下载文件
const downloadFile = async () => {
  if (!currentFileUrl.value) {
    ElMessage.warning('文件地址不存在')
    return
  }

  try {
    // 使用后端代理下载
    const downloadUrl = `/api/file-proxy/download?fileUrl=${encodeURIComponent(currentFileUrl.value)}`

    // 创建隐藏a标签触发下载
    const link = document.createElement('a')
    link.href = downloadUrl
    link.download = getFileName(currentFileUrl.value)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)

    ElMessage.success('文件下载开始')
  } catch (error) {
    console.error('下载文件失败:', error)
    ElMessage.error('下载失败，请重试')
  }
}

// 获取收藏状态
const loadFavoriteStatus = async () => {
  const id = route.params.id || route.query.id
  if (!id) return

  if (!userStore.token) {
    isFavorited.value = false
    favoriteCount.value = 0
    return
  }

  try {
    const response = await fetch(`/api/favorite/status/${id}`, {
      headers: {
        'Authorization': `Bearer ${userStore.token}`
      }
    })

    const result = await response.json()

    if (result.code === 200 && result.data) {
      // 后端返回的字段是 isFavorited 和 favoriteCount
      isFavorited.value = result.data.isFavorited === true
      favoriteCount.value = result.data.favoriteCount || 0
    } else {
      isFavorited.value = false
      favoriteCount.value = 0
    }
  } catch (error) {
    console.error('获取收藏状态失败:', error)
    isFavorited.value = false
    favoriteCount.value = 0
  }
}

// 切换收藏状态
const toggleFavorite = async () => {
  // 防止重复点击
  if (favoriteLoading.value) {
    return
  }

  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }

  const id = route.params.id || route.query.id
  if (!id) return

  favoriteLoading.value = true
  const wasCollected = isFavorited.value

  try {
    const url = wasCollected ? '/api/favorite/remove' : '/api/favorite/add'

    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${userStore.token}`
      },
      body: JSON.stringify({ kbId: parseInt(id) })
    })

    const result = await response.json()

    if (result.code === 200) {
      // 操作成功，重新加载收藏状态以确保一致性
      await loadFavoriteStatus()
      ElMessage.success(result.message || (wasCollected ? '取消收藏成功' : '收藏成功'))
    } else {
      ElMessage.error(result.message || '操作失败')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error('操作失败，请重试')
  } finally {
    favoriteLoading.value = false
  }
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
    // 检测是否是推荐请求
    if (detectRecommendationIntent(q)) {
      await handleRecommendation()
      return
    }

    // 检测搜索模式
    const searchMode = detectSearchMode(q)

    // 发送 AI 问答请求
    const res = await chatApi({
      question: q,
      enableWebSearch: enableWebSearch.value,
      enableThinking: enableThinking.value,
      currentKbId: parseInt(route.params.id), // 当前知识ID
      searchMode: searchMode // 智能判断的搜索模式
    })

    chatMessages.value.push({ role: 'assistant', content: res.data.answer })

    await nextTick(() => {
      if (chatMessagesRef.value) {
        chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
      }
      if (mobileChatMessagesRef.value) {
        mobileChatMessagesRef.value.scrollTop = mobileChatMessagesRef.value.scrollHeight
      }
    })
  } catch (error) {
    console.error('AI 问答失败:', error)
    ElMessage.error('AI 回答失败，请重试')
    // 移除用户消息
    chatMessages.value.pop()
  } finally {
    loadingChat.value = false
  }
}

/**
 * 检测用户是否想要推荐相关知识
 */
const detectRecommendationIntent = (question) => {
  const q = question.toLowerCase()
  const keywords = ['推荐', '相关知识', '类似', '相似', '还有什么', '其他知识', '推荐几个']
  return keywords.some(keyword => q.includes(keyword))
}

/**
 * 检测搜索模式
 */
const detectSearchMode = (question) => {
  const q = question.toLowerCase()

  // 检测是否需要综合搜索
  if (q.includes('综合') || q.includes('所有知识') || q.includes('整体') ||
      q.includes('总结') || q.includes('全局') || q.includes('所有资料')) {
    return 'all'
  }

  // 检测是否明确指向当前知识
  if (q.includes('这个') || q.includes('这篇') || q.includes('这份') ||
      q.includes('当前') || q.includes('本文') || q.includes('介绍')) {
    return 'current'
  }

  // 默认使用智能判断（传 null 让后端判断）
  return null
}

/**
 * 处理知识推荐
 */
const handleRecommendation = async () => {
  try {
    // 显示加载提示
    chatMessages.value.push({
      role: 'assistant',
      content: '正在为您查找相关知识...'
    })

    // 调用推荐 API
    const res = await recommendApi(parseInt(route.params.id), 5)

    if (res.code === 200 && res.data && res.data.length > 0) {
      recommendedKnowledge.value = res.data
      showingRecommendations.value = true

      // 替换加载提示为推荐结果
      chatMessages.value[chatMessages.value.length - 1] = {
        role: 'assistant',
        content: '为您找到以下相关知识：',
        type: 'recommendation'
      }
    } else {
      chatMessages.value[chatMessages.value.length - 1] = {
        role: 'assistant',
        content: '抱歉，暂时没有找到相关的知识推荐。'
      }
    }
  } catch (error) {
    console.error('知识推荐失败:', error)
    chatMessages.value[chatMessages.value.length - 1] = {
      role: 'assistant',
      content: '获取推荐失败，请稍后重试。'
    }
  } finally {
    loadingChat.value = false
  }
}

/**
 * 跳转到推荐的知识详情页
 */
const viewRecommendedKnowledge = (kbId) => {
  window.open(`/app/knowledge-detail/${kbId}`, '_blank')
}

/**
 * 格式化相似度分数
 */
const formatSimilarity = (score) => {
  return (score * 100).toFixed(1) + '%'
}

const clearChatHistory = () => { chatMessages.value = [] }
const insertEmoji = (e) => { commentForm.value.content += e; showEmojiPicker.value = false }

// 配置 marked
marked.setOptions({
  breaks: true,
  gfm: true,
  highlight: function(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(code, { language: lang }).value
      } catch (err) {}
    }
    return hljs.highlightAuto(code).value
  }
})

const renderMarkdown = (text) => {
  if (!text) return ''
  try {
    const html = marked.parse(text)
    return DOMPurify.sanitize(html)
  } catch (error) {
    console.error('Markdown 渲染失败:', error)
    return text.replace(/\n/g, '<br>')
  }
}

onMounted(() => {
  userStore.loadFromStorage()
  loadKnowledgeDetail()
  loadComments()
})

// 监听路由变化，重新加载数据
watch(() => route.params.id, (newId, oldId) => {
  if (newId && newId !== oldId) {
    loadKnowledgeDetail()
    loadComments()
    // 清空AI聊天记录
    chatMessages.value = []
  }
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
.kb-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 1rem;
}

.kb-title-section {
  flex: 1;
  min-width: 0;
}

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

/* 收藏按钮区域（右上角） */
.kb-actions {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

/* 预览区域 */
.preview-section {
  min-height: 600px;
  display: flex;
  flex-direction: column;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
  margin-bottom: 1rem;
}

.preview-header h3 {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.preview-content {
  flex: 1;
  display: flex;
  position: relative;
  min-height: 500px;
}

.empty-preview {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 文件预览样式 */
.file-preview {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.preview-image {
  max-width: 100%;
  max-height: 100%;
  border-radius: 8px;
  object-fit: contain;
}

.preview-iframe {
  width: 100%;
  height: 100%;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 8px;
}

:deep(html.dark) .preview-iframe {
  border-color: rgba(255, 255, 255, 0.08);
}

.preview-text {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: auto;
}

.preview-text pre {
  margin: 0;
  padding: 1rem;
  background: var(--el-bg-color);
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 8px;
  font-size: 0.875rem;
  line-height: 1.6;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  color: var(--text-main);
  white-space: pre-wrap;
  word-wrap: break-word;
  flex: 1;
  min-height: 100%;
}

:deep(html.dark) .preview-text pre {
  border-color: rgba(255, 255, 255, 0.08);
}

.preview-code {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: auto;
}

.preview-code pre {
  margin: 0;
  background: #0d1117;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 8px;
  flex: 1;
  min-height: 100%;
}

.preview-code code {
  display: block;
  padding: 1rem;
  font-size: 0.875rem;
  line-height: 1.6;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  color: #c9d1d9;
  min-height: 100%;
}

:deep(html.dark) .preview-code pre {
  border-color: rgba(255, 255, 255, 0.08);
  background: #0d1117;
}

/* Highlight.js 样式调整 */
.preview-code .hljs {
  background: #0d1117 !important;
  padding: 1rem !important;
}

.preview-audio,
.preview-video {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
}

.audio-player {
  width: 100%;
  max-width: 600px;
}

.video-player {
  width: 100%;
  max-width: 800px;
  max-height: 100%;
  border-radius: 8px;
}

.download-only {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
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

/* 知识推荐卡片样式 */
.recommendation-cards {
  display: grid;
  flex-direction: column;
  gap: 0.75rem;
  margin-top: 0.5rem;
  width: 100%;
}

.recommendation-card {
  background: var(--glass-bg);
  border: 1px solid rgba(0, 0, 0, 0.12);
  border-radius: 10px;
  padding: 0.875rem;
  transition: all 0.3s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

:deep(html.dark) .recommendation-card {
  border: 1px solid var(--glass-border);
}

.recommendation-card:hover {
  transform: translateX(2px);
  border-color: var(--primary);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.15);
}

.rec-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
}

.rec-title {
  margin: 0;
  font-size: 0.95rem;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rec-meta {
  display: flex;
  gap: 1rem;
  align-items: center;
  font-size: 0.8rem;
  color: var(--text-sub);
}

.rec-meta-item {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.rec-meta-item .el-icon {
  color: var(--text-sub);
}

/* 响应式适配 */
@media (max-width: 768px) {
  .recommendation-card {
    padding: 0.75rem;
  }

  .rec-title {
    font-size: 0.9rem;
  }

  .rec-meta {
    font-size: 0.75rem;
    flex-wrap: wrap;
    gap: 0.5rem;
  }
}

/* Markdown 样式 */
.markdown-body {
  line-height: 1.6;
  word-break: break-word;
}

.markdown-body h1,
.markdown-body h2,
.markdown-body h3,
.markdown-body h4,
.markdown-body h5,
.markdown-body h6 {
  margin-top: 1em;
  margin-bottom: 0.5em;
  font-weight: 700;
  line-height: 1.3;
  color: var(--text-main);
}

.markdown-body h1 { font-size: 1.4em; }
.markdown-body h2 { font-size: 1.25em; }
.markdown-body h3 { font-size: 1.1em; }
.markdown-body h4 { font-size: 1em; }

.markdown-body p {
  margin-top: 0;
  margin-bottom: 0.8em;
}

.markdown-body ul,
.markdown-body ol {
  margin-top: 0;
  margin-bottom: 0.8em;
  padding-left: 1.8em;
}

.markdown-body li {
  margin-bottom: 0.25em;
}

/* 行内代码 */
.markdown-body code {
  background: rgba(150, 150, 150, 0.15);
  color: #e83e8c;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-size: 0.88em;
  font-family: 'Courier New', 'Consolas', monospace;
  word-break: break-word;
}

:deep(html.dark) .markdown-body code {
  background: rgba(255, 255, 255, 0.1);
  color: #ff7eb6;
}

/* 代码块容器 */
.markdown-body pre {
  background: #f6f8fa;
  padding: 1em;
  border-radius: 6px;
  overflow-x: auto;
  overflow-y: hidden;
  margin: 0.8em 0;
  max-width: 100%;
}

:deep(html.dark) .markdown-body pre {
  background: #161b22;
}

/* 代码块内的代码 */
.markdown-body pre code {
  background: none;
  color: inherit;
  padding: 0;
  font-size: 0.85em;
  display: block;
  white-space: pre;
  word-break: normal;
  overflow-wrap: normal;
}

/* 代码块滚动条样式 */
.markdown-body pre::-webkit-scrollbar {
  height: 8px;
}

.markdown-body pre::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.markdown-body pre::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

:deep(html.dark) .markdown-body pre::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
}

:deep(html.dark) .markdown-body pre::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
}

.markdown-body pre::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.3);
}

:deep(html.dark) .markdown-body pre::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

.markdown-body blockquote {
  margin: 0.8em 0;
  padding-left: 1em;
  border-left: 3px solid var(--primary);
  color: var(--text-sub);
  font-style: italic;
}

.markdown-body table {
  border-collapse: collapse;
  width: 100%;
  margin: 0.8em 0;
  overflow-x: auto;
  display: block;
}

.markdown-body table th,
.markdown-body table td {
  border: 1px solid rgba(0, 0, 0, 0.12);
  padding: 0.5em 0.8em;
  text-align: left;
}

:deep(html.dark) .markdown-body table th,
:deep(html.dark) .markdown-body table td {
  border-color: rgba(255, 255, 255, 0.12);
}

.markdown-body table th {
  background: rgba(0, 0, 0, 0.03);
  font-weight: 700;
}

:deep(html.dark) .markdown-body table th {
  background: rgba(255, 255, 255, 0.05);
}

.markdown-body a {
  color: var(--primary);
  text-decoration: none;
}

.markdown-body a:hover {
  text-decoration: underline;
}

.markdown-body hr {
  border: none;
  border-top: 1px solid rgba(0, 0, 0, 0.12);
  margin: 1.2em 0;
}

:deep(html.dark) .markdown-body hr {
  border-top-color: rgba(255, 255, 255, 0.12);
}

.markdown-body strong {
  font-weight: 700;
  color: var(--text-main);
}

.markdown-body em {
  font-style: italic;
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