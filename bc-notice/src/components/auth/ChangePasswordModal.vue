<script setup>
import { reactive, ref } from 'vue'
import BaseModal from '../BaseModal.vue'
import { changePassword } from '../../api/auth'
import { useUiI18n } from '../../composables/useUiI18n'

const emit = defineEmits(['close', 'changed'])
const { t } = useUiI18n()
const form = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
})
const error = ref('')
const submitting = ref(false)

async function save() {
  error.value = ''
  if (form.newPassword !== form.confirmPassword) {
    error.value = t('auth.passwordMismatch')
    return
  }
  submitting.value = true
  try {
    await changePassword({
      currentPassword: form.currentPassword,
      newPassword: form.newPassword,
    })
    emit('changed')
  } catch (exception) {
    error.value = exception.message
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <BaseModal
    :title="t('profile.changePassword')"
    :subtitle="t('profile.passwordHint')"
    @close="emit('close')"
  >
    <p
      v-if="error"
      class="auth-alert"
    >
      {{ error }}
    </p>
    <div class="account-form one-column">
      <label class="auth-field"
        ><span>{{ t('auth.currentPassword') }}</span
        ><input
          v-model="form.currentPassword"
          type="password"
          autocomplete="current-password"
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
    </div>
    <template #footer>
      <button
        class="ui-btn light"
        @click="emit('close')"
      >
        {{ t('common.cancel') }}
      </button>
      <button
        class="ui-btn primary"
        :disabled="submitting"
        @click="save"
      >
        {{ submitting ? t('auth.processing') : t('profile.updatePassword') }}
      </button>
    </template>
  </BaseModal>
</template>
