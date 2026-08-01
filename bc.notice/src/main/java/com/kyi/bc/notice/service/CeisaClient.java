package com.kyi.bc.notice.service;

import com.kyi.bc.notice.config.CeisaProperties;

import tools.jackson.databind.JsonNode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(prefix = "ceisa", name = "api-key")
public class CeisaClient {
    private final CeisaProperties props;
    private final CeisaTokenService tokenService;
    private final WebClient webClient;
    
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = 
        new ParameterizedTypeReference<Map<String, Object>>() {};

    public CeisaClient(CeisaProperties props, CeisaTokenService tokenService) {
        this.props = props;
        this.tokenService = tokenService;
        this.webClient = WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .defaultHeader("beacukai-api-key", props.getApiKey() == null ? "" : props.getApiKey())
                .build();
    }

    private WebClient authedClient() {
        return webClient.mutate()
                .defaultHeader("Authorization", "Bearer " + tokenService.getAccessToken())
                .build();
    }
    
    private Map<String, Object> execute(WebClient.RequestHeadersSpec<?> requestSpec) {
        return requestSpec
                .retrieve()
                .bodyToMono(MAP_TYPE)
                .block(Duration.ofMillis(props.getReadTimeout()));
    }

    public Map<String, Object> kirimDokumen(Map<String, Object> payload, boolean isFinal, boolean isRevision) {
        return execute(authedClient().post()
                .uri(uri -> uri.path("/document")
                        .queryParam("isFinal", isFinal)
                        .queryParam("isRevision", isRevision)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload));
    }

    public Map<String, Object> checkSchema(Map<String, Object> payload) {
        return execute(authedClient().post()
                .uri("/document/check")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload));
    }

    public Map<String, Object> getStatusByNomorAju(String nomorAju) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/status/{nomorAju}").build(nomorAju)));
    }

    public Map<String, Object> getStatusByNitku(String idPerusahaan) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/status").queryParam("idPerusahaan", idPerusahaan).build()));
    }

    public byte[] getFormulirPdf(String nomorAju, boolean finalVersion) {
        String path = finalVersion ? "/respon/cetak-formulir/final" : "/respon/cetak-formulir/draft";
        return authedClient().get()
                .uri(uri -> uri.path(path).queryParam("nomorAju", nomorAju).build())
                .retrieve()
                .bodyToMono(byte[].class)
                .block(Duration.ofMillis(props.getReadTimeout()));
    }

    public Map<String, Object> getResponPdf(String nomorAju, String kodeRespon) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/respon/pdf")
                        .queryParam("nomorAju", nomorAju)
                        .queryParam("kodeRespon", kodeRespon)
                        .build()));
    }

    public Map<String, Object> getResponBilling(String kodeBilling) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/respon/billing").queryParam("kodeBilling", kodeBilling).build()));
    }

    public Map<String, Object> downloadRespon(String path) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/download-respon").queryParam("path", path).build()));
    }

    public Map<String, Object> tarifHs(String tanggal, String kodeHs) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/tarif-hs")
                        .queryParam("tanggal", tanggal)
                        .queryParam("kodeHs", kodeHs)
                        .build()));
    }

    public Map<String, Object> kurs(String kodeValuta) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/kurs/{kodeValuta}").build(kodeValuta)));
    }

    public Map<String, Object> getManifesBc11(String kodeKantor, String tglHostBl, String noHostBl, String nama) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/manifes-bc11")
                        .queryParam("kodeKantor", kodeKantor)
                        .queryParam("tglHostBl", tglHostBl)
                        .queryParam("noHostBl", noHostBl)
                        .queryParam("nama", nama)
                        .build()));
    }

    public Map<String, Object> getDocumentDetail(String jenisDokumen, String nomorAju, String kodeKantor) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/document/detail/{jenisDokumen}/{nomorAju}/{kodeKantor}")
                        .build(jenisDokumen, nomorAju, kodeKantor)));
    }

    public Map<String, Object> referensiTpsGudang(String kodeKantor) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/referensi/tps-gudang/{kodeKantor}").build(kodeKantor)));
    }

    public Map<String, Object> referensiPelabuhanLuarNegeri(String kata) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/referensi/pelabuhan-luar-negeri/{kata}").build(kata)));
    }

    public Map<String, Object> referensiPelabuhanDalamNegeri(String kodeKantor) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/referensi/pelabuhan-dalam-negeri/{kodeKantor}").build(kodeKantor)));
    }

    public Map<String, Object> gateInKontainer(String nomorAju, String nomorKontainer, String waktuGate) {
        return execute(authedClient().post()
                .uri("/gate/kontainer/gate-in")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "nomorAju", nomorAju,
                        "nomorKontainer", nomorKontainer,
                        "waktuGate", waktuGate)));
    }

    public Map<String, Object> gateInKemasan(String nomorAju, String nomorPolisi, String waktuGate) {
        return execute(authedClient().post()
                .uri("/gate/kemasan/gate-in")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "nomorAju", nomorAju,
                        "nomorPolisi", nomorPolisi,
                        "waktuGate", waktuGate)));
    }

    public Map<String, Object> gateOutKemasan(String nomorAju, String nomorPolisi, String nomorSegel, String waktuGate) {
        return execute(authedClient().post()
                .uri("/gate/kemasan/gate-out")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "nomorAju", nomorAju,
                        "nomorPolisi", nomorPolisi,
                        "nomorSegel", nomorSegel,
                        "waktuGate", waktuGate)));
    }

    public Map<String, Object> getGateDokumen(String nomorAju) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/gate/dokumen").queryParam("nomorAju", nomorAju).build()));
    }

    public Map<String, Object> rekamHasilBongkar(String nomorAju) {
        return execute(authedClient().post()
                .uri("/gate/rekam-hasil-bongkar")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("nomorAju", nomorAju)));
    }

    public Map<String, Object> rekamHasilStuffing(String nomorAju) {
        return execute(authedClient().post()
                .uri("/gate/rekam-hasil-stuffing")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("nomorAju", nomorAju)));
    }

    public Map<String, Object> generatePungutanBc20(String nomorAju) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/generate-pungutan/20/{nomorAju}").build(nomorAju)));
    }

    public Map<String, Object> npeBc33(String kodeDokumen, String tanggalDokumen, String kodeGudang) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/respon/npe-bc33/{kodeDokumen}/{tanggalDokumen}")
                        .queryParam("kodeGudang", kodeGudang)
                        .build(kodeDokumen, tanggalDokumen)));
    }

    public Map<String, Object> kirimCnPibk(List<Map<String, Object>> payloads) {
        return execute(authedClient().post()
                .uri("/cnpibk/kirim-data-cnpibk")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payloads));
    }

    public Map<String, Object> kirimCnPibkEkspor(List<Map<String, Object>> payloads) {
        return execute(authedClient().post()
                .uri("/cnpibk/kirim-data-cnpibk-ekspor")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payloads));
    }

    public Map<String, Object> kirimBc14(List<Map<String, Object>> payloads) {
        return execute(authedClient().post()
                .uri("/cnpibk/bc14/kirim-data")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payloads));
    }

    public Map<String, Object> cekStatusBc14(String noAju) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/cnpibk/bc14/cek-status-bc14").queryParam("noAju", noAju).build()));
    }

    public Map<String, Object> updateBc11(Map<String, Object> payload) {
        return execute(authedClient().post()
                .uri("/cnpibk/bc11/update-bc11")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload));
    }

    public Map<String, Object> tarikResponByAju(String nomorAju) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/cnpibk/respon/tarik-respon-by-aju").queryParam("nomorAju", nomorAju).build()));
    }

    public Map<String, Object> tarikResponByStatus(String status) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/cnpibk/respon/tarik-respon-by-status").queryParam("status", status).build()));
    }

    public Map<String, Object> eksporByTanggalSubmit(String tanggal) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/cnpibk/respon/ekspor-by-tanggal-submit").queryParam("tanggal", tanggal).build()));
    }

    public Map<String, Object> eksporByTanggalDaftar(String tanggal) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/cnpibk/respon/ekspor-by-tanggal-daftar").queryParam("tanggal", tanggal).build()));
    }

    public Map<String, Object> eksporByDokumen(String nomorAju) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/cnpibk/respon/ekspor-by-dokumen").queryParam("nomorAju", nomorAju).build()));
    }

    public Map<String, Object> tarikRespon() {
        return execute(authedClient().get()
                .uri("/cnpibk/respon/tarik-respon"));
    }

    public Map<String, Object> tarikBilling() {
        return execute(authedClient().get()
                .uri("/cnpibk/billing-konsolidasi/tarik-billing"));
    }

    public Map<String, Object> tarikBillingByKodeBilling(String kodeBilling) {
        return execute(authedClient().get()
                .uri(uri -> uri.path("/cnpibk/billing-konsolidasi/tarik-billing-by-kodeBilling")
                        .queryParam("kodeBilling", kodeBilling).build()));
    }

    public Map<String, Object> uploadDokumen(byte[] file, JsonNode param) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(file) {
            @Override public String getFilename() { return "dokumen.pdf"; }
        });
        if (param != null) {
            builder.part("param", param.toString());
        }
        return execute(authedClient().post()
                .uri("/file/dokumen")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build())));
    }

    public Map<String, Object> uploadBarang(byte[] file, JsonNode param) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(file) {
            @Override public String getFilename() { return "barang.pdf"; }
        });
        if (param != null) {
            builder.part("param", param.toString());
        }
        return execute(authedClient().post()
                .uri("/file/barang")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build())));
    }

    public Map<String, Object> kirimDokapNpd(byte[] file, JsonNode param) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(file) {
            @Override public String getFilename() { return "dokap-npd.pdf"; }
        });
        if (param != null) {
            builder.part("param", param.toString());
        }
        return execute(authedClient().post()
                .uri("/file/upload-dokap-npd")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build())));
    }

    public Map<String, Object> kirimLaporanEmonitoring(String type, Object payload, Boolean isFinal, Boolean isRevision) {
        String path = "/e-monitoring/laporan/" + ("mutasi".equals(type) ? "mutasi" : "inventori");
        return execute(authedClient().post()
                .uri(uri -> {
                    var b = uri.path(path);
                    if (isFinal != null) b.queryParam("isFinal", isFinal);
                    if (isRevision != null) b.queryParam("isRevision", isRevision);
                    return b.build();
                })
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload));
    }
}
