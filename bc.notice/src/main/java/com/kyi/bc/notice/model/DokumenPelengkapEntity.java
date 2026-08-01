package com.kyi.bc.notice.model;

import java.time.LocalDate;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCDOKUMEN_PELENGKAP}. */
@Data
public class DokumenPelengkapEntity {
    private Long idDokumen;
    private Long id;
    private Integer seriDokumen;
    private String kodeDokumen;
    private String kodeFasilitas;
    private String kodeIjin;
    private String nomorDokumen;
    private LocalDate tanggalDokumen;
    private String urlDokumen;
}
