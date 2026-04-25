<template>
  <el-container class="app-container">
    <el-header class="app-header" v-if="!isMobile">
      <div class="header-left">
        <el-icon :size="28" color="#409eff"><Hospital /></el-icon>
        <span class="title">护士智能排班及绩效薪资管理平台</span>
      </div>
      <div class="header-right">
        <el-dropdown>
          <span class="user-info">
            <el-icon><UserFilled /></el-icon>
            <span>管理员</span>
          </span>
        </el-dropdown>
      </div>
    </el-header>

    <el-container>
      <el-aside :width="isMobile ? '0' : '220px'" class="app-aside">
        <el-menu
          :default-active="activeMenu"
          router
          :collapse="false"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
          class="sidebar-menu"
        >
          <el-menu-item index="/dashboard">
            <el-icon><DataBoard /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/nurse">
            <el-icon><User /></el-icon>
            <span>护士管理</span>
          </el-menu-item>
          <el-menu-item index="/schedule">
            <el-icon><Calendar /></el-icon>
            <span>排班管理</span>
          </el-menu-item>
          <el-menu-item index="/attendance">
            <el-icon><Clock /></el-icon>
            <span>考勤管理</span>
          </el-menu-item>
          <el-menu-item index="/salary">
            <el-icon><Money /></el-icon>
            <span>薪资管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-main class="app-main">
        <el-tabs v-model="activeMenu" class="mobile-tabs" v-if="isMobile">
          <el-tab-pane label="仪表盘" name="/dashboard"></el-tab-pane>
          <el-tab-pane label="护士" name="/nurse"></el-tab-pane>
          <el-tab-pane label="排班" name="/schedule"></el-tab-pane>
          <el-tab-pane label="考勤" name="/attendance"></el-tab-pane>
          <el-tab-pane label="薪资" name="/salary"></el-tab-pane>
        </el-tabs>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const activeMenu = ref('/dashboard')
const isMobile = ref(false)

const checkMobile = () => {
  isMobile.value = window.innerWidth <= 768
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
})

watch(
  () => route.path,
  (path) => {
    activeMenu.value = path
  },
  { immediate: true }
)

watch(activeMenu, (val) => {
  if (isMobile.value) {
    router.push(val)
  }
})
</script>

<style scoped>
.app-container {
  height: 100vh;
}

.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 1px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  cursor: pointer;
}

.app-aside {
  background-color: #304156;
  border-right: none;
}

.sidebar-menu {
  border-right: none;
  height: 100%;
}

.app-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.mobile-tabs {
  margin-bottom: 16px;
}

@media (max-width: 768px) {
  .app-main {
    padding: 12px;
  }
}
</style>
