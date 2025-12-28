<template>
  <el-config-provider :locale="zhCn">
    <div class="app-container">
      <el-container>
        <el-header class="app-header" v-if="$route.path !== '/login'">
          <h2>企业文件管理系统</h2>
          <el-menu
            :default-active="$route.path"
            mode="horizontal"
            router
            class="header-menu"
          >
            <el-menu-item index="/dashboard">仪表板</el-menu-item>
            <el-menu-item index="/file-upload">文件上传</el-menu-item>
          </el-menu>
        </el-header>
        <el-main class="app-main">
          <router-view />
        </el-main>
      </el-container>
    </div>
  </el-config-provider>
</template>

<script setup>
import { ElConfigProvider, ElContainer, ElHeader, ElMain, ElMenu, ElMenuItem } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
</script>

<style>
.app-container {
  min-height: 100vh;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px !important;
}

.header-menu {
  border-bottom: none;
}

.app-main {
  padding-top: 20px;
}
</style>