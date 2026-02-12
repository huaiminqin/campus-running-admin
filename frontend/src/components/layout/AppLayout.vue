<template>
  <a-layout class="layout">
    <a-layout-sider :width="220" class="sider">
      <div class="logo">
        <span>🏃 校园跑管理</span>
      </div>
      <a-menu :selected-keys="[currentRoute]" @menu-item-click="handleMenuClick">
        <a-menu-item key="dashboard">
          <template #icon><icon-dashboard /></template>
          仪表盘
        </a-menu-item>
        <a-sub-menu key="org">
          <template #icon><icon-home /></template>
          <template #title>组织管理</template>
          <a-menu-item key="colleges">学院专业</a-menu-item>
          <a-menu-item key="semesters">学期管理</a-menu-item>
        </a-sub-menu>
        <a-sub-menu key="student">
          <template #icon><icon-user /></template>
          <template #title>学生管理</template>
          <a-menu-item key="users">学生列表</a-menu-item>
          <a-menu-item key="import">批量导入</a-menu-item>
        </a-sub-menu>
        <a-sub-menu key="running">
          <template #icon><icon-thunderbolt /></template>
          <template #title>跑步管理</template>
          <a-menu-item key="tasks">跑步任务</a-menu-item>
          <a-menu-item key="checkpoints">打卡点</a-menu-item>
          <a-menu-item key="records">跑步记录</a-menu-item>
          <a-menu-item key="anomaly">异常检测</a-menu-item>
        </a-sub-menu>
        <a-menu-item key="achievements">
          <template #icon><icon-trophy /></template>
          成绩统计
        </a-menu-item>
        <a-menu-item key="announcements">
          <template #icon><icon-notification /></template>
          公告管理
        </a-menu-item>
        <a-menu-item key="surveys">
          <template #icon><icon-file /></template>
          问卷调查
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="header">
        <div class="header-right">
          <span>{{ authStore.nickname || authStore.username }}</span>
          <a-button type="text" @click="handleLogout">退出登录</a-button>
        </div>
      </a-layout-header>
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { IconDashboard, IconUser, IconFile, IconHome, IconThunderbolt, IconTrophy, IconNotification } from '@arco-design/web-vue/es/icon'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const currentRoute = computed(() => route.path.split('/')[1] || 'dashboard')

function handleMenuClick(key: string) {
  router.push(`/${key}`)
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>


<style scoped>
.layout {
  height: 100vh;
}
.sider {
  background: #fff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
  color: #165DFF;
  border-bottom: 1px solid #e5e6eb;
}
.header {
  background: #fff;
  padding: 0 24px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.content {
  padding: 24px;
  overflow: auto;
}
</style>
