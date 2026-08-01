package com.kyi.bc.notice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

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
import com.kyi.bc.notice.model.BcHeadEntity;

class BcNoticeCrudServiceTest {

    private final BcNoticeCrudService service = buildService();

    private static BcNoticeCrudService buildService() {
        return new BcNoticeCrudService(
                stubMapper(BcHeadMapper.class, new HeadStub()),
                stubMapper(EntitasMapper.class, null),
                stubMapper(KemasanMapper.class, null),
                stubMapper(KontainerMapper.class, null),
                stubMapper(PengangkutMapper.class, null),
                stubMapper(DokumenPelengkapMapper.class, null),
                stubMapper(JaminanMapper.class, null),
                stubMapper(PungutanMapper.class, null),
                stubMapper(BankDevisaMapper.class, null),
                stubMapper(KesiapanBarangMapper.class, null),
                stubMapper(BarangMapper.class, null),
                stubMapper(BarangTarifMapper.class, null),
                stubMapper(BarangDokumenMapper.class, null),
                stubMapper(BarangSpekKhususMapper.class, null),
                stubMapper(BarangPemilikMapper.class, null));
    }

    @Test
    void buildHeadEntityCopiesMandatoryFields() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nomorAju", "01234567890123456789012345");
        payload.put("kodeDokumen", "30");
        payload.put("asalData", "S");
        payload.put("namaTtd", "John Doe");
        payload.put("jabatanTtd", "Manager");
        payload.put("kotaTtd", "Jakarta");
        payload.put("tanggalAju", LocalDate.of(2026, 7, 31));
        payload.put("tanggalTtd", LocalDate.of(2026, 7, 31));
        payload.put("kodeValuta", "USD");
        payload.put("kodeKantor", "050100");
        payload.put("kodeTujuanTpb", "1");
        payload.put("seri", 1);

        BcHeadEntity entity = invokeBuild(payload);
        assertNotNull(entity);
        assertEquals("30", entity.getKodeDokumen());
        assertEquals("USD", entity.getKodeValuta());
        assertEquals(Integer.valueOf(1), entity.getSeri());
    }

    @Test
    void toFullDocumentBuildsExpectedStructure() {
        BcHeadEntity entity = new BcHeadEntity();
        entity.setId(99L);
        entity.setNomorAju("ABC");
        entity.setKodeDokumen("30");
        assertEquals("ABC", entity.getNomorAju());
        Map<String, Object> doc = invokeDocument(entity);
        assertNotNull(doc);
        assertTrue(doc.containsKey("kodedokumen"));
        assertEquals("30", doc.get("kodedokumen"));
        assertTrue(doc.containsKey("entitas"));
        assertTrue(doc.containsKey("barang"));
        Object id = doc.get("id");
        assertNotNull(id);
        assertEquals(99L, ((Number) id).longValue());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> invokeDocument(BcHeadEntity entity) {
        try {
            var method = BcNoticeCrudService.class
                    .getDeclaredMethod("toFullDocument", BcHeadEntity.class);
            method.setAccessible(true);
            return (Map<String, Object>) method.invoke(service, entity);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private BcHeadEntity invokeBuild(Map<String, Object> payload) {
        try {
            var method = BcNoticeCrudService.class
                    .getDeclaredMethod("toHeadEntity", Map.class);
            method.setAccessible(true);
            return (BcHeadEntity) method.invoke(service, payload);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    /** Head mapper stub that responds to common find/update/delete methods. */
    private static class HeadStub implements InvocationHandler {
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String n = method.getName();
            if ("findAll".equals(n)) return List.<BcHeadEntity>of();
            if ("findById".equals(n)) return null;
            if ("findByNomorAju".equals(n)) return null;
            if ("insert".equals(n)) return null;
            if ("update".equals(n)) return 0;
            if ("deleteById".equals(n)) return 0;
            if ("nextHeaderId".equals(n)) return 1L;
            return defaultReturn(method.getReturnType());
        }
    }

    private static Object defaultReturn(Class<?> rt) {
        if (rt == void.class) return null;
        if (rt == boolean.class) return false;
        if (rt == int.class) return 0;
        if (rt == long.class) return 0L;
        if (rt.isPrimitive()) return 0;
        if (rt == java.util.List.class) return List.of();
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T> T stubMapper(Class<T> iface, InvocationHandler customHandler) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (customHandler != null) {
                return customHandler.invoke(proxy, method, args);
            }
            return defaultReturn(method.getReturnType());
        };
        return (T) Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, handler);
    }
}
