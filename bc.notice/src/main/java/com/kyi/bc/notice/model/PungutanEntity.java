package com.kyi.bc.notice.model;

import java.math.BigDecimal;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCPUNGUTAN}. */
@Data
public class PungutanEntity {
    private Long idPungutan;
    private Long id;
    private String kodeFasilitasTarif;
    private String kodeJenisPungutan;
    private BigDecimal nilaiPungutan;
}
