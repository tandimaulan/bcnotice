package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.KemasanEntity;

@Mapper
public interface KemasanMapper {
    @Select("SELECT * FROM BCSYS.TB_BCKEMASAN WHERE ID = #{headerId} ORDER BY SERI_KEMASAN")
    @Results({
        @Result(id = true, property = "idKemasan", column = "ID_KEMASAN"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriKemasan", column = "SERI_KEMASAN"),
        @Result(property = "kodeJenisKemasan", column = "KODE_JENIS_KEMASAN"),
        @Result(property = "jumlahKemasan", column = "JUMLAH_KEMASAN"),
        @Result(property = "merkKemasan", column = "MERK_KEMASAN"),
    })
    List<KemasanEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCKEMASAN (",
        "ID_KEMASAN, ID, SERI_KEMASAN, KODE_JENIS_KEMASAN, JUMLAH_KEMASAN, MERK_KEMASAN",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_KEMASAN.NEXTVAL, #{id}, #{seriKemasan}, #{kodeJenisKemasan}, ",
        "#{jumlahKemasan}, #{merkKemasan})",
    })
    void insert(KemasanEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCKEMASAN WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
