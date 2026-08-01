package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBAHAN_BAKU_DOKUMEN}. */
@Data
public class BahanBakuDokumenEntity {
    private Long idBahanBakuDokumen;
    private Long idBahanBaku;
    private Long id;
    private Long idBarang;
    private Integer seriDokumen;
}
