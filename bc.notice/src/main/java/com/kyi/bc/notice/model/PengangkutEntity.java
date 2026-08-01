package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCPENGANGKUT}. */
@Data
public class PengangkutEntity {
    private Long idPengangkut;
    private Long id;
    private Integer seriPengangkut;
    private String kodeBendera;
    private String namaPengangkut;
    private String nomorPengangkut;
    private String kodeCaraAngkut;
    private String caraPengangkutanLainnya;
}
