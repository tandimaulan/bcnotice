package com.kyi.bc.notice.model;

public enum BcType {
    BC23("23", "BC 2.3"),
    BC25("25", "BC 2.5"),
    BC261("261", "BC 2.6.1"),
    BC262("262", "BC 2.6.2"),
    BC27("27", "BC 2.7"),
    BC30("30", "BC 3.0"),
    BC33("33", "BC 3.3"),
    BC40("40", "BC 4.0"),
    BC41("41", "BC 4.1");

    private final String kode;
    private final String label;

    BcType(String kode, String label) { this.kode = kode; this.label = label; }
    public String kode() { return kode; }
    public String label() { return label; }

    public static BcType fromKode(String kode) {
        for (BcType t : values()) if (t.kode.equals(kode)) return t;
        throw new IllegalArgumentException("Unknown BC type: " + kode);
    }
}
