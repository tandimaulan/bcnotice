package com.kyi.bc.notice.controller;

import com.kyi.bc.notice.dto.ValidationResult;
import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.service.BcNoticeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bc")
public class BcDocumentController {
    private final BcNoticeService service;

    public BcDocumentController(BcNoticeService service) { this.service = service; }

    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(required = false) List<String> kode,
            @RequestParam(required = false) String query) {
        List<BcType> types = kode == null || kode.isEmpty()
                ? List.of(BcType.values())
                : kode.stream().map(BcType::fromKode).toList();
        return service.list(types, query);
    }

    @GetMapping("/{kode}/{id}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String kode, @PathVariable long id) {
        return service.getById(BcType.fromKode(kode), id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{kode}/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable String kode, @PathVariable long id,
            @RequestBody Map<String, Object> payload) {
        return service.updateById(BcType.fromKode(kode), id, payload)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{kode}/{id}/final")
    public ResponseEntity<Map<String, Object>> updateFinal(
            @PathVariable String kode, @PathVariable long id,
            @RequestBody Map<String, Object> payload) {
        return service.finalizeById(BcType.fromKode(kode), id, payload)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{kode}/{id}")
    public ResponseEntity<Void> delete(@PathVariable String kode, @PathVariable long id) {
        return service.deleteById(BcType.fromKode(kode), id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{kode}/{id}/status")
    public ResponseEntity<Map<String, Object>> status(@PathVariable String kode, @PathVariable long id) {
        return service.getById(BcType.fromKode(kode), id)
                .map(document -> {
                    Map<String, Object> result = service.getStatus(String.valueOf(document.get("nomorAju")));
                    return result.containsKey("error")
                            ? ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(result)
                            : ResponseEntity.ok(result);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{kode}/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable String kode, @PathVariable long id,
                                      @RequestParam(defaultValue = "true") boolean finalVersion) {
        return service.getById(BcType.fromKode(kode), id)
                .map(document -> pdfResponse(String.valueOf(document.get("nomorAju")), finalVersion))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private ResponseEntity<byte[]> pdfResponse(String nomorAju, boolean finalVersion) {
        byte[] body = service.getFormulirPdf(nomorAju, finalVersion);
        if (body == null || body.length == 0) return ResponseEntity.noContent().build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nomorAju + ".pdf\"")
                .body(body);
    }

    @PostMapping("/{kode}/validate")
    public ResponseEntity<ValidationResult> validate(
            @PathVariable String kode, @RequestBody Map<String, Object> payload) {
        ValidationResult result = service.validate(BcType.fromKode(kode), payload);
        return ResponseEntity.status(result.valid() ? HttpStatus.OK : HttpStatus.UNPROCESSABLE_ENTITY).body(result);
    }

    @PostMapping("/{kode}/submit")
    public ResponseEntity<Map<String, Object>> submit(@PathVariable String kode, @RequestBody Map<String, Object> payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submit(BcType.fromKode(kode), payload, false, false));
    }

    @PostMapping("/{kode}/final")
    public ResponseEntity<Map<String, Object>> submitFinal(@PathVariable String kode, @RequestBody Map<String, Object> payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submit(BcType.fromKode(kode), payload, true, false));
    }

    @PostMapping("/{kode}/revision")
    public ResponseEntity<Map<String, Object>> submitRevision(@PathVariable String kode, @RequestBody Map<String, Object> payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submit(BcType.fromKode(kode), payload, false, true));
    }

    @PostMapping("/{kode}/batch")
    public ResponseEntity<Map<String, Object>> batch(@PathVariable String kode, @RequestBody List<Map<String, Object>> payloads) {
        BcType type = BcType.fromKode(kode);
        List<Long> ids = payloads.stream()
                .map(payload -> service.submit(type, payload, false, false))
                .map(result -> ((Number) result.get("id")).longValue())
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ids", ids, "count", ids.size()));
    }
}
