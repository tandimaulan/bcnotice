package com.kyi.bc.notice.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kyi.bc.notice.service.BcNoticeCrudService;

/**
 * REST endpoints for shipping and arrival notices. Maps to BC schema
 * described in the database diagram and uses MyBatis mappers for persistence.
 */
@RestController
@RequestMapping("/api/bcnotice")
public class BcNoticeController {

    private final BcNoticeCrudService service;

    public BcNoticeController(BcNoticeCrudService service) { this.service = service; }

    // --- Headers ---

    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(required = false) String kodeDokumen,
            @RequestParam(required = false) String query) {
        return service.list(kodeDokumen, query);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/nomor/{nomorAju}")
    public ResponseEntity<Map<String, Object>> getByNomorAju(@PathVariable String nomorAju) {
        return service.getByNomorAju(nomorAju)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> payload) {
        Long id = service.create(payload);
        return ResponseEntity.status(201).body(Map.of("id", id, "status", "created"));
    }

    @PutMapping("/id/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {
        boolean ok = service.update(id, payload);
        return ok ? ResponseEntity.ok(Map.of("status", "updated", "id", id))
                  : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // --- Convenience aliases for the two flows (shipping/arrival) ---

    @GetMapping("/shipping")
    public List<Map<String, Object>> shippingList(
            @RequestParam(required = false) String query) {
        return service.list("30", query);
    }

    @GetMapping("/arrival")
    public List<Map<String, Object>> arrivalList(
            @RequestParam(required = false) String query) {
        return service.list("40", query);
    }
}
