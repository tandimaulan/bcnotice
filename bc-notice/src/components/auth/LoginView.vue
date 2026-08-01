<script setup>
import { reactive, ref } from 'vue'
import { useUiI18n } from '../../composables/useUiI18n'

const emit = defineEmits(['login', 'forgot'])
const { t } = useUiI18n()
const form = reactive({ usernameOrEmail: '', password: '' })
const error = ref('')
const submitting = ref(false)
const probe = ref(null)

async function runProbe() {
  error.value = ''
  probe.value = null
  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        usernameOrEmail: form.usernameOrEmail.trim(),
        password: form.password,
      }),
    })
    const text = await response.text()
    probe.value = {
      status: response.status,
      body: text.slice(0, 320),
    }
  } catch (exception) {
    probe.value = { status: 0, body: exception.message }
  }
}

async function submit() {
  error.value = ''
  if (!form.usernameOrEmail.trim() || !form.password) {
    error.value = t('auth.requiredCredentials')
    return
  }
  submitting.value = true
  emit(
    'login',
    { ...form },
    (message) => (error.value = message),
    () => (submitting.value = false),
  )
}
</script>

<template>
  <main class="auth-screen">
    <section class="auth-story">
      <div class="auth-brand">
        <img
          src="/ky-logo.png"
          alt="KYI Logo"
        />
        <div>
          <strong>BC <span>NOTICE</span></strong
          ><small>{{ t('app.systemName') }}</small>
        </div>
      </div>
      <div class="auth-story-copy">
        <p class="auth-kicker">{{ t('auth.secureWorkspace') }}</p>
        <h1>{{ t('auth.welcomeTitle') }}</h1>
        <p>{{ t('auth.welcomeDescription') }}</p>
      </div>
    </section>
    <section class="auth-panel">
      <form
        class="auth-card"
        @submit.prevent="submit"
      >
        <div class="auth-card-head">
          <span class="auth-step">01</span>
          <div>
            <h2>{{ t('auth.signIn') }}</h2>
            <p>{{ t('auth.signInHint') }}</p>
          </div>
        </div>
        <p
          v-if="error"
          class="auth-alert"
        >
          {{ error }}
        </p>
        <label class="auth-field">
          <span>{{ t('auth.usernameOrEmail') }}</span>
          <input
            v-model="form.usernameOrEmail"
            autocomplete="username"
            autofocus
          />
        </label>
        <label class="auth-field">
          <span>{{ t('auth.password') }}</span>
          <input
            v-model="form.password"
            type="password"
            autocomplete="current-password"
          />
        </label>
        <button
          class="auth-submit"
          :disabled="submitting"
        >
          {{ submitting ? t('auth.signingIn') : t('auth.signIn') }}
          <span>→</span>
        </button>
        <button
          type="button"
          class="auth-link"
          @click="emit('forgot')"
        >
          {{ t('auth.forgotPassword') }}
        </button>
        <pre
          v-if="probe"
          class="auth-probe"
        >HTTP {{ probe.status }}
{{ probe.body }}</pre>
        <button
          v-if="!submitting"
          type="button"
          class="auth-link"
          @click="runProbe"
        >
          {{ t('auth.debugProbe') }}
        </button>
      </form>
    </section>
  </main>
</template>
