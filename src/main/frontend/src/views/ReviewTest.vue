<template>
  <div class="review-test">
    <el-card class="review-container">
      <template #header>
        <div class="card-header">
          <h2>评论管理测试</h2>
          <el-button @click="goBack" size="small">返回</el-button>
        </div>
      </template>

      <!-- 功能区域 -->
      <div class="function-area">
        <el-form :inline="true" :model="formData" class="demo-form-inline">
          <el-form-item label="知识库ID">
            <el-input-number v-model="formData.kbId" :min="1" placeholder="知识库ID" />
          </el-form-item>
          <el-form-item label="评价人">
            <el-input v-model="formData.person" placeholder="评价人" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadReviews">加载评论</el-button>
            <el-button type="success" @click="openAddDialog">添加评论</el-button>
          </el-form-item>
        </el-form>

        <!-- 搜索区域 -->
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="搜索关键字">
            <el-input v-model="searchForm.keyword" placeholder="输入关键字" clearable />
          </el-form-item>
          <el-form-item label="搜索类型">
            <el-select v-model="searchForm.searchType" placeholder="选择类型">
              <el-option label="按评价人" value="person" />
              <el-option label="按内容" value="context" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchReviews">搜索</el-button>
          </el-form-item>
        </el-form>

        <!-- 统计信息 -->
        <div class="stats" v-if="stats.total !== null">
          <el-tag type="info">知识库 {{ formData.kbId }} 共有 {{ stats.total }} 条评论</el-tag>
        </div>
      </div>

      <!-- 评论列表 -->
      <div class="review-list">
        <el-table 
          :data="reviews" 
          style="width: 100%" 
          :loading="loading"
          border
          stripe
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="num" label="业务编号" width="180" />
          <el-table-column prop="person" label="评价人" width="120" />
          <el-table-column prop="reviewDate" label="评价日期" width="120" />
          <el-table-column prop="context" label="评价内容" show-overflow-tooltip />
          <el-table-column prop="kbId" label="知识库ID" width="100" />
          <el-table-column prop="createdAt" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteReview(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 添加评论对话框 -->
    <el-dialog v-model="addDialogVisible" title="添加评论" width="500px">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="知识库ID">
          <el-input-number v-model="addForm.kbId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="评价人">
          <el-input v-model="addForm.person" placeholder="请输入评价人" />
        </el-form-item>
        <el-form-item label="评价日期">
          <el-date-picker 
            v-model="addForm.reviewDate" 
            type="date" 
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input 
            v-model="addForm.context" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入评价内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>

    <!-- 编辑评论对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑评论" width="500px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="ID">
          <el-input v-model="editForm.id" disabled />
        </el-form-item>
        <el-form-item label="业务编号">
          <el-input v-model="editForm.num" disabled />
        </el-form-item>
        <el-form-item label="评价日期">
          <el-date-picker 
            v-model="editForm.reviewDate" 
            type="date" 
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input 
            v-model="editForm.context" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入评价内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  addReviewApi, 
  deleteReviewApi, 
  updateReviewApi, 
  listReviewsApi, 
  searchReviewsApi,
  countReviewsApi
} from '@/api/review'

const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const reviews = ref([])

const formData = reactive({
  kbId: 1,
  person: ''
})

const searchForm = reactive({
  keyword: '',
  searchType: 'context'
})

const stats = reactive({
  total: null
})

const addDialogVisible = ref(false)
const addForm = reactive({
  kbId: 1,
  person: '',
  context: '',
  reviewDate: null
})

const editDialogVisible = ref(false)
const editForm = reactive({
  id: null,
  num: '',
  context: '',
  reviewDate: null
})

// 返回上一页
const goBack = () => {
  router.back()
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 加载评论列表
const loadReviews = async () => {
  if (!formData.kbId) {
    ElMessage.warning('请输入知识库ID')
    return
  }

  loading.value = true
  try {
    const res = await listReviewsApi(formData.kbId)
    reviews.value = res.data
    
    // 同时获取统计信息
    const countRes = await countReviewsApi(formData.kbId)
    stats.total = countRes.data.count
    
    ElMessage.success('加载成功')
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

// 搜索评论
const searchReviews = async () => {
  if (!formData.kbId) {
    ElMessage.warning('请输入知识库ID')
    return
  }

  loading.value = true
  try {
    const res = await searchReviewsApi({
      kbId: formData.kbId,
      keyword: searchForm.keyword,
      searchType: searchForm.searchType
    })
    reviews.value = res.data
    ElMessage.success(`搜索成功，找到 ${res.data.length} 条结果`)
  } catch (error) {
    ElMessage.error(error.message || '搜索失败')
  } finally {
    loading.value = false
  }
}

// 打开添加对话框
const openAddDialog = () => {
  addForm.kbId = formData.kbId || 1
  addForm.person = formData.person || ''
  addForm.context = ''
  addForm.reviewDate = null
  addDialogVisible.value = true
}

// 提交添加
const submitAdd = async () => {
  if (!addForm.person || !addForm.context) {
    ElMessage.warning('请填写评价人和评价内容')
    return
  }

  submitting.value = true
  try {
    const res = await addReviewApi(addForm)
    ElMessage.success(`添加成功！业务编号：${res.data.num}`)
    addDialogVisible.value = false
    loadReviews()
  } catch (error) {
    ElMessage.error(error.message || '添加失败')
  } finally {
    submitting.value = false
  }
}

// 打开编辑对话框
const openEditDialog = (row) => {
  editForm.id = row.id
  editForm.num = row.num
  editForm.context = row.context
  editForm.reviewDate = row.reviewDate
  editDialogVisible.value = true
}

// 提交编辑
const submitEdit = async () => {
  if (!editForm.context) {
    ElMessage.warning('请填写评价内容')
    return
  }

  submitting.value = true
  try {
    await updateReviewApi({
      id: editForm.id,
      context: editForm.context,
      reviewDate: editForm.reviewDate
    })
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    loadReviews()
  } catch (error) {
    ElMessage.error(error.message || '更新失败')
  } finally {
    submitting.value = false
  }
}

// 删除评论
const deleteReview = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteReviewApi(id)
    ElMessage.success('删除成功')
    loadReviews()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}
</script>

<style scoped>
.review-test {
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.review-container {
  max-width: 1400px;
  margin: 0 auto;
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

.function-area {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.search-form {
  margin-top: 16px;
}

.stats {
  margin-top: 16px;
}

.review-list {
  margin-top: 20px;
}

:deep(.el-table) {
  font-size: 13px;
}

:deep(.el-table th) {
  background: #f5f7fa;
  color: #333;
  font-weight: 600;
}
</style>
