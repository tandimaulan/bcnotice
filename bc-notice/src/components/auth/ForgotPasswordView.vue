<script setup>
import { ref } from 'vue'
import { forgotPassword } from '../../api/auth'
import { useUiI18n } from '../../composables/useUiI18n'

const emit = defineEmits(['back', 'reset'])
const { t } = useUiI18n()
const email = ref('')
const error = ref('')
const message = ref('')
const submitting = ref(false)

async function submit() {
  error.value = ''
  message.value = ''
  submitting.value = true
  try {
    const response = await forgotPassword(email.value)
    message.value = response.message
    if (response.resetToken) emit('reset', response.resetToken)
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
        <span class="auth-step">02</span>
        <div>
          <h2>{{ t('auth.forgotPassword') }}</h2>
          <p>{{ t('auth.forgotHint') }}</p>
        </div>
      </div>
      <p
        v-if="error"
        class="auth-alert"
      >
        {{ error }}
      </p>
      <p
        v-if="message"
        class="auth-success"
      >
        {{ message }}
      </p>
      <label class="auth-field"
        ><span>{{ t('auth.email') }}</span
        ><input
          v-model="email"
          type="email"
          autocomplete="email"
          required
      /></label>
      <button
        class="auth-submit"
        :disabled="submitting"
      >
        {{ submitting ? t('auth.processing') : t('auth.requestReset') }}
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
