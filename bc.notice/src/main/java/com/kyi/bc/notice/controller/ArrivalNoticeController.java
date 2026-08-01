package com.kyi.bc.notice.controller;

import com.kyi.bc.notice.service.BcNoticeService;
import com.kyi.bc.notice.model.BcType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/arrival-notice")
@ConditionalOnBean(BcNoticeService.class)
public class ArrivalNoticeController {
    private final BcNoticeService service;

    public ArrivalNoticeController(BcNoticeService service) { this.service = service; }

    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String status) {
        return service.list(BcType.BC40, query);
    }

    @GetMapping("/{nomorAju}")
    public ResponseEntity<Map<String, Object>> getByNomorAju(@PathVariable String nomorAju) {
        return service.getByNomorAju(BcType.BC40, nomorAju)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submit(BcType.BC40, payload, false, false));
    }

    @PostMapping("/final")
    public ResponseEntity<Map<String, Object>> createFinal(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submit(BcType.BC40, payload, true, false));
    }

    @PutMapping("/{nomorAju}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable String nomorAju,
            @RequestBody Map<String, Object> payload) {
        return service.update(BcType.BC40, nomorAju, payload)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{nomorAju}/revision")
    public ResponseEntity<Map<String, Object>> revision(
            @PathVariable String nomorAju,
            @RequestBody Map<String, Object> payload) {
        return service.revise(BcType.BC40, nomorAju, payload)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{nomorAju}")
    public ResponseEntity<Void> delete(@PathVariable String nomorAju) {
        return service.deleteByNomorAju(BcType.BC40, nomorAju)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{nomorAju}/status")
    public ResponseEntity<Map<String, Object>> status(@PathVariable String nomorAju) {
        return ResponseEntity.ok(service.getStatus(nomorAju));
    }

    @GetMapping("/{nomorAju}/pdf")
    public ResponseEntity<byte[]> pdf(
            @PathVariable String nomorAju,
            @RequestParam(defaultValue = "true") boolean finalVersion) {
        byte[] body = service.getFormulirPdf(nomorAju, finalVersion);
        if (body == null || body.length == 0) {
            return ResponseEntity.noContent().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", nomorAju + ".pdf");
        return new ResponseEntity<>(body, headers, HttpStatus.OK);
    }
}
