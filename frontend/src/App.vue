<template>
  <el-container class="layout-container">
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <el-icon><Calendar /></el-icon>
          <span>招聘面试排期系统</span>
        </div>
        <div class="user-info">
          <el-avatar icon="User" />
          <span>管理员</span>
        </div>
      </div>
    </el-header>
    <el-container>
      <el-aside width="220px" class="aside">
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>统计看板</span>
          </el-menu-item>
          <el-menu-item index="/candidates">
            <el-icon><User /></el-icon>
            <span>候选人管理</span>
          </el-menu-item>
          <el-menu-item index="/interviewers">
            <el-icon><UserFilled /></el-icon>
            <span>面试官管理</span>
          </el-menu-item>
          <el-menu-item index="/meeting-rooms">
            <el-icon><OfficeBuilding /></el-icon>
            <span>会议室管理</span>
          </el-menu-item>
          <el-menu-item index="/positions">
            <el-icon><Briefcase /></el-icon>
            <span>岗位管理</span>
          </el-menu-item>
          <el-menu-item index="/schedules">
            <el-icon><Calendar /></el-icon>
            <span>面试排期管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.header {
  background: #fff;
  padding: 0;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}
.logo .el-icon {
  color: #409EFF;
  font-size: 24px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #606266;
}
.aside {
  background: #304156;
}
.main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
