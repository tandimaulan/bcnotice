package com.kyi.bc.notice.model;

import lombok.Data;

/** Maps to {@code BCSYS.TB_BCBANK_DEVISA}. */
@Data
public class BankDevisaEntity {
    private Long idBankDevisa;
    private Long id;
    private Integer seriBank;
    private String kodeBank;
    private String namaBank;
}
