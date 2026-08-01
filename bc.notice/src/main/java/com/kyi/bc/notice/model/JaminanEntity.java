package com.kyi.bc.notice.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCJAMINAN}. */
@Data
public class JaminanEntity {
    private Long idJaminan;
    private Long id;
    private String nomorBpj;
    private LocalDate tanggalBpj;
    private String kodeJenisJaminan;
    private String nomorJaminan;
    private LocalDate tanggalJaminan;
    private LocalDate tanggalJatuhTempo;
    private String penjamin;
    private BigDecimal nilaiJaminan;
}
