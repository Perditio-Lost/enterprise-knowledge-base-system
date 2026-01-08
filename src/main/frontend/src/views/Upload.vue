<template>
  <div class="upload-container">
    <div class="upload-header">
      <div class="header-content">
        <h2>上传贡献</h2>
        <p class="desc">上传文件贡献知识</p>
      </div>
    </div>
    <div class="glass-card">
      <div class="meta-form">
        <div class="form-row">
          <div class="row-label">标题</div>
          <div class="row-content">
            <el-input v-model="form.title" placeholder="输入知识标题" clearable />
          </div>
        </div>

        <div class="form-row">
          <div class="row-label">标签</div>
          <div class="row-content">
            <div class="unified-input-style tag-box" @click="focusTagInput">
              <div class="tags-wrapper">
                <span v-for="(tag, index) in form.tags" :key="index" class="custom-tag">
                  {{ tag }}
                  <el-icon @click.stop="removeTag(index)"><Close /></el-icon>
                </span>
                <input
                    ref="tagInputRef"
                    v-model="tagInput"
                    type="text"
                    placeholder="回车添加标签"
                    @keydown.enter.prevent="addTag"
                    @keydown.backspace="handleTagBackspace"
                />
              </div>
            </div>
          </div>
        </div>

        <div class="form-row">
          <div class="row-label">关键字</div>
          <div class="row-content">
            <el-input v-model="form.keywords" placeholder="使用空格隔开" clearable />
          </div>
        </div>
      </div>

      <div class="upload-main">
        <el-upload
            ref="uploadRef"
            class="upload-area"
            drag
            action="#"
            multiple
            :auto-upload="false"
            :on-change="handleFileChange"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">将文件拖到此处，或 <em>点击上传</em></div>
          <div class="el-upload__tip">支持的格式：TXT、PDF、DOC、DOCX、XLS、XLSX、PPT、PPTX、HTML、HTM、XML、MD 等</div>
        </el-upload>

        <div v-if="fileList.length > 0" class="progress-list">
          <div v-for="file in fileList" :key="file.uid" class="progress-item">
            <div class="file-meta">
              <span class="file-name">{{ file.name }}</span>
              <span class="file-status">{{ file.percentage === 100 ? '已就绪' : '等待上传' }}</span>
            </div>
            <el-progress :percentage="file.percentage || 0" :stroke-width="3" :show-text="false" color="#2563EB" />
          </div>
        </div>
      </div>

      <div class="footer-actions">
        <el-button class="cancel-btn" @click="handleCancel">取消上传</el-button>
        <el-button class="upload-btn" @click="submitUpload">开始上传</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import {Close, Refresh, UploadFilled} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { uploadFile } from '@/api/file'
import { useUserStore } from '@/store/user'

const form = reactive({ title: '', tags: [] as string[], keywords: '' })
const tagInput = ref('')
const tagInputRef = ref<HTMLInputElement | null>(null)
const fileList = ref<any[]>([])
const uploadRef = ref<any>(null)

const userStore = useUserStore()

const addTag = () => {
  const val = tagInput.value.trim()
  if (val && !form.tags.includes(val)) {
    form.tags.push(val)
    tagInput.value = ''
  }
}
const removeTag = (index: number) => form.tags.splice(index, 1)
const handleTagBackspace = () => {
  if (!tagInput.value && form.tags.length > 0) removeTag(form.tags.length - 1)
}
const focusTagInput = () => tagInputRef.value?.focus()
const handleFileChange = (file: any, currentFileList: any[]) => fileList.value = currentFileList

const submitUpload = async () => {
  console.log('新的上传函数被调用');
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  
  // 检查用户是否已登录
  if (!userStore.token) {
    ElMessage.error('请先登录后再上传文件');
    return;
  }
  
  // 将标签数组转换为字符串
  const tagsString = form.tags.join(',')
  
  // 为本次上传生成唯一的batchId
  let batchId = null;
  
  // 遍历文件列表，逐个上传（所有文件使用相同的title/tags/keywords和batchId）
  for (const file of fileList.value) {
    console.log('正在处理文件:', file.name);
    try {
      // 更新文件上传进度
      file.percentage = 0
      
      const username = userStore.username;
      console.log('使用用户名:', username);
      
      // 所有文件使用相同的标题、标签、关键字和batchId
      // 第一个文件上传后会返回batchId，后续文件使用相同的batchId
      // 后端审核时会根据相同的num将多个文件关联到同一个知识库
      const response = await uploadFile(file.raw, form.title, tagsString, form.keywords, batchId);
      console.log('API响应:', response);
      
      if (response.code === 200) {
        file.percentage = 100
        // 如果是第一个文件，保存返回的batchId供后续文件使用
        if (!batchId && response.data.batchId) {
          batchId = response.data.batchId;
          console.log('获取到batchId:', batchId);
        }
        ElMessage.success(`${file.name} 上传成功`)
        // 触发 Dashboard 刷新事件
        window.dispatchEvent(new CustomEvent('dashboard-refresh'))
      } else {
        file.percentage = -1 // 标记为失败
        const errorMsg = response.message || '未知错误'
        ElMessage.error(`${file.name} 上传失败: ${errorMsg}`)
      }
    } catch (error: any) {
      console.error('上传错误:', error)
      file.percentage = -1 // 标记为失败
      
      // 防止XSS，对文件名进行基本处理
      const sanitizedName = file.name ? file.name.replace(/[<>'"&]/g, (match) => {
        const escapeMap = {'<': '&lt;', '>': '&gt;', "'": '&#x27;', '"': '&quot;', '&': '&amp;'};
        return escapeMap[match];
      }) : '未知文件';
      
      let errorMessage = `${sanitizedName} 上传失败`;
      
      // 检查错误类型并提供更具体的错误信息
      if (error.response) {
        // 服务器响应错误
        const status = error.response.status;
        const errorMsg = error.response.data?.message || error.response.statusText;
        
        if (status === 413) { // Payload Too Large
          errorMessage += ': 文件大小超过50MB限制';
        } else if (status === 401) { // Unauthorized
          errorMessage += ': 未授权访问，请重新登录';
          // 可能需要跳转到登录页面
        } else if (status === 500) { // Internal Server Error
          // 显示更具体的服务器错误信息
          const serverErrorMsg = error.response.data?.message || '服务器内部错误';
          errorMessage += `: ${serverErrorMsg}`;
        } else {
          errorMessage += `: ${status} ${errorMsg}`;
        }
      } else if (error.request) {
        // 请求发送但没有响应
        errorMessage += ': 网络连接错误，请检查网络连接';
      } else {
        // 其他错误
        errorMessage += `: ${error.message || '未知错误'}`;
      }
      
      ElMessage.error(errorMessage);
    }
  }
  
  // 检查是否有上传失败的文件
  const failedFiles = fileList.value.filter(file => file.percentage === -1);
  if (failedFiles.length > 0) {
    console.log(`${failedFiles.length} 个文件上传失败`);
  } else {
    console.log('所有文件上传完成');
    // 上传完成后自动清空文件列表
    if (uploadRef.value) {
      uploadRef.value.clearFiles()
    }
    fileList.value = []
    // 清空表单
    form.title = ''
    form.tags = []
    form.keywords = ''
  }
}

const handleCancel = () => {
  // 清空逻辑
  form.title = ''
  form.tags = []
  form.keywords = ''
  fileList.value = []
  // 清空el-upload组件内部的文件列表
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
  console.log('已取消并清空表单')
}
</script>

<style scoped>
/* 1. 变量统一定义 */
.upload-container {
  --input-height: 42px;
  --input-bg: var(--glass-bg);
  --input-border: color-mix(in srgb, var(--text-sub), transparent 70%);

  margin: 0 auto;
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow-y: auto;
  padding: 5px;
}

html.dark .upload-container {
  --input-bg: rgba(255, 255, 255, 0.05);
  --input-border: rgba(255, 255, 255, 0.1);
}

/* 2. 字体强制应用 */
.glass-card:deep(input),
.glass-card:deep(.el-input__inner),
.tag-box input,
.row-label,
.upload-btn {
  font-family: 'LXGW WenKai', sans-serif !important;
}

.glass-card:deep(input)::placeholder,
.tag-box input::placeholder {
  font-family: 'LXGW WenKai', sans-serif !important;
  color: var(--text-sub);
}
.tag-box input::placeholder{
  transform: translateX(-2px);
}

/* 3. 输入框高度与背景绝对统一 */
:deep(.el-input__wrapper),
.unified-input-style {
  height: var(--input-height) !important;
  background-color: var(--input-bg) !important;
  border: 1px solid var(--input-border) !important;
  box-shadow: none !important;
  border-radius: 8px !important;
  box-sizing: border-box !important;
  transition: all 0.2s ease;
}

.glass-card:deep(.el-input__wrapper.is-focus),
.unified-input-style:focus-within {
  border-color: var(--primary) !important;
  border-width: 1.5px !important;
}

/* 4. 标签输入框特定布局 */
.tag-box {
  display: flex;
  align-items: center;
  padding: 0 12px;
  cursor: text;
  overflow: hidden;
}

.tags-wrapper {
  display: flex;
  flex-wrap: nowrap; /* 保持单行，若需多行高度自动可改为 wrap 但高度需设为 min-height */
  align-items: center;
  gap: 6px;
  width: 100%;
  overflow-x: auto; /* 标签过多时支持横向滚动 */
}

/* 隐藏滚动条 */
.tags-wrapper::-webkit-scrollbar { display: none; }

.custom-tag {
  background: var(--primary);
  color: #fff;
  padding: 0 8px;
  height: 26px;
  line-height: 26px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  flex-shrink: 0;
}

.tag-box input {
  border: none;
  outline: none;
  background: transparent;
  color: var(--text-main);
  font-size: 14px;
  min-width: 100px;
  flex: 1;
  height: 100%;
}

/* 5. 基础布局 */
.meta-form { display: flex; flex-direction: column; gap: 20px; }
.form-row { display: flex; align-items: center; gap: 24px; }
.row-label { width: 60px; font-size: 15px; font-weight: 600; color: var(--text-main); text-align: right; }
.row-content { flex: 1; margin-right: 2rem;}

/* 6. 上传区 */
.glass-card:deep(.el-upload-dragger) {
  background: transparent;
  border: 2px dashed var(--input-border);
  border-radius: 12px;
  font-family: 'LXGW WenKai', sans-serif !important;
  margin: 40px;
}

/* 进度列表容器：增加间距，防止紧贴上传区 */
.progress-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 16px;
  /* 如果文件很多，允许局部滚动，不撑开整个页面 */
  max-height: 300px;
  overflow-y: auto;
  padding-right: 4px; /* 为滚动条留出空间 */
}

/* 自定义滚动条样式，保持简洁 */
.progress-list::-webkit-scrollbar {
  width: 4px;
}
.progress-list::-webkit-scrollbar-thumb {
  background: var(--glass-border);
  border-radius: 10px;
}

/* 进度条卡片：与输入框风格统一 */
.progress-item {
  border-radius: 10px;
  padding: 14px 16px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

/* 文件信息布局 */
.file-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px; /* 为进度条留出空间 */
}

/* 文件名：强制应用文楷，增强易读性 */
.file-name {
  font-family: 'LXGW WenKai', sans-serif;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-main);
  /* 防止文件名过长撑破布局 */
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 70%;
}

/* 状态文字：稍微淡化 */
.file-status {
  font-family: 'LXGW WenKai', sans-serif;
  font-size: 12px;
  color: var(--text-sub);
  letter-spacing: 1px;
}

/* 进度条动画微调 */
.glass-card:deep(.el-progress-bar__outer) {
  background-color: rgba(0, 0, 0, 0.05) !important;
  overflow: hidden;
}

html.dark .glass-card:deep(.el-progress-bar__outer) {
  background-color: rgba(255, 255, 255, 0.1) !important;
}

/* 进度条本身的圆角，配合整体的沉稳感 */
.glass-card:deep(.el-progress-bar__inner) {
  transition: width 0.3s ease-in-out;
  border-radius: 2px;
}

.footer-actions {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 开始上传按钮样式与 Hover */
.upload-btn {
  background-color: var(--primary) !important;
  color: #fff !important;
  border: none !important;
  padding: 0 54px !important;
  height: 46px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  font-family: 'LXGW WenKai', sans-serif !important;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
}

/* 取消上传按钮样式 */
.cancel-btn {
  background: transparent !important;
  border: 1px solid var(--input-border) !important;
  color: var(--text-sub) !important;
  padding: 0 54px !important;
  height: 46px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  font-family: 'LXGW WenKai', sans-serif !important;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.upload-btn:hover {
  opacity: 0.95;
  transform: translateY(-2px); /* 向上轻微浮动 */
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.4); /* 阴影加深 */
}

.upload-btn:active {
  transform: translateY(0); /* 点击时下沉 */
}

.cancel-btn:hover {
  background: rgba(255, 255, 255, 0.05) !important;
  color: var(--text-main) !important;
  border-color: var(--text-sub) !important;
}

/* 适配暗色模式下的取消按钮 */
html.dark .cancel-btn:hover {
  background: rgba(255, 255, 255, 0.05) !important;
}

.upload-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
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
  padding: 40px;
  flex: 1;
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


/* 响应式调整 */
@media (max-width: 768px) {
  .footer-placeholder { display: none; }
  .footer-actions {
    flex-direction: column-reverse;
    gap: 16px;
  }
  .upload-btn { width: 50% !important; margin: 0 auto;}
  .cancel-btn { width: 50% !important; margin: 0 auto;}
  .upload-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}

.glass-card:deep(.el-upload-list) { display: none; }
</style>