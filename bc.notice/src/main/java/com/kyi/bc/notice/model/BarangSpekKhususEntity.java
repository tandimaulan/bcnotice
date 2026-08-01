package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBARANG_SPEK_KHUSUS}. */
@Data
public class BarangSpekKhususEntity {
    private Long idBarangSpekKhusus;
    private Long idBarang;
    private Long id;
    private Integer seriBarangSpekKhusus;
    private Integer kodeSpekKhusus;
    private String uraianBarangSpekKhusus;
}
