<template>
  <div class="account-manage-wrapper">
    <!-- 头部 -->
    <div class="manage-header">
      <div class="header-content">
        <h2>账户管理</h2>
        <p class="desc">管理系统所有用户账户</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="fetchAllAccounts" :loading="loading">
        刷新列表
      </el-button>
    </div>

    <!-- Root 用户表格 -->
    <div class="table-card glass-card" v-if="rootAccount">
      <div class="table-title">
        <h3>Root 管理员</h3>
      </div>
      <el-table
        :data="[rootAccount]"
        :header-cell-style="{
          background: 'transparent',
          color: 'var(--text-main)',
          fontWeight: '600',
          fontSize: '14px',
          borderBottom: '1px solid var(--glass-border)'
        }"
        style="width: 100%"
      >
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column label="邮箱" min-width="180">
          <template #default="{ row }">
            {{ getEmail(row) }}
          </template>
        </el-table-column>
        <el-table-column label="姓名" width="120">
          <template #default="{ row }">
            {{ getFullName(row) }}
          </template>
        </el-table-column>
        <el-table-column label="生日" width="120">
          <template #default="{ row }">
            {{ getBirthday(row) }}
          </template>
        </el-table-column>
        <el-table-column label="角色" width="120" prop="role" align="center">
          <template #default>
            <el-tag type="danger" effect="dark">ROOT</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center">
          <template #default>
            <span class="no-action">不可操作</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Manager 用户表格 -->
    <div class="table-card glass-card">
      <div class="table-title">
        <h3>管理员用户 ({{ managerAccounts.length }})</h3>
      </div>
      <el-table
        :data="managerAccounts"
        v-loading="loading"
        :header-cell-style="{
          background: 'transparent',
          color: 'var(--text-main)',
          fontWeight: '600',
          fontSize: '14px',
          borderBottom: '1px solid var(--glass-border)'
        }"
        style="width: 100%"
        :empty-text="loading ? '加载中...' : '暂无管理员用户'"
      >
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column label="邮箱" min-width="180">
          <template #default="{ row }">
            {{ getEmail(row) }}
          </template>
        </el-table-column>
        <el-table-column label="姓名" width="120">
          <template #default="{ row }">
            {{ getFullName(row) }}
          </template>
        </el-table-column>
        <el-table-column label="生日" width="120">
          <template #default="{ row }">
            {{ getBirthday(row) }}
          </template>
        </el-table-column>
        <el-table-column label="角色" width="120" prop="role" align="center">
          <template #default>
            <el-tag type="warning" effect="dark">MANAGER</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center">
          <template #default="{ row }">
            <el-button
              size="small"
              type="info"
              :icon="ArrowDown"
              @click="handleDemote(row)"
              :disabled="!isRoot"
              link
            >
              降权
            </el-button>
            <el-button
              size="small"
              type="danger"
              :icon="Delete"
              @click="handleDelete(row)"
              :disabled="!isRoot"
              link
            >
              注销
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- User 用户表格 -->
    <div class="table-card glass-card">
      <div class="table-title">
        <h3>普通用户 ({{ userAccounts.length }})</h3>
      </div>
      <el-table
        :data="userAccounts"
        v-loading="loading"
        :header-cell-style="{
          background: 'transparent',
          color: 'var(--text-main)',
          fontWeight: '600',
          fontSize: '14px',
          borderBottom: '1px solid var(--glass-border)'
        }"
        style="width: 100%"
        :empty-text="loading ? '加载中...' : '暂无普通用户'"
      >
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column label="邮箱" min-width="180">
          <template #default="{ row }">
            {{ getEmail(row) }}
          </template>
        </el-table-column>
        <el-table-column label="姓名" width="120">
          <template #default="{ row }">
            {{ getFullName(row) }}
          </template>
        </el-table-column>
        <el-table-column label="生日" width="120">
          <template #default="{ row }">
            {{ getBirthday(row) }}
          </template>
        </el-table-column>
        <el-table-column label="角色" width="120" prop="role" align="center">
          <template #default>
            <el-tag type="primary" effect="dark">USER</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center">
          <template #default="{ row }">
            <el-button
              size="small"
              type="success"
              :icon="ArrowUp"
              @click="handlePromote(row)"
              :disabled="!isRoot"
              link
            >
              提权
            </el-button>
            <el-button
              size="small"
              type="danger"
              :icon="Delete"
              @click="handleDelete(row)"
              :disabled="!isRoot"
              link
            >
              注销
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, ArrowUp, ArrowDown, Delete } from '@element-plus/icons-vue'
import { getAllAccountsApi, promoteUserApi, demoteUserApi, deleteAccountApi } from '@/api/account'

// ==================== 响应式数据 ====================
const allAccounts = ref([])
const loading = ref(false)
const currentUserRole = ref('')

// ==================== 计算属性 ====================
const isRoot = computed(() => currentUserRole.value === 'root')

// Root 账户
const rootAccount = computed(() => {
  return allAccounts.value.find(account => {
    const accountRole = normalizeRole(account.role)
    return accountRole === 'root'
  })
})

// Manager 账户列表
const managerAccounts = computed(() => {
  return allAccounts.value.filter(account => {
    const accountRole = normalizeRole(account.role)
    return accountRole === 'manager'
  })
})

// User 账户列表
const userAccounts = computed(() => {
  return allAccounts.value.filter(account => {
    const accountRole = normalizeRole(account.role)
    return accountRole === 'user'
  })
})

// ==================== 工具函数 ====================
/**
 * 标准化角色字段（兼容字符串和枚举对象）
 */
const normalizeRole = (role) => {
  if (typeof role === 'string') {
    return role.toLowerCase()
  }
  if (role && typeof role === 'object' && role.name) {
    return role.name.toLowerCase()
  }
  return ''
}

/**
 * 获取邮箱
 */
const getEmail = (account) => {
  return account.email || '-'
}

/**
 * 获取姓名
 */
const getFullName = (account) => {
  return account.fullName || '-'
}

/**
 * 获取生日
 */
const getBirthday = (account) => {
  return account.birthday || '-'
}

/**
 * 获取当前用户角色
 */
const getCurrentUserRole = () => {
  const role = localStorage.getItem('role')
  currentUserRole.value = role || ''
  return role
}

// ==================== API 调用 ====================
/**
 * 获取所有账户
 */
const fetchAllAccounts = async () => {
  loading.value = true
  try {
    // 检查权限
    const role = getCurrentUserRole()
    if (role !== 'root') {
      ElMessage.warning('只有 Root 用户可以访问账户管理')
      return
    }

    const response = await getAllAccountsApi()
    // response 是 Result对象，需要取 data 字段
    const data = response.data || []
    allAccounts.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('获取账户列表失败:', error)
    ElMessage.error(error.message || '获取账户列表失败')
    allAccounts.value = [] // 错误时设置为空数组
  } finally {
    loading.value = false
  }
}

/**
 * 提权操作：user → manager
 */
const handlePromote = async (account) => {
  if (!isRoot.value) {
    ElMessage.error('只有 Root 用户可以执行提权操作')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要将用户 "${account.username}" 提权为管理员吗？`,
      '提权确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    await promoteUserApi(account.username)
    ElMessage.success('提权成功')
    await fetchAllAccounts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提权操作失败:', error)
      ElMessage.error(error.message || '提权操作失败')
    }
  }
}

/**
 * 降权操作：manager → user
 */
const handleDemote = async (account) => {
  if (!isRoot.value) {
    ElMessage.error('只有 Root 用户可以执行降权操作')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要将管理员 "${account.username}" 降权为普通用户吗？`,
      '降权确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    await demoteUserApi(account.username)
    ElMessage.success('降权成功')
    await fetchAllAccounts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('降权操作失败:', error)
      ElMessage.error(error.message || '降权操作失败')
    }
  }
}

/**
 * 注销账户
 */
const handleDelete = async (account) => {
  if (!isRoot.value) {
    ElMessage.error('只有 Root 用户可以执行注销操作')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要注销用户 "${account.username}" 吗？此操作不可恢复！`,
      '注销确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error',
      }
    )

    await deleteAccountApi(account.username)
    ElMessage.success('注销成功')
    await fetchAllAccounts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('注销操作失败:', error)
      ElMessage.error(error.message || '注销操作失败')
    }
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchAllAccounts()
})
</script>

<style scoped>
.account-manage-wrapper {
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

/* 暗色模式下恢复默认边框 */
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

/* 链接按钮样式 */
.table-card :deep(.el-button.is-link) {
  padding: 4px 8px;
  font-family: 'LXGW WenKai', sans-serif;
}

.table-card :deep(.el-button.is-link:disabled) {
  color: var(--text-sub);
  opacity: 0.5;
  cursor: not-allowed;
}

/* 不可操作文字 */
.no-action {
  color: var(--text-sub);
  font-size: 13px;
  font-family: 'LXGW WenKai', sans-serif;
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
