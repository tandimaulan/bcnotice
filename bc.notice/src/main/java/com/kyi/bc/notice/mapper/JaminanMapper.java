package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.JaminanEntity;

@Mapper
public interface JaminanMapper {
    @Select("SELECT * FROM BCSYS.TB_BCJAMINAN WHERE ID = #{headerId}")
    @Results({
        @Result(id = true, property = "idJaminan", column = "ID_JAMINAN"),
        @Result(property = "id", column = "ID"),
        @Result(property = "nomorBpj", column = "NOMOR_BPJ"),
        @Result(property = "tanggalBpj", column = "TANGGAL_BPJ"),
        @Result(property = "kodeJenisJaminan", column = "KODE_JENIS_JAMINAN"),
        @Result(property = "nomorJaminan", column = "NOMOR_JAMINAN"),
        @Result(property = "tanggalJaminan", column = "TANGGAL_JAMINAN"),
        @Result(property = "tanggalJatuhTempo", column = "TANGGAL_JATUH_TEMPO"),
        @Result(property = "penjamin", column = "PENJAMIN"),
        @Result(property = "nilaiJaminan", column = "NILAI_JAMINAN"),
    })
    List<JaminanEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCJAMINAN (",
        "ID_JAMINAN, ID, NOMOR_BPJ, TANGGAL_BPJ, KODE_JENIS_JAMINAN, NOMOR_JAMINAN, ",
        "TANGGAL_JAMINAN, TANGGAL_JATUH_TEMPO, PENJAMIN, NILAI_JAMINAN",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_JAMINAN.NEXTVAL, #{id}, #{nomorBpj}, #{tanggalBpj}, ",
        "#{kodeJenisJaminan}, #{nomorJaminan}, #{tanggalJaminan}, #{tanggalJatuhTempo}, ",
        "#{penjamin}, #{nilaiJaminan})",
    })
    void insert(JaminanEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCJAMINAN WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
