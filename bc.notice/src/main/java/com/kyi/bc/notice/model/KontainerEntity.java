package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCKONTAINER}. */
@Data
public class KontainerEntity {
    private Long idKontainer;
    private Long id;
    private Integer seriKontainer;
    private String kodeJenisKontainer;
    private String kodeTipeKontainer;
    private String kodeUkuranKontainer;
    private String nomorKontainer;
}
