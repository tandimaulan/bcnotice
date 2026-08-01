package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBARANG_DOKUMEN}. */
@Data
public class BarangDokumenEntity {
    private Long idBarangDokumen;
    private Long idBarang;
    private Long id;
    private Integer seriDokumen;
    private Integer seriIjin;
}
