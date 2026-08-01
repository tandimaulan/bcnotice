export const bcTypes = [
  {
    code: '23',
    label: 'BC 2.3',
    flows: ['arrival'],
    flow: 'arrival',
    name: 'Pemasukan ke TPB',
  },
  {
    code: '25',
    label: 'BC 2.5',
    flows: ['shipping'],
    flow: 'shipping',
    name: 'Pengeluaran dari TPB',
  },
  {
    code: '261',
    label: 'BC 2.6.1',
    flows: ['shipping'],
    flow: 'shipping',
    name: 'Pengeluaran sementara',
  },
  {
    code: '262',
    label: 'BC 2.6.2',
    flows: ['arrival'],
    flow: 'arrival',
    name: 'Pemasukan kembali',
  },
  {
    code: '27',
    label: 'BC 2.7',
    flows: ['shipping', 'arrival'],
    flow: 'shipping',
    name: 'Perpindahan antar TPB',
  },
  {
    code: '30',
    label: 'BC 3.0',
    flows: ['shipping'],
    flow: 'shipping',
    name: 'Pemberitahuan ekspor',
  },
  {
    code: '40',
    label: 'BC 4.0',
    flows: ['arrival'],
    flow: 'arrival',
    name: 'Pemasukan barang lokal',
  },
  {
    code: '41',
    label: 'BC 4.1',
    flows: ['shipping'],
    flow: 'shipping',
    name: 'Pengeluaran barang lokal',
  },
]

export const bcTypesForFlow = (flow) =>
  bcTypes.filter((item) => item.flows.includes(flow))

const field = (key, label, type = 'text', options = [], required = true) => ({
  key,
  label,
  type,
  options,
  required,
})

export const commonHeaderFields = [
  field('nomorAju', 'Nomor Pengajuan (26 karakter)'),
  field('kodeKantor', 'Kantor Pabean', 'select', [
    '050100 - Bekasi',
    '040300 - Tanjung Priok',
    '050700 - Cikarang',
  ]),
  field('tanggalAju', 'Tanggal Pengajuan', 'date'),
  field('kodeValuta', 'Valuta', 'select', ['IDR', 'USD', 'JPY', 'EUR']),
  field('bruto', 'Berat Kotor / Bruto (Kg)', 'number'),
  field('netto', 'Berat Bersih / Netto (Kg)', 'number'),
  field('jumlahKontainer', 'Jumlah Kontainer', 'number', [], false),
  field('hargaPenyerahan', 'Harga Penyerahan', 'number'),
]

export const bcSpecificFields = {
  23: [
    field('kodeKantorBongkar', 'Kantor Pabean Bongkar'),
    field('kodePelMuat', 'Pelabuhan Muat'),
    field('kodePelBongkar', 'Pelabuhan Bongkar'),
    field('tanggalTiba', 'Perkiraan Tanggal Tiba', 'date'),
    field('kodeIncoterm', 'Incoterm', 'select', ['FOB', 'CIF', 'CFR']),
    field('cif', 'Nilai CIF', 'number'),
  ],
  25: [
    field('kodeJenisTpb', 'Jenis TPB', 'select', [
      '1 - Kawasan Berikat',
      '2 - Gudang Berikat',
      '7 - PLB',
    ]),
    field('kodeTujuanPengiriman', 'Tujuan Pengiriman'),
    field('kodeCaraBayar', 'Cara Bayar'),
    field('kodeLokasiBayar', 'Lokasi Bayar', 'select', [
      '1 - Bank',
      '2 - Pos',
      '3 - Kantor Pabean',
      '4 - NTPN',
    ]),
    field('volume', 'Volume (m3)', 'number'),
    field('cif', 'Nilai CIF', 'number'),
  ],
  261: [
    field('kodeTujuanPengiriman', 'Tujuan Pengiriman'),
    field('nilaiBarang', 'Nilai Barang', 'number'),
    field('uangMuka', 'Uang Muka', 'number'),
    field('vd', 'Voluntary Declaration', 'number'),
    field('biayaTambahan', 'Biaya Tambahan', 'number'),
    field('biayaPengurang', 'Biaya Pengurang', 'number'),
  ],
  262: [
    field('kodeTujuanPemasukan', 'Tujuan Pemasukan'),
    field('nilaiBarang', 'Nilai Barang', 'number'),
    field('uangMuka', 'Uang Muka', 'number'),
    field('vd', 'Voluntary Declaration', 'number'),
    field('biayaTambahan', 'Biaya Tambahan', 'number'),
    field('biayaPengurang', 'Biaya Pengurang', 'number'),
  ],
  27: [
    field('kodeKantorTujuan', 'Kantor Pabean Tujuan'),
    field('kodeTujuanPengiriman', 'Tujuan Pengiriman', 'select', [
      '1 - Penyerahan BKP',
      '2 - Penyerahan JKP',
      '3 - Retur',
      '4 - Non Penyerahan',
      '5 - Lainnya',
    ]),
    field('kodeJenisTpb', 'Jenis TPB', 'select', [
      '1 - Kawasan Berikat',
      '2 - Gudang Berikat',
      '7 - PLB',
    ]),
    field('kodeTps', 'TPS'),
    field('nilaiJasa', 'Nilai Jasa', 'number'),
    field('cif', 'Nilai CIF', 'number'),
  ],
  30: [
    field('kodeJenisEkspor', 'Jenis Ekspor'),
    field('kodeKategoriEkspor', 'Kategori Ekspor'),
    field('kodeNegaraTujuan', 'Negara Tujuan', 'select', [
      'VN - Vietnam',
      'JP - Jepang',
      'TH - Thailand',
      'US - Amerika Serikat',
    ]),
    field('kodePelEkspor', 'Pelabuhan Ekspor'),
    field('tanggalEkspor', 'Perkiraan Tanggal Ekspor', 'date'),
    field('fob', 'Nilai FOB', 'number'),
  ],
  40: [
    field('kodeJenisTpb', 'Jenis TPB', 'select', [
      '1 - Kawasan Berikat',
      '2 - Gudang Berikat',
      '7 - PLB',
    ]),
    field('kodeTujuanPengiriman', 'Tujuan Pengiriman'),
    field('volume', 'Volume (m3)', 'number'),
    field('nilaiJasa', 'Nilai Jasa', 'number'),
    field('uangMuka', 'Uang Muka', 'number'),
  ],
  41: [
    field('kodeJenisTpb', 'Jenis TPB', 'select', [
      '1 - Kawasan Berikat',
      '2 - Gudang Berikat',
      '7 - PLB',
    ]),
    field('kodeTujuanPengiriman', 'Tujuan Pengiriman'),
    field('kodeLokasiBayar', 'Lokasi Bayar'),
    field('kodePembayar', 'Pembayar'),
    field('volume', 'Volume (m3)', 'number'),
    field('nilaiBarang', 'Nilai Barang', 'number'),
  ],
}

export const collectionConfig = {
  barang: {
    label: 'Barang',
    columns: [
      'kodeBarang',
      'uraian',
      'posTarif',
      'jumlahSatuan',
      'kodeSatuanBarang',
      'netto',
      'nilaiBarang',
    ],
  },
  entitas: {
    label: 'Entitas',
    columns: ['kodeEntitas', 'namaEntitas', 'nomorIdentitas', 'alamatEntitas'],
  },
  dokumen: {
    label: 'Dokumen',
    columns: ['kodeDokumen', 'nomorDokumen', 'tanggalDokumen'],
  },
  kemasan: {
    label: 'Kemasan',
    columns: ['kodeJenisKemasan', 'merkKemasan', 'jumlahKemasan'],
  },
  kontainer: {
    label: 'Kontainer',
    columns: ['nomorKontainer', 'kodeUkuranKontainer', 'kodeJenisKontainer'],
  },
  pengangkut: {
    label: 'Pengangkut',
    columns: ['namaPengangkut', 'nomorPengangkut', 'kodeCaraAngkut'],
  },
  pungutan: {
    label: 'Pungutan',
    columns: ['kodeJenisPungutan', 'kodeFasilitasTarif', 'nilaiPungutan'],
  },
  jaminan: {
    label: 'Jaminan',
    columns: [
      'kodeJenisJaminan',
      'nomorJaminan',
      'tanggalJatuhTempo',
      'nilaiJaminan',
    ],
  },
  bankDevisa: { label: 'Bank Devisa', columns: ['kodeBank', 'namaBank'] },
  kesiapanBarang: {
    label: 'Kesiapan Barang',
    columns: [
      'lokasiSiapPeriksa',
      'namaPic',
      'nomorTelpPic',
      'waktuSiapPeriksa',
    ],
  },
}

export const collectionsByBc = {
  23: ['barang', 'entitas', 'dokumen', 'kemasan', 'kontainer', 'pengangkut'],
  25: ['barang', 'entitas', 'dokumen', 'kemasan', 'kontainer', 'pengangkut'],
  261: [
    'barang',
    'entitas',
    'dokumen',
    'kemasan',
    'kontainer',
    'pengangkut',
    'jaminan',
    'pungutan',
  ],
  262: [
    'barang',
    'entitas',
    'dokumen',
    'kemasan',
    'kontainer',
    'pengangkut',
    'jaminan',
    'pungutan',
  ],
  27: [
    'barang',
    'entitas',
    'dokumen',
    'kemasan',
    'kontainer',
    'pengangkut',
    'pungutan',
  ],
  30: [
    'barang',
    'entitas',
    'dokumen',
    'kemasan',
    'kontainer',
    'pengangkut',
    'bankDevisa',
    'kesiapanBarang',
  ],
  40: [
    'barang',
    'entitas',
    'dokumen',
    'kemasan',
    'kontainer',
    'pengangkut',
    'pungutan',
  ],
  41: ['barang', 'entitas', 'dokumen', 'kemasan', 'kontainer', 'pengangkut'],
}
export const selectionOptions = {
  negara: [
    'ID - Indonesia',
    'VN - Vietnam',
    'JP - Jepang',
    'TH - Thailand',
    'US - Amerika Serikat',
    'CN - China',
    'MY - Malaysia',
    'SG - Singapura',
  ],
  incoterm: ['FOB', 'CIF', 'CFR', 'EXW', 'FCA', 'CPT', 'DAP'],
  caraBayar: ['1 - Tunai', '2 - Biasa', '3 - Berkala', '9 - Gabungan/Lainnya'],
  caraAngkut: [
    '1 - Laut',
    '2 - Kereta Api',
    '3 - Darat',
    '4 - Udara',
    '5 - Pos',
    '6 - Multimoda',
    '7 - Instalasi/Pipa',
    '8 - Perairan',
    '9 - Lainnya',
  ],
  jenisTpb: [
    '1 - Kawasan Berikat',
    '2 - Gudang Berikat',
    '3 - TPPB',
    '4 - TBB',
    '5 - TLB',
    '6 - KDUB',
    '7 - PLB',
    '8 - Lainnya',
  ],
  tujuanPengiriman: [
    '1 - Penyerahan BKP',
    '2 - Penyerahan JKP',
    '3 - Retur',
    '4 - Non Penyerahan',
    '5 - Lainnya',
  ],
  tujuanPemasukan: [
    '1 - Dipasukan kembali',
    '2 - Dikembalikan ke TPB',
    '3 - Dipasukan untuk diolah',
    '4 - Lainnya',
  ],
  jenisImpor: [
    '1 - Untuk dipakai',
    '2 - Untuk ditimbun',
    '3 - Untuk diekspor',
    '4 - Dipasukan kembali',
  ],
  jenisProsedur: [
    '1 - Impormal',
    '2 - Job Order',
    '3 - Subkontrak',
    '4 - IP',
    '5 - Lainnya',
  ],
  kategoriEkspor: [
    '1 - Ekspor Biasa',
    '2 - Ekspor Fasilitas',
    '3 - Ekspor SDA',
    '4 - Re-ekspor',
  ],
  statusPengusaha: [
    '1 - KOPERASI',
    '2 - PMDN (MIGAS)',
    '3 - PMDN (NON MIGAS)',
    '4 - PMA (MIGAS)',
    '5 - PMA (NON MIGAS)',
    '6 - BUMN',
    '7 - BUMD',
    '8 - PERORANGAN',
    '9 - UMKM',
    '10 - LAINNYA',
  ],
  jenisIdentitas: [
    '2 - Paspor',
    '3 - KTP',
    '4 - Lainnya',
    '5 - NPWP 15 Digit',
    '6 - NPWP 16 Digit',
  ],
  fasilitasTarif: [
    '1 - Dibayar',
    '2 - Tidak dipungut',
    '3 - Ditangguhkan',
    '5 - Dibebaskan',
    '6 - Sudah Dilunasi',
    '7 - VT',
    '8 - PPn BM DTP',
  ],
  jenisTarif: ['1 - Advalorum', '2 - Spesifik'],
  jenisPungutan: ['BM', 'PPH', 'PPN', 'PPnBM'],
  jenisKemasan: [
    'CT - Carton',
    'PL - Pallet',
    'BX - Box',
    'BG - Bag',
    'DR - Drum',
    'PK - Pack',
  ],
  tipeKontainer: [
    '1 - General/Dry Cargo',
    '2 - Tunnel Type',
    '3 - Open Top Steel',
    '4 - Flat Rack',
    '5 - Reefer',
    '6 - Barge Container',
    '7 - Bulk Container',
    '8 - Isotank',
    '99 - Lain-lain',
  ],
  ukuranKontainer: ['20', '40', '45', '60'],
  jenisKontainer: ['4 - Empty', '7 - LCL', '8 - FCL'],
  satuanBarang: ['PCE', 'KGM', 'SET', 'MTR', 'LTR', 'PR'],
  ascii: ['S'],
  tutupPu: ['11 - BC 1.1', '12 - BC 1.2', '14 - BC 1.4'],
  lokasiBayar: ['1 - Bank', '2 - Pos', '3 - Kantor Pabean', '4 - NTPN'],
}

export const getOptions = (key) => selectionOptions[key] ?? []

export const docTypeByBc = {
  23: '23',
  25: '25',
  261: '261',
  262: '262',
  27: '27',
  30: '30',
  40: '40',
  41: '41',
}

export const baranPriceFields = [
  'cif',
  'cifRupiah',
  'hargaSatuan',
  'nilaiBarang',
  'netto',
]
export const itemSubSchemas = {
  barangTarif: {
    label: 'Tarif & Fasilitas',
    columns: [
      'kodeJenisPungutan',
      'kodeJenisTarif',
      'tarif',
      'kodeFasilitasTarif',
      'kodeSatuanBarang',
      'jumlahSatuan',
      'nilaiBayar',
      'nilaiFasilitas',
    ],
  },
  bahanBaku: {
    label: 'Bahan Baku',
    columns: [
      'kodeBarang',
      'uraianBarang',
      'posTarif',
      'kodeAsalBahanBaku',
      'jumlahSatuan',
      'kodeSatuanBarang',
      'nilaiJasa',
    ],
  },
}

export const bcSummaries = {
  23: ['barang', 'entitas', 'dokumen', 'pengangkut'],
  25: ['barang', 'entitas', 'dokumen'],
  261: ['barang', 'entitas', 'pungutan', 'jaminan'],
  262: ['barang', 'entitas', 'pungutan', 'jaminan'],
  27: ['barang', 'entitas', 'pungutan'],
  30: ['barang', 'bankDevisa', 'kesiapanBarang'],
  40: ['barang', 'entitas', 'pungutan'],
  41: ['barang', 'entitas'],
}

export const numericConversionField = (value) => {
  const parsed = Number(String(value ?? 0).replace(/[^0-9.-]/g, ''))
  return Number.isFinite(parsed) ? parsed : 0
}

export const totalize = (rows, key) =>
  (rows ?? []).reduce((sum, row) => sum + numericConversionField(row?.[key]), 0)
