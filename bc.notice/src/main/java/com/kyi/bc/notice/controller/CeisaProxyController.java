package com.kyi.bc.notice.controller;

import com.kyi.bc.notice.service.CeisaClient;

import java.util.List;
import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/ceisa")
@ConditionalOnBean(CeisaClient.class)
public class CeisaProxyController {
    private final CeisaClient client;

    public CeisaProxyController(CeisaClient client) { this.client = client; }

    @PostMapping("/document")
    public ResponseEntity<Map<String, Object>> kirimDokumen(
            @RequestParam(defaultValue = "false") boolean isFinal,
            @RequestParam(defaultValue = "false") boolean isRevision,
            @RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(client.kirimDokumen(payload, isFinal, isRevision));
    }

    @PostMapping("/document/check")
    public ResponseEntity<Map<String, Object>> checkSchema(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(client.checkSchema(payload));
    }

    @GetMapping("/status/aju/{nomorAju}")
    public ResponseEntity<Map<String, Object>> statusByAju(@PathVariable String nomorAju) {
        return ResponseEntity.ok(client.getStatusByNomorAju(nomorAju));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> statusByNitku(@RequestParam String idPerusahaan) {
        return ResponseEntity.ok(client.getStatusByNitku(idPerusahaan));
    }

    @GetMapping("/formulir/{nomorAju}")
    public ResponseEntity<byte[]> formulirPdf(
            @PathVariable String nomorAju,
            @RequestParam(defaultValue = "true") boolean finalVersion) {
        byte[] pdf = client.getFormulirPdf(nomorAju, finalVersion);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", nomorAju + ".pdf");
        return new ResponseEntity<>(pdf, headers, org.springframework.http.HttpStatus.OK);
    }

    @GetMapping("/respon/pdf")
    public ResponseEntity<Map<String, Object>> responPdf(
            @RequestParam String nomorAju, @RequestParam String kodeRespon) {
        return ResponseEntity.ok(client.getResponPdf(nomorAju, kodeRespon));
    }

    @GetMapping("/respon/billing")
    public ResponseEntity<Map<String, Object>> billing(@RequestParam String kodeBilling) {
        return ResponseEntity.ok(client.getResponBilling(kodeBilling));
    }

    @GetMapping("/tarif-hs")
    public ResponseEntity<Map<String, Object>> tarifHs(
            @RequestParam String tanggal, @RequestParam String kodeHs) {
        return ResponseEntity.ok(client.tarifHs(tanggal, kodeHs));
    }

    @GetMapping("/kurs/{kodeValuta}")
    public ResponseEntity<Map<String, Object>> kurs(@PathVariable String kodeValuta) {
        return ResponseEntity.ok(client.kurs(kodeValuta));
    }

    @GetMapping("/manifes-bc11")
    public ResponseEntity<Map<String, Object>> manifesBc11(
            @RequestParam String kodeKantor, @RequestParam String tglHostBl,
            @RequestParam String noHostBl, @RequestParam String nama) {
        return ResponseEntity.ok(client.getManifesBc11(kodeKantor, tglHostBl, noHostBl, nama));
    }

    @GetMapping("/document/detail/{jenisDokumen}/{nomorAju}/{kodeKantor}")
    public ResponseEntity<Map<String, Object>> documentDetail(
            @PathVariable String jenisDokumen, @PathVariable String nomorAju, @PathVariable String kodeKantor) {
        return ResponseEntity.ok(client.getDocumentDetail(jenisDokumen, nomorAju, kodeKantor));
    }

    @GetMapping("/referensi/tps-gudang/{kodeKantor}")
    public ResponseEntity<Map<String, Object>> tpsGudang(@PathVariable String kodeKantor) {
        return ResponseEntity.ok(client.referensiTpsGudang(kodeKantor));
    }

    @GetMapping("/referensi/pelabuhan-luar-negeri/{kata}")
    public ResponseEntity<Map<String, Object>> pelabuhanLuarNegeri(@PathVariable String kata) {
        return ResponseEntity.ok(client.referensiPelabuhanLuarNegeri(kata));
    }

    @GetMapping("/referensi/pelabuhan-dalam-negeri/{kodeKantor}")
    public ResponseEntity<Map<String, Object>> pelabuhanDalamNegeri(@PathVariable String kodeKantor) {
        return ResponseEntity.ok(client.referensiPelabuhanDalamNegeri(kodeKantor));
    }

    @PostMapping("/gate/kontainer/gate-in")
    public ResponseEntity<Map<String, Object>> gateInKontainer(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(client.gateInKontainer(
                body.get("nomorAju"), body.get("nomorKontainer"), body.get("waktuGate")));
    }

    @PostMapping("/gate/kemasan/gate-in")
    public ResponseEntity<Map<String, Object>> gateInKemasan(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(client.gateInKemasan(
                body.get("nomorAju"), body.get("nomorPolisi"), body.get("waktuGate")));
    }

    @PostMapping("/gate/kemasan/gate-out")
    public ResponseEntity<Map<String, Object>> gateOutKemasan(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(client.gateOutKemasan(
                body.get("nomorAju"), body.get("nomorPolisi"), body.get("nomorSegel"), body.get("waktuGate")));
    }

    @GetMapping("/gate/dokumen")
    public ResponseEntity<Map<String, Object>> gateDokumen(@RequestParam(required = false) String nomorAju) {
        return ResponseEntity.ok(client.getGateDokumen(nomorAju));
    }

    @PostMapping("/gate/rekam-hasil-bongkar")
    public ResponseEntity<Map<String, Object>> rekamHasilBongkar(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(client.rekamHasilBongkar(body.get("nomorAju")));
    }

    @PostMapping("/gate/rekam-hasil-stuffing")
    public ResponseEntity<Map<String, Object>> rekamHasilStuffing(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(client.rekamHasilStuffing(body.get("nomorAju")));
    }

    @GetMapping("/generate-pungutan/20/{nomorAju}")
    public ResponseEntity<Map<String, Object>> generatePungutanBc20(@PathVariable String nomorAju) {
        return ResponseEntity.ok(client.generatePungutanBc20(nomorAju));
    }

    @GetMapping("/npe-bc33/{kodeDokumen}/{tanggalDokumen}")
    public ResponseEntity<Map<String, Object>> npeBc33(
            @PathVariable String kodeDokumen,
            @PathVariable String tanggalDokumen,
            @RequestParam String kodeGudang) {
        return ResponseEntity.ok(client.npeBc33(kodeDokumen, tanggalDokumen, kodeGudang));
    }

    @PostMapping("/cnpibk/kirim-data-cnpibk")
    public ResponseEntity<Map<String, Object>> kirimCnPibk(@RequestBody List<Map<String, Object>> payload) {
        return ResponseEntity.ok(client.kirimCnPibk(payload));
    }

    @PostMapping("/cnpibk/kirim-data-cnpibk-ekspor")
    public ResponseEntity<Map<String, Object>> kirimCnPibkEkspor(@RequestBody List<Map<String, Object>> payload) {
        return ResponseEntity.ok(client.kirimCnPibkEkspor(payload));
    }

    @PostMapping("/cnpibk/bc14/kirim-data")
    public ResponseEntity<Map<String, Object>> kirimBc14(@RequestBody List<Map<String, Object>> payload) {
        return ResponseEntity.ok(client.kirimBc14(payload));
    }

    @GetMapping("/cnpibk/bc14/cek-status-bc14")
    public ResponseEntity<Map<String, Object>> cekStatusBc14(@RequestParam String noAju) {
        return ResponseEntity.ok(client.cekStatusBc14(noAju));
    }

    @PostMapping("/cnpibk/bc11/update-bc11")
    public ResponseEntity<Map<String, Object>> updateBc11(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(client.updateBc11(payload));
    }

    @GetMapping("/cnpibk/respon/tarik-respon-by-aju")
    public ResponseEntity<Map<String, Object>> tarikResponByAju(@RequestParam String nomorAju) {
        return ResponseEntity.ok(client.tarikResponByAju(nomorAju));
    }

    @GetMapping("/cnpibk/respon/tarik-respon-by-status")
    public ResponseEntity<Map<String, Object>> tarikResponByStatus(@RequestParam String status) {
        return ResponseEntity.ok(client.tarikResponByStatus(status));
    }

    @GetMapping("/cnpibk/respon/ekspor-by-tanggal-submit")
    public ResponseEntity<Map<String, Object>> eksporByTanggalSubmit(@RequestParam String tanggal) {
        return ResponseEntity.ok(client.eksporByTanggalSubmit(tanggal));
    }

    @GetMapping("/cnpibk/respon/ekspor-by-tanggal-daftar")
    public ResponseEntity<Map<String, Object>> eksporByTanggalDaftar(@RequestParam String tanggal) {
        return ResponseEntity.ok(client.eksporByTanggalDaftar(tanggal));
    }

    @GetMapping("/cnpibk/respon/ekspor-by-dokumen")
    public ResponseEntity<Map<String, Object>> eksporByDokumen(@RequestParam String nomorAju) {
        return ResponseEntity.ok(client.eksporByDokumen(nomorAju));
    }

    @GetMapping("/cnpibk/respon/tarik-respon")
    public ResponseEntity<Map<String, Object>> tarikRespon() {
        return ResponseEntity.ok(client.tarikRespon());
    }

    @GetMapping("/cnpibk/billing-konsolidasi/tarik-billing")
    public ResponseEntity<Map<String, Object>> tarikBilling() {
        return ResponseEntity.ok(client.tarikBilling());
    }

    @GetMapping("/cnpibk/billing-konsolidasi/tarik-billing-by-kodeBilling")
    public ResponseEntity<Map<String, Object>> tarikBillingByKodeBilling(@RequestParam String kodeBilling) {
        return ResponseEntity.ok(client.tarikBillingByKodeBilling(kodeBilling));
    }

    @PostMapping("/file/dokumen")
    public ResponseEntity<Map<String, Object>> uploadDokumen(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "param", required = false) String param) throws Exception {
        JsonNode paramJson = param == null ? null : new tools.jackson.databind.ObjectMapper().readTree(param);
        return ResponseEntity.ok(client.uploadDokumen(file.getBytes(), paramJson));
    }

    @PostMapping("/file/barang")
    public ResponseEntity<Map<String, Object>> uploadBarang(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "param", required = false) String param) throws Exception {
        JsonNode paramJson = param == null ? null : new ObjectMapper().readTree(param);
        return ResponseEntity.ok(client.uploadBarang(file.getBytes(), paramJson));
    }

    @PostMapping("/file/upload-dokap-npd")
    public ResponseEntity<Map<String, Object>> uploadDokapNpd(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "param", required = false) String param) throws Exception {
        JsonNode paramJson = param == null ? null : new ObjectMapper().readTree(param);
        return ResponseEntity.ok(client.kirimDokapNpd(file.getBytes(), paramJson));
    }

    @PostMapping("/e-monitoring/laporan/{type}")
    public ResponseEntity<Map<String, Object>> eMonitoring(
            @PathVariable String type,
            @RequestParam(required = false) Boolean isFinal,
            @RequestParam(required = false) Boolean isRevision,
            @RequestBody Object payload) {
        return ResponseEntity.ok(client.kirimLaporanEmonitoring(type, payload, isFinal, isRevision));
    }
}
