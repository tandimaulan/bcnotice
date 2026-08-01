package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBARANG_PEMILIK}. */
@Data
public class BarangPemilikEntity {
    private Long idBarangPemilik;
    private Long idBarang;
    private Long id;
    private Integer seriEntitas;
}
