package com.kyi.bc.notice.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBARANG}. */
@Data
public class BarangEntity {
    private Long idBarang;
    private Long id;
    private Integer seriBarang;
    private String kodeBarang;
    private String kodeDokumen;
    private String kodeKategoriBarang;
    private String kodeJenisKemasan;
    private String kodeSatuanBarang;
    private String kodeNegaraAsal;
    private String kodePerhitungan;
    private String kodeAsalBahanBaku;
    private String kodeAsalBarang;
    private String kodeGunaBarang;
    private String kodeKondisiBarang;
    private String kodeDaerahAsal;
    private String kodeJenisEkspor;
    private String uraian;
    private String merk;
    private String tipe;
    private String ukuran;
    private String spesifikasiLain;
    private BigDecimal hargaPenyerahan;
    private BigDecimal hargaSatuan;
    private BigDecimal hargaEkspor;
    private BigDecimal hargaPatokan;
    private BigDecimal hargaPerolehan;
    private BigDecimal nilaiBarang;
    private BigDecimal nilaiJasa;
    private BigDecimal nilaiTambah;
    private BigDecimal nilaiDanaSawit;
    private BigDecimal cif;
    private BigDecimal cifRupiah;
    private BigDecimal fob;
    private BigDecimal freight;
    private BigDecimal asuransi;
    private BigDecimal diskon;
    private BigDecimal bruto;
    private BigDecimal netto;
    private BigDecimal ndpbm;
    private BigDecimal uangMuka;
    private BigDecimal volume;
    private BigDecimal jumlahKemasan;
    private BigDecimal jumlahSatuan;
    private BigDecimal isiPerKemasan;
    private BigDecimal ndSfp;
    private LocalDate tanggalDaftarDokAsal;
    private String idBarangDokAsal;
    private String nomorDaftarDokAsal;
    private String kodeDokAsal;
    private String kodeKantorDokAsal;
    private String seriBahanBaku;
    private String nik;
    private String flag4tahun;
}
