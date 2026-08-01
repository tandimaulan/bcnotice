package com.kyi.bc.notice.controller;

import com.kyi.bc.notice.service.GwcolrefService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/references")
public class GwcolrefController {
    private final GwcolrefService service;

    public GwcolrefController(GwcolrefService service) {
        this.service = service;
    }

    @GetMapping("/codes")
    public List<Map<String, Object>> findCodes() {
        return service.findCodes();
    }

    @GetMapping
    public List<Map<String, Object>> find(
            @RequestParam String column,
            @RequestParam(required = false) String refNob,
            @RequestParam(required = false) String query) {
        return service.find(column, refNob, query);
    }

    @GetMapping("/{refNob}/{refNo}")
    public ResponseEntity<Map<String, Object>> findOne(
            @PathVariable String refNob,
            @PathVariable String refNo) {
        return service.findOne(refNob, refNo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
