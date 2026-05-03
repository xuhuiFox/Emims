import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getUserInfo } from '../api/auth'
import { getToken, setToken, removeToken, getUsername } from '../utils'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const username = ref(getUsername() || '')
  const realName = ref('')
  const menus = ref([])
  const permissions = ref([])

  async function login(form) {
    const res = await loginApi(form)
    token.value = res.data.token
    username.value = res.data.username
    setToken(res.data.token)
    localStorage.setItem('username', res.data.username)
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    realName.value = res.data.realName
    menus.value = res.data.menus || []
    permissions.value = res.data.permissions || []
  }

  function logout() {
    token.value = ''
    username.value = ''
    realName.value = ''
    menus.value = []
    permissions.value = []
    removeToken()
    localStorage.removeItem('username')
  }

  return { token, username, realName, menus, permissions, login, fetchUserInfo, logout }
})
