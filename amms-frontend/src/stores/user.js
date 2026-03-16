import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo as getUserInfoApi } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { getUnreadCount } from '@/api/message'
import { getMyMenus } from '@/api/resource'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const unreadCount = ref(0)
  const menus = ref(JSON.parse(localStorage.getItem('menus') || '[]'))

  async function refreshUnreadCount() {
    if (!token.value) {
      unreadCount.value = 0
      return
    }
    try {
      const res = await getUnreadCount()
      unreadCount.value = res.data || 0
    } catch {}
  }

  // 当前角色编码
  const roleCode = computed(() => userInfo.value?.roleCode || '')

  // 角色判断辅助方法
  const isAdmin        = computed(() => roleCode.value === 'ADMIN')
  const isAssetManager = computed(() => roleCode.value === 'ASSET_MANAGER')
  const isDispatcher   = computed(() => roleCode.value === 'DISPATCHER')
  const isOperator     = computed(() => roleCode.value === 'OPERATOR')
  const isViewer       = computed(() => roleCode.value === 'VIEWER')

  /** 判断是否拥有指定角色之一 */
  function hasRole(...roles) {
    if (roleCode.value === 'ADMIN') {
      return true
    }
    return roles.includes(roleCode.value)
  }

  async function fetchMenus() {
    try {
      const res = await getMyMenus()
      menus.value = res.data || []
      localStorage.setItem('menus', JSON.stringify(menus.value))
    } catch {
      menus.value = []
    }
  }

  async function login(loginData) {
    const res = await loginApi(loginData)
    token.value = res.data.token
    setToken(res.data.token)
    userInfo.value = {
      userId: res.data.userId,
      username: res.data.username,
      realName: res.data.realName,
      roleCode: res.data.roleCode
    }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    try {
      await Promise.all([fetchUserInfo(), fetchMenus()])
    } catch {}
    return res.data
  }

  function logout() {
    token.value = ''
    unreadCount.value = 0
    userInfo.value = null
    menus.value = []
    removeToken()
    localStorage.removeItem('userInfo')
    localStorage.removeItem('menus')
  }

  async function fetchUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = { ...userInfo.value, ...res.data }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return res.data
  }

  return {
    token,
    userInfo,
    unreadCount,
    menus,
    roleCode,
    isAdmin,
    isAssetManager,
    isDispatcher,
    isOperator,
    isViewer,
    hasRole,
    login,
    logout,
    fetchUserInfo,
    fetchMenus,
    refreshUnreadCount
  }
})


