package com.kyi.bc.notice.utils;

import com.kyi.bc.notice.exception.BcPayloadValidationException;
import com.kyi.bc.notice.model.BcType;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class BcPayloadValidator {
    private static final Pattern NOMOR_AJU = Pattern.compile("^[A-Za-z0-9]{26}$");
    private static final Set<String> DATE_FIELDS = Set.of(
            "tanggalAju", "tanggalTtd", "tanggalTiba", "tanggalPeriksa", "tanggalEkspor", "tanggalBc11",
            "tglAwalBerlaku", "tglAkhirBerlaku");
    private static final Set<String> COLLECTIONS = Set.of(
            "barang", "entitas", "kemasan", "kontainer", "dokumen", "pengangkut", "pungutan",
            "jaminan", "bankDevisa", "kesiapanBarang");
    private static final Map<String, Set<String>> ENUMS = Map.ofEntries(
            Map.entry("asalData", Set.of("S")),
            Map.entry("kodeAsuransi", Set.of("LN", "DN")),
            Map.entry("disclaimer", Set.of("0", "1")),
            Map.entry("kodeLokasiBayar", Set.of("1", "2", "3", "4")),
            Map.entry("kodeTutupPu", Set.of("11", "12", "14")),
            Map.entry("flagBarkir", Set.of("Y", "T")),
            Map.entry("flagMigas", Set.of("1", "2")),
            Map.entry("flagCurah", Set.of("1", "2")));
    private static final Map<BcType, Set<String>> REQUIRED = requiredFields();

    public void validate(BcType type, Map<String, Object> payload) {
        List<String> errors = new ArrayList<>();
        if (payload == null) throw new BcPayloadValidationException(List.of("payload wajib diisi"));

        required(type).forEach(field -> {
            if (isMissing(payload.get(field))) errors.add(field + " wajib diisi");
        });
        if (!type.kode().equals(payload.get("kodeDokumen"))) {
            errors.add("kodeDokumen harus " + type.kode());
        }
        Object nomorAju = payload.get("nomorAju");
        if (nomorAju != null && (!(nomorAju instanceof String value) || !NOMOR_AJU.matcher(value).matches())) {
            errors.add("nomorAju harus 26 karakter alfanumerik");
        }
        DATE_FIELDS.forEach(field -> validateDate(payload, field, errors));
        validateEnums(payload, errors);
        validateNumericFields(payload, errors);
        COLLECTIONS.forEach(field -> validateArray(payload, field, errors));
        required(type).stream()
                .filter(COLLECTIONS::contains)
                .forEach(field -> validateRequiredArray(payload, field, errors));
        validateNested(payload, errors);
        validateConditional(type, payload, errors);
        if (!errors.isEmpty()) throw new BcPayloadValidationException(errors);
    }

    private void validateNested(Map<String, Object> payload, List<String> errors) {
        validateObjectItems(payload.get("barang"), "barang", errors, barang -> {
            require(barang, "seriBarang", "barang[].seriBarang", errors);
            validateDateFields(barang, "barang[]", errors);
            validateArray(barang, "barangTarif", errors, "barang[].barangTarif");
            validateArray(barang, "barangDokumen", errors, "barang[].barangDokumen");
            validateArray(barang, "bahanBaku", errors, "barang[].bahanBaku");
        });
        validateObjectItems(payload.get("entitas"), "entitas", errors,
                item -> {
                    require(item, "kodeEntitas", "entitas[].kodeEntitas", errors);
                    require(item, "seriEntitas", "entitas[].seriEntitas", errors);
                    validateDateFields(item, "entitas[]", errors);
                });
        validateSequencedItems(payload, "dokumen", "seriDokumen", errors);
        validateSequencedItems(payload, "kemasan", "seriKemasan", errors);
        validateSequencedItems(payload, "pengangkut", "seriPengangkut", errors);
        validateSequencedItems(payload, "kontainer", "seriKontainer", errors);
        validateObjectItems(payload.get("pungutan"), "pungutan", errors, item -> {
            require(item, "kodeFasilitasTarif", "pungutan[].kodeFasilitasTarif", errors);
            require(item, "kodeJenisPungutan", "pungutan[].kodeJenisPungutan", errors);
            require(item, "nilaiPungutan", "pungutan[].nilaiPungutan", errors);
            Object nilai = item.get("nilaiPungutan");
            if (nilai != null && !(nilai instanceof Number)) {
                errors.add("pungutan[].nilaiPungutan harus berupa number");
            }
        });
    }

    private void validateConditional(BcType type, Map<String, Object> payload, List<String> errors) {
        if (type == BcType.BC30 && "9".equals(payload.get("kodeCaraBayar"))) {
            require(payload, "kodePembayar", "kodePembayar", errors);
        }
        if (type == BcType.BC30 && "T".equals(payload.get("flagBarkir"))) {
            require(payload, "flagCurah", "flagCurah", errors);
        }
    }

    private static Set<String> required(BcType type) {
        return REQUIRED.get(type);
    }

    private static Map<BcType, Set<String>> requiredFields() {
        Map<BcType, Set<String>> fields = new EnumMap<>(BcType.class);
        fields.put(BcType.BC23, set("asalData asuransi bruto cif fob freight hargaPenyerahan jabatanTtd jumlahKontainer kodeAsuransi kodeDokumen kodeIncoterm kodeKantor kodeKantorBongkar kodePelBongkar kodePelMuat kodePelTransit kodeTps kodeTujuanTpb kodeTutupPu kodeValuta kotaTtd namaTtd ndpbm netto nilaiBarang nomorAju nomorBc11 posBc11 seri subposBc11 tanggalBc11 tanggalTiba tanggalTtd biayaTambahan biayaPengurang barang entitas kemasan dokumen pengangkut"));
        fields.put(BcType.BC25, set("asalData barang bruto cif disclaimer dokumen entitas hargaPenyerahan idPengguna jabatanTtd jumlahKontainer kemasan kodeCaraBayar kodeDokumen kodeJenisTpb kodeKantor kodeLokasiBayar kodeTujuanPengiriman kodeValuta kontainer kotaTtd namaTtd ndpbm netto nomorAju pengangkut seri tanggalAju tanggalTtd volume"));
        fields.put(BcType.BC261, set("asalData asuransi biayaTambahan biayaPengurang bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeTujuanPengiriman kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd tempatStuffing tglAkhirBerlaku tglAwalBerlaku totalDanaSawit barang dokumen entitas jaminan kemasan pengangkut pungutan uangMuka vd"));
        fields.put(BcType.BC262, set("asalData asuransi biayaTambahan biayaPengurang bruto cif disclaimer freight hargaPenyerahan jabatanTtd kodeDokumen kodeKantor kodeTujuanPemasukan kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd barang dokumen entitas jaminan kemasan kontainer pengangkut pungutan uangMuka vd"));
        fields.put(BcType.BC27, set("asalData asuransi biayaPengurang biayaTambahan bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeJenisTpb kodeKantor kodeKantorTujuan kodeTps kodeTujuanPengiriman kodeTujuanTpb kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nilaiJasa nomorAju seri tanggalAju tanggalTtd barang dokumen entitas kemasan kontainer pengangkut pungutan uangMuka vd"));
        fields.put(BcType.BC30, set("asuransi bruto flagBarkir flagMigas fob freight jabatanTtd jumlahKontainer kodeAsuransi kodeCaraBayar kodeDokumen kodeJenisEkspor kodeJenisPengangkutan kodeKantor kodeKantorEkspor kodeKantorMuat kodeKategoriEkspor kodeLokasi kodePelEkspor kodePelMuat kodePelTujuan kodeValuta kotaTtd namaTtd ndpbm netto nomorAju tanggalPeriksa tanggalTtd barang entitas kemasan kontainer dokumen pengangkut bankDevisa kesiapanBarang"));
        // Schema BC 3.3 was not supplied; enforce the common CEISA document envelope.
        fields.put(BcType.BC33, set("asalData kodeDokumen kodeKantor nomorAju seri tanggalAju tanggalTtd barang entitas kemasan dokumen pengangkut"));
        fields.put(BcType.BC40, set("asalData bruto kodeJenisTpb hargaPenyerahan jabatanTtd kodeDokumen kodeKantor kodeTujuanPengiriman kotaTtd namaTtd netto nomorAju seri tanggalAju tanggalTtd entitas pengangkut kemasan pungutan barang"));
        fields.put(BcType.BC41, set("asalData asuransi bruto cif kodeJenisTpb freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeLokasiBayar kodePembayar kodeTujuanPengiriman kotaTtd namaTtd netto nilaiBarang nomorAju seri tanggalAju tanggalTtd userPortal volume biayaTambahan biayaPengurang entitas dokumen pengangkut kemasan barang"));
        return Map.copyOf(fields);
    }

    private static Set<String> set(String fields) {
        return Set.of(fields.split(" "));
    }

    private static boolean isMissing(Object value) {
        return value == null || value instanceof String text && text.isBlank();
    }

    private static void validateEnums(Map<String, Object> payload, List<String> errors) {
        ENUMS.forEach((field, allowed) -> {
            Object value = payload.get(field);
            if (value != null && !allowed.contains(value.toString())) {
                errors.add(field + " harus salah satu dari " + allowed);
            }
        });
    }

    private static void validateNumericFields(Map<String, Object> payload, List<String> errors) {
        Set<String> fields = Set.of("asuransi", "bruto", "cif", "fob", "freight", "hargaPenyerahan",
                "jumlahKontainer", "ndpbm", "netto", "nilaiBarang", "biayaTambahan", "biayaPengurang",
                "uangMuka", "vd", "volume", "nilaiJasa", "totalDanaSawit");
        fields.forEach(field -> {
            Object value = payload.get(field);
            if (value != null && !(value instanceof Number)) errors.add(field + " harus berupa number");
        });
    }

    private static void validateSequencedItems(Map<String, Object> payload, String collection, String sequence,
                                               List<String> errors) {
        validateObjectItems(payload.get(collection), collection, errors, item -> {
            require(item, sequence, collection + "[]." + sequence, errors);
            validateDateFields(item, collection + "[]", errors);
        });
    }

    private static void validateDateFields(Map<String, Object> item, String path, List<String> errors) {
        item.forEach((field, value) -> {
            if (field.startsWith("tanggal") && value != null) {
                List<String> nestedErrors = new ArrayList<>();
                validateDate(item, field, nestedErrors);
                nestedErrors.forEach(error -> errors.add(path + "." + error));
            }
        });
    }

    private static void require(Map<String, Object> item, String field, String path, List<String> errors) {
        if (isMissing(item.get(field))) errors.add(path + " wajib diisi");
    }

    private static void validateDate(Map<String, Object> payload, String field, List<String> errors) {
        Object value = payload.get(field);
        if (value == null) return;
        if (!(value instanceof String text)) {
            errors.add(field + " harus berupa tanggal YYYY-MM-DD");
            return;
        }
        try {
            LocalDate.parse(text);
        } catch (DateTimeParseException ex) {
            errors.add(field + " harus berformat YYYY-MM-DD");
        }
    }

    private static void validateArray(Map<String, Object> payload, String field, List<String> errors) {
        validateArray(payload, field, errors, field);
    }

    private static void validateArray(Map<String, Object> payload, String field, List<String> errors, String path) {
        Object value = payload.get(field);
        if (value != null && !(value instanceof List<?>)) errors.add(path + " harus berupa array");
    }

    private static void validateRequiredArray(Map<String, Object> payload, String field, List<String> errors) {
        Object value = payload.get(field);
        if (value instanceof List<?> list && list.isEmpty()) {
            errors.add(field + " minimal harus berisi satu data");
        }
    }

    private static void validateObjectItems(Object value, String path, List<String> errors,
                                            java.util.function.Consumer<Map<String, Object>> validator) {
        if (!(value instanceof List<?> list)) return;
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            if (!(item instanceof Map<?, ?> raw)) {
                errors.add(path + "[" + i + "] harus berupa object");
                continue;
            }
            @SuppressWarnings("unchecked") Map<String, Object> map = (Map<String, Object>) raw;
            validator.accept(map);
        }
    }
}
