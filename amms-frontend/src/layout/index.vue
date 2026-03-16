<template>
  <el-container class="layout-container">
    <!-- 左侧菜单 -->
    <el-aside width="220px" class="layout-aside">
      <div class="logo">
        <el-icon size="24" color="#fff"><SetUp /></el-icon>
        <span>农机管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        class="side-menu"
      >
        <template v-for="menu in userStore.menus" :key="menu.id">
          <!-- 有子菜单 -->
          <el-sub-menu
            v-if="menu.children && menu.children.length > 0"
            :index="`sub-${menu.id}`"
          >
            <template #title>
              <el-icon v-if="menu.icon"><component :is="Icons[menu.icon]" /></el-icon>
              <span>{{ menu.name }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="child.path"
            >
              <el-icon v-if="child.icon"><component :is="Icons[child.icon]" /></el-icon>
              <span>{{ child.name }}</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- 叶子菜单 -->
          <el-menu-item v-else :index="menu.path">
            <el-icon v-if="menu.icon"><component :is="Icons[menu.icon]" /></el-icon>
            <span>{{ menu.name }}</span>
            <el-badge
              v-if="menu.path === '/message' && unreadCount > 0"
              :value="unreadCount"
              class="menu-badge"
            />
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 右侧内容 -->
    <el-container>
      <!-- 顶部 Header -->
      <el-header class="layout-header">
        <div class="header-left">
          <span class="page-title">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <!-- 消息图标 -->
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="msg-badge">
            <el-button
              circle
              :icon="Bell"
              size="small"
              @click="$router.push('/message')"
            />
          </el-badge>

          <!-- 用户信息 -->
          <el-dropdown @command="handleCommand" class="user-dropdown">
            <div class="user-info">
              <el-upload
                :http-request="handleAvatarUpload"
                :show-file-list="false"
                accept="image/*"
                style="display:inline-flex"
                @click.stop
              >
                <el-image
                  v-if="userStore.userInfo?.avatar"
                  :src="userStore.userInfo.avatar"
                  fit="cover"
                  style="width:32px;height:32px;border-radius:50%;cursor:pointer;vertical-align:middle"
                />
                <el-avatar
                  v-else
                  :size="32"
                  :icon="UserFilled"
                  style="cursor:pointer"
                />
              </el-upload>
              <span class="username">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { uploadAvatar } from '@/api/auth'
import { ElMessageBox, ElMessage } from 'element-plus'
import * as Icons from '@element-plus/icons-vue'
import { Bell, UserFilled, ArrowDown, SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const unreadCount = computed(() => userStore.unreadCount)
let unreadTimer = null

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '')

async function handleAvatarUpload({ file }) {
  try {
    const res = await uploadAvatar(file)
    userStore.userInfo = { ...userStore.userInfo, avatar: res.data }
    localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    ElMessage.success('头像更新成功')
  } catch {
    ElMessage.error('头像上传失败')
  }
}

function clearUnreadTimer() {
  if (unreadTimer) {
    clearInterval(unreadTimer)
    unreadTimer = null
  }
}

function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning'
    }).then(() => {
      clearUnreadTimer()
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}

onMounted(() => {
  // 页面刷新时若 menus 为空则重新拉取
  if (userStore.menus.length === 0) {
    userStore.fetchMenus()
  }
  userStore.refreshUnreadCount()
  unreadTimer = setInterval(() => userStore.refreshUnreadCount(), 60000)
})

onUnmounted(() => {
  clearUnreadTimer()
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background-color: #304156;
  overflow: hidden;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 20px;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  background-color: #263445;
}

.side-menu {
  border-right: none;
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.menu-badge {
  position: absolute;
  right: 10px;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  border-bottom: 1px solid #e8ecef;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
}

.header-left {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.msg-badge {
  cursor: pointer;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
}

.username {
  font-size: 14px;
}

.layout-main {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}
</style>
