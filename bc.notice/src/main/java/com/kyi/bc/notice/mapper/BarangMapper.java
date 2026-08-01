package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectKey;

import com.kyi.bc.notice.model.BarangEntity;

@Mapper
public interface BarangMapper {

  @Select("SELECT * FROM BCSYS.TB_BCBARANG WHERE ID = #{headerId} ORDER BY SERI_BARANG")@Results(id = "barangResult", value = {@Result(id = true, property = "idBarang", column = "ID_BARANG"),
    @Result(property = "id", column = "ID"),
    @Result(property = "seriBarang", column = "SERI_BARANG"),
    @Result(property = "kodeBarang", column = "KODE_BARANG"),
    @Result(property = "kodeDokumen", column = "KODE_DOKUMEN"),
    @Result(property = "kodeKategoriBarang", column = "KODE_KATEGORI_BARANG"),
    @Result(property = "kodeJenisKemasan", column = "KODE_JENIS_KEMASAN"),
    @Result(property = "kodeSatuanBarang", column = "KODE_SATUAN_BARANG"),
    @Result(property = "kodeNegaraAsal", column = "KODE_NEGARA_ASAL"),
    @Result(property = "kodePerhitungan", column = "KODE_PERHITUNGAN"),
    @Result(property = "kodeAsalBahanBaku", column = "KODE_ASAL_BAHAN_BAKU"),
    @Result(property = "kodeAsalBarang", column = "KODE_ASAL_BARANG"),
    @Result(property = "kodeGunaBarang", column = "KODE_GUNA_BARANG"),
    @Result(property = "kodeKondisiBarang", column = "KODE_KONDISI_BARANG"),
    @Result(property = "kodeDaerahAsal", column = "KODE_DAERAH_ASAL"),
    @Result(property = "kodeJenisEkspor", column = "KODE_JENIS_EKSPOR"),
    @Result(property = "uraian", column = "URAIAN"),
    @Result(property = "merk", column = "MERK"),
    @Result(property = "tipe", column = "TIPE"),
    @Result(property = "ukuran", column = "UKURAN"),
    @Result(property = "spesifikasiLain", column = "SPESIFIKASI_LAIN"),
    @Result(property = "hargaPenyerahan", column = "HARGA_PENYERAHAN"),
    @Result(property = "hargaSatuan", column = "HARGA_SATUAN"),
    @Result(property = "hargaEkspor", column = "HARGA_EKSPOR"),
    @Result(property = "hargaPatokan", column = "HARGA_PATOKAN"),
    @Result(property = "hargaPerolehan", column = "HARGA_PEROLEHAN"),
    @Result(property = "nilaiBarang", column = "NILAI_BARANG"),
    @Result(property = "nilaiJasa", column = "NILAI_JASA"),
    @Result(property = "nilaiTambah", column = "NILAI_TAMBAH"),
    @Result(property = "nilaiDanaSawit", column = "NILAI_DANA_SAWIT"),
    @Result(property = "cif", column = "CIF"),
    @Result(property = "cifRupiah", column = "CIF_RUPIAH"),
    @Result(property = "fob", column = "FOB"),
    @Result(property = "freight", column = "FREIGHT"),
    @Result(property = "asuransi", column = "ASURANSI"),
    @Result(property = "diskon", column = "DISKON"),
    @Result(property = "bruto", column = "BRUTO"),
    @Result(property = "netto", column = "NETTO"),
    @Result(property = "ndpbm", column = "NDPBM"),
    @Result(property = "uangMuka", column = "UANG_MUKA"),
    @Result(property = "volume", column = "VOLUME"),
    @Result(property = "jumlahKemasan", column = "JUMLAH_KEMASAN"),
    @Result(property = "jumlahSatuan", column = "JUMLAH_SATUAN"),
    @Result(property = "isiPerKemasan", column = "ISI_PER_KEMASAN"),
    @Result(property = "ndSfp", column = "ND_SFP"),
    @Result(property = "tanggalDaftarDokAsal", column = "TANGGAL_DAFTAR_DOK_ASAL"),
    @Result(property = "idBarangDokAsal", column = "ID_BARANG_DOK_ASAL"),
    @Result(property = "nomorDaftarDokAsal", column = "NOMOR_DAFTAR_DOK_ASAL"),
    @Result(property = "kodeDokAsal", column = "KODE_DOK_ASAL"),
    @Result(property = "kodeKantorDokAsal", column = "KODE_KANTOR_DOK_ASAL"),
    @Result(property = "seriBahanBaku", column = "SERI_BAHAN_BAKU"),
    @Result(property = "nik", column = "NIK"),
    @Result(property = "flag4tahun", column = "FLAG_4_TAHUN"),
  })
  List < BarangEntity > findByHeader(@Param("headerId") Long headerId);

  @Select("SELECT * FROM BCSYS.TB_BCBARANG WHERE ID_BARANG = #{idBarang}")@ResultMap("barangResult")
  BarangEntity findById(@Param("idBarang") Long idBarang);

  @Insert({
    "INSERT INTO BCSYS.TB_BCBARANG (",
    "ID_BARANG, ID, SERI_BARANG, KODE_BARANG, KODE_DOKUMEN, KODE_KATEGORI_BARANG, ",
    "KODE_JENIS_KEMASAN, KODE_SATUAN_BARANG, KODE_NEGARA_ASAL, KODE_PERHITUNGAN, ",
    "KODE_ASAL_BAHAN_BAKU, KODE_ASAL_BARANG, KODE_GUNA_BARANG, KODE_KONDISI_BARANG, ",
    "KODE_DAERAH_ASAL, KODE_JENIS_EKSPOR, URAIAN, MERK, TIPE, UKURAN, SPESIFIKASI_LAIN, ",
    "HARGA_PENYERAHAN, HARGA_SATUAN, HARGA_EKSPOR, HARGA_PATOKAN, HARGA_PEROLEHAN, ",
    "NILAI_BARANG, NILAI_JASA, NILAI_TAMBAH, NILAI_DANA_SAWIT, CIF, CIF_RUPIAH, FOB, FREIGHT, ",
    "ASURANSI, DISKON, BRUTO, NETTO, NDPBM, UANG_MUKA, VOLUME, JUMLAH_KEMASAN, JUMLAH_SATUAN, ",
    "ISI_PER_KEMASAN, ND_SFP, TANGGAL_DAFTAR_DOK_ASAL, ID_BARANG_DOK_ASAL, NOMOR_DAFTAR_DOK_ASAL, ",
    "KODE_DOK_ASAL, KODE_KANTOR_DOK_ASAL, SERI_BAHAN_BAKU, NIK, FLAG_4_TAHUN",
    ") VALUES (",
    "BCSYS.SEQ_TB_BC_BARANG.NEXTVAL, #{id}, #{seriBarang}, #{kodeBarang}, #{kodeDokumen}, ",
    "#{kodeKategoriBarang}, #{kodeJenisKemasan}, #{kodeSatuanBarang}, #{kodeNegaraAsal}, ",
    "#{kodePerhitungan}, #{kodeAsalBahanBaku}, #{kodeAsalBarang}, #{kodeGunaBarang}, ",
    "#{kodeKondisiBarang}, #{kodeDaerahAsal}, #{kodeJenisEkspor}, #{uraian}, #{merk}, #{tipe}, ",
    "#{ukuran}, #{spesifikasiLain}, #{hargaPenyerahan}, #{hargaSatuan}, #{hargaEkspor}, ",
    "#{hargaPatokan}, #{hargaPerolehan}, #{nilaiBarang}, #{nilaiJasa}, #{nilaiTambah}, ",
    "#{nilaiDanaSawit}, #{cif}, #{cifRupiah}, #{fob}, #{freight}, #{asuransi}, #{diskon}, ",
    "#{bruto}, #{netto}, #{ndpbm}, #{uangMuka}, #{volume}, #{jumlahKemasan}, #{jumlahSatuan}, ",
    "#{isiPerKemasan}, #{ndSfp}, #{tanggalDaftarDokAsal}, #{idBarangDokAsal}, #{nomorDaftarDokAsal}, ",
    "#{kodeDokAsal}, #{kodeKantorDokAsal}, #{seriBahanBaku}, #{nik}, #{flag4tahun}",
    ")",
  })@SelectKey(
  statement = "SELECT BCSYS.SEQ_TB_BC_BARANG.CURRVAL FROM DUAL", keyProperty = "idBarang", before = false, resultType = Long.class)
  void insert(BarangEntity entity);

  @Delete("DELETE FROM BCSYS.TB_BCBARANG WHERE ID = #{headerId}")
  int deleteByHeader(@Param("headerId") Long headerId);
}
