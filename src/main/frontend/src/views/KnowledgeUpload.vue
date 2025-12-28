<template>
  <div class="file-upload">
    <h2>文件上传</h2>
    
    <el-upload
      class="upload-demo"
      drag
      :on-change="handleFileChange"
      :on-remove="handleFileRemove"
      :file-list="fileList"
      :auto-upload="false"
      :limit="1"
    >
      <el-icon class="el-icon--upload"><upload-filled /></el-icon>
      <div class="el-upload__text">
        拖拽文件到此处或<em>点击上传</em>
      </div>
      <template #tip>
        <div class="el-upload__tip">
          支持的文件格式：TXT, PDF, DOC, DOCX, XLS, XLSX, PPT, PPTX, HTML, XML, MD 等
        </div>
      </template>
    </el-upload>
    
    <div class="upload-actions" v-if="selectedFile">
      <el-button type="primary" @click="uploadFile">上传</el-button>
      <el-button @click="resetForm">重置</el-button>
    </div>
    
    <div class="document-list" v-if="documents.length > 0">
      <h3>我的文件</h3>
      <el-table :data="documents" style="width: 100%">
        <el-table-column prop="title" label="文件标题" />
        <el-table-column prop="fileType" label="文件类型" />
        <el-table-column prop="fileSize" label="文件大小" />
        <el-table-column prop="uploadTime" label="上传时间" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { uploadFileDocumentApi, getFileDocumentsApi } from '@/api/knowledge'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const store = useUserStore()
const selectedFile = ref(null)
const fileList = ref([])
const documents = ref([])

const handleFileChange = (file, fileList) => {
  selectedFile.value = file.raw
  // 只保留一个文件
  if (fileList.length > 1) {
    fileList.value = [fileList[fileList.length - 1]]
  }
}

const handleFileRemove = () => {
  selectedFile.value = null
}

const uploadFile = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请选择文件')
    return
  }
  
  try {
    const response = await uploadFileDocumentApi(selectedFile.value, store.username)
    if (response.code === 200) {
      ElMessage.success('文件上传成功')
      resetForm()
      await loadDocuments()
    } else {
      ElMessage.error(response.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '上传失败')
  }
}

const resetForm = () => {
  selectedFile.value = null
  fileList.value = []
}

const loadDocuments = async () => {
  try {
    const response = await getFileDocumentsApi(store.username)
    if (response.code === 200) {
      documents.value = response.data
    }
  } catch (error) {
    ElMessage.error('获取文件列表失败')
  }
}

onMounted(async () => {
  await loadDocuments()
})
</script>

<style scoped>
.file-upload {
  padding: 20px;
}

.upload-actions {
  margin-top: 20px;
  text-align: center;
}

.document-list {
  margin-top: 30px;
}
</style>