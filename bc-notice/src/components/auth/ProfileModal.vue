<script setup>
import { reactive, ref } from 'vue'
import BaseModal from '../BaseModal.vue'
import { updateProfile } from '../../api/auth'
import { useUiI18n } from '../../composables/useUiI18n'

const props = defineProps({ user: { type: Object, required: true } })
const emit = defineEmits(['close', 'saved', 'password'])
const { t } = useUiI18n()
const form = reactive({
  fullName: props.user.fullName ?? '',
  email: props.user.email ?? '',
})
const error = ref('')
const submitting = ref(false)

async function save() {
  error.value = ''
  submitting.value = true
  try {
    emit('saved', await updateProfile(form))
  } catch (exception) {
    error.value = exception.message
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <BaseModal
    :title="t('profile.title')"
    :subtitle="t('profile.subtitle')"
    @close="emit('close')"
  >
    <div class="account-summary">
      <span>{{
        (user.fullName || user.username || '?').slice(0, 2).toUpperCase()
      }}</span>
      <div>
        <b>{{ user.fullName || user.username }}</b
        ><small>@{{ user.username }}</small>
      </div>
    </div>
    <p
      v-if="error"
      class="auth-alert"
    >
      {{ error }}
    </p>
    <div class="account-form">
      <label class="auth-field"
        ><span>{{ t('profile.username') }}</span
        ><input
          :value="user.username"
          disabled
      /></label>
      <label class="auth-field"
        ><span>{{ t('profile.fullName') }}</span
        ><input
          v-model="form.fullName"
          maxlength="255"
          required
      /></label>
      <label class="auth-field"
        ><span>{{ t('auth.email') }}</span
        ><input
          v-model="form.email"
          type="email"
          maxlength="255"
          required
      /></label>
    </div>
    <button
      class="auth-link account-password-link"
      @click="emit('password')"
    >
      {{ t('profile.changePassword') }} →
    </button>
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
        {{ submitting ? t('profile.saving') : t('common.save') }}
      </button>
    </template>
  </BaseModal>
</template>
