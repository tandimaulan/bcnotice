import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import {
  getProfile,
  login as loginRequest,
  logout as logoutRequest,
  refreshSession,
} from '../api/auth'
import { configureAuth } from '../api/http'

const STORAGE_KEY = 'bc-notice-session'

function readSession() {
  try {
    return JSON.parse(sessionStorage.getItem(STORAGE_KEY) ?? 'null')
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const saved = readSession()
  const accessToken = ref(saved?.accessToken ?? '')
  const refreshToken = ref(saved?.refreshToken ?? '')
  const user = ref(saved?.user ?? null)
  const status = ref(saved?.accessToken ? 'loading' : 'anonymous')
  const authenticated = computed(() => status.value === 'authenticated')

  function persist() {
    if (!accessToken.value) {
      sessionStorage.removeItem(STORAGE_KEY)
      return
    }
    sessionStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({
        accessToken: accessToken.value,
        refreshToken: refreshToken.value,
        user: user.value,
      }),
    )
  }

  function applySession(response) {
    accessToken.value = response.accessToken
    refreshToken.value = response.refreshToken
    user.value = {
      id: response.userId,
      username: response.username,
      fullName: response.fullName,
      email: response.email,
    }
    status.value = 'authenticated'
    persist()
  }

  function clear() {
    accessToken.value = ''
    refreshToken.value = ''
    user.value = null
    status.value = 'anonymous'
    persist()
  }

  async function refresh() {
    if (!refreshToken.value) return false
    try {
      applySession(await refreshSession(refreshToken.value))
      return true
    } catch {
      clear()
      return false
    }
  }

  configureAuth({
    getAccessToken: () => accessToken.value,
    refresh,
    clear,
  })

  async function bootstrap() {
    if (!accessToken.value) {
      status.value = 'anonymous'
      return
    }
    try {
      user.value = await getProfile()
      status.value = 'authenticated'
      persist()
    } catch {
      clear()
    }
  }

  async function login(credentials) {
    applySession(await loginRequest(credentials))
    user.value = await getProfile()
    persist()
  }

  async function logout() {
    try {
      await logoutRequest()
    } finally {
      clear()
    }
  }

  function setUser(profile) {
    user.value = profile
    persist()
  }

  return {
    accessToken,
    user,
    status,
    authenticated,
    bootstrap,
    login,
    logout,
    refresh,
    clear,
    setUser,
  }
})
