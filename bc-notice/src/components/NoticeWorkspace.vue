<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import NoticeForm from './NoticeForm.vue'
import BaseModal from './BaseModal.vue'
import SearchableSelect from './SearchableSelect.vue'
import { bcTypes, bcTypesForFlow } from '../data/noticeConfig'
import { useUiI18n } from '../composables/useUiI18n'
import {
  deleteBcDocument,
  downloadBcDocumentPdf,
  getBcDocument,
  getBcDocumentStatus,
  listBcDocuments,
} from '../api/bcDocuments'

const { t, tr, trStatus, trBcTypeName } = useUiI18n()

const props = defineProps({ flow: { type: String, required: true } })
const emit = defineEmits(['notify'])
const query = ref('')
const statusFilter = ref('')
const bcFilter = ref('')
const editor = ref(false)
const editing = ref(null)
const selected = ref(null)
const drawerOpen = ref(false)
const drawerRowId = ref(null)
const confirmDelete = ref(null)
const mobileMenuOpen = ref(false)
const formNoInput = ref(null)
const compactView = ref(false)
const currentPage = ref(1)
const pageSize = 8
const activeDropdown = ref(null)

function toggleMobileMenu() {
  mobileMenuOpen.value = !mobileMenuOpen.value
}

function closeMobileMenu() {
  mobileMenuOpen.value = false
}

function focusSearch() {
  nextTick(() => formNoInput.value?.focus())
}

function toggleDropdown(rowId) {
  if (activeDropdown.value === rowId) {
    activeDropdown.value = null
  } else {
    activeDropdown.value = rowId
  }
}

function closeDropdown() {
  activeDropdown.value = null
}

function handleClickOutside(event) {
  if (activeDropdown.value !== null) {
    const dropdown = event.target.closest('.action-dropdown')
    if (!dropdown) {
      activeDropdown.value = null
    }
  }
}

onMounted(() => document.addEventListener('click', handleClickOutside))
onUnmounted(() => document.removeEventListener('click', handleClickOutside))

function cloneNoticeData(data) {
  if (!data) return null
  if (typeof data !== 'object' || data === null) return data
  if (data instanceof Date) return new Date(data)
  if (Array.isArray(data)) return data.map((item) => cloneNoticeData(item))
  const cloned = {}
  for (const key in data) {
    if (Object.prototype.hasOwnProperty.call(data, key)) {
      cloned[key] = cloneNoticeData(data[key])
    }
  }
  return cloned
}

const rows = ref([])
const flowTypes = computed(() => bcTypesForFlow(props.flow))
const bcFilterOptions = computed(() =>
  flowTypes.value.map((item) => ({ value: item.code, label: item.label })),
)
const statusFilterOptions = computed(() =>
  ['Draft', 'Submitted', 'Completed', 'Rejected'].map((status) => ({
    value: status,
    label: trStatus(status),
  })),
)
const loading = ref(false)
const statusLoading = ref(false)
const typeOf = (code) =>
  bcTypesForFlow(props.flow).find((item) => item.code === code) ??
  bcTypes.find((item) => item.code === code)

function normalizeRow(row) {
  const bcCode = String(row.kodeDokumen ?? row.bcCode ?? '')
  return {
    ...row,
    bcCode,
    flow: props.flow,
    formNo: row.formNo ?? row.nomorAju ?? `BC-${row.id}`,
    partner: row.partner ?? row.namaTtd ?? t('workspace.partnerNotSelected'),
    invoice: row.invoice ?? '-',
    value: Number(row.hargaPenyerahan ?? row.nilaiBarang ?? row.cif ?? 0),
    itemCount: Number(row.itemCount ?? row.barang?.length ?? 0),
    status: row.status ?? 'Draft',
    updated: row.updatedAt ?? row.createdAt ?? t('common.today'),
    completedPercent: Number(row.completedPercent ?? 0),
  }
}

async function loadRows() {
  loading.value = true
  try {
    rows.value = (
      await listBcDocuments(
        flowTypes.value.map((item) => item.code),
        query.value,
      )
    ).map(normalizeRow)
  } catch (error) {
    emit('notify', error.message)
  } finally {
    loading.value = false
  }
}

onMounted(loadRows)
watch(() => props.flow, loadRows)
let searchTimer
watch(query, () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(loadRows, 350)
})
onUnmounted(() => clearTimeout(searchTimer))
const visibleRows = computed(() =>
  rows.value.filter(
    (row) =>
      row.flow === props.flow &&
      (!statusFilter.value || row.status === statusFilter.value) &&
      (!bcFilter.value || row.bcCode === bcFilter.value) &&
      (!query.value ||
        [row.formNo, row.partner, row.invoice, row.nomorAju]
          .join(' ')
          .toLowerCase()
          .includes(query.value.toLowerCase())),
  ),
)

watch(visibleRows, () => {
  currentPage.value = 1
})

const totalPages = computed(() =>
  Math.max(1, Math.ceil(visibleRows.value.length / pageSize)),
)

const pagedRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return visibleRows.value.slice(start, start + pageSize)
})

function goPage(page) {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
}
const stats = computed(() => ({
  total: visibleRows.value.length,
  draft: visibleRows.value.filter((r) => r.status === 'Draft').length,
  process: visibleRows.value.filter((r) => r.status === 'Submitted').length,
  done: visibleRows.value.filter((r) => r.status === 'Completed').length,
}))
function openCreate() {
  editing.value = null
  editor.value = true
  closeDropdown()
}
function clearFilters() {
  query.value = ''
  bcFilter.value = ''
  statusFilter.value = ''
}
function closeEditor() {
  editor.value = false
  editing.value = null
}
async function fetchDocument(row) {
  const document = await getBcDocument(row.bcCode, row.id)
  const normalized = normalizeRow({ ...document, status: row.status })
  normalized.collections = Object.fromEntries(
    [
      'barang',
      'entitas',
      'kemasan',
      'kontainer',
      'dokumen',
      'pengangkut',
      'pungutan',
      'jaminan',
      'bankDevisa',
      'kesiapanBarang',
    ].map((key) => [key, document[key] ?? []]),
  )
  return normalized
}

async function openEdit(row) {
  selected.value = null
  closeDropdown()
  try {
    editing.value = await fetchDocument(row)
    editor.value = true
  } catch (error) {
    emit('notify', error.message)
  }
}

async function openDetail(row) {
  try {
    selected.value = await fetchDocument(row)
  } catch (error) {
    emit('notify', error.message)
  }
}

async function refreshStatus(row) {
  statusLoading.value = true
  try {
    const result = await getBcDocumentStatus(row.bcCode, row.id)
    row.ceisaStatus =
      result.status ?? result.ceisaStatus ?? result.kodeStatus ?? 'Tersedia'
    row.ceisaMessage = result.message ?? result.ceisaMessage ?? ''
    emit('notify', row.ceisaMessage || `Status CEISA: ${row.ceisaStatus}`)
  } catch (error) {
    emit('notify', error.message)
  } finally {
    statusLoading.value = false
  }
}

async function downloadPdf(row) {
  try {
    const blob = await downloadBcDocumentPdf(row.bcCode, row.id)
    const url = URL.createObjectURL(blob)
    const anchor = document.createElement('a')
    anchor.href = url
    anchor.download = `${row.nomorAju}.pdf`
    anchor.click()
    URL.revokeObjectURL(url)
  } catch (error) {
    emit('notify', error.message)
  }
}
async function save(payload) {
  const partner =
    payload.entitas ||
    payload.collections?.entitas?.[0]?.namaEntitas ||
    t('workspace.partnerNotSelected')
  const invoice =
    payload.invoice || payload.collections?.dokumen?.[0]?.nomorDokumen || '-'
  const value = Number(
    payload.hargaPenyerahan ||
      payload.nilaiBarang ||
      payload.cif ||
      payload.collections?.barang?.reduce(
        (sum, item) => sum + Number(item?.nilaiBarang || 0),
        0,
      ) ||
      0,
  )
  const itemCount =
    payload.collections?.barang?.filter((item) => item && item.kodeBarang)
      .length || 0
  if (editing.value)
    Object.assign(editing.value, payload, {
      partner: payload.partner || editing.value.partner || partner,
      invoice: payload.invoice || editing.value.invoice || invoice,
      value: value || editing.value.value,
      itemCount: itemCount || editing.value.itemCount,
      updated: t('common.today'),
    })
  else
    rows.value.unshift({
      ...payload,
      id: payload.id,
      flow: props.flow,
      formNo: `${props.flow === 'shipping' ? 'SN' : 'AN'}-2026-${String(rows.value.length + 401).padStart(5, '0')}`,
      partner,
      invoice,
      value,
      updated: t('common.today'),
      itemCount,
    })
  editor.value = false
  editing.value = null
  closeDropdown()
  await loadRows()
  emit('notify', t('workspace.noticeSaved'))
}
function remove(row) {
  confirmDelete.value = row
  closeDropdown()
}

async function confirmRemove() {
  if (!confirmDelete.value) return
  const row = confirmDelete.value
  try {
    await deleteBcDocument(row.bcCode, row.id)
    rows.value = rows.value.filter((item) => item.id !== row.id)
    selected.value = null
    confirmDelete.value = null
    closeDropdown()
    emit('notify', t('workspace.noticeDeleted'))
  } catch (error) {
    emit('notify', error.message)
  }
}

function cancelRemove() {
  confirmDelete.value = null
}

function duplicate(row) {
  const clonedRow = cloneNoticeData(row)
  rows.value.unshift({
    ...clonedRow,
    id: Date.now(),
    formNo: `${row.formNo}-COPY`,
    status: 'Draft',
    nomorAju: '-',
  })
  closeDropdown()
  emit('notify', t('workspace.noticeDuplicated'))
}
</script>

<template>
  <div class="workspace notice-workspace">
    <div class="workspace-head notice-hero">
      <div>
        <div
          class="eyebrow"
          :class="{ teal: flow === 'arrival' }"
        >
          {{ t('workspace.eyebrow') }}
        </div>
        <h1>
          {{
            flow === 'shipping'
              ? t('workspace.shippingTitle')
              : t('workspace.arrivalTitle')
          }}
        </h1>
        <p>
          {{
            flow === 'shipping'
              ? t('workspace.shippingDesc')
              : t('workspace.arrivalDesc')
          }}
        </p>
      </div>
      <div class="workspace-actions">
        <button
          type="button"
          class="ui-btn light"
          :disabled="loading"
          @click="loadRows"
        >
          ↻ {{ t('workspace.refreshBtn') }}</button
        ><button
          type="button"
          class="ui-btn light"
          @click="emit('notify', t('workspace.templatePreparing'))"
        >
          ↓ {{ t('workspace.templateBtn') }}</button
        ><button
          type="button"
          class="ui-btn primary"
          @click="openCreate"
        >
          + {{ t('workspace.createNotice') }}
        </button>
      </div>
    </div>

    <div class="notice-stats">
      <article>
        <span>{{ t('workspace.statsTotal') }}</span
        ><b>{{ stats.total }}</b
        ><small>{{ t('workspace.statsTotalHint') }}</small>
      </article>
      <article>
        <span>{{ t('workspace.statsDraft') }}</span
        ><b>{{ stats.draft }}</b
        ><small>{{ t('workspace.statsDraftHint') }}</small>
      </article>
      <article>
        <span>{{ t('workspace.statsProcess') }}</span
        ><b>{{ stats.process }}</b
        ><small>{{ t('workspace.statsProcessHint') }}</small>
      </article>
      <article>
        <span>{{ t('workspace.statsDone') }}</span
        ><b>{{ stats.done }}</b
        ><small>{{ t('workspace.statsDoneHint') }}</small>
      </article>
    </div>

    <section class="content-card notice-card">
      <header class="notice-list-head">
        <div>
          <h2>
            {{
              flow === 'shipping'
                ? t('workspace.listShippingTitle')
                : t('workspace.listArrivalTitle')
            }}
          </h2>
          <p>{{ t('workspace.listHint') }}</p>
        </div>
        <div class="notice-view-toggle">
          <button
            type="button"
            :class="{ active: !compactView }"
            @click="compactView = false"
          >
            ☷ {{ t('workspace.viewList') }}</button
          ><button
            type="button"
            :class="{ active: compactView }"
            @click="compactView = true"
          >
            ▦ {{ t('workspace.viewCompact') }}
          </button>
        </div>
      </header>
      <div class="notice-filters">
        <label class="notice-search"
          >⌕<input
            v-model="query"
            ref="formNoInput"
            :placeholder="t('workspace.searchPlaceholder')" /></label
        ><SearchableSelect
          v-model="bcFilter"
          :options="bcFilterOptions"
          :placeholder="t('workspace.allBcType')"
        />
        <SearchableSelect
          v-model="statusFilter"
          :options="statusFilterOptions"
          :placeholder="t('workspace.allStatus')"
        />
        ><button
          class="ui-btn light"
          @click="clearFilters"
        >
          {{ t('workspace.reset') }}
        </button>
      </div>
      <div class="data-table notice-table">
        <table>
          <thead>
            <tr>
              <th>{{ t('workspace.thFormNo') }}</th>
              <th>{{ t('workspace.thBcType') }}</th>
              <th>{{ t('workspace.thPartner') }}</th>
              <th>{{ t('workspace.thInvoice') }}</th>
              <th>{{ t('workspace.thValue') }}</th>
              <th>{{ t('workspace.thItems') }}</th>
              <th>{{ t('workspace.thAju') }}</th>
              <th>{{ t('workspace.thStatus') }}</th>
              <th>{{ t('workspace.thUpdated') }}</th>
              <th>{{ t('workspace.thActions') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="row in pagedRows"
              :key="row.id"
              @click="openDetail(row)"
            >
              <td>
                <b class="form-number">{{ row.formNo }}</b
                ><small>{{ trBcTypeName(row.bcCode) }}</small>
              </td>
              <td>
                <span class="bc-pill">{{ typeOf(row.bcCode)?.label }}</span>
              </td>
              <td>
                <b>{{ row.partner }}</b
                ><small>{{ t('workspace.npwpVerified') }}</small>
              </td>
              <td>{{ row.invoice }}</td>
              <td>
                <b>Rp {{ row.value.toLocaleString('id-ID') }}</b>
              </td>
              <td>{{ t('workspace.itemsCount', { count: row.itemCount }) }}</td>
              <td class="mono">{{ row.nomorAju }}</td>
              <td>
                <span
                  class="status"
                  :class="row.status.toLowerCase()"
                  ><i></i>{{ trStatus(row.status) }}</span
                >
              </td>
              <td>{{ row.updated }}</td>
              <td>
                <div
                  class="action-dropdown"
                  @click.stop
                >
                  <button
                    type="button"
                    class="dropdown-toggle"
                    @click="toggleDropdown(row.id)"
                  >
                    ⋮
                  </button>
                  <div
                    v-if="activeDropdown === row.id"
                    class="dropdown-menu"
                  >
                    <button
                      type="button"
                      class="dropdown-item edit"
                      @click="openEdit(row)"
                    >
                      ✎ {{ t('workspace.editRow') }}
                    </button>
                    <button
                      type="button"
                      class="dropdown-item copy"
                      @click="duplicate(row)"
                    >
                      ⧉ {{ t('workspace.duplicate') }}
                    </button>
                    <button
                      type="button"
                      class="dropdown-item danger"
                      @click="remove(row)"
                    >
                      × {{ t('workspace.delete') }}
                    </button>
                  </div>
                </div>
              </td>
            </tr>
            <tr v-if="!visibleRows.length">
              <td
                colspan="10"
                class="notice-empty"
              >
                {{ t('workspace.noMatches') }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <footer class="table-foot">
        <span>{{
          t('workspace.showingCount', { count: visibleRows.length })
        }}</span
        ><small v-if="totalPages > 1">{{
          t('workspace.pageOf', { current: currentPage, total: totalPages })
        }}</small>
        <div>
          <button
            type="button"
            :disabled="currentPage <= 1"
            @click="goPage(currentPage - 1)"
          >
            ‹
          </button>
          <button
            v-for="page in totalPages"
            :key="page"
            type="button"
            :class="{ active: page === currentPage }"
            @click="goPage(page)"
          >
            {{ page }}
          </button>
          <button
            type="button"
            :disabled="currentPage >= totalPages"
            @click="goPage(currentPage + 1)"
          >
            ›
          </button>
        </div>
      </footer>
    </section>

    <div class="notice-cards">
      <article
        v-for="row in visibleRows"
        :key="'m-' + row.id"
        class="notice-card-mobile"
        @click="openDetail(row)"
      >
        <header>
          <div>
            <b class="form-number">{{ row.formNo }}</b>
            <span class="bc-pill">{{ typeOf(row.bcCode)?.label }}</span>
          </div>
          <span
            class="status"
            :class="row.status.toLowerCase()"
            ><i></i>{{ trStatus(row.status) }}</span
          >
        </header>
        <dl>
          <div>
            <dt>{{ t('workspace.partner') }}</dt>
            <dd>{{ row.partner }}</dd>
          </div>
          <div>
            <dt>{{ t('workspace.drawerInvoice') }}</dt>
            <dd>{{ row.invoice }}</dd>
          </div>
          <div>
            <dt>{{ t('workspace.value') }}</dt>
            <dd>Rp {{ row.value.toLocaleString('id-ID') }}</dd>
          </div>
          <div>
            <dt>{{ t('workspace.thItems') }}</dt>
            <dd>{{ t('workspace.itemsCount', { count: row.itemCount }) }}</dd>
          </div>
          <div>
            <dt>{{ t('workspace.thAju') }}</dt>
            <dd class="mono">{{ row.nomorAju }}</dd>
          </div>
          <div>
            <dt>{{ t('workspace.thUpdated') }}</dt>
            <dd>{{ row.updated }}</dd>
          </div>
        </dl>
        <footer>
          <button
            type="button"
            class="ui-btn light"
            @click.stop="openEdit(row)"
          >
            ✎ {{ t('workspace.editRow') }}
          </button>
          <button
            type="button"
            class="ui-btn light"
            @click.stop="duplicate(row)"
          >
            ⧉ {{ t('workspace.duplicate') }}
          </button>
          <button
            type="button"
            class="ui-btn danger-outline"
            @click.stop="remove(row)"
          >
            × {{ t('workspace.delete') }}
          </button>
        </footer>
      </article>
      <p
        v-if="!visibleRows.length"
        class="notice-empty-card"
      >
        {{ t('workspace.noMatches') }}
      </p>
    </div>
  </div>

  <div
    v-if="selected"
    class="detail-drawer-backdrop"
    @click.self="selected = null"
  >
    <aside class="detail-drawer">
      <header>
        <div>
          <span class="bc-pill">{{ typeOf(selected.bcCode)?.label }}</span>
          <h2>{{ selected.formNo }}</h2>
          <p>{{ trBcTypeName(selected.bcCode) }}</p>
        </div>
        <button @click="selected = null">×</button>
      </header>
      <div class="drawer-status">
        <span
          class="status"
          :class="selected.status.toLowerCase()"
          ><i></i>{{ trStatus(selected.status) }}</span
        ><small>{{
          t('workspace.drawerUpdated', { date: selected.updated })
        }}</small>
      </div>
      <dl>
        <div>
          <dt>{{ t('workspace.drawerPartner') }}</dt>
          <dd>{{ selected.partner }}</dd>
        </div>
        <div>
          <dt>{{ t('workspace.drawerInvoice') }}</dt>
          <dd>{{ selected.invoice }}</dd>
        </div>
        <div>
          <dt>{{ t('workspace.drawerAju') }}</dt>
          <dd class="mono">{{ selected.nomorAju }}</dd>
        </div>
        <div>
          <dt>{{ t('workspace.drawerItemCount') }}</dt>
          <dd>
            {{ t('workspace.itemsCount', { count: selected.itemCount }) }}
          </dd>
        </div>
        <div>
          <dt>{{ t('workspace.drawerValue') }}</dt>
          <dd>Rp {{ selected.value.toLocaleString('id-ID') }}</dd>
        </div>
      </dl>
      <div class="drawer-schema">
        <b>{{ t('workspace.drawerSchemaCompletion') }}</b
        ><span
          ><i
            :style="{ width: (selected.completedPercent ?? 78) + '%' }"
          ></i></span
        ><small>{{
          t('workspace.drawerCompletionHint', {
            percent: selected.completedPercent ?? 78,
          })
        }}</small>
      </div>
      <div
        v-if="selected.ceisaStatus"
        class="drawer-schema"
      >
        <b>Status CEISA: {{ selected.ceisaStatus }}</b>
        <small v-if="selected.ceisaMessage">{{ selected.ceisaMessage }}</small>
      </div>
      <footer>
        <button
          class="ui-btn light"
          :disabled="statusLoading"
          @click="refreshStatus(selected)"
        >
          ↻ Status
        </button>
        <button
          class="ui-btn light"
          @click="downloadPdf(selected)"
        >
          ↓ PDF
        </button>
        <button
          class="ui-btn light danger"
          @click="remove(selected)"
        >
          × {{ t('workspace.delete') }}</button
        ><button
          class="ui-btn light"
          @click="duplicate(selected)"
        >
          ⧉ {{ t('workspace.duplicate') }}</button
        ><button
          class="ui-btn primary"
          @click="openEdit(selected)"
        >
          ✎ {{ t('workspace.editNotice') }}
        </button>
      </footer>
    </aside>
  </div>
  <NoticeForm
    v-if="editor"
    :flow="flow"
    :notice="editing"
    @close="closeEditor"
    @save="save"
  />
  <BaseModal
    v-if="confirmDelete"
    :title="t('workspace.confirmDeleteTitle')"
    :subtitle="
      t('workspace.confirmDeleteSubtitle', { formNo: confirmDelete.formNo })
    "
    @close="cancelRemove"
  >
    <div class="confirm-body">
      <div class="confirm-icon">!</div>
      <p
        v-html="
          t('workspace.confirmDeleteBody', {
            formNo: confirmDelete.formNo,
            partner: confirmDelete.partner,
          })
        "
      ></p>
      <ul>
        <li>
          {{ t('workspace.confirmDeleteAju') }}:
          <span class="mono">{{ confirmDelete.nomorAju }}</span>
        </li>
        <li>
          {{ t('workspace.confirmDeleteStatus') }}:
          {{ trStatus(confirmDelete.status) }}
        </li>
        <li>
          {{ t('workspace.confirmDeleteValue') }}: Rp
          {{ confirmDelete.value.toLocaleString('id-ID') }}
        </li>
      </ul>
    </div>
    <template #footer>
      <span class="autosave-note">{{ t('workspace.backupNote') }}</span>
      <button
        class="ui-btn light"
        @click="cancelRemove"
      >
        {{ t('common.cancel') }}
      </button>
      <button
        class="ui-btn danger"
        @click="confirmRemove"
      >
        {{ t('workspace.deleteNotice') }}
      </button>
    </template>
  </BaseModal>
</template>

<style scoped>
.action-dropdown {
  position: relative;
  display: inline-block;
}

.dropdown-toggle {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  color: #64748b;
  line-height: 1;
  transition: background-color 0.2s;
}

.dropdown-toggle:hover {
  background-color: #f1f5f9;
  color: #1e293b;
}

.dropdown-menu {
  position: absolute;
  right: 0;
  top: 100%;
  margin-top: 4px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  box-shadow:
    0 10px 15px -3px rgba(0, 0, 0, 0.1),
    0 4px 6px -2px rgba(0, 0, 0, 0.05);
  min-width: 140px;
  z-index: 1000;
  overflow: hidden;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 8px 16px;
  border: none;
  background: none;
  text-align: left;
  cursor: pointer;
  font-size: 14px;
  color: #1e293b;
  transition: background-color 0.2s;
}

.dropdown-item:hover {
  background-color: #f8fafc;
}

.dropdown-item.edit:hover {
  background-color: #eff6ff;
  color: #3b82f6;
}

.dropdown-item.copy:hover {
  background-color: #f0fdf4;
  color: #22c55e;
}

.dropdown-item.danger:hover {
  background-color: #fef2f2;
  color: #ef4444;
}

.dropdown-item.danger {
  border-top: 1px solid #f1f5f9;
}

td:last-child {
  text-align: center;
  vertical-align: middle;
}

tr {
  cursor: pointer;
}

td .action-dropdown {
  cursor: default;
}
</style>
