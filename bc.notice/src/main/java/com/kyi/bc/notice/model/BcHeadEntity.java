package com.kyi.bc.notice.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import lombok.Data;

/**
 * Document header record. Maps to {@code BCSYS.TB_BCHEAD}.
 */
@Data
public class BcHeadEntity {
    private Long id;
    private String nomorAju;
    private String kodeDokumen;
    private String asalData;
    private String namaTtd;
    private String jabatanTtd;
    private String kotaTtd;
    private LocalDate tanggalAju;
    private LocalDate tanggalTtd;
    private LocalDate tanggalTiba;
    private LocalDate tanggalEkspor;
    private BigDecimal nilaiBarang;
    private String kodeValuta;
    private BigDecimal bruto;
    private BigDecimal netto;
    private Integer jumlahKontainer;
    private Integer seri;
    private String kodeKantor;
    private String kodeTujuanTpb;
    private String kodeJenisTpb;
    private String kodeTujuanPengiriman;
    private String kodePembayar;
    private String kodeCaraBayar;
    private String kodeLokasiBayar;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String status;
}
