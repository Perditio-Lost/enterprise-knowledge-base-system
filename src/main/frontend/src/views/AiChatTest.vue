<template>
  <div class="ai-chat-test">
    <el-card class="chat-container">
      <template #header>
        <div class="card-header">
          <h2>AI 智能问答测试</h2>
          <el-button @click="goBack" size="small">返回</el-button>
        </div>
      </template>

      <!-- 聊天消息区域 -->
      <div class="chat-messages" ref="messagesRef">
        <div 
          v-for="(msg, index) in messages" 
          :key="index" 
          :class="['message', msg.role]"
        >
          <div class="message-content">
            <div class="message-header">
              <span class="role-label">{{ msg.role === 'user' ? '👤 用户' : '🤖 AI助手' }}</span>
              <span class="time">{{ msg.time }}</span>
            </div>
            <div class="message-text">{{ msg.content }}</div>
            
            <!-- 知识来源 -->
            <div v-if="msg.sources && msg.sources.length > 0" class="sources">
              <el-divider content-position="left">📚 知识来源</el-divider>
              <div 
                v-for="(source, idx) in msg.sources" 
                :key="idx" 
                class="source-item"
              >
                <div class="source-header">
                  <el-tag size="small" type="info">来源 {{ idx + 1 }}</el-tag>
                  <span class="source-title">{{ source.title }}</span>
                  <span class="source-uploader">上传者: {{ source.uploader }}</span>
                </div>
                <div class="source-content">{{ source.content }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 加载中提示 -->
        <div v-if="loading" class="message assistant loading-message">
          <div class="message-content">
            <div class="message-header">
              <span class="role-label">🤖 AI助手</span>
            </div>
            <div class="loading-dots">
              <span>正在思考</span>
              <span class="dot">.</span>
              <span class="dot">.</span>
              <span class="dot">.</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input">
        <!-- 功能开关 -->
        <div class="feature-switches">
          <div class="switch-item">
            <el-switch 
              v-model="enableWebSearch" 
              size="default"
            />
            <span class="switch-label">联网搜索</span>
          </div>
          <div class="switch-item">
            <el-switch 
              v-model="enableThinking" 
              size="default"
            />
            <span class="switch-label">深度思考</span>
          </div>
        </div>
        
        <el-input
          v-model="question"
          type="textarea"
          :rows="3"
          placeholder="请输入您的问题..."
          @keydown.ctrl.enter="sendMessage"
        />
        <div class="input-actions">
          <span class="tip">Ctrl + Enter 发送</span>
          <el-button 
            type="primary" 
            @click="sendMessage"
            :loading="loading"
            :disabled="!question.trim()"
          >
            {{ loading ? '发送中...' : '发送' }}
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { chatApi } from '@/api/aichat'

const router = useRouter()
const question = ref('')
const messages = ref([])
const loading = ref(false)
const messagesRef = ref(null)

// 功能开关
const enableWebSearch = ref(false)  // 联网搜索开关
const enableThinking = ref(false)   // 深度思考开关

// 返回上一页
const goBack = () => {
  router.back()
}

// 获取当前时间
const getCurrentTime = () => {
  const now = new Date()
  return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

// 发送消息
const sendMessage = async () => {
  if (!question.value.trim() || loading.value) {
    return
  }

  const userQuestion = question.value.trim()
  
  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: userQuestion,
    time: getCurrentTime()
  })
  
  question.value = ''
  scrollToBottom()
  
  // 调用 AI 接口
  loading.value = true
  try {
    const res = await chatApi({ 
      question: userQuestion,
      enableWebSearch: enableWebSearch.value,
      enableThinking: enableThinking.value
    })
    
    // 添加 AI 回复
    messages.value.push({
      role: 'assistant',
      content: res.data.answer,
      sources: res.data.sources,
      time: getCurrentTime()
    })
    
    scrollToBottom()
  } catch (error) {
    ElMessage.error(error.message || 'AI 回答失败，请稍后重试')
    
    // 添加错误消息
    messages.value.push({
      role: 'assistant',
      content: '抱歉，我遇到了一些问题，请稍后再试。',
      time: getCurrentTime()
    })
    
    scrollToBottom()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.ai-chat-test {
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
}

.chat-container {
  width: 100%;
  max-width: 900px;
  height: 80vh;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.message {
  margin-bottom: 20px;
  display: flex;
}

.message.user {
  justify-content: flex-end;
}

.message.assistant {
  justify-content: flex-start;
}

.message-content {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message.user .message-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message.assistant .message-content {
  background: white;
  color: #333;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 12px;
}

.role-label {
  font-weight: 600;
}

.message.user .role-label,
.message.user .time {
  color: rgba(255, 255, 255, 0.9);
}

.message.assistant .role-label,
.message.assistant .time {
  color: #999;
}

.time {
  font-size: 11px;
}

.message-text {
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.sources {
  margin-top: 16px;
}

.source-item {
  background: #f9fafb;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 8px;
  border-left: 3px solid #667eea;
}

.source-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.source-title {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.source-uploader {
  font-size: 12px;
  color: #999;
}

.source-content {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
  padding: 8px;
  background: white;
  border-radius: 4px;
}

.loading-message .message-content {
  background: white;
  color: #333;
}

.loading-steps {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 8px 0;
}

.loading-steps .step {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.loading-steps .el-icon {
  color: #667eea;
  font-size: 16px;
}

.loading-dots {
  display: flex;
  align-items: center;
  gap: 2px;
}

.loading-dots .dot {
  animation: blink 1.4s infinite;
}

.loading-dots .dot:nth-child(2) {
  animation-delay: 0.2s;
}

.loading-dots .dot:nth-child(3) {
  animation-delay: 0.4s;
}

.loading-dots .dot:nth-child(4) {
  animation-delay: 0.6s;
}

@keyframes blink {
  0%, 60%, 100% {
    opacity: 1;
  }
  30% {
    opacity: 0.3;
  }
}

.chat-input {
  margin-top: auto;
}

.feature-switches {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.switch-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.switch-label {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  user-select: none;
}

.feature-switches :deep(.el-switch) {
  --el-switch-on-color: #667eea;
  --el-switch-off-color: #dcdfe6;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.tips {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.tip {
  font-size: 12px;
  color: #999;
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #555;
}
</style>
