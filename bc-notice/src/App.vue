<script setup>
import { computed, onMounted, ref } from 'vue'
import NoticeWorkspace from './components/NoticeWorkspace.vue'
import LoginView from './components/auth/LoginView.vue'
import ForgotPasswordView from './components/auth/ForgotPasswordView.vue'
import ResetPasswordView from './components/auth/ResetPasswordView.vue'
import ProfileModal from './components/auth/ProfileModal.vue'
import ChangePasswordModal from './components/auth/ChangePasswordModal.vue'
import { availableLanguages } from './data/languages'
import { useUiI18n } from './composables/useUiI18n'
import { useAuthStore } from './stores/auth'

const { t, locale, setLocale } = useUiI18n()
const auth = useAuthStore()

const module = ref('shipping')
const menuOpen = ref(false)
const languageOpen = ref(false)
const userOpen = ref(false)
const toast = ref('')
const authView = ref('login')
const resetToken = ref(
  new URLSearchParams(window.location.search).get('token') ?? '',
)
const profileOpen = ref(false)
const passwordOpen = ref(false)
const displayName = computed(
  () => auth.user?.fullName || auth.user?.username || '',
)
const initials = computed(() =>
  displayName.value
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0])
    .join('')
    .toUpperCase(),
)
const language = computed(
  () =>
    availableLanguages.find((item) => item.value === locale.value) ??
    availableLanguages[0],
)
function selectModule(value) {
  module.value = value
  menuOpen.value = false
}
function selectLanguage(value) {
  setLocale(value.value)
  languageOpen.value = false
  notify(t('app.languageChanged', { language: value.label }))
}
function closeMenus() {
  menuOpen.value = false
  languageOpen.value = false
  userOpen.value = false
}
function notify(message) {
  toast.value = message
  setTimeout(() => {
    toast.value = ''
  }, 2600)
}
async function handleLogin(credentials, setError, done) {
  try {
    await auth.login(credentials)
  } catch (error) {
    setError(error.message)
  } finally {
    done()
  }
}
async function handleLogout() {
  userOpen.value = false
  await auth.logout()
  notify(t('auth.signedOut'))
}
function showProfile() {
  userOpen.value = false
  profileOpen.value = true
}
function profileSaved(profile) {
  auth.setUser(profile)
  profileOpen.value = false
  notify(t('profile.saved'))
}
function openPassword() {
  profileOpen.value = false
  passwordOpen.value = true
}
async function passwordChanged() {
  passwordOpen.value = false
  auth.clear()
  notify(t('profile.passwordChanged'))
}
function showReset(token = '') {
  resetToken.value = token
  authView.value = 'reset'
}
function resetComplete() {
  authView.value = 'login'
  resetToken.value = ''
  window.history.replaceState({}, '', window.location.pathname)
  notify(t('auth.resetComplete'))
}
onMounted(async () => {
  if (resetToken.value) authView.value = 'reset'
  await auth.bootstrap()
})
</script>
<template>
  <div
    v-if="auth.status === 'loading'"
    class="auth-loading"
  >
    <img
      src="/ky-logo.png"
      alt=""
    /><span>{{ t('auth.loadingSession') }}</span>
  </div>
  <ForgotPasswordView
    v-else-if="!auth.authenticated && authView === 'forgot'"
    @back="authView = 'login'"
    @reset="showReset"
  />
  <ResetPasswordView
    v-else-if="!auth.authenticated && authView === 'reset'"
    :token="resetToken"
    @back="authView = 'login'"
    @complete="resetComplete"
  />
  <LoginView
    v-else-if="!auth.authenticated"
    @login="handleLogin"
    @forgot="authView = 'forgot'"
  />
  <div
    v-else
    class="app-shell"
    @click.self="closeMenus"
  >
    <header class="global-header">
      <div class="brand compact-brand">
        <div class="brand-mark">
          <img
            src="/ky-logo.png"
            alt="KYI Logo"
            style="width: 32px; height: 32px; display: block"
          />
        </div>
        <div>
          <strong>BC <span>NOTICE</span></strong
          ><small>{{ t('app.systemName') }}</small>
        </div>
      </div>
      <div class="header-divider"></div>
      <div class="module-switch">
        <button
          class="module-button"
          @click="menuOpen = !menuOpen"
        >
          <span class="module-icon">{{
            module === 'shipping' ? '↗' : '↙'
          }}</span>
          <div>
            <small>{{ t('common.activeModule') }}</small
            ><b>{{
              module === 'shipping'
                ? t('common.shippingNotice')
                : t('common.arrivalNotice')
            }}</b>
          </div>
          <i>⌄</i>
        </button>
        <div
          v-if="menuOpen"
          class="module-menu"
        >
          <small>{{ t('common.selectModule') }}</small
          ><button
            :class="{ active: module === 'shipping' }"
            @click="selectModule('shipping')"
          >
            <b>↗</b
            ><span
              >{{ t('common.shippingNotice')
              }}<em>{{ t('common.outgoingNotification') }}</em></span
            ><i>✓</i></button
          ><button
            :class="{ active: module === 'arrival' }"
            @click="selectModule('arrival')"
          >
            <b>↙</b
            ><span
              >{{ t('common.arrivalNotice')
              }}<em>{{ t('common.incomingNotification') }}</em></span
            ><i>✓</i>
          </button>
        </div>
      </div>

      <div class="header-actions">
        <button
          class="head-icon"
          @click="notify(t('app.noNotifications'))"
        >
          ♢<i></i>
        </button>
        <div class="language-switch">
          <button @click="languageOpen = !languageOpen">
            <img
              class="language-flag"
              :src="language.icon"
              :alt="`${language.label} flag`"
            />
            <div>
              <small>{{ t('common.language') }}</small
              ><b>{{ language.shortLabel }}</b>
            </div>
            <i>⌄</i>
          </button>
          <div
            v-if="languageOpen"
            class="language-menu"
          >
            <button
              v-for="lang in availableLanguages"
              :key="lang.value"
              :class="{ active: lang.value === locale }"
              @click="selectLanguage(lang)"
            >
              <img
                class="language-flag"
                :src="lang.icon"
                :alt="`${lang.label} flag`"
              />
              <span>{{ lang.label }}</span
              ><i>✓</i>
            </button>
          </div>
        </div>
        <div class="user-switch">
          <button @click="userOpen = !userOpen">
            <span>{{ initials }}</span>
            <div>
              <b>{{ displayName }}</b
              ><small>{{ auth.user?.email }}</small>
            </div>
            <i>⌄</i>
          </button>
          <div
            v-if="userOpen"
            class="user-popup"
          >
            <button @click="showProfile">
              {{ t('common.profileSettings') }}</button
            ><button @click="handleLogout">{{ t('common.signOut') }}</button>
          </div>
        </div>
      </div>
    </header>
    <main class="application-main">
      <NoticeWorkspace
        :flow="module"
        @notify="notify"
      />
    </main>
    <footer class="global-footer">
      <span>© 2026 KA YUEN INDONESIA · BC NOTICE v1.0.0</span>
      <div>
        <a href="#">{{ t('common.privacyPolicy') }}</a
        ><a href="#">{{ t('common.termsConditions') }}</a
        ><a href="#">{{ t('common.helpCenter') }}</a>
      </div>
    </footer>
    <Transition name="toast"
      ><div
        v-if="toast"
        class="toast"
      >
        <span>✓</span>{{ toast }}
      </div></Transition
    >
    <ProfileModal
      v-if="profileOpen"
      :user="auth.user"
      @close="profileOpen = false"
      @saved="profileSaved"
      @password="openPassword"
    />
    <ChangePasswordModal
      v-if="passwordOpen"
      @close="passwordOpen = false"
      @changed="passwordChanged"
    />
  </div>
</template>
