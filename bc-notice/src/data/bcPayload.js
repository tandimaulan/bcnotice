const numericFields = new Set([
  'asuransi',
  'biayaPengurang',
  'biayaTambahan',
  'bruto',
  'cif',
  'cifRupiah',
  'diskon',
  'fob',
  'freight',
  'hargaEkspor',
  'hargaPatokan',
  'hargaPenyerahan',
  'hargaPerolehan',
  'hargaSatuan',
  'isiPerKemasan',
  'jumlahContainer20',
  'jumlahContainer40',
  'jumlahKemasan',
  'jumlahKontainer',
  'jumlahRealisasi',
  'jumlahSatuan',
  'ndpbm',
  'netto',
  'nilaiBarang',
  'nilaiBayar',
  'nilaiDanaSawit',
  'nilaiFasilitas',
  'nilaiJaminan',
  'nilaiJasa',
  'nilaiMaklon',
  'nilaiPungutan',
  'nilaiSudahDilunasi',
  'nilaiTambah',
  'tarif',
  'tarifFasilitas',
  'totalDanaSawit',
  'uangMuka',
  'vd',
  'volume',
])

const sequenceFields = {
  barang: 'seriBarang',
  entitas: 'seriEntitas',
  dokumen: 'seriDokumen',
  kemasan: 'seriKemasan',
  kontainer: 'seriKontainer',
  pengangkut: 'seriPengangkut',
  bankDevisa: 'seriBank',
}

const uiFields = new Set([
  'bcCode',
  'bcType',
  'collections',
  'completedPercent',
  'flow',
  'formNo',
  'id',
  'invoice',
  'itemCount',
  'partner',
  'status',
  'updated',
  'value',
])

function normalizeReference(value) {
  if (typeof value !== 'string') return value
  const match = value.match(/^([^\s]+)\s+-\s+/)
  return match ? match[1] : value.trim()
}

function normalizeObject(source) {
  return Object.fromEntries(
    Object.entries(source ?? {})
      .filter(
        ([key, value]) => !uiFields.has(key) && value !== '' && value != null,
      )
      .map(([key, value]) => {
        if (Array.isArray(value)) return [key, value.map(normalizeObject)]
        if (value && typeof value === 'object')
          return [key, normalizeObject(value)]
        if (numericFields.has(key)) {
          const number = Number(value)
          return [key, Number.isFinite(number) ? number : value]
        }
        return [key, normalizeReference(value)]
      }),
  )
}

function withSequences(collection, rows, bcCode) {
  const sequence = sequenceFields[collection]
  return (rows ?? []).map((row, index) => {
    const normalized = normalizeObject(row)
    if (
      sequence &&
      (normalized[sequence] === undefined || normalized[sequence] === '')
    ) {
      normalized[sequence] = index + 1
    }
    if (collection === 'jaminan') normalized.idJaminan ??= String(index + 1)
    if (
      collection === 'pengangkut' &&
      ['261', '262'].includes(String(bcCode))
    ) {
      normalized.idPengangkut ??= String(index + 1)
    }
    if (collection === 'barang') {
      normalized.barangTarif = (normalized.barangTarif ?? []).map((tarif) => ({
        ...tarif,
        seriBarang: normalized.seriBarang,
      }))
      normalized.bahanBaku = (normalized.bahanBaku ?? []).map(
        (bahan, bahanIndex) => ({
          ...bahan,
          seriBarang: normalized.seriBarang,
          seriBahanBaku: bahan.seriBahanBaku ?? bahanIndex + 1,
          ...(['25', '261', '262', '27'].includes(String(bcCode)) &&
          !bahan.bahanBakuTarif
            ? { bahanBakuTarif: [] }
            : {}),
        }),
      )
      normalized.barangSpekKhusus = (normalized.barangSpekKhusus ?? []).map(
        (spek, spekIndex) => ({
          ...spek,
          seriBarangSpekKhusus: spek.seriBarangSpekKhusus ?? spekIndex + 1,
        }),
      )
    }
    return normalized
  })
}

export function toBcPayload(form) {
  const payload = normalizeObject(form)
  Object.entries(form.collections ?? {}).forEach(([collection, rows]) => {
    payload[collection] = withSequences(collection, rows, form.bcCode)
  })
  payload.kodeDokumen = String(form.bcCode)
  payload.asalData ??= 'S'
  return payload
}
