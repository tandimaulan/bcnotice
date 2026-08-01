<script setup>
defineProps({ title: String, subtitle: String, wide: Boolean, full: Boolean })
defineEmits(['close'])
</script>
<template>
  <Teleport to="body">
    <div
      class="modal-backdrop"
      @mousedown.self="$emit('close')"
    >
      <section
        class="modal-card"
        :class="{ wide, full }"
        role="dialog"
        aria-modal="true"
      >
        <header class="modal-head">
          <div>
            <h2>{{ title }}</h2>
            <p v-if="subtitle">{{ subtitle }}</p>
          </div>
          <button
            aria-label="Close"
            @click="$emit('close')"
          >
            ×
          </button>
        </header>
        <div class="modal-body"><slot /></div>
        <footer
          v-if="$slots.footer"
          class="modal-foot"
        >
          <slot name="footer" />
        </footer>
      </section>
    </div>
  </Teleport>
</template>
