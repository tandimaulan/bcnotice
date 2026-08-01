package com.kyi.bc.notice.model;

import java.math.BigDecimal;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBARANG_TARIF}. */
@Data
public class BarangTarifEntity {
    private Long idBarangTarif;
    private Long idBarang;
    private Long id;
    private Integer seriBarang;
    private String kodeJenisTarif;
    private String kodeFasilitasTarif;
    private String kodeJenisPungutan;
    private String kodeSatuanBarang;
    private BigDecimal jumlahSatuan;
    private BigDecimal tarif;
    private BigDecimal tarifFasilitas;
    private BigDecimal nilaiBayar;
    private BigDecimal nilaiFasilitas;
    private BigDecimal nilaiSudahDilunasi;
}
