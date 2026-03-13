import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getUserInfo as getUserInfoApi } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(null)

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
    return res.data
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    removeToken()
  }

  async function fetchUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = { ...userInfo.value, ...res.data }
    return res.data
  }

  return {
    token,
    userInfo,
    login,
    logout,
    fetchUserInfo
  }
})
