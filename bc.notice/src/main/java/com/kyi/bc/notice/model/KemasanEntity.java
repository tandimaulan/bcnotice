package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCKEMASAN}. */
@Data
public class KemasanEntity {
    private Long idKemasan;
    private Long id;
    private Integer seriKemasan;
    private String kodeJenisKemasan;
    private Integer jumlahKemasan;
    private String merkKemasan;
}
