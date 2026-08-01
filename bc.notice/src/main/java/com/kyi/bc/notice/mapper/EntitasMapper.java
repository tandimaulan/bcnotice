package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.EntitasEntity;

@Mapper
public interface EntitasMapper {
    @Select("SELECT * FROM BCSYS.TB_BCENTITAS WHERE ID = #{headerId} ORDER BY SERI_ENTITAS")
    @Results({
        @Result(id = true, property = "idEntitas", column = "ID_ENTITAS"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriEntitas", column = "SERI_ENTITAS"),
        @Result(property = "kodeEntitas", column = "KODE_ENTITAS"),
        @Result(property = "kodeJenisIdentitas", column = "KODE_JENIS_IDENTITAS"),
        @Result(property = "kodeJenisApi", column = "KODE_JENIS_API"),
        @Result(property = "kodeStatus", column = "KODE_STATUS"),
        @Result(property = "kodeNegara", column = "KODE_NEGARA"),
        @Result(property = "namaEntitas", column = "NAMA_ENTITAS"),
        @Result(property = "nibEntitas", column = "NIB_ENTITAS"),
        @Result(property = "niperEntitas", column = "NIPER_ENTITAS"),
        @Result(property = "nomorIdentitas", column = "NOMOR_IDENTITAS"),
        @Result(property = "nomorIjinEntitas", column = "NOMOR_IJIN_ENTITAS"),
        @Result(property = "tanggalIjinEntitas", column = "TANGGAL_IJIN_ENTITAS"),
        @Result(property = "alamatEntitas", column = "ALAMAT_ENTITAS"),
    })
    List<EntitasEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCENTITAS (",
        "ID_ENTITAS, ID, SERI_ENTITAS, KODE_ENTITAS, KODE_JENIS_IDENTITAS, KODE_JENIS_API, ",
        "KODE_STATUS, KODE_NEGARA, NAMA_ENTITAS, NIB_ENTITAS, NIPER_ENTITAS, ",
        "NOMOR_IDENTITAS, NOMOR_IJIN_ENTITAS, TANGGAL_IJIN_ENTITAS, ALAMAT_ENTITAS",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_ENTITAS.NEXTVAL, #{id}, #{seriEntitas}, #{kodeEntitas}, ",
        "#{kodeJenisIdentitas}, #{kodeJenisApi}, #{kodeStatus}, #{kodeNegara}, #{namaEntitas}, ",
        "#{nibEntitas}, #{niperEntitas}, #{nomorIdentitas}, #{nomorIjinEntitas}, ",
        "#{tanggalIjinEntitas}, #{alamatEntitas})",
    })
    void insert(EntitasEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCENTITAS WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
