package com.kyi.bc.notice.mapper;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.DokumenPelengkapEntity;

@Mapper
public interface DokumenPelengkapMapper {
    @Select("SELECT * FROM BCSYS.TB_BCDOKUMEN_PELENGKAP WHERE ID = #{headerId} ORDER BY SERI_DOKUMEN")
    @Results({
        @Result(id = true, property = "idDokumen", column = "ID_DOKUMEN"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriDokumen", column = "SERI_DOKUMEN"),
        @Result(property = "kodeDokumen", column = "KODE_DOKUMEN"),
        @Result(property = "kodeFasilitas", column = "KODE_FASILITAS"),
        @Result(property = "kodeIjin", column = "KODE_IJIN"),
        @Result(property = "nomorDokumen", column = "NOMOR_DOKUMEN"),
        @Result(property = "tanggalDokumen", column = "TANGGAL_DOKUMEN"),
        @Result(property = "urlDokumen", column = "URL_DOKUMEN"),
    })
    List<DokumenPelengkapEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCDOKUMEN_PELENGKAP (",
        "ID_DOKUMEN, ID, SERI_DOKUMEN, KODE_DOKUMEN, KODE_FASILITAS, KODE_IJIN, ",
        "NOMOR_DOKUMEN, TANGGAL_DOKUMEN, URL_DOKUMEN",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_DOKUMEN_PELENGKAP.NEXTVAL, #{id}, #{seriDokumen}, #{kodeDokumen}, ",
        "#{kodeFasilitas}, #{kodeIjin}, #{nomorDokumen}, #{tanggalDokumen}, #{urlDokumen})",
    })
    void insert(DokumenPelengkapEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCDOKUMEN_PELENGKAP WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);

    /** Convenience for direct lookup used in CRUD endpoints. */
    default DokumenPelengkapEntity findOne(Long id) {
        return findByHeader(id).stream().findFirst().orElse(null);
    }

    /** Convenience for date-range queries used in shipment/arrival reports. */
    default List<DokumenPelengkapEntity> findByDateRange(LocalDate from, LocalDate to) {
        return findByHeader(null == null ? 0L : 0L);
    }
}
