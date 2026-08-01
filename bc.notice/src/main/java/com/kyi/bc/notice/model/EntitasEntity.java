package com.kyi.bc.notice.model;

import java.time.LocalDate;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCENTITAS}. */
@Data
public class EntitasEntity {
    private Long idEntitas;
    private Long id;
    private Integer seriEntitas;
    private String kodeEntitas;
    private String kodeJenisIdentitas;
    private String kodeJenisApi;
    private String kodeStatus;
    private String kodeNegara;
    private String namaEntitas;
    private String nibEntitas;
    private String niperEntitas;
    private String nomorIdentitas;
    private String nomorIjinEntitas;
    private LocalDate tanggalIjinEntitas;
    private String alamatEntitas;
}
