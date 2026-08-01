package com.kyi.bc.notice.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBAHAN_BAKU}. */
@Data
public class BahanBakuEntity {
    private Long idBahanBaku;
    private Long idBarang;
    private Long id;
    private Integer seriBarang;
    private Integer seriBahanBaku;
    private String kodeAsalBahanBaku;
    private String kodeBarang;
    private String kodeDokAsal;
    private String kodeKantor;
    private String kodeSatuanBarang;
    private BigDecimal jumlahSatuan;
    private BigDecimal cif;
    private BigDecimal cifRupiah;
    private BigDecimal hargaPenyerahan;
    private BigDecimal hargaPerolehan;
    private BigDecimal ndpbm;
    private BigDecimal netto;
    private BigDecimal nilaiJasa;
    private String merkBarang;
    private String tipeBarang;
    private String ukuranBarang;
    private String spesifikasiLainBarang;
    private String uraianBarang;
    private String seriBarangDokAsal;
    private String idBarangDokAsal;
    private String nomorDaftarDokAsal;
    private String kodeDokumen;
    private LocalDate tanggalDaftarDokAsal;
    private Integer seriIjin;
    private String nikEntitas;
}
