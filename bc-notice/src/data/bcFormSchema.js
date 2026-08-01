const words = (value) => value.trim().split(/\s+/)
const title = (key) =>
  key.replace(/([A-Z])/g, ' $1').replace(/^./, (c) => c.toUpperCase())

const numberFields = new Set(
  words(`
  asuransi bruto cif dasarPengenaanPajak fob freight hargaPenyerahan jumlahKontainer
  ndpbm netto nilaiBarang nilaiJasa nilaiMaklon totalDanaSawit biayaTambahan biayaPengurang
  uangMuka vd volume ppnPajak ppnbmPajak tarifPpnPajak tarifPpnbmPajak seri
  tarifFasilitas tarif nilaiBayar nilaiFasilitas nilaiSudahDilunasi nilaiPungutan
  nilaiJaminan hargaSatuan hargaEkspor hargaPatokan hargaPerolehan cifRupiah
  diskon isiPerKemasan jumlahRealisasi nilaiDanaSawit nilaiTambah
  kodeJenisPungutan kodeFasilitasTarif kodeJenisTarif kodeJenisBarang
  kodeSpekKhusus kodeJenisBagian kodeKategoriKonsolidator
  kodeJenisGudang kodeCaraStuffing kodeCaraBayar kodeCaraDagang kodeCaraAngkut
  kodeKategoriBarang kodeKategoriEkspor kodeKenaPajak kodeStatus kodeNegara
  kodeNegaraAsal kodeNegaraTujuan
`),
)
const integerFields = new Set(
  words(`
  seri jumlahKontainer jumlahKemasan jumlahSatuan jumlahRealisasi
  jumlahContainer20 jumlahContainer40
  seriDokumen seriKemasan seriKontainer seriPengangkut seriEntitas seriBarang
  seriBahanBaku seriBank seriBarangSpekKhusus
`),
)
const dateFields = new Set(
  words(`
  tanggalAju tanggalBc11 tanggalEkspor tanggalPeriksa tanggalTiba tanggalTtd tglAwalBerlaku
  tglAkhirBerlaku
  tanggalDaftarDokAsal tanggalBpj tanggalJaminan tanggalJatuhTempo
  tanggalIjinEntitas tanggalPkb tanggalDokumen
`),
)
const hiddenFields = new Set(['asalData', 'kodeDokumen', 'seri'])
const generatedFields = new Set(
  words(`
  idDokumen idPengangkut idJaminan idPungutan seriBarang seriEntitas seriDokumen
  seriKemasan seriKontainer seriPengangkut seriBank seriBahanBaku seriBarangSpekKhusus
`),
)

const headerProperties = {
  23: words(
    `asalData asuransi bruto cif fob freight hargaPenyerahan jabatanTtd jumlahKontainer kodeAsuransi kodeDokumen kodeIncoterm kodeKantor kodeKantorBongkar kodePelBongkar kodePelMuat kodePelTransit kodeTps kodeTujuanTpb kodeTutupPu kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju nomorBc11 posBc11 seri subposBc11 tanggalBc11 tanggalTiba tanggalTtd biayaTambahan biayaPengurang kodeKenaPajak`,
  ),
  25: words(
    `asalData bruto cif dasarPengenaanPajak disclaimer kodeJenisTpb hargaPenyerahan idPengguna jabatanTtd jumlahKontainer kodeCaraBayar kodeDokumen kodeKantor kodeLokasiBayar kodeTujuanPengiriman kodeValuta kotaTtd namaTtd ndpbm netto nomorAju seri tanggalAju tanggalTtd volume ppnPajak ppnbmPajak tarifPpnPajak tarifPpnbmPajak`,
  ),
  261: words(
    `asalData asuransi bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeTujuanPengiriman kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd biayaTambahan biayaPengurang vd uangMuka tempatStuffing tglAkhirBerlaku tglAwalBerlaku totalDanaSawit`,
  ),
  262: words(
    `asalData asuransi bruto cif disclaimer freight hargaPenyerahan jabatanTtd kodeDokumen kodeKantor kodeTujuanPemasukan kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd biayaTambahan biayaPengurang vd uangMuka`,
  ),
  27: words(
    `asalData asuransi bruto cif dasarPengenaanPajak disclaimer kodeJenisTpb freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeKantorTujuan kodeTps kodeTujuanPengiriman kodeTujuanTpb kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd biayaTambahan biayaPengurang vd uangMuka nilaiJasa ppnPajak ppnbmPajak tarifPpnPajak tarifPpnbmPajak`,
  ),
  30: words(
    `asalData asuransi bruto cif disclaimer flagCurah flagMigas fob freight idPengguna jabatanTtd jumlahKontainer kodeAsuransi kodeCaraBayar kodeCaraDagang kodeDokumen kodeIncoterm kodeJenisProsedur kodeJenisEkspor kodeJenisNilai kodeKantor kodeKantorEkspor kodeKantorMuat kodeKantorPeriksa kodeKategoriEkspor kodeLokasi kodeNegaraTujuan kodePelEkspor kodePelMuat kodePelTujuan kodePembayar kodeTps kodeValuta kotaTtd namaTtd ndpbm netto nilaiMaklon nomorAju seri tanggalAju tanggalEkspor tanggalPeriksa tanggalTtd totalDanaSawit flagBarkir kodeJenisPengangkutan`,
  ),
  40: words(
    `asalData asuransi bruto cif kodeJenisTpb freight hargaPenyerahan idPengguna jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeTujuanPengiriman kotaTtd namaTtd netto nik nomorAju seri tanggalAju tanggalTtd userPortal volume biayaTambahan biayaPengurang vd uangMuka nilaiJasa`,
  ),
  41: words(
    `asalData asuransi bruto cif dasarPengenaanPajak kodeJenisTpb kodeJenisImpor kodeJenisEkspor freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeLokasiBayar kodePembayar kodeTujuanPengiriman kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd volume biayaTambahan biayaPengurang vd uangMuka ppnPajak ppnbmPajak tarifPpnPajak tarifPpnbmPajak userPortal`,
  ),
}

const headerRequired = {
  23: words(
    `asalData asuransi bruto cif fob freight hargaPenyerahan jabatanTtd jumlahKontainer kodeAsuransi kodeDokumen kodeIncoterm kodeKantor kodeKantorBongkar kodePelBongkar kodePelMuat kodePelTransit kodeTps kodeTujuanTpb kodeTutupPu kodeValuta kotaTtd namaTtd ndpbm netto nilaiBarang nomorAju nomorBc11 posBc11 seri subposBc11 tanggalBc11 tanggalTiba tanggalTtd biayaTambahan biayaPengurang barang entitas kemasan dokumen pengangkut`,
  ),
  25: words(
    `asalData barang bruto cif disclaimer dokumen entitas hargaPenyerahan idPengguna jabatanTtd jumlahKontainer kemasan kodeCaraBayar kodeDokumen kodeJenisTpb kodeKantor kodeLokasiBayar kodeTujuanPengiriman kodeValuta kontainer kotaTtd namaTtd ndpbm netto nomorAju pengangkut seri tanggalAju tanggalTtd volume`,
  ),
  261: words(
    `asalData asuransi biayaTambahan biayaPengurang bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeTujuanPengiriman kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd tempatStuffing tglAkhirBerlaku tglAwalBerlaku totalDanaSawit barang dokumen entitas jaminan kemasan pengangkut pungutan uangMuka vd`,
  ),
  262: words(
    `asalData asuransi biayaTambahan biayaPengurang bruto cif disclaimer freight hargaPenyerahan jabatanTtd kodeDokumen kodeKantor kodeTujuanPemasukan kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd barang dokumen entitas jaminan kemasan kontainer pengangkut pungutan uangMuka vd`,
  ),
  27: words(
    `asalData asuransi biayaPengurang biayaTambahan bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeJenisTpb kodeKantor kodeKantorTujuan kodeTps kodeTujuanPengiriman kodeTujuanTpb kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nilaiJasa nomorAju seri tanggalAju tanggalTtd barang dokumen entitas kemasan kontainer pengangkut pungutan uangMuka vd`,
  ),
  30: words(
    `asuransi bruto flagBarkir flagMigas fob freight jabatanTtd jumlahKontainer kodeAsuransi kodeCaraBayar kodeJenisEkspor kodeJenisPengangkutan kodeKantor kodeKantorEkspor kodeKantorMuat kodeKategoriEkspor kodeLokasi kodePelEkspor kodePelMuat kodePelTujuan kodeValuta kotaTtd namaTtd ndpbm netto nomorAju tanggalPeriksa tanggalTtd barang entitas kemasan kontainer dokumen pengangkut bankDevisa kesiapanBarang`,
  ),
  40: words(
    `asalData bruto kodeJenisTpb hargaPenyerahan jabatanTtd kodeDokumen kodeKantor kodeTujuanPengiriman kotaTtd namaTtd netto nomorAju seri tanggalAju tanggalTtd entitas pengangkut kemasan pungutan barang`,
  ),
  41: words(
    `asalData asuransi bruto cif kodeJenisTpb freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeLokasiBayar kodePembayar kodeTujuanPengiriman kotaTtd namaTtd netto nilaiBarang nomorAju seri tanggalAju tanggalTtd userPortal volume biayaTambahan biayaPengurang entitas dokumen pengangkut kemasan barang`,
  ),
}

const headerOrder = {
  23: words(
    `asalData asuransi bruto cif fob freight hargaPenyerahan jabatanTtd jumlahKontainer kodeAsuransi kodeIncoterm kodeKantor kodeKantorBongkar kodePelBongkar kodePelMuat kodePelTransit kodeTps kodeTujuanTpb kodeTutupPu kodeValuta kotaTtd namaTtd ndpbm netto nilaiBarang nomorAju nomorBc11 posBc11 subposBc11 tanggalBc11 tanggalTiba tanggalTtd biayaTambahan biayaPengurang kodeKenaPajak`,
  ),
  25: words(
    `asalData bruto cif dasarPengenaanPajak disclaimer kodeJenisTpb hargaPenyerahan idPengguna jabatanTtd jumlahKontainer kodeCaraBayar kodeLokasiBayar kodeTujuanPengiriman kodeValuta kodeKantor kotaTtd namaTtd ndpbm netto nomorAju seri tanggalAju tanggalTtd volume ppnPajak ppnbmPajak tarifPpnPajak tarifPpnbmPajak kodeDokumen`,
  ),
  261: words(
    `asalData asuransi bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeTujuanPengiriman kodeValuta kodeKantor kodeDokumen kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd tempatStuffing tglAkhirBerlaku tglAwalBerlaku totalDanaSawit uangMuka vd biayaTambahan biayaPengurang`,
  ),
  262: words(
    `asalData asuransi bruto cif disclaimer freight hargaPenyerahan jabatanTtd kodeTujuanPemasukan kodeValuta kodeKantor kodeDokumen kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd uangMuka vd biayaTambahan biayaPengurang`,
  ),
  27: words(
    `asalData asuransi bruto cif dasarPengenaanPajak disclaimer kodeJenisTpb freight hargaPenyerahan jabatanTtd jumlahKontainer kodeKantorTujuan kodeTps kodeTujuanPengiriman kodeTujuanTpb kodeValuta kodeKantor kodeDokumen kotaTtd namaTtd ndpbm netto nik nilaiBarang nilaiJasa nomorAju seri tanggalAju tanggalTtd uangMuka vd biayaTambahan biayaPengurang`,
  ),
  30: words(
    `asalData asuransi bruto cif disclaimer fob freight idPengguna jabatanTtd jumlahKontainer kodeAsuransi kodeCaraBayar kodeCaraDagang kodeIncoterm kodeJenisProsedur kodeJenisEkspor kodeJenisNilai kodeKantorMuat kodeKantorPeriksa kodeKategoriEkspor kodeKantor kodeKantorEkspor kodeLokasi kodeNegaraTujuan kodePelEkspor kodePelMuat kodePelTujuan kodePembayar kodeTps kodeValuta kotaTtd namaTtd ndpbm netto nilaiMaklon nomorAju seri tanggalAju tanggalEkspor tanggalPeriksa tanggalTtd totalDanaSawit flagBarkir kodeJenisPengangkutan flagMigas flagCurah`,
  ),
  40: words(
    `asalData bruto kodeJenisTpb hargaPenyerahan jabatanTtd kodeKantor kodeTujuanPengiriman kotaTtd namaTtd netto nomorAju seri tanggalAju tanggalTtd kodeDokumen userPortal volume biayaTambahan biayaPengurang vd uangMuka nilaiJasa`,
  ),
  41: words(
    `asalData asuransi bruto cif kodeJenisTpb freight hargaPenyerahan jabatanTtd jumlahKontainer kodeKantor kodeLokasiBayar kodePembayar kodeTujuanPengiriman kotaTtd namaTtd netto nilaiBarang nomorAju seri tanggalAju tanggalTtd volume biayaTambahan biayaPengurang vd uangMuka ppnPajak ppnbmPajak tarifPpnPajak tarifPpnbmPajak userPortal`,
  ),
}

const enums = {
  asalData: { S: 'Host to Host' },
  disclaimer: { 0: 'Tidak', 1: 'Ya' },
  kodeAsuransi: { LN: 'Luar Negeri', DN: 'Dalam Negeri' },
  kodeTutupPu: { 11: 'BC 1.1', 12: 'BC 1.2', 14: 'BC 1.4' },
  kodeKenaPajak: { 1: 'Pembelian BKP', 2: 'Penerima Jasa BKP' },
  flagBarkir: { Y: 'Ya', T: 'Tidak' },
  flagMigas: { 1: 'Barang Migas', 2: 'Barang Nonmigas' },
  flagCurah: { 1: 'Barang Curah', 2: 'Barang Noncurah' },
  kodeLokasi: {
    1: 'KP Tempat Pemuatan',
    2: 'Gudang Eksportir',
    3: 'Tempat Lain yang Diizinkan',
    4: 'TPS',
    5: 'TPP',
    6: 'TPB',
    7: 'Tempat Penimbunan Lainnya',
    8: 'Gudang Konsolidator',
  },
  kodeLokasiBayar: { 1: 'Bank', 2: 'Pos', 3: 'Kantor Pabean', 4: 'NTPN' },
  kodePerhitungan: { 0: 'Harga Pemasukan', 1: 'Harga Pengeluaran' },
  kodeAsalBahanBaku: { 0: 'Impor', 1: 'Lokal' },
  kodeJenisTarif: { 1: 'Advalorum', 2: 'Spesifik' },
  kodeJenisBarang: {
    1: 'Barang Ekspor Gabungan',
    2: 'Bahan/Barang Asal Impor Fasilitas',
  },
  kodeJenisGudang: {
    1: 'Gudang Veem',
    2: 'Gudang Pabrik',
    3: 'Gudang Konsolidasi',
    4: 'Lainnya',
  },
  kodeJenisPartOf: {
    1: 'Gabungan Kemudahan Ekspor',
    2: 'Gabungan Ke/Non-Ke',
  },
  kodeGunaBarang: {
    0: 'Barang Berhubungan Langsung',
    1: 'Tidak Berhubungan Langsung',
    2: 'Barang Konsumsi',
    3: 'Barang Hasil Olahan',
    4: 'Barang Lainnya',
  },
}

export function enumOptions(key) {
  return Object.entries(enums[key] ?? {}).map(([value, label]) => ({
    value,
    label,
  }))
}

export function hasEnumOptions(key) {
  return Boolean(enums[key])
}

export function headerFieldsForBc(code) {
  const required = new Set(headerRequired[code] ?? [])
  const order = headerOrder[code] ?? headerProperties[code] ?? []
  const known = new Set(order)
  const ordered = order.filter(
    (key) => required.has(key) && !hiddenFields.has(key),
  )
  const tail = (headerProperties[code] ?? []).filter(
    (key) => required.has(key) && !hiddenFields.has(key) && !known.has(key),
  )
  return [...ordered, ...tail].map((key) => {
    let type = 'text'
    if (dateFields.has(key)) type = 'date'
    else if (integerFields.has(key)) type = 'integer'
    else if (numberFields.has(key)) type = 'number'
    else if (enums[key]) type = 'select'
    return {
      key,
      label: title(key),
      required: required.has(key),
      type,
      options: enumOptions(key),
    }
  })
}

const barangProperties = {
  23: words(
    `idBarang asuransi cif diskon fob freight hargaEkspor hargaPenyerahan hargaSatuan isiPerKemasan jumlahKemasan jumlahSatuan kodeBarang kodeDokumen kodeKategoriBarang kodeJenisKemasan kodeNegaraAsal kodePerhitungan kodeSatuanBarang merk netto nilaiBarang nilaiTambah posTarif seriBarang spesifikasiLain tipe ukuran uraian ndpbm cifRupiah hargaPerolehan kodeAsalBahanBaku`,
  ),
  25: words(
    `bruto cif cifRupiah diskon fob freight hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahKemasan jumlahSatuan kodeBarang kodeDokAsal kodeGunaBarang kodeJenisKemasan kodeKategoriBarang kodeKondisiBarang kodePerhitungan kodeSatuanBarang merk netto nilaiBarang ndpbm posTarif seriBarang spesifikasiLain tipe ukuran uraian`,
  ),
  261: words(
    `cif cifRupiah hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahKemasan jumlahSatuan kodeAsalBahanBaku kodeAsalBarang kodeBarang kodeDokumen kodeJenisKemasan kodeNegaraAsal kodeSatuanBarang merk ndpbm netto nilaiBarang nilaiJasa posTarif seriBarang spesifikasiLain tipe uangMuka ukuran uraian`,
  ),
  262: words(
    `cif cifRupiah hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahKemasan jumlahSatuan kodeAsalBahanBaku kodeAsalBarang kodeBarang kodeDokumen kodeJenisKemasan kodeNegaraAsal kodeSatuanBarang merk ndpbm netto nilaiBarang nilaiJasa posTarif seriBarang spesifikasiLain tipe uangMuka ukuran uraian`,
  ),
  27: words(
    `cif cifRupiah hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahSatuan kodeBarang merk ndpbm netto nilaiBarang nilaiJasa posTarif seriBarang spesifikasiLain tipe uangMuka ukuran uraian`,
  ),
  30: words(
    `fob hargaEkspor hargaPatokan hargaSatuan jumlahKemasan jumlahSatuan kodeAsalBahanBaku kodeBarang kodeDaerahAsal kodeDokumen kodeJenisKemasan kodeNegaraAsal kodeSatuanBarang merk ndpbm netto nilaiBarang nilaiDanaSawit posTarif seriBarang spesifikasiLain tipe ukuran uraian kodeJenisEkspor`,
  ),
  40: words(
    `asuransi bruto cif diskon hargaEkspor hargaPenyerahan hargaSatuan isiPerKemasan jumlahKemasan jumlahRealisasi jumlahSatuan kodeBarang kodeDokumen kodeJenisKemasan kodeSatuanBarang merk netto nilaiBarang posTarif seriBarang spesifikasiLain tipe ukuran uraian volume cifRupiah hargaPerolehan kodeAsalBahanBaku ndpbm uangMuka nilaiJasa`,
  ),
  41: words(
    `cif hargaEkspor hargaPenyerahan isiPerKemasan jumlahKemasan jumlahSatuan kodeBarang kodeDokumen kodeJenisKemasan kodeSatuanBarang merk netto nilaiBarang posTarif seriBarang spesifikasiLain tipe ukuran uraian volume cifRupiah hargaPerolehan kodeAsalBahanBaku ndpbm uangMuka nilaiJasa`,
  ),
}

const barangRequired = {
  23: words(
    `asuransi cif diskon fob freight hargaEkspor hargaPenyerahan hargaSatuan isiPerKemasan jumlahKemasan jumlahSatuan kodeBarang kodeDokumen kodeKategoriBarang kodeJenisKemasan kodeNegaraAsal kodePerhitungan kodeSatuanBarang merk netto nilaiBarang nilaiTambah posTarif spesifikasiLain tipe ukuran uraian ndpbm cifRupiah hargaPerolehan kodeAsalBahanBaku`,
  ),
  25: words(
    `cif cifRupiah diskon fob freight hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahKemasan jumlahSatuan kodeBarang kodeDokAsal kodeGunaBarang kodeJenisKemasan kodeKategoriBarang kodeKondisiBarang kodePerhitungan kodeSatuanBarang merk ndpbm netto nilaiBarang posTarif spesifikasiLain tipe ukuran uraian`,
  ),
  261: words(
    `cif cifRupiah hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahKemasan jumlahSatuan kodeAsalBahanBaku kodeAsalBarang kodeBarang kodeDokumen kodeJenisKemasan kodeNegaraAsal kodeSatuanBarang merk ndpbm netto nilaiBarang nilaiJasa posTarif spesifikasiLain tipe uangMuka ukuran uraian`,
  ),
  262: words(
    `cif cifRupiah hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahKemasan jumlahSatuan kodeAsalBahanBaku kodeAsalBarang kodeBarang kodeDokumen kodeJenisKemasan kodeNegaraAsal kodeSatuanBarang merk ndpbm netto nilaiBarang nilaiJasa posTarif spesifikasiLain tipe uangMuka ukuran uraian`,
  ),
  27: words(
    `cif cifRupiah hargaEkspor hargaPenyerahan hargaPerolehan isiPerKemasan jumlahSatuan kodeBarang merk ndpbm netto nilaiBarang nilaiJasa posTarif spesifikasiLain tipe uangMuka ukuran uraian`,
  ),
  30: words(
    `fob hargaPatokan hargaSatuan jumlahKemasan kodeJenisKemasan merk posTarif spesifikasiLain tipe uraian kodeJenisEkspor`,
  ),
  40: words(
    `hargaPenyerahan jumlahKemasan jumlahSatuan kodeBarang kodeDokumen kodeJenisKemasan kodeSatuanBarang netto nilaiBarang posTarif spesifikasiLain tipe ukuran uraian volume`,
  ),
  41: words(
    `cif hargaEkspor hargaPenyerahan isiPerKemasan jumlahKemasan jumlahSatuan kodeBarang kodeDokumen kodeJenisKemasan kodeSatuanBarang merk netto nilaiBarang posTarif spesifikasiLain tipe ukuran uraian volume cifRupiah hargaPerolehan kodeAsalBahanBaku ndpbm`,
  ),
}

const entitasProperties = {
  23: words(
    `alamatEntitas kodeEntitas kodeJenisIdentitas kodeNegara kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas seriEntitas`,
  ),
  25: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas niperEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas seriEntitas`,
  ),
  261: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas seriEntitas tanggalIjinEntitas`,
  ),
  262: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas seriEntitas tanggalIjinEntitas`,
  ),
  27: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas seriEntitas tanggalIjinEntitas`,
  ),
  30: words(
    `alamatEntitas kodeEntitas kodeJenisIdentitas kodeNegara namaEntitas nibEntitas nomorIdentitas seriEntitas`,
  ),
  40: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas seriEntitas tanggalIjinEntitas`,
  ),
  41: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas seriEntitas tanggalIjinEntitas`,
  ),
}

const entitasRequired = {
  23: words(
    `alamatEntitas kodeEntitas kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas`,
  ),
  25: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas niperEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas`,
  ),
  261: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas`,
  ),
  262: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas`,
  ),
  27: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas`,
  ),
  30: words(
    `alamatEntitas kodeEntitas kodeJenisIdentitas kodeNegara namaEntitas nomorIdentitas`,
  ),
  40: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas`,
  ),
  41: words(
    `alamatEntitas kodeEntitas kodeJenisApi kodeJenisIdentitas kodeStatus namaEntitas nibEntitas nomorIdentitas nomorIjinEntitas tanggalIjinEntitas`,
  ),
}

const kemasanProperties = {
  23: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  25: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  261: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  262: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  27: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  30: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  40: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  41: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
}

const kemasanRequired = {
  23: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  25: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  261: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  262: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  27: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  30: words(`jumlahKemasan kodeJenisKemasan merkKemasan seriKemasan`),
  40: words(`jumlahKemasan kodeJenisKemasan seriKemasan`),
  41: words(`jumlahKemasan kodeJenisKemasan seriKemasan`),
}

const kontainerProperties = words(
  `kodeJenisKontainer kodeTipeKontainer kodeUkuranKontainer nomorKontainer seriKontainer`,
)

const kontainerRequired = {
  23: words(
    `kodeTipeKontainer kodeUkuranKontainer nomorKontainer seriKontainer`,
  ),
  25: words(
    `kodeJenisKontainer kodeTipeKontainer kodeUkuranKontainer nomorKontainer seriKontainer`,
  ),
  262: words(
    `kodeTipeKontainer kodeUkuranKontainer nomorKontainer seriKontainer`,
  ),
  27: words(
    `kodeTipeKontainer kodeUkuranKontainer nomorKontainer seriKontainer`,
  ),
  30: words(
    `kodeTipeKontainer kodeUkuranKontainer nomorKontainer seriKontainer`,
  ),
}

const pengangkutProperties = {
  23: words(
    `kodeBendera namaPengangkut nomorPengangkut kodeCaraAngkut seriPengangkut`,
  ),
  25: words(`namaPengangkut nomorPengangkut kodeCaraAngkut seriPengangkut`),
  261: words(`idPengangkut kodeCaraAngkut seriPengangkut`),
  262: words(`idPengangkut kodeCaraAngkut seriPengangkut`),
  27: words(`namaPengangkut nomorPengangkut seriPengangkut`),
  30: words(
    `kodeBendera namaPengangkut nomorPengangkut kodeCaraAngkut seriPengangkut`,
  ),
  40: words(`namaPengangkut nomorPengangkut seriPengangkut`),
  41: words(`namaPengangkut nomorPengangkut seriPengangkut`),
}

const pengangkutRequired = {
  23: words(
    `kodeBendera namaPengangkut nomorPengangkut kodeCaraAngkut seriPengangkut`,
  ),
  25: words(`kodeCaraAngkut namaPengangkut nomorPengangkut seriPengangkut`),
  261: words(`idPengangkut kodeCaraAngkut seriPengangkut`),
  262: words(`idPengangkut kodeCaraAngkut seriPengangkut`),
  27: words(`namaPengangkut nomorPengangkut seriPengangkut`),
  30: words(
    `kodeBendera namaPengangkut nomorPengangkut kodeCaraAngkut seriPengangkut`,
  ),
  40: words(`namaPengangkut nomorPengangkut seriPengangkut`),
  41: words(`namaPengangkut nomorPengangkut seriPengangkut`),
}

const dokumenProperties = {
  23: words(`idDokumen kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
  25: words(`idDokumen kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
  261: words(`idDokumen kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
  262: words(`idDokumen kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
  27: words(`idDokumen kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
  30: words(`idDokumen kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
  40: words(`kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
  41: words(`idDokumen kodeDokumen nomorDokumen seriDokumen tanggalDokumen`),
}

// Beberapa BC mensyaratkan dokumen pelengkap ketika seriDokumen diisi.
// Daftar tampil berikut berisi kolom yang ditampilkan di UI; kolom seri/ID dibuat otomatis.
const dokumenRequired = {
  23: words(`kodeDokumen nomorDokumen tanggalDokumen`),
  25: words(`kodeDokumen nomorDokumen tanggalDokumen`),
  261: words(`kodeDokumen nomorDokumen tanggalDokumen`),
  262: words(`kodeDokumen nomorDokumen tanggalDokumen`),
  27: words(`kodeDokumen nomorDokumen tanggalDokumen`),
  30: words(`kodeDokumen nomorDokumen tanggalDokumen`),
  40: words(`kodeDokumen nomorDokumen tanggalDokumen`),
  41: words(`kodeDokumen nomorDokumen tanggalDokumen`),
}

const jaminanProperties = words(
  `idJaminan nomorBpj tanggalBpj kodeJenisJaminan nomorJaminan tanggalJaminan tanggalJatuhTempo penjamin nilaiJaminan`,
)
const jaminanRequired = words(
  `kodeJenisJaminan nilaiJaminan nomorBpj nomorJaminan penjamin tanggalBpj tanggalJaminan tanggalJatuhTempo`,
)

const pungutanProperties = words(
  `idPungutan kodeFasilitasTarif kodeJenisPungutan nilaiPungutan`,
)
const pungutanRequired = words(
  `kodeFasilitasTarif kodeJenisPungutan nilaiPungutan`,
)

const bankDevisaProperties = words(`kodeBank namaBank seriBank`)
const bankDevisaRequired = words(`kodeBank namaBank seriBank`)

const kesiapanBarangProperties = words(
  `kodeJenisBarang kodeJenisGudang namaPic alamat nomorTelpPic jumlahContainer20 jumlahContainer40 lokasiSiapPeriksa kodeCaraStuffing kodeJenisPartOf tanggalPkb waktuSiapPeriksa`,
)
const kesiapanBarangRequired = words(
  `kodeJenisGudang namaPic alamat nomorTelpPic lokasiSiapPeriksa tanggalPkb waktuSiapPeriksa`,
)

const bahanBakuProperties = {
  25: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeKantor kodeSatuanBarang merkBarang ndpbm nomorAjuDokAsal nomorDaftarDokAsal posTarif seriBahanBaku seriBarang seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang nilaiJasa`,
  ),
  261: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan isiPerKemasan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeDokumen kodeKantor kodeSatuanBarang merkBarang ndpbm netto nomorDaftarDokAsal posTarif seriBahanBaku seriBarang seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang nilaiJasa`,
  ),
  262: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeDokumen kodeKantor kodeSatuanBarang merkBarang ndpbm netto nomorAjuDokAsal nomorDaftarDokAsal posTarif seriBahanBaku seriBarang seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang nilaiJasa`,
  ),
  27: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeKantor kodeSatuanBarang merkBarang ndpbm netto nilaiJasa posTarif seriBahanBaku seriBarang seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang`,
  ),
  41: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeDokumen kodeKantor kodeSatuanBarang ndpbm netto nomorAjuDokAsal nomorDaftarDokAsal posTarif seriBahanBaku seriBarang seriBarangDokAsal seriIjin tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang nilaiJasa`,
  ),
}

const bahanBakuRequired = {
  25: words(
    `cif cifRupiah hargaPenyerahan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeKantor kodeSatuanBarang merkBarang ndpbm nomorAjuDokAsal nomorDaftarDokAsal posTarif seriBahanBaku seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang`,
  ),
  261: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeKantor kodeSatuanBarang merkBarang ndpbm netto nomorDaftarDokAsal posTarif seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang nilaiJasa`,
  ),
  262: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeKantor kodeSatuanBarang merkBarang ndpbm netto nomorAjuDokAsal nomorDaftarDokAsal posTarif seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang nilaiJasa`,
  ),
  27: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeKantor kodeSatuanBarang merkBarang ndpbm netto nilaiJasa posTarif seriBarangDokAsal seriIjin spesifikasiLainBarang tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang`,
  ),
  41: words(
    `cif cifRupiah hargaPenyerahan hargaPerolehan jumlahSatuan kodeSatuanBarang kodeAsalBahanBaku kodeBarang kodeDokAsal kodeKantor kodeSatuanBarang ndpbm netto nomorAjuDokAsal nomorDaftarDokAsal posTarif seriBarangDokAsal seriIjin tanggalDaftarDokAsal tipeBarang ukuranBarang uraianBarang nilaiJasa`,
  ),
}

const barangTarifProperties = words(
  `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
)

// BC 23 memiliki tiga varian barangTarif (BM/PPH/PPN) yang field wajibnya identik.
// BC 25 hanya memiliki varian BM.
// BC 40 hanya memiliki varian PPN.
const barangTarifRequiredByBc = {
  23: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
  25: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
  40: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
}

const bahanBakuTarifProperties = words(
  `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
)

const bahanBakuTarifRequired = {
  25: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
  261: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
  262: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
  27: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
  41: words(
    `kodeJenisTarif jumlahSatuan kodeFasilitasTarif kodeSatuanBarang kodeJenisPungutan nilaiBayar nilaiFasilitas nilaiSudahDilunasi tarif tarifFasilitas`,
  ),
}

function getCollectionProperties(code, key) {
  if (key === 'barang') return barangProperties[code] ?? []
  if (key === 'entitas') return entitasProperties[code] ?? []
  if (key === 'kemasan') return kemasanProperties[code] ?? []
  if (key === 'kontainer') return kontainerProperties
  if (key === 'pengangkut') return pengangkutProperties[code] ?? []
  if (key === 'dokumen') return dokumenProperties[code] ?? []
  if (key === 'jaminan') return jaminanProperties
  if (key === 'pungutan') return pungutanProperties
  if (key === 'bankDevisa') return bankDevisaProperties
  if (key === 'kesiapanBarang') return kesiapanBarangProperties
  return []
}

function getCollectionRequired(code, key) {
  if (key === 'barang') return barangRequired[code] ?? []
  if (key === 'entitas') return entitasRequired[code] ?? []
  if (key === 'kemasan') return kemasanRequired[code] ?? []
  if (key === 'kontainer') return kontainerRequired[code] ?? []
  if (key === 'pengangkut') return pengangkutRequired[code] ?? []
  if (key === 'dokumen') return dokumenRequired[code] ?? []
  if (key === 'jaminan') return jaminanRequired
  if (key === 'pungutan') return pungutanRequired
  if (key === 'bankDevisa') return bankDevisaRequired
  if (key === 'kesiapanBarang') return kesiapanBarangRequired
  return []
}

export function collectionColumnsForBc(code, key) {
  const required = new Set(getCollectionRequired(code, key))
  const properties = getCollectionProperties(code, key)
  return properties.filter(
    (field) => required.has(field) && !generatedFields.has(field),
  )
}

export function nestedColumnsForBc(code, key) {
  let properties
  let required
  if (key === 'barangTarif') {
    properties = barangTarifProperties
    required = barangTarifRequiredByBc[code] ?? []
  } else if (key === 'bahanBakuTarif') {
    properties = bahanBakuTarifProperties
    required = bahanBakuTarifRequired[code] ?? []
  } else if (key === 'bahanBaku') {
    properties = bahanBakuProperties[code] ?? []
    required = bahanBakuRequired[code] ?? []
  } else {
    return []
  }
  const requiredSet = new Set(required)
  return properties.filter(
    (field) => requiredSet.has(field) && !generatedFields.has(field),
  )
}

export function requiredCollectionKeysForBc(code) {
  const required = new Set(headerRequired[code] ?? [])
  const keys = []
  if (required.has('barang')) keys.push('barang')
  if (required.has('entitas')) keys.push('entitas')
  if (required.has('kemasan')) keys.push('kemasan')
  if (required.has('kontainer')) keys.push('kontainer')
  if (required.has('pengangkut')) keys.push('pengangkut')
  if (required.has('dokumen')) keys.push('dokumen')
  if (required.has('jaminan')) keys.push('jaminan')
  if (required.has('pungutan')) keys.push('pungutan')
  if (required.has('bankDevisa')) keys.push('bankDevisa')
  if (required.has('kesiapanBarang')) keys.push('kesiapanBarang')
  return keys
}

export function requiredColumnsForBc(code, key) {
  return getCollectionRequired(code, key)
}

export function nestedKeysForBc(code) {
  const barangReq = barangRequired[code] ?? []
  const hasBarangTarif = (barangTarifRequiredByBc[code] ?? []).length > 0
  const hasBahanBaku = (bahanBakuRequired[code] ?? []).length > 0
  const keys = []
  if (hasBarangTarif) keys.push('barangTarif')
  if (barangReq.includes('barangDokumen')) keys.push('barangDokumen')
  if (hasBahanBaku) keys.push('bahanBaku')
  return keys
}

export function isCollectionRequiredForBc(code, key) {
  return requiredCollectionKeysForBc(code).includes(key)
}

export function conditionalRequiredHeadersForBc(code, form) {
  const missing = []
  if (code === '30' && form?.kodeCaraBayar === '9' && !form?.kodePembayar) {
    missing.push('kodePembayar')
  }
  if (code === '30' && form?.flagBarkir === 'T' && !form?.flagCurah) {
    missing.push('flagCurah')
  }
  return missing
}

export const nestedColumns = {
  barangTarif: barangTarifProperties,
  barangDokumen: words(`seriDokumen`),
  bahanBaku: null,
  bahanBakuTarif: bahanBakuTarifProperties,
  barangSpekKhusus: words(`kodeSpekKhusus uraianBarangSpekKhusus`),
  barangPemilik: words(`seriEntitas`),
}

export const hiddenRequiredNestedKeysForBc = (code) => {
  return ['23', '25'].includes(code) ? ['barangDokumen'] : []
}
