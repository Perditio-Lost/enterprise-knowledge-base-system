<template>
  <div class="dashboard">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>主控面板</span>
        </div>
      </template>
      <div class="dashboard-content">
        <h2>欢迎使用知识库系统</h2>
        <p>这是主界面</p>
        
        <el-divider />
        
        <div class="quick-actions">
          <h3>快速入口</h3>
          <el-button type="primary" @click="goToAiChat">
            🤖 AI 智能问答测试
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goToAiChat = () => {
  router.push('/ai-chat-test')
}
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  padding: 20px;
  background: #f5f7fa;
}

.box-card {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dashboard-content {
  padding: 20px;
}

.dashboard-content h2 {
  margin-bottom: 10px;
  color: #333;
}

.dashboard-content p {
  color: #666;
}

.quick-actions {
  margin-top: 20px;
}

.quick-actions h3 {
  margin-bottom: 16px;
  color: #333;
  font-size: 16px;
}
</style>