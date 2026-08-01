package com.kyi.bc.notice.model;

import java.math.BigDecimal;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBAHAN_BAKU_TARIF}. */
@Data
public class BahanBakuTarifEntity {
    private Long idBahanBakuTarif;
    private Long idBahanBaku;
    private Long id;
    private Long idBarang;
    private Integer seriBahanBaku;
    private String kodeJenisPungutan;
    private String kodeFasilitasTarif;
    private String kodeSatuanBarang;
    private String kodeJenisTarif;
    private Integer jumlahKemasan;
    private BigDecimal jumlahSatuan;
    private BigDecimal tarif;
    private BigDecimal tarifFasilitas;
    private BigDecimal nilaiBayar;
    private BigDecimal nilaiFasilitas;
    private BigDecimal nilaiSudahDilunasi;
}
