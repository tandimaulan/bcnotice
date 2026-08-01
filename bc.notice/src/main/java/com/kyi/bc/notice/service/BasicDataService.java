package com.kyi.bc.notice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.kyi.bc.notice.mapper.GuestMapper;
import com.kyi.bc.notice.mapper.HsCodeMapper;
import com.kyi.bc.notice.mapper.MaterialMapper;
import com.kyi.bc.notice.mapper.SupplierMapper;
import com.kyi.bc.notice.model.Guest;
import com.kyi.bc.notice.model.HsCode;
import com.kyi.bc.notice.model.Material;
import com.kyi.bc.notice.model.Supplier;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BasicDataService {
    private final SupplierMapper supplierMapper;
    private final MaterialMapper materialMapper;
    private final HsCodeMapper hsCodeMapper;
    private final GuestMapper guestMapper;

    public List<Supplier> findAllSuppliers() {
        return supplierMapper.findAll();
    }

    public List<Material> findAllMaterials() {
        return materialMapper.findAll();
    }

    public List<HsCode> findAllHsCodes() {
        return hsCodeMapper.findAll();
    }

    public List<Guest> findAllGuests() {
        return guestMapper.findAll();
    }

}
