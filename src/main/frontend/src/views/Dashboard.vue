<template>
  <div class="dashboard">
    <h1>欢迎使用企业知识库系统</h1>
    <p>您可以使用左侧导航菜单访问不同的功能模块</p>
    <div class="dashboard-cards">
      <el-card class="dashboard-card">
        <template #header>
          <div class="card-header">
            <span>知识文档管理</span>
          </div>
          <p>上传和管理知识文档</p>
          <el-button type="primary" @click="goToKnowledgeUpload" style="margin-top: 15px;">上传文档</el-button>
        </template>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goToKnowledgeUpload = () => {
  router.push('/knowledge-upload')
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.dashboard-cards {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}

.dashboard-card {
  width: 300px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>