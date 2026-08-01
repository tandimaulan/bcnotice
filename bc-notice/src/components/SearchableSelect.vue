<script setup>
import { computed, nextTick, onBeforeUnmount, ref } from 'vue'

const props = defineProps({
  modelValue: { type: [String, Number], default: '' },
  options: { type: Array, default: () => [] },
  placeholder: { type: String, default: '' },
})
const emit = defineEmits(['update:modelValue'])

const root = ref(null)
const query = ref('')
const open = ref(false)
const activeIndex = ref(-1)
const menuStyle = ref({})

const selectedOption = computed(() =>
  props.options.find(
    (option) => String(option.value) === String(props.modelValue),
  ),
)
const selectedLabel = computed(() => optionLabel(selectedOption.value))
const filteredOptions = computed(() => {
  const search = query.value.trim().toLowerCase()
  
  // Build options list including placeholder if needed
  let options = [...props.options]
  if (props.placeholder && !search) {
    options = [
      { value: '', label: props.placeholder, placeholder: true },
      ...props.options,
    ]
  } else if (props.placeholder && search) {
    // When searching, still include placeholder in search but don't show it in filtered results
    // unless it matches the search term
    const placeholderOption = { value: '', label: props.placeholder, placeholder: true }
    const placeholderMatches = props.placeholder.toLowerCase().includes(search)
    
    if (placeholderMatches) {
      options = [placeholderOption, ...props.options]
    }
  }
  
  if (!search) return options
  
  // Filter options based on search term matching either value or label
  return options.filter((option) => {
    if (option.placeholder) {
      return option.label.toLowerCase().includes(search)
    }
    // Search in both value and label fields
    const searchValue = String(option.value).toLowerCase()
    const searchLabel = option.label ? String(option.label).toLowerCase() : ''
    return searchValue.includes(search) || searchLabel.includes(search)
  })
})

function optionLabel(option) {
  if (!option) return ''
  if (option.placeholder) return option.label
  return option.label || String(option.value)
}

async function showMenu() {
  query.value = ''
  open.value = true
  activeIndex.value = -1
  await nextTick()
  updateMenuPosition()
  window.addEventListener('scroll', updateMenuPosition, true)
  window.addEventListener('resize', updateMenuPosition)
}

function hideMenu() {
  open.value = false
  window.removeEventListener('scroll', updateMenuPosition, true)
  window.removeEventListener('resize', updateMenuPosition)
}

function updateMenuPosition() {
  if (!root.value) return
  const rect = root.value.getBoundingClientRect()
  const spaceBelow = window.innerHeight - rect.bottom
  const menuHeight = Math.min(240, filteredOptions.value.length * 35 + 8)
  menuStyle.value = {
    left: `${rect.left}px`,
    top: `${spaceBelow >= menuHeight ? rect.bottom + 4 : Math.max(4, rect.top - menuHeight - 4)}px`,
    width: `${rect.width}px`,
    maxHeight: `${menuHeight}px`,
  }
}

function selectOption(option) {
  emit('update:modelValue', option.value)
  hideMenu()
}

function moveActive(step) {
  if (!open.value) {
    showMenu()
    return
  }
  const count = filteredOptions.value.length
  if (count) activeIndex.value = (activeIndex.value + step + count) % count
}

function selectActive() {
  const option = filteredOptions.value[activeIndex.value]
  if (option) selectOption(option)
}

function onInput(event) {
  query.value = event.target.value
  activeIndex.value = -1
  updateMenuPosition()
}

function onOutsidePointer(event) {
  if (
    open.value &&
    !root.value?.contains(event.target) &&
    !event.target.closest('.searchable-select-menu')
  ) {
    hideMenu()
  }
}

document.addEventListener('pointerdown', onOutsidePointer)
onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', onOutsidePointer)
  hideMenu()
})
</script>

<template>
  <div
    ref="root"
    class="searchable-select"
    :class="{ open }"
  >
    <input
      :value="open ? query : selectedLabel"
      :placeholder="placeholder"
      autocomplete="off"
      role="combobox"
      :aria-expanded="open"
      @focus="showMenu"
      @input="onInput"
      @keydown.down.prevent="moveActive(1)"
      @keydown.up.prevent="moveActive(-1)"
      @keydown.enter.prevent="selectActive"
      @keydown.esc="hideMenu"
    />
    <button
      type="button"
      tabindex="-1"
      aria-label="Buka pilihan"
      @click="open ? hideMenu() : showMenu()"
    ></button>
    <Teleport to="body">
      <div
        v-if="open"
        class="searchable-select-menu"
        :style="menuStyle"
        role="listbox"
      >
        <button
          v-for="(option, index) in filteredOptions"
          :key="`${option.group || ''}:${option.value}`"
          type="button"
          :class="{
            active: index === activeIndex,
            selected: String(option.value) === String(modelValue),
          }"
          @pointerdown.prevent="selectOption(option)"
        >
          <b>{{ option.value }}</b>
          <span v-if="option.label">{{ option.label }}</span>
          <i v-if="option.placeholder">↺</i>
        </button>
        <p v-if="!filteredOptions.length" class="searchable-select-empty">
          {{ placeholder ? 'Tidak ada hasil.' : 'Belum ada pilihan.' }}
        </p>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.searchable-select {
  position: relative;
  width: 100%;
}
.searchable-select input {
  width: 100%;
  height: 34px;
  padding: 0 36px 0 12px;
  outline: 0;
  border: 1px solid #dce2e9;
  border-radius: 5px;
  color: #29374f;
  background: #fff;
  font-size: 9.5px;
}
.searchable-select input:focus {
  border-color: #81afe6;
  box-shadow: 0 0 0 3px #1769dc10;
}
.searchable-select > button {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 26px;
  height: 26px;
  border: 0;
  border-radius: 4px;
  color: #6a758a;
  background: transparent;
  font-size: 14px;
  cursor: pointer;
}
.searchable-select > button:hover {
  color: #1769dc;
  background: #eef4fb;
}
.searchable-select-menu {
  position: fixed;
  z-index: 90;
  display: grid;
  gap: 2px;
  padding: 4px;
  border: 1px solid #dfe4eb;
  border-radius: 7px;
  background: #fff;
  box-shadow: 0 18px 36px #1a29451f;
  overflow: auto;
}
.searchable-select-menu button {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 9px;
  padding: 7px 10px;
  border: 0;
  border-radius: 5px;
  color: #445168;
  background: transparent;
  text-align: left;
  font-size: 9.5px;
}
.searchable-select-menu button.active,
.searchable-select-menu button:hover {
  color: #1769dc;
  background: #f0f6ff;
}
.searchable-select-menu b {
  color: #1769dc;
  font-size: 9px;
  font-weight: 700;
}
.searchable-select-menu span {
  color: #54627a;
  font-size: 9px;
}
.searchable-select-menu i {
  color: #8993a4;
  font-style: normal;
  font-size: 9px;
}
.searchable-select-menu .searchable-select-empty {
  margin: 0;
  padding: 12px;
  color: #8993a4;
  text-align: center;
  font-size: 9px;
}
</style>