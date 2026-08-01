<script setup>
import { reactive, ref } from 'vue'
import { resetPassword } from '../../api/auth'
import { useUiI18n } from '../../composables/useUiI18n'

const props = defineProps({ token: { type: String, default: '' } })
const emit = defineEmits(['complete', 'back'])
const { t } = useUiI18n()
const form = reactive({
  token: props.token,
  newPassword: '',
  confirmPassword: '',
})
const error = ref('')
const submitting = ref(false)

async function submit() {
  error.value = ''
  if (form.newPassword !== form.confirmPassword) {
    error.value = t('auth.passwordMismatch')
    return
  }
  submitting.value = true
  try {
    await resetPassword({ token: form.token, newPassword: form.newPassword })
    emit('complete')
  } catch (exception) {
    error.value = exception.message
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="auth-screen auth-screen-simple">
    <form
      class="auth-card"
      @submit.prevent="submit"
    >
      <div class="auth-card-head">
        <span class="auth-step">03</span>
        <div>
          <h2>{{ t('auth.resetPassword') }}</h2>
          <p>{{ t('auth.resetHint') }}</p>
        </div>
      </div>
      <p
        v-if="error"
        class="auth-alert"
      >
        {{ error }}
      </p>
      <label
        v-if="!props.token"
        class="auth-field"
        ><span>{{ t('auth.resetToken') }}</span
        ><input
          v-model="form.token"
          required
      /></label>
      <label class="auth-field"
        ><span>{{ t('auth.newPassword') }}</span
        ><input
          v-model="form.newPassword"
          type="password"
          minlength="8"
          autocomplete="new-password"
          required
      /></label>
      <label class="auth-field"
        ><span>{{ t('auth.confirmPassword') }}</span
        ><input
          v-model="form.confirmPassword"
          type="password"
          minlength="8"
          autocomplete="new-password"
          required
      /></label>
      <button
        class="auth-submit"
        :disabled="submitting"
      >
        {{ submitting ? t('auth.processing') : t('auth.resetPassword') }}
      </button>
      <button
        type="button"
        class="auth-link"
        @click="emit('back')"
      >
        ← {{ t('auth.backToLogin') }}
      </button>
    </form>
  </main>
</template>
