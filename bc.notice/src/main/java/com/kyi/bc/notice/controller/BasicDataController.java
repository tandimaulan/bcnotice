package com.kyi.bc.notice.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kyi.bc.notice.model.Guest;
import com.kyi.bc.notice.model.HsCode;
import com.kyi.bc.notice.model.Material;
import com.kyi.bc.notice.model.Supplier;
import com.kyi.bc.notice.service.BasicDataService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/basic-data")
@RequiredArgsConstructor
public class BasicDataController {
    private final BasicDataService basicDataService;

    @RequestMapping("/hscodes")
    public List<HsCode> getHsCodes() {
        return basicDataService.findAllHsCodes();
    }

    @RequestMapping("/material")
    public List<Material> getMaterials() {
        return basicDataService.findAllMaterials();
    }

    @RequestMapping("/guest")
    public List<Guest> getGuests() {
        return basicDataService.findAllGuests();
    }

    @RequestMapping("/supplier")
    public List<Supplier> getSuppliers() {
        return basicDataService.findAllSuppliers();
    }


}
