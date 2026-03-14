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
        <!-- 所有角色可见 -->
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          <span>首页概览</span>
        </el-menu-item>

        <!-- 农机管理：所有角色均可查看（写操作由后端控制） -->
        <el-menu-item index="/machine">
          <el-icon><SetUp /></el-icon>
          <span>农机管理</span>
        </el-menu-item>

        <!-- 预约管理：所有角色可见预约列表；调度看板仅调度员+管理员 -->
        <el-sub-menu index="reservation">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>预约管理</span>
          </template>
          <el-menu-item index="/reservation">预约列表</el-menu-item>
          <el-menu-item
            v-if="userStore.hasRole('ADMIN', 'DISPATCHER')"
            index="/reservation/board"
          >调度看板</el-menu-item>
        </el-sub-menu>

        <!-- 作业记录：所有角色 -->
        <el-menu-item index="/work-record">
          <el-icon><Document /></el-icon>
          <span>作业记录</span>
        </el-menu-item>

        <!-- 维护管理：管理员、农机管理员、机手 -->
        <el-sub-menu
          v-if="userStore.hasRole('ADMIN', 'ASSET_MANAGER', 'OPERATOR')"
          index="maintenance"
        >
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>维护管理</span>
          </template>
          <el-menu-item index="/maintenance/alerts">维护预警</el-menu-item>
          <el-menu-item
            v-if="userStore.hasRole('ADMIN', 'ASSET_MANAGER')"
            index="/maintenance/repairs"
          >维修记录</el-menu-item>
        </el-sub-menu>

        <!-- 配件库存：管理员、农机管理员 -->
        <el-menu-item
          v-if="userStore.hasRole('ADMIN', 'ASSET_MANAGER')"
          index="/parts"
        >
          <el-icon><Box /></el-icon>
          <span>配件库存</span>
        </el-menu-item>

        <!-- 消息中心：所有角色 -->
        <el-menu-item index="/message">
          <el-icon><Message /></el-icon>
          <span>消息中心</span>
          <el-badge
            v-if="unreadCount > 0"
            :value="unreadCount"
            class="menu-badge"
          />
        </el-menu-item>

        <!-- 用户管理：仅系统管理员 -->
        <el-menu-item
          v-if="userStore.isAdmin"
          index="/system/users"
        >
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>

        <el-menu-item
          v-if="userStore.hasRole('ADMIN', 'ASSET_MANAGER')"
          index="/system/dicts"
        >
          <el-icon><Collection /></el-icon>
          <span>字典管理</span>
        </el-menu-item>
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
import {
  Bell, UserFilled, ArrowDown, SwitchButton,
  House, SetUp, Calendar, Document, Tools, Box, Message, User, Collection
} from '@element-plus/icons-vue'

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
