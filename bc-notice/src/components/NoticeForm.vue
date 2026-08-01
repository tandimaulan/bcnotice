<script setup>
import { computed, reactive, ref, watch } from 'vue'
import BaseModal from './BaseModal.vue'
import SearchableSelect from './SearchableSelect.vue'
import { BcApiError, submitBcDocument } from '../api/bcDocuments'
import { toBcPayload } from '../data/bcPayload'
import {
  collectionColumnsForBc,
  enumOptions,
  hasEnumOptions,
  headerFieldsForBc,
  hiddenRequiredNestedKeysForBc,
  nestedColumnsForBc,
  nestedKeysForBc,
  requiredCollectionKeysForBc,
  requiredColumnsForBc,
} from '../data/bcFormSchema'
import { useRefcol } from '../composables/useRefcol'
import {
  bcTypes,
  bcTypesForFlow,
  collectionConfig,
  docTypeByBc,
  totalize,
} from '../data/noticeConfig'
import { useUiI18n } from '../composables/useUiI18n'

const { t, tr, trBcTypeName } = useUiI18n()

const props = defineProps({
  notice: { type: Object, default: null },
  flow: { type: String, required: true },
})
const emit = defineEmits(['close', 'save'])

const form = reactive({})
const activeTab = ref('header')
const errors = ref({})
const expandedRow = ref(null)
const submitting = ref(false)
const {
  isReferenceField,
  loadFields,
  options: referenceOptions,
} = useRefcol(() => form.bcCode)

const availableTypes = computed(() => bcTypesForFlow(props.flow))
const availableTypeOptions = computed(() =>
  availableTypes.value.map((item) => ({
    value: item.code,
    label: `${item.label} · ${item.name}`,
  })),
)
const selectedType = computed(
  () =>
    bcTypes.find((item) => item.code === form.bcCode) ??
    availableTypes.value[0],
)
const fields = computed(() => headerFieldsForBc(form.bcCode))
const collections = computed(() =>
  requiredCollectionKeysForBc(form.bcCode).map((key) => ({
    key,
    ...collectionConfig[key],
    columns: collectionColumnsForBc(form.bcCode, key),
  })),
)
const activeCollection = computed(() =>
  collections.value.find((item) => item.key === activeTab.value),
)
const activeSubSchemas = computed(() => ({
  barangTarif: {
    key: 'barangTarif',
    label: t('noticeForm.tarifLabel'),
    columns: nestedColumnsForBc(form.bcCode, 'barangTarif'),
  },
  barangDokumen: {
    key: 'barangDokumen',
    label: t('noticeForm.barangDocLabel'),
    columns: nestedColumnsForBc(form.bcCode, 'barangDokumen'),
  },
  bahanBaku: {
    key: 'bahanBaku',
    label: t('noticeForm.bahanBakuLabel'),
    columns: nestedColumnsForBc(form.bcCode, 'bahanBaku'),
  },
  barangSpekKhusus: {
    key: 'barangSpekKhusus',
    label: t('noticeForm.spekKhususLabel'),
    columns: nestedColumnsForBc(form.bcCode, 'barangSpekKhusus'),
  },
  barangPemilik: {
    key: 'barangPemilik',
    label: t('noticeForm.pemilikLabel'),
    columns: nestedColumnsForBc(form.bcCode, 'barangPemilik'),
  },
}))
const enabledSubKeys = computed(() => nestedKeysForBc(form.bcCode))

function isSelectField(field) {
  return isReferenceField(field) || hasEnumOptions(field)
}

function selectOptions(field) {
  if (referenceOptions(field).length) {
    return referenceOptions(field).map((option) => ({
      value: String(option.REF_NO),
      label: option.NM_NOS,
      group: option.REF_NOB,
    }))
  }
  return enumOptions(field)
}

function rows(key) {
  form.collections[key] ??= []
  return form.collections[key]
}

function subRows(itemKey, parentIndex, subKey) {
  const item = rows(itemKey)[parentIndex]
  if (!item) return []
  item[subKey] ??= []
  return item[subKey]
}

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

function initialize() {
  Object.keys(form).forEach((key) => delete form[key])

  const clonedData = props.notice ? cloneNoticeData(props.notice) : null

  Object.assign(
    form,
    clonedData || {
      bcCode: availableTypes.value[0]?.code,
      status: 'Draft',
      asalData: 'S',
      tanggalAju: new Date().toISOString().slice(0, 10),
      kodeValuta: 'IDR',
      kodeDokumen: docTypeByBc[availableTypes.value[0]?.code],
      collections: {},
    },
  )
  form.collections ??= {}
  expandedRow.value = null
}

watch(() => [props.notice, props.flow], initialize, { immediate: true })
watch(
  [fields, collections],
  ([headerFields, sections]) => {
    loadFields([
      ...headerFields.map((item) => item.key),
      ...sections.flatMap((section) => section.columns),
      ...Object.values(activeSubSchemas.value).flatMap(
        (schema) => schema.columns,
      ),
    ])
  },
  { immediate: true },
)
watch(
  () => form.bcCode,
  () => {
    activeTab.value = 'header'
    errors.value = {}
    form.kodeDokumen = docTypeByBc[form.bcCode]
    expandedRow.value = null
  },
)

function addRow(section) {
  const item = Object.fromEntries(section.columns.map((column) => [column, '']))
  if (section.key === 'barang') {
    ;[
      ...enabledSubKeys.value,
      ...hiddenRequiredNestedKeysForBc(form.bcCode),
    ].forEach((key) => {
      item[key] = []
    })
  }
  rows(section.key).push(item)
  if (section.key === 'barang') expandedRow.value = rows('barang').length - 1
}

function addSubRow(parentIndex, subKey) {
  const sub = activeSubSchemas.value[subKey]
  if (!sub) return
  subRows('barang', parentIndex, subKey).push(
    Object.fromEntries(sub.columns.map((column) => [column, ''])),
  )
}

function removeRow(section, index) {
  rows(section).splice(index, 1)
}

function removeSubRow(parentIndex, subKey, index) {
  subRows('barang', parentIndex, subKey).splice(index, 1)
}

const barangTotals = computed(() => {
  const items = rows('barang')
  return {
    qty: totalize(items, 'jumlahSatuan'),
    netto: totalize(items, 'netto'),
    nilai: totalize(items, 'nilaiBarang'),
    cif: totalize(items, 'cif'),
  }
})

const pungutanTotals = computed(() =>
  totalize(rows('pungutan'), 'nilaiPungutan'),
)
const jaminanTotals = computed(() => totalize(rows('jaminan'), 'nilaiJaminan'))

function validate() {
  const next = {}
  fields.value.forEach((item) => {
    if (item.required && (form[item.key] === '' || form[item.key] == null))
      next[item.key] = t('noticeForm.required')
  })
  if (form.nomorAju && !/^[A-Za-z0-9]{26}$/.test(form.nomorAju))
    next.nomorAju = t('noticeForm.ajuFormat')
  if (!rows('barang').length) next.barang = t('noticeForm.minOneBarang')
  collections.value.forEach((section) => {
    if (!rows(section.key).length)
      next[section.key] = t('noticeForm.minOneCollection', {
        collection: tr(section.label),
      })
  })
  collections.value.forEach((section) => {
    const required = requiredColumnsForBc(form.bcCode, section.key)
    rows(section.key).forEach((row, index) => {
      const missing = required.filter(
        (key) => row[key] === '' || row[key] == null,
      )
      if (missing.length)
        next[section.key] = t('noticeForm.rowRequired', {
          row: index + 1,
          fields: missing.join(', '),
        })
    })
  })
  rows('barang').forEach((item, index) => {
    if (
      enabledSubKeys.value.includes('barangTarif') &&
      !item.barangTarif?.length
    )
      next.barang = t('noticeForm.barangTarifRequired', { row: index + 1 })
    if (enabledSubKeys.value.includes('bahanBaku') && !item.bahanBaku?.length)
      next.barang = t('noticeForm.bahanBakuRequired', { row: index + 1 })
  })
  errors.value = next
  return !Object.keys(next).length
}

function completeness() {
  const required = fields.value.filter((item) => item.required).length
  const filled = fields.value.filter(
    (item) => item.required && form[item.key] !== '' && form[item.key] != null,
  ).length
  const collectionsRequired = collections.value
  const collectionsFilled = collectionsRequired.filter(
    (c) => rows(c.key).length > 0,
  ).length
  const total = required + collectionsRequired.length
  const value = filled + collectionsFilled
  return Math.round((value / Math.max(total, 1)) * 100)
}

const completedPercent = computed(() => completeness())

function applyServerErrors(details) {
  const next = {}
  details.forEach((detail) => {
    const field = detail.match(/^([A-Za-z0-9]+)/)?.[1]
    if (field && fields.value.some((item) => item.key === field))
      next[field] = detail
    else if (field && collections.value.some((item) => item.key === field))
      next[field] = detail
    else (next.server ??= []).push(detail)
  })
  errors.value = next
  if (next.barang) activeTab.value = 'barang'
  else if (next.entitas) activeTab.value = 'entitas'
  else activeTab.value = 'header'
}

async function submit(status) {
  if (!validate()) {
    activeTab.value =
      collections.value.find((section) => errors.value[section.key])?.key ??
      'header'
    return
  }

  submitting.value = true
  errors.value = {}
  try {
    const result = await submitBcDocument(form.bcCode, toBcPayload(form), {
      id: props.notice?.id,
      final: status === 'Submitted',
    })
    if (status === 'Submitted' && result.forwarded === false) {
      throw new BcApiError(
        result.forwardError ||
          'Dokumen tersimpan lokal, tetapi gagal dikirim ke CEISA.',
      )
    }
    emit('save', {
      ...cloneNoticeData(form),
      ...result,
      status,
      bcType: selectedType.value.label,
      completedPercent: completedPercent.value,
    })
  } catch (error) {
    if (error instanceof BcApiError && error.details.length)
      applyServerErrors(error.details)
    else
      errors.value = { server: [error.message || t('noticeForm.serverError')] }
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <BaseModal
    :title="notice ? t('noticeForm.editTitle') : t('noticeForm.createTitle')"
    :subtitle="`${flow === 'shipping' ? t('workspace.shippingTitle') : t('workspace.arrivalTitle')} · ${selectedType?.label} · ${trBcTypeName(form.bcCode)}`"
    full
    @close="emit('close')"
  >
    <div
      v-if="errors.server?.length"
      class="form-alert"
    >
      <b>{{ t('noticeForm.validationError') }}</b>
      <div
        v-for="message in errors.server"
        :key="message"
      >
        {{ message }}
      </div>
    </div>
    <div class="schema-form-head">
      <div class="notice-kind">
        <span :class="flow">{{
          flow === 'shipping'
            ? t('noticeForm.outbound')
            : t('noticeForm.inbound')
        }}</span>
        <div>
          <small>{{ t('noticeForm.noticeKindLabel') }}</small>
          <b>{{
            flow === 'shipping'
              ? t('workspace.shippingTitle')
              : t('workspace.arrivalTitle')
          }}</b>
          <small
            v-if="notice"
            style="color: var(--accent); margin-left: 0.5rem"
            >·{{ t('noticeForm.editing') }}</small
          >
        </div>
      </div>

      <label v-if="!notice">
        <span>{{ t('noticeForm.bcTypeLabel') }}</span>
        <SearchableSelect
          v-model="form.bcCode"
          :options="availableTypeOptions"
          :placeholder="t('noticeForm.bcTypeLabel')"
        />
      </label>

      <div
        v-else
        class="bc-type-display"
      >
        <span>{{ t('noticeForm.bcTypeLabel') }}</span>
        <b>{{ selectedType?.label }} ·{{ selectedType?.name }}</b>
        <small>{{ t('noticeForm.cannotChange') }}</small>
      </div>
    </div>

    <nav class="schema-tabs">
      <button
        :class="{ active: activeTab === 'header' }"
        @click="activeTab = 'header'"
      >
        {{ t('noticeForm.headerTab') }} <span>{{ fields.length }}</span>
      </button>
      <button
        v-for="section in collections"
        :key="section.key"
        :class="{ active: activeTab === section.key }"
        @click="activeTab = section.key"
      >
        {{ tr(section.label) }}
        <span>{{ rows(section.key).length }}</span>
      </button>
    </nav>

    <section
      v-if="activeTab === 'header'"
      class="schema-panel"
    >
      <div class="section-heading">
        <div>
          <small>{{ t('noticeForm.mainData') }}</small>
          <h3>
            {{ t('noticeForm.headerInfoBc', { label: selectedType?.label }) }}
          </h3>
          <p>{{ t('noticeForm.requiredFieldHint') }}</p>
        </div>
        <span
          class="flow-chip"
          :class="flow"
          >{{ selectedType?.name }}</span
        >
      </div>
      <div class="schema-grid">
        <label
          v-for="item in fields"
          :key="item.key"
          :class="{ invalid: errors[item.key] }"
        >
          <span>{{ tr(item.label) }} <b v-if="item.required">*</b></span>
          <SearchableSelect
            v-if="item.type === 'select' || isSelectField(item.key)"
            v-model="form[item.key]"
            :options="selectOptions(item.key)"
            :placeholder="
              t('noticeForm.selectLabel', { label: tr(item.label) })
            "
          />
          <input
            v-else
            v-model="form[item.key]"
            :type="item.type"
            :step="item.type === 'number' ? '0.0001' : undefined"
            :min="
              item.type === 'number' || item.type === 'integer' ? 0 : undefined
            "
            :placeholder="tr(item.label)"
          />
          <small v-if="errors[item.key]">{{ errors[item.key] }}</small>
        </label>
      </div>
      <div class="signature-block">
        <div>
          <small>{{ t('noticeForm.signatureBlock') }}</small
          ><b>{{ t('noticeForm.signResponsible') }}</b>
        </div>
        <label
          ><span>{{ t('noticeForm.signerName') }}</span
          ><input
            v-model="form.namaTtd"
            :placeholder="t('noticeForm.signerNamePlaceholder')"
        /></label>
        <label
          ><span>{{ t('noticeForm.signerPosition') }}</span
          ><input
            v-model="form.jabatanTtd"
            :placeholder="t('noticeForm.signerPositionPlaceholder')"
        /></label>
        <label
          ><span>{{ t('noticeForm.signerDate') }}</span
          ><input
            v-model="form.tanggalTtd"
            type="date"
        /></label>
      </div>
      <div class="schema-stats">
        <div>
          <span>{{ t('noticeForm.totalQty') }}</span
          ><b>{{ barangTotals.qty.toLocaleString('id-ID') }}</b>
        </div>
        <div>
          <span>{{ t('noticeForm.totalNetto') }}</span
          ><b
            >{{ barangTotals.netto.toLocaleString('id-ID') }}
            {{ t('noticeForm.unitKg') }}</b
          >
        </div>
        <div>
          <span>{{ t('noticeForm.totalCif') }}</span
          ><b>Rp {{ barangTotals.cif.toLocaleString('id-ID') }}</b>
        </div>
        <div>
          <span>{{ t('noticeForm.documentValue') }}</span
          ><b>Rp {{ barangTotals.nilai.toLocaleString('id-ID') }}</b>
        </div>
      </div>
    </section>

    <section
      v-else-if="activeTab === 'barang'"
      class="schema-panel collection-panel"
    >
      <div class="section-heading">
        <div>
          <h3>{{ t('noticeForm.barangTitle') }}</h3>
          <p>
            {{ t('noticeForm.barangHint', { label: selectedType?.label }) }}
          </p>
        </div>
        <button
          class="ui-btn primary"
          @click="addRow(collections.find((item) => item.key === 'barang'))"
        >
          + {{ t('noticeForm.addBarang') }}
        </button>
      </div>
      <div
        v-if="errors.barang"
        class="form-alert"
      >
        {{ errors.barang }}
      </div>
      <div
        v-if="rows('barang').length"
        class="schema-stats"
      >
        <div>
          <span>{{ t('noticeForm.itemCount') }}</span
          ><b>{{ rows('barang').length }}</b>
        </div>
        <div>
          <span>{{ t('noticeForm.totalQtyShort') }}</span
          ><b>{{ barangTotals.qty.toLocaleString('id-ID') }}</b>
        </div>
        <div>
          <span>{{ t('noticeForm.totalNetto') }}</span
          ><b
            >{{ barangTotals.netto.toLocaleString('id-ID') }}
            {{ t('noticeForm.unitKg') }}</b
          >
        </div>
        <div>
          <span>{{ t('noticeForm.totalCifShort') }}</span
          ><b>Rp {{ barangTotals.cif.toLocaleString('id-ID') }}</b>
        </div>
      </div>
      <div
        v-if="!rows('barang').length"
        class="schema-empty"
      >
        <b>{{ t('noticeForm.noBarang') }}</b>
        <span>{{ t('noticeForm.noBarangHint') }}</span>
        <button
          class="ui-btn light"
          @click="addRow(collections.find((item) => item.key === 'barang'))"
        >
          + {{ t('noticeForm.addData') }}
        </button>
      </div>
      <div
        v-else
        class="barang-stack"
      >
        <article
          v-for="(barang, index) in rows('barang')"
          :key="index"
          class="barang-card"
          :class="{ expanded: expandedRow === index }"
        >
          <header @click="expandedRow = expandedRow === index ? null : index">
            <div>
              <span class="badge">{{ index + 1 }}</span>
              <div>
                <b>{{ barang.kodeBarang || t('form.newMaterial') }}</b>
                <small>{{
                  barang.uraian || t('noticeForm.uraianEmpty')
                }}</small>
              </div>
            </div>
            <div class="barang-summary">
              <span
                ><b>{{ barang.jumlahSatuan || 0 }}</b>
                {{
                  barang.kodeSatuanBarang || t('noticeForm.unitDefault')
                }}</span
              >
              <span
                ><b
                  >Rp
                  {{
                    Number(barang.nilaiBarang || 0).toLocaleString('id-ID')
                  }}</b
                ></span
              >
              <button
                class="row-delete"
                @click.stop="removeRow('barang', index)"
              >
                {{ t('common.delete') }}
              </button>
            </div>
          </header>
          <div
            v-if="expandedRow === index"
            class="barang-body"
          >
            <div class="collection-table">
              <table>
                <thead>
                  <tr>
                    <th>{{ t('noticeForm.fieldCol') }}</th>
                    <th>{{ t('noticeForm.valueCol') }}</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="column in collectionColumnsForBc(
                      form.bcCode,
                      'barang',
                    )"
                    :key="column"
                  >
                    <td>{{ tr(column) }}</td>
                    <td>
                      <SearchableSelect
                        v-if="isSelectField(column)"
                        v-model="barang[column]"
                        :options="selectOptions(column)"
                        :placeholder="tr(column)"
                      />
                      <input
                        v-else
                        v-model="barang[column]"
                        :placeholder="tr(column)"
                      />
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div
              v-if="enabledSubKeys.includes('barangTarif')"
              class="sub-section"
            >
              <div class="sub-section-head">
                <div>
                  <small>{{ t('noticeForm.subCollection') }}</small>
                  <h4>{{ activeSubSchemas.barangTarif.label }}</h4>
                </div>
                <button
                  class="ui-btn light"
                  @click="addSubRow(index, 'barangTarif')"
                >
                  + {{ t('noticeForm.addTarif') }}
                </button>
              </div>
              <div
                v-if="!subRows('barang', index, 'barangTarif').length"
                class="schema-empty outline"
              >
                <b>{{ t('noticeForm.noTarif') }}</b>
                <span>{{ t('noticeForm.noTarifHint') }}</span>
              </div>
              <div
                v-else
                class="collection-table"
              >
                <table>
                  <thead>
                    <tr>
                      <th>{{ t('noticeForm.noCol') }}</th>
                      <th
                        v-for="column in activeSubSchemas.barangTarif.columns"
                        :key="column"
                      >
                        {{ tr(column) }}
                      </th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr
                      v-for="(sub, subIndex) in subRows(
                        'barang',
                        index,
                        'barangTarif',
                      )"
                      :key="subIndex"
                    >
                      <td>{{ subIndex + 1 }}</td>
                      <td
                        v-for="column in activeSubSchemas.barangTarif.columns"
                        :key="column"
                      >
                        <SearchableSelect
                          v-if="isSelectField(column)"
                          v-model="sub[column]"
                          :options="selectOptions(column)"
                          :placeholder="tr(column)"
                        />
                        <input
                          v-else
                          v-model="sub[column]"
                          :placeholder="tr(column)"
                        />
                      </td>
                      <td>
                        <button
                          class="row-delete"
                          @click="removeSubRow(index, 'barangTarif', subIndex)"
                        >
                          {{ t('common.delete') }}
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
            <div
              v-if="barang.bahanBaku"
              class="sub-section"
            >
              <div class="sub-section-head">
                <div>
                  <small>{{ t('noticeForm.subCollection') }}</small>
                  <h4>{{ activeSubSchemas.bahanBaku.label }}</h4>
                </div>
                <button
                  class="ui-btn light"
                  @click="addSubRow(index, 'bahanBaku')"
                >
                  + {{ t('noticeForm.addBahanBaku') }}
                </button>
              </div>
              <div
                v-if="!subRows('barang', index, 'bahanBaku').length"
                class="schema-empty outline"
              >
                <b>{{ t('noticeForm.noBahanBaku') }}</b>
                <span>{{ t('noticeForm.noBahanBakuHint') }}</span>
              </div>
              <div
                v-else
                class="collection-table"
              >
                <table>
                  <thead>
                    <tr>
                      <th>{{ t('noticeForm.noCol') }}</th>
                      <th
                        v-for="column in activeSubSchemas.bahanBaku.columns"
                        :key="column"
                      >
                        {{ tr(column) }}
                      </th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr
                      v-for="(sub, subIndex) in subRows(
                        'barang',
                        index,
                        'bahanBaku',
                      )"
                      :key="subIndex"
                    >
                      <td>{{ subIndex + 1 }}</td>
                      <td
                        v-for="column in activeSubSchemas.bahanBaku.columns"
                        :key="column"
                      >
                        <SearchableSelect
                          v-if="isSelectField(column)"
                          v-model="sub[column]"
                          :options="selectOptions(column)"
                          :placeholder="tr(column)"
                        />
                        <input
                          v-else
                          v-model="sub[column]"
                          :placeholder="tr(column)"
                        />
                      </td>
                      <td>
                        <button
                          class="row-delete"
                          @click="removeSubRow(index, 'bahanBaku', subIndex)"
                        >
                          {{ t('common.delete') }}
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
            <div
              v-for="subKey in enabledSubKeys.filter(
                (key) => !['barangTarif', 'bahanBaku'].includes(key),
              )"
              :key="subKey"
              class="sub-section"
            >
              <div class="sub-section-head">
                <div>
                  <small>{{ t('noticeForm.subCollection') }}</small>
                  <h4>{{ activeSubSchemas[subKey].label }}</h4>
                </div>
                <button
                  class="ui-btn light"
                  @click="addSubRow(index, subKey)"
                >
                  +
                  {{
                    t('noticeForm.addTarifLabel', {
                      label: activeSubSchemas[subKey].label,
                    })
                  }}
                </button>
              </div>
              <div
                v-if="!subRows('barang', index, subKey).length"
                class="schema-empty outline"
              >
                <b>{{
                  t('noticeForm.belumAda', {
                    label: activeSubSchemas[subKey].label,
                  })
                }}</b>
              </div>
              <div
                v-else
                class="collection-table"
              >
                <table>
                  <thead>
                    <tr>
                      <th>{{ t('noticeForm.noCol') }}</th>
                      <th
                        v-for="column in activeSubSchemas[subKey].columns"
                        :key="column"
                      >
                        {{ tr(column) }}
                      </th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr
                      v-for="(sub, subIndex) in subRows(
                        'barang',
                        index,
                        subKey,
                      )"
                      :key="subIndex"
                    >
                      <td>{{ subIndex + 1 }}</td>
                      <td
                        v-for="column in activeSubSchemas[subKey].columns"
                        :key="column"
                      >
                        <SearchableSelect
                          v-if="isSelectField(column)"
                          v-model="sub[column]"
                          :options="selectOptions(column)"
                          :placeholder="tr(column)"
                        />
                        <input
                          v-else
                          v-model="sub[column]"
                          :placeholder="tr(column)"
                        />
                      </td>
                      <td>
                        <button
                          class="row-delete"
                          @click="removeSubRow(index, subKey, subIndex)"
                        >
                          {{ t('common.delete') }}
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </article>
      </div>
    </section>

    <section
      v-else-if="activeTab === 'pungutan' || activeTab === 'jaminan'"
      class="schema-panel collection-panel"
    >
      <div class="section-heading">
        <div>
          <h3>{{ tr(collectionConfig[activeTab].label) }}</h3>
          <p>{{ t('noticeForm.descTail') }} {{ selectedType?.label }}</p>
        </div>
        <button
          class="ui-btn primary"
          @click="addRow(activeCollection)"
        >
          +
          {{
            t('noticeForm.addTarifLabel', {
              label: tr(collectionConfig[activeTab].label),
            })
          }}
        </button>
      </div>
      <div
        v-if="activeTab === 'pungutan' && rows('pungutan').length"
        class="schema-stats single"
      >
        <div>
          <span>{{ t('noticeForm.totalPungutan') }}</span
          ><b>Rp {{ pungutanTotals.toLocaleString('id-ID') }}</b>
        </div>
      </div>
      <div
        v-if="activeTab === 'jaminan' && rows('jaminan').length"
        class="schema-stats single"
      >
        <div>
          <span>{{ t('noticeForm.totalJaminan') }}</span
          ><b>Rp {{ jaminanTotals.toLocaleString('id-ID') }}</b>
        </div>
      </div>
      <div
        v-if="!rows(activeTab).length"
        class="schema-empty"
      >
        <b>{{
          t('noticeForm.belumAda', {
            label: tr(collectionConfig[activeTab].label),
          })
        }}</b>
        <span>{{ t('noticeForm.noBarangHint') }}</span>
        <button
          class="ui-btn light"
          @click="addRow({ key: activeTab, ...collectionConfig[activeTab] })"
        >
          + {{ t('noticeForm.addData') }}
        </button>
      </div>
      <div
        v-else
        class="collection-table"
      >
        <table>
          <thead>
            <tr>
              <th>{{ t('noticeForm.noCol') }}</th>
              <th
                v-for="column in activeCollection.columns"
                :key="column"
              >
                {{ tr(column) }}
              </th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(row, index) in rows(activeTab)"
              :key="index"
            >
              <td>{{ index + 1 }}</td>
              <td
                v-for="column in activeCollection.columns"
                :key="column"
              >
                <SearchableSelect
                  v-if="isSelectField(column)"
                  v-model="row[column]"
                  :options="selectOptions(column)"
                  :placeholder="tr(column)"
                />
                <input
                  v-else
                  v-model="row[column]"
                  :placeholder="tr(column)"
                />
              </td>
              <td>
                <button
                  class="row-delete"
                  @click="removeRow(activeTab, index)"
                >
                  {{ t('common.delete') }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section
      v-else
      class="schema-panel collection-panel"
    >
      <div class="section-heading">
        <div>
          <h3>{{ tr(collectionConfig[activeTab].label) }}</h3>
          <p>{{ t('noticeForm.descTail') }} {{ selectedType?.label }}</p>
        </div>
        <button
          class="ui-btn primary"
          @click="addRow(activeCollection)"
        >
          +
          {{
            t('noticeForm.addTarifLabel', {
              label: tr(collectionConfig[activeTab].label),
            })
          }}
        </button>
      </div>
      <div
        v-if="errors[activeTab]"
        class="form-alert"
      >
        {{ errors[activeTab] }}
      </div>
      <div
        v-if="!rows(activeTab).length"
        class="schema-empty"
      >
        <b>{{
          t('noticeForm.belumAda', {
            label: tr(collectionConfig[activeTab].label),
          })
        }}</b>
        <span>{{ t('noticeForm.noBarangHint') }}</span>
        <button
          class="ui-btn light"
          @click="addRow(activeCollection)"
        >
          + {{ t('noticeForm.addData') }}
        </button>
      </div>
      <div
        v-else
        class="collection-table"
      >
        <table>
          <thead>
            <tr>
              <th>{{ t('noticeForm.noCol') }}</th>
              <th
                v-for="column in activeCollection.columns"
                :key="column"
              >
                {{ tr(column) }}
              </th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(row, index) in rows(activeTab)"
              :key="index"
            >
              <td>{{ index + 1 }}</td>
              <td
                v-for="column in activeCollection.columns"
                :key="column"
              >
                <SearchableSelect
                  v-if="isSelectField(column)"
                  v-model="row[column]"
                  :options="selectOptions(column)"
                  :placeholder="tr(column)"
                />
                <input
                  v-else
                  v-model="row[column]"
                  :placeholder="tr(column)"
                />
              </td>
              <td>
                <button
                  class="row-delete"
                  @click="removeRow(activeTab, index)"
                >
                  {{ t('common.delete') }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <template #footer>
      <span class="autosave-note">{{ t('noticeForm.autosaveNote') }}</span>
      <button
        class="ui-btn light"
        :disabled="submitting"
        @click="emit('close')"
      >
        {{ t('common.cancel') }}
      </button>
      <button
        class="ui-btn light"
        :disabled="submitting"
        @click="submit('Draft')"
      >
        {{ submitting ? t('noticeForm.saving') : t('noticeForm.saveDraft') }}
      </button>
      <button
        class="ui-btn primary"
        :disabled="submitting"
        @click="submit('Submitted')"
      >
        {{ t('noticeForm.validateSubmit') }}
      </button>
    </template>
  </BaseModal>
</template>

<style scoped>
.bc-type-display {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  background: var(--bg-subtle, #f5f7fb);
  padding: 0.5rem 0.75rem;
  border-radius: 0.5rem;
  border: 1px solid var(--border-light, #e2e8f0);
  min-width: 200px;
}

.bc-type-display span {
  font-size: 0.65rem;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: var(--text-muted, #64748b);
}

.bc-type-display b {
  font-size: 0.9rem;
  color: var(--text-primary, #1e293b);
}

.bc-type-display small {
  font-size: 0.7rem;
  color: var(--text-muted, #64748b);
  font-style: italic;
}

.notice-kind small {
  display: inline-flex;
  align-items: center;
}

.notice-kind small .edit-indicator {
  color: var(--accent, #3b82f6);
  font-weight: 500;
}

.schema-form-head {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 1rem 1.5rem;
  background: var(--bg-card, #ffffff);
  border-bottom: 1px solid var(--border-light, #e2e8f0);
  flex-wrap: wrap;
}

.notice-kind {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.notice-kind > span {
  width: auto;
  min-width: 38px;
  height: 38px;
  padding: 0 12px;
  font-size: 1.25rem;
  line-height: 1;
  white-space: nowrap;
  letter-spacing: 0.02em;
}

.notice-kind div {
  display: flex;
  flex-direction: column;
}

.notice-kind small {
  font-size: 0.6rem;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: var(--text-muted, #64748b);
}

.notice-kind b {
  font-size: 0.95rem;
  color: var(--text-primary, #1e293b);
}

.schema-badge {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.3rem 0.75rem;
  background: var(--bg-subtle, #f5f7fb);
  border-radius: 2rem;
  font-size: 0.75rem;
}

.schema-badge b {
  color: var(--text-primary, #1e293b);
}

.schema-badge span {
  color: var(--text-muted, #64748b);
}

.schema-badge small {
  background: var(--accent, #3b82f6);
  color: white;
  padding: 0.1rem 0.5rem;
  border-radius: 1rem;
  font-weight: 600;
}

@media (max-width: 768px) {
  .schema-form-head {
    flex-direction: column;
    align-items: stretch;
    gap: 0.75rem;
    padding: 0.75rem 1rem;
  }

  .notice-kind {
    justify-content: center;
  }

  .schema-badge {
    margin-left: 0;
    justify-content: center;
    flex-wrap: wrap;
  }

  .bc-type-display {
    min-width: unset;
  }
}
</style>
