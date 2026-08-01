package com.kyi.bc.notice.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCKESIAPAN_BARANG}. */
@Data
public class KesiapanBarangEntity {
    private Long idKesiapan;
    private Long id;
    private String kodeJenisBarang;
    private String kodeJenisGudang;
    private String namaPic;
    private String alamat;
    private String nomorTelpPic;
    private Integer jumlahContainer20;
    private Integer jumlahContainer40;
    private String lokasiSiapPeriksa;
    private String kodeCaraStuffing;
    private String kodeJenisPartOf;
    private LocalDate tanggalPkb;
    private OffsetDateTime waktuSiapPeriksa;
}
