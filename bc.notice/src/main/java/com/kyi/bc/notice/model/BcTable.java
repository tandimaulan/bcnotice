package com.kyi.bc.notice.model;

public enum BcTable {
    DOKUMEN_HEADER("TB_BCHEAD", "SEQ_TB_BC_DOKUMEN_HEADER", "ID", null, "ID"),
    BARANG("TB_BCBARANG", "SEQ_TB_BC_BARANG", "ID_BARANG", null, "ID_BARANG"),
    BARANG_TARIF("TB_BCBARANG_TARIF", "SEQ_TB_BC_BARANG_TARIF", "ID_BARANG_TARIF", "ID_BARANG", "ID_BARANG_TARIF"),
    BARANG_DOKUMEN("TB_BCBARANG_DOKUMEN", "SEQ_TB_BC_BARANG_DOKUMEN", "ID_BARANG_DOKUMEN", "ID_BARANG", "ID_BARANG_DOKUMEN"),
    BARANG_SPEK_KHUSUS("TB_BCBARANG_SPEK_KHUSUS", "SEQ_TB_BC_BARANG_SPEK", "ID_BARANG_SPEK_KHUSUS", "ID_BARANG", "ID_BARANG_SPEK_KHUSUS"),
    BARANG_PEMILIK("TB_BCBARANG_PEMILIK", "SEQ_TB_BC_BARANG_PEMILIK", "ID_BARANG_PEMILIK", "ID_BARANG", "ID_BARANG_PEMILIK"),
    BAHAN_BAKU("TB_BCBAHAN_BAKU", "SEQ_TB_BC_BAHAN_BAKU", "ID_BAHANBAKU", null, "ID_BAHANBAKU"),
    BAHAN_BAKU_TARIF("TB_BCBAHAN_BAKU_TARIF", "SEQ_TB_BC_BAHAN_BAKU_TARIF", "ID_BAHAN_BAKU_TARIF", "ID_BAHANBAKU", "ID_BAHAN_BAKU_TARIF"),
    BAHAN_BAKU_DOKUMEN("TB_BCBAHAN_BAKU_DOKUMEN", "SEQ_TB_BC_BAHAN_BAKU_DOKUMEN", "ID_BAHAN_BAKU_DOKUMEN", "ID_BAHANBAKU", "ID_BAHAN_BAKU_DOKUMEN"),
    ENTITAS("TB_BCENTITAS", "SEQ_TB_BC_ENTITAS", "ID_ENTITAS", "ID", "ID_ENTITAS"),
    KEMASAN("TB_BCKEMASAN", "SEQ_TB_BC_KEMASAN", "ID_KEMASAN", "ID", "ID_KEMASAN"),
    KONTAINER("TB_BCKONTAINER", "SEQ_TB_BC_KONTAINER", "ID_KONTAINER", "ID", "ID_KONTAINER"),
    PELENGKAP("TB_BCDOKUMEN_PELENGKAP", "SEQ_TB_BC_DOKUMEN_PELENGKAP", "ID_DOKUMEN", "ID", "ID_DOKUMEN"),
    PENGANGKUT("TB_BCPENGANGKUT", "SEQ_TB_BC_PENGANGKUT", "ID_PENGANGKUT", "ID", "ID_PENGANGKUT"),
    JAMINAN("TB_BCJAMINAN", "SEQ_TB_BC_JAMINAN", "ID_JAMINAN", "ID", "ID_JAMINAN"),
    PUNGUTAN("TB_BCPUNGUTAN", "SEQ_TB_BC_PUNGUTAN", "ID_PUNGUTAN", "ID", "ID_PUNGUTAN"),
    BANK_DEVISA("TB_BCBANK_DEVISA", "SEQ_TB_BC_BANK_DEVISA", "ID_BANK_DEVISA", "ID", "ID_BANK_DEVISA"),
    KESIAPAN_BARANG("TB_BCKESIAPAN_BARANG", "SEQ_TB_BC_KESIAPAN_BARANG", "ID_KESIAPAN", "ID", "ID_KESIAPAN");

    private final String table;
    private final String sequence;
    private final String idColumn;
    private final String parentFkColumn;
    private final String pkColumn;

    BcTable(String table, String sequence, String idColumn, String parentFkColumn, String pkColumn) {
        this.table = table;
        this.sequence = sequence;
        this.idColumn = idColumn;
        this.parentFkColumn = parentFkColumn;
        this.pkColumn = pkColumn;
    }

    public String table() { return table; }
    public String sequence() { return sequence; }
    public String idColumn() { return idColumn; }
    public String parentFkColumn() { return parentFkColumn; }
    public String pkColumn() { return pkColumn; }
    public boolean hasParentFk() { return parentFkColumn != null; }
}
