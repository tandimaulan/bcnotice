import { reactive } from 'vue'
import { request } from '../api/http'

const cache = reactive({})
const loading = new Set()
const aliases = {
  kodeDokAsal: 'KODE_DOKUMEN',
  kodeKantorEkspor: 'KODE_KANTOR',
  kodeKantorMuat: 'KODE_KANTOR',
  kodeKantorPeriksa: 'KODE_KANTOR',
  kodeKantorBongkar: 'KODE_KANTOR',
  kodeKantorTujuan: 'KODE_KANTOR',
  kodeNegaraAsal: 'KODE_NEGARA',
  kodeNegaraTujuan: 'KODE_NEGARA',
  kodePelBongkar: 'KODE_PELABUHAN',
  kodePelEkspor: 'KODE_PELABUHAN',
  kodePelMuat: 'KODE_PELABUHAN',
  kodePelTransit: 'KODE_PELABUHAN',
  kodePelTujuan: 'KODE_PELABUHAN',
  kodeTujuanTpb: 'KODE_JENIS_TPB',
}

const referenceGroups = {
  kodeAsalBarang: 'BC01',
  kodeJenisTpb: 'BC36',
  kodeTujuanTpb: 'BC36',
  kodeKategoriEkspor: 'BC42',
  kodeSpekKhusus: 'BC56',
  kodeStatus: 'BC57',
}

const destinationGroups = {
  25: 'BC71',
  261: 'BC72',
  27: 'BC73',
  40: 'BC74',
  41: 'BC75',
  512: 'BC76',
  513: 'BC77',
  522: 'BC78',
}

const referenceColumns = new Set([
  'KODE_ASAL_BARANG',
  'KODE_BANK',
  'KODE_CARA_ANGKUT',
  'KODE_CARA_BAYAR',
  'KODE_CARA_DAGANG',
  'KODE_DAERAH_ASAL',
  'KODE_DOKUMEN',
  'KODE_ENTITAS',
  'KODE_FASILITAS',
  'KODE_FASILITAS_TARIF',
  'KODE_IJIN',
  'KODE_INCOTERM',
  'KODE_JENIS_API',
  'KODE_JENIS_EKSPOR',
  'KODE_JENIS_IDENTITAS',
  'KODE_JENIS_IMPOR',
  'KODE_JENIS_JAMINAN',
  'KODE_JENIS_KEMASAN',
  'KODE_JENIS_KONTAINER',
  'KODE_JENIS_PENGANGKUTAN',
  'KODE_JENIS_PROSEDUR',
  'KODE_JENIS_PUNGUTAN',
  'KODE_JENIS_TARIF',
  'KODE_JENIS_TPB',
  'KODE_KANTOR',
  'KODE_KATEGORI_BARANG',
  'KODE_KATEGORI_EKSPOR',
  'KODE_KONDISI_BARANG',
  'KODE_LOKASI_BAYAR',
  'KODE_NEGARA',
  'KODE_SATUAN_BARANG',
  'KODE_SPEK_KHUSUS',
  'KODE_STATUS',
  'KODE_TIPE_KONTAINER',
  'KODE_TUJUAN_PEMASUKAN',
  'KODE_TUJUAN_PENGIRIMAN',
  'KODE_TUTUP_PU',
  'KODE_UKURAN_KONTAINER',
  'KODE_VALUTA',
])

export function refcolName(field) {
  return (
    aliases[field] ?? field.replace(/([a-z0-9])([A-Z])/g, '$1_$2').toUpperCase()
  )
}

export function referenceGroup(field, bcCode) {
  if (field === 'kodeTujuanPengiriman') return destinationGroups[bcCode]
  return referenceGroups[field]
}

export function isReferenceField(field) {
  return referenceColumns.has(refcolName(field))
}

function cacheKey(field, bcCode) {
  return `${field}:${referenceGroup(field, bcCode) ?? ''}`
}

async function load(field, bcCode) {
  const key = cacheKey(field, bcCode)
  if (!isReferenceField(field) || cache[key] || loading.has(key)) return

  loading.add(key)
  try {
    const params = new URLSearchParams({ column: refcolName(field) })
    const refNob = referenceGroup(field, bcCode)
    if (refNob) params.set('refNob', refNob)
    cache[key] = await request(`/api/references?${params}`)
  } catch {
    cache[key] = []
  } finally {
    loading.delete(key)
  }
}

export function useRefcol(getBcCode = () => undefined) {
  function loadFields(fields) {
    const bcCode = String(getBcCode() ?? '')
    fields.filter(isReferenceField).forEach((field) => load(field, bcCode))
  }

  function options(field) {
    return cache[cacheKey(field, String(getBcCode() ?? ''))] ?? []
  }

  return { isReferenceField, loadFields, options }
}
