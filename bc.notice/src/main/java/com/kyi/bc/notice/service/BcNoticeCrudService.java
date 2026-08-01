package com.kyi.bc.notice.service;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kyi.bc.notice.mapper.BankDevisaMapper;
import com.kyi.bc.notice.mapper.BarangDokumenMapper;
import com.kyi.bc.notice.mapper.BarangMapper;
import com.kyi.bc.notice.mapper.BarangPemilikMapper;
import com.kyi.bc.notice.mapper.BarangSpekKhususMapper;
import com.kyi.bc.notice.mapper.BarangTarifMapper;
import com.kyi.bc.notice.mapper.BcHeadMapper;
import com.kyi.bc.notice.mapper.DokumenPelengkapMapper;
import com.kyi.bc.notice.mapper.EntitasMapper;
import com.kyi.bc.notice.mapper.JaminanMapper;
import com.kyi.bc.notice.mapper.KemasanMapper;
import com.kyi.bc.notice.mapper.KesiapanBarangMapper;
import com.kyi.bc.notice.mapper.KontainerMapper;
import com.kyi.bc.notice.mapper.PengangkutMapper;
import com.kyi.bc.notice.mapper.PungutanMapper;
import com.kyi.bc.notice.model.BankDevisaEntity;
import com.kyi.bc.notice.model.BarangDokumenEntity;
import com.kyi.bc.notice.model.BarangEntity;
import com.kyi.bc.notice.model.BarangPemilikEntity;
import com.kyi.bc.notice.model.BarangSpekKhususEntity;
import com.kyi.bc.notice.model.BarangTarifEntity;
import com.kyi.bc.notice.model.BcHeadEntity;
import com.kyi.bc.notice.model.DokumenPelengkapEntity;
import com.kyi.bc.notice.model.EntitasEntity;
import com.kyi.bc.notice.model.JaminanEntity;
import com.kyi.bc.notice.model.KemasanEntity;
import com.kyi.bc.notice.model.KesiapanBarangEntity;
import com.kyi.bc.notice.model.KontainerEntity;
import com.kyi.bc.notice.model.PengangkutEntity;
import com.kyi.bc.notice.model.PungutanEntity;
import com.kyi.bc.notice.utils.JdbcResultMapper;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class BcNoticeCrudService {

    private final BcHeadMapper headMapper;
    private final EntitasMapper entitasMapper;
    private final KemasanMapper kemasanMapper;
    private final KontainerMapper kontainerMapper;
    private final PengangkutMapper pengangkutMapper;
    private final DokumenPelengkapMapper dokumenMapper;
    private final JaminanMapper jaminanMapper;
    private final PungutanMapper pungutanMapper;
    private final BankDevisaMapper bankDevisaMapper;
    private final KesiapanBarangMapper kesiapanBarangMapper;
    private final BarangMapper barangMapper;
    private final BarangTarifMapper barangTarifMapper;
    private final BarangDokumenMapper barangDokumenMapper;
    private final BarangSpekKhususMapper barangSpekKhususMapper;
    private final BarangPemilikMapper barangPemilikMapper;

    public List<Map<String, Object>> list(String kodeDokumen, String query) {
        return headMapper.findAll(kodeDokumen, query).stream().map(this::toCamel).toList();
    }

    public Optional<Map<String, Object>> getById(Long id) {
        BcHeadEntity entity = headMapper.findById(id);
        return Optional.ofNullable(entity).map(this::toFullDocument);
    }

    public Optional<Map<String, Object>> getByNomorAju(String nomorAju) {
        BcHeadEntity entity = headMapper.findByNomorAju(nomorAju);
        return Optional.ofNullable(entity).map(this::toFullDocument);
    }

    @Transactional
    public Long create(Map<String, Object> payload) {
        BcHeadEntity entity = toHeadEntity(payload);
        headMapper.insert(entity);
        return entity.getId();
    }

    @Transactional
    public boolean update(Long id, Map<String, Object> payload) {
        BcHeadEntity existing = headMapper.findById(id);
        if (existing == null) return false;
        BcHeadEntity entity = toHeadEntity(payload);
        entity.setId(id);
        return headMapper.update(entity) > 0;
    }

    @Transactional
    public boolean delete(Long id) {
        deleteChildren(id);
        return headMapper.deleteById(id) > 0;
    }

    private BcHeadEntity toHeadEntity(Map<String, Object> payload) {
        BcHeadEntity entity = new BcHeadEntity();
        copyIfPresent(payload, "nomorAju", entity::setNomorAju);
        copyIfPresent(payload, "kodeDokumen", entity::setKodeDokumen);
        copyIfPresent(payload, "asalData", entity::setAsalData);
        copyIfPresent(payload, "namaTtd", entity::setNamaTtd);
        copyIfPresent(payload, "jabatanTtd", entity::setJabatanTtd);
        copyIfPresent(payload, "kotaTtd", entity::setKotaTtd);
        copyLocalDateIfPresent(payload, "tanggalAju", entity::setTanggalAju);
        copyLocalDateIfPresent(payload, "tanggalTtd", entity::setTanggalTtd);
        copyLocalDateIfPresent(payload, "tanggalTiba", entity::setTanggalTiba);
        copyLocalDateIfPresent(payload, "tanggalEkspor", entity::setTanggalEkspor);
        copyBigDecimalIfPresent(payload, "nilaiBarang", entity::setNilaiBarang);
        copyIfPresent(payload, "kodeValuta", entity::setKodeValuta);
        copyBigDecimalIfPresent(payload, "bruto", entity::setBruto);
        copyBigDecimalIfPresent(payload, "netto", entity::setNetto);
        copyIntegerIfPresent(payload, "jumlahKontainer", entity::setJumlahKontainer);
        copyIntegerIfPresent(payload, "seri", entity::setSeri);
        copyIfPresent(payload, "kodeKantor", entity::setKodeKantor);
        copyIfPresent(payload, "kodeTujuanTpb", entity::setKodeTujuanTpb);
        copyIfPresent(payload, "kodeJenisTpb", entity::setKodeJenisTpb);
        copyIfPresent(payload, "kodeTujuanPengiriman", entity::setKodeTujuanPengiriman);
        copyIfPresent(payload, "kodePembayar", entity::setKodePembayar);
        copyIfPresent(payload, "kodeCaraBayar", entity::setKodeCaraBayar);
        copyIfPresent(payload, "kodeLokasiBayar", entity::setKodeLokasiBayar);
        copyIfPresent(payload, "status", entity::setStatus);
        return entity;
    }

    private void deleteChildren(Long headerId) {
        barangMapper.findByHeader(headerId).forEach(b -> {
            Long barangId = b.getIdBarang();
            barangTarifMapper.deleteByBarang(barangId);
            barangDokumenMapper.deleteByBarang(barangId);
            barangSpekKhususMapper.deleteByBarang(barangId);
            barangPemilikMapper.deleteByBarang(barangId);
        });
        barangMapper.deleteByHeader(headerId);
        entitasMapper.deleteByHeader(headerId);
        kemasanMapper.deleteByHeader(headerId);
        kontainerMapper.deleteByHeader(headerId);
        pengangkutMapper.deleteByHeader(headerId);
        dokumenMapper.deleteByHeader(headerId);
        jaminanMapper.deleteByHeader(headerId);
        pungutanMapper.deleteByHeader(headerId);
        bankDevisaMapper.deleteByHeader(headerId);
        kesiapanBarangMapper.deleteByHeader(headerId);
    }

    private Map<String, Object> toFullDocument(BcHeadEntity head) {
        Map<String, Object> doc = toCamel(head);
        long headerId = head.getId();
        doc.put("entitas", entitasMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("kemasan", kemasanMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("kontainer", kontainerMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("pengangkut", pengangkutMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("dokumen", dokumenMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("jaminan", jaminanMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("pungutan", pungutanMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("bankDevisa", bankDevisaMapper.findByHeader(headerId).stream().map(this::toCamel).toList());
        doc.put("kesiapanBarang", kesiapanBarangMapper.findByHeader(headerId).stream().map(this::toCamel).toList());

        List<Map<String, Object>> barangList = new ArrayList<>();
        for (BarangEntity barang : barangMapper.findByHeader(headerId)) {
            Map<String, Object> barangDoc = toCamel(barang);
            Long barangId = barang.getIdBarang();
            barangDoc.put("barangTarif", barangTarifMapper.findByBarang(barangId).stream().map(this::toCamel).toList());
            barangDoc.put("barangDokumen", barangDokumenMapper.findByBarang(barangId).stream().map(this::toCamel).toList());
            barangDoc.put("barangSpekKhusus", barangSpekKhususMapper.findByBarang(barangId).stream().map(this::toCamel).toList());
            barangDoc.put("barangPemilik", barangPemilikMapper.findByBarang(barangId).stream().map(this::toCamel).toList());
            barangList.add(barangDoc);
        }
        doc.put("barang", barangList);
        return doc;
    }

    private Map<String, Object> toCamel(Object entity) {
        return JdbcResultMapper.toCamelCase(toMap(entity));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> toMap(Object entity) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Field field : entity.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            try {
                field.setAccessible(true);
                result.put(field.getName(), field.get(entity));
            } catch (IllegalAccessException ex) {
                throw new IllegalStateException("Cannot read field " + field.getName(), ex);
            }
        }
        return result;
    }

    private static void copyIfPresent(Map<String, Object> src, String key, Consumer<String> setter) {
        Object value = src.get(key);
        if (value != null && !"".equals(value)) setter.accept(String.valueOf(value));
    }

    private static void copyBigDecimalIfPresent(Map<String, Object> src, String key, Consumer<BigDecimal> setter) {
        Object value = src.get(key);
        if (value == null || "".equals(value)) return;
        if (value instanceof BigDecimal decimal) setter.accept(decimal);
        else setter.accept(new BigDecimal(String.valueOf(value)));
    }

    private static void copyLocalDateIfPresent(Map<String, Object> src, String key, Consumer<LocalDate> setter) {
        Object value = src.get(key);
        if (value == null || "".equals(value)) return;
        if (value instanceof LocalDate date) setter.accept(date);
        else setter.accept(LocalDate.parse(String.valueOf(value)));
    }

    private static void copyIntegerIfPresent(Map<String, Object> src, String key, Consumer<Integer> setter) {
        Object value = src.get(key);
        if (value == null || "".equals(value)) return;
        if (value instanceof Integer integer) setter.accept(integer);
        else setter.accept(Integer.valueOf(String.valueOf(value).trim()));
    }

    @Transactional
    public Long addBarang(Long headerId, BarangEntity barang) {
        barang.setId(headerId);
        barangMapper.insert(barang);
        return barang.getIdBarang();
    }

    @Transactional
    public void addEntitas(Long headerId, EntitasEntity entitas) {
        entitas.setId(headerId);
        entitasMapper.insert(entitas);
    }

    @Transactional
    public void addKemasan(Long headerId, KemasanEntity kemasan) {
        kemasan.setId(headerId);
        kemasanMapper.insert(kemasan);
    }

    @Transactional
    public void addKontainer(Long headerId, KontainerEntity kontainer) {
        kontainer.setId(headerId);
        kontainerMapper.insert(kontainer);
    }

    @Transactional
    public void addPengangkut(Long headerId, PengangkutEntity pengangkut) {
        pengangkut.setId(headerId);
        pengangkutMapper.insert(pengangkut);
    }

    @Transactional
    public void addDokumen(Long headerId, DokumenPelengkapEntity dokumen) {
        dokumen.setId(headerId);
        dokumenMapper.insert(dokumen);
    }

    @Transactional
    public void addJaminan(Long headerId, JaminanEntity jaminan) {
        jaminan.setId(headerId);
        jaminanMapper.insert(jaminan);
    }

    @Transactional
    public void addPungutan(Long headerId, PungutanEntity pungutan) {
        pungutan.setId(headerId);
        pungutanMapper.insert(pungutan);
    }

    @Transactional
    public void addBankDevisa(Long headerId, BankDevisaEntity bank) {
        bank.setId(headerId);
        bankDevisaMapper.insert(bank);
    }

    @Transactional
    public void addKesiapanBarang(Long headerId, KesiapanBarangEntity kesiapan) {
        kesiapan.setId(headerId);
        kesiapanBarangMapper.insert(kesiapan);
    }

    @Transactional
    public void addBarangTarif(Long barangId, BarangTarifEntity tarif) {
        tarif.setIdBarang(barangId);
        barangTarifMapper.insert(tarif);
    }

    @Transactional
    public void addBarangDokumen(Long barangId, BarangDokumenEntity dokumen) {
        dokumen.setIdBarang(barangId);
        barangDokumenMapper.insert(dokumen);
    }

    @Transactional
    public void addBarangSpekKhusus(Long barangId, BarangSpekKhususEntity spek) {
        spek.setIdBarang(barangId);
        barangSpekKhususMapper.insert(spek);
    }

    @Transactional
    public void addBarangPemilik(Long barangId, BarangPemilikEntity pemilik) {
        pemilik.setIdBarang(barangId);
        barangPemilikMapper.insert(pemilik);
    }
}
