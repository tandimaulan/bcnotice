package com.kyi.bc.notice.controller;

import com.kyi.bc.notice.exception.ApiExceptionHandler;
import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.repository.BcDocumentQueryService;
import com.kyi.bc.notice.service.BcDocumentService;
import com.kyi.bc.notice.service.BcNoticeService;
import com.kyi.bc.notice.service.CeisaClient;
import com.kyi.bc.notice.service.CeisaSchemaValidationService;
import com.kyi.bc.notice.utils.BcPayloadValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BcFrontendBackendIntegrationTest {
    private static final Set<BcType> TYPES_WITH_CEISA_SCHEMA = Set.of(
            BcType.BC23, BcType.BC25, BcType.BC261, BcType.BC262,
            BcType.BC27, BcType.BC30, BcType.BC40, BcType.BC41);
    private static final Set<String> NUMBER_FIELDS = Set.of(
            "asuransi", "biayaTambahan", "biayaPengurang", "bruto", "cif", "fob",
            "freight", "hargaPenyerahan", "jumlahKontainer", "ndpbm", "netto",
            "nilaiBarang", "nilaiJasa", "totalDanaSawit", "uangMuka", "vd", "volume");
    private static final Set<String> ARRAY_FIELDS = Set.of(
            "barang", "entitas", "kemasan", "kontainer", "dokumen", "pengangkut",
            "pungutan", "jaminan", "bankDevisa", "kesiapanBarang");
    private static final Map<BcType, Set<String>> REQUIRED = requiredFields();

    private MockMvc mockMvc;
    private BcDocumentService documentService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        documentService = mock(BcDocumentService.class);
        BcNoticeService noticeService = new BcNoticeService(
                documentService,
                mock(BcDocumentQueryService.class),
                mock(CeisaClient.class),
                new CeisaSchemaValidationService(new BcPayloadValidator()));
        mockMvc = MockMvcBuilders
                .standaloneSetup(new BcDocumentController(noticeService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void frontendCanCheckGeneratedJsonBeforeSubmit() throws Exception {
        mockMvc.perform(post("/api/bc/23/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(frontendPayload()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.kodeDokumen").value("23"))
                .andExpect(jsonPath("$.errors", hasItem("nomorAju wajib diisi")))
                .andExpect(jsonPath("$.errors", hasItem("barang wajib diisi")));

        verifyNoInteractions(documentService);
    }

    @Test
    void backendBlocksInvalidFrontendJsonBeforeDatabaseAndCeisa() throws Exception {
        mockMvc.perform(post("/api/bc/23/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(frontendPayload()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid BC payload"))
                .andExpect(jsonPath("$.details", hasItem("nomorAju wajib diisi")))
                .andExpect(jsonPath("$.details", hasItem("entitas wajib diisi")));

        verifyNoInteractions(documentService);
    }

    @ParameterizedTest(name = "BC {0} accepts frontend JSON matching CEISA root schema")
    @EnumSource(BcType.class)
    void allSuppliedBcSchemasAcceptMatchingFrontendJson(BcType type) throws Exception {
        if (!TYPES_WITH_CEISA_SCHEMA.contains(type)) return;

        mockMvc.perform(post("/api/bc/{kode}/validate", type.kode())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRootPayload(type))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.kodeDokumen").value(type.kode()))
                .andExpect(jsonPath("$.errors").isEmpty());

        verifyNoInteractions(documentService);
    }

    @ParameterizedTest(name = "BC {0} rejects incomplete frontend JSON")
    @EnumSource(BcType.class)
    void allSuppliedBcSchemasRejectIncompleteFrontendJson(BcType type) throws Exception {
        if (!TYPES_WITH_CEISA_SCHEMA.contains(type)) return;

        mockMvc.perform(post("/api/bc/{kode}/validate", type.kode())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.kodeDokumen").value(type.kode()))
                .andExpect(jsonPath("$.errors").isNotEmpty());

        verifyNoInteractions(documentService);
    }

    private Map<String, Object> validRootPayload(BcType type) {
        Map<String, Object> payload = new LinkedHashMap<>();
        for (String field : REQUIRED.get(type)) {
            if (ARRAY_FIELDS.contains(field)) payload.put(field, List.of(validCollectionRow(field)));
            else if (NUMBER_FIELDS.contains(field)) payload.put(field, 1);
            else if (field.startsWith("tanggal") || field.startsWith("tgl")) payload.put(field, "2026-07-29");
            else payload.put(field, validString(field, type));
        }
        payload.put("kodeDokumen", type.kode());
        return payload;
    }

    private Map<String, Object> validCollectionRow(String collection) {
        return switch (collection) {
            case "barang" -> Map.of("seriBarang", 1);
            case "entitas" -> Map.of("kodeEntitas", "3", "seriEntitas", 1);
            case "kemasan" -> Map.of("seriKemasan", 1);
            case "kontainer" -> Map.of("seriKontainer", 1);
            case "dokumen" -> Map.of("seriDokumen", 1);
            case "pengangkut" -> Map.of("seriPengangkut", 1);
            case "pungutan" -> Map.of(
                    "kodeFasilitasTarif", "1",
                    "kodeJenisPungutan", "PPN",
                    "nilaiPungutan", 1);
            default -> Map.of();
        };
    }

    private String validString(String field, BcType type) {
        return switch (field) {
            case "asalData" -> "S";
            case "disclaimer" -> "1";
            case "flagBarkir" -> "Y";
            case "flagMigas", "flagCurah" -> "1";
            case "kodeAsuransi" -> "LN";
            case "kodeLokasi", "kodeLokasiBayar" -> "1";
            case "kodeTutupPu" -> "11";
            case "nomorAju" -> "0501" + type.kode().substring(0, Math.min(2, type.kode().length()))
                    + "ABCDEF20260729000001";
            default -> "1";
        };
    }

    private static Map<BcType, Set<String>> requiredFields() {
        Map<BcType, Set<String>> fields = new LinkedHashMap<>();
        fields.put(BcType.BC23, words("asalData asuransi bruto cif fob freight hargaPenyerahan jabatanTtd jumlahKontainer kodeAsuransi kodeDokumen kodeIncoterm kodeKantor kodeKantorBongkar kodePelBongkar kodePelMuat kodePelTransit kodeTps kodeTujuanTpb kodeTutupPu kodeValuta kotaTtd namaTtd ndpbm netto nilaiBarang nomorAju nomorBc11 posBc11 seri subposBc11 tanggalBc11 tanggalTiba tanggalTtd biayaTambahan biayaPengurang barang entitas kemasan dokumen pengangkut"));
        fields.put(BcType.BC25, words("asalData barang bruto cif disclaimer dokumen entitas hargaPenyerahan idPengguna jabatanTtd jumlahKontainer kemasan kodeCaraBayar kodeDokumen kodeJenisTpb kodeKantor kodeLokasiBayar kodeTujuanPengiriman kodeValuta kontainer kotaTtd namaTtd ndpbm netto nomorAju pengangkut seri tanggalAju tanggalTtd volume"));
        fields.put(BcType.BC261, words("asalData asuransi biayaTambahan biayaPengurang bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeTujuanPengiriman kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd tempatStuffing tglAkhirBerlaku tglAwalBerlaku totalDanaSawit barang dokumen entitas jaminan kemasan pengangkut pungutan uangMuka vd"));
        fields.put(BcType.BC262, words("asalData asuransi biayaTambahan biayaPengurang bruto cif disclaimer freight hargaPenyerahan jabatanTtd kodeDokumen kodeKantor kodeTujuanPemasukan kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nomorAju seri tanggalAju tanggalTtd barang dokumen entitas jaminan kemasan kontainer pengangkut pungutan uangMuka vd"));
        fields.put(BcType.BC27, words("asalData asuransi biayaPengurang biayaTambahan bruto cif disclaimer freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeJenisTpb kodeKantor kodeKantorTujuan kodeTps kodeTujuanPengiriman kodeTujuanTpb kodeValuta kotaTtd namaTtd ndpbm netto nik nilaiBarang nilaiJasa nomorAju seri tanggalAju tanggalTtd barang dokumen entitas kemasan kontainer pengangkut pungutan uangMuka vd"));
        fields.put(BcType.BC30, words("asuransi bruto flagBarkir flagMigas fob freight jabatanTtd jumlahKontainer kodeAsuransi kodeCaraBayar kodeDokumen kodeJenisEkspor kodeJenisPengangkutan kodeKantor kodeKantorEkspor kodeKantorMuat kodeKategoriEkspor kodeLokasi kodePelEkspor kodePelMuat kodePelTujuan kodeValuta kotaTtd namaTtd ndpbm netto nomorAju tanggalPeriksa tanggalTtd barang entitas kemasan kontainer dokumen pengangkut bankDevisa kesiapanBarang"));
        fields.put(BcType.BC40, words("asalData bruto kodeJenisTpb hargaPenyerahan jabatanTtd kodeDokumen kodeKantor kodeTujuanPengiriman kotaTtd namaTtd netto nomorAju seri tanggalAju tanggalTtd entitas pengangkut kemasan pungutan barang"));
        fields.put(BcType.BC41, words("asalData asuransi bruto cif kodeJenisTpb freight hargaPenyerahan jabatanTtd jumlahKontainer kodeDokumen kodeKantor kodeLokasiBayar kodePembayar kodeTujuanPengiriman kotaTtd namaTtd netto nilaiBarang nomorAju seri tanggalAju tanggalTtd userPortal volume biayaTambahan biayaPengurang entitas dokumen pengangkut kemasan barang"));
        return Map.copyOf(fields);
    }

    private static Set<String> words(String fields) {
        return Set.of(fields.split(" "));
    }

    private String frontendPayload() {
        return """
                {
                  "bcCode": "23",
                  "asalData": "S",
                  "kodeDokumen": "23",
                  "tanggalAju": "2026-07-29",
                  "kodeValuta": "IDR",
                  "collections": {}
                }
                """;
    }
}
