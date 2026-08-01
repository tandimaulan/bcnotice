package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.PengangkutEntity;

@Mapper
public interface PengangkutMapper {
    @Select("SELECT * FROM BCSYS.TB_BCPENGANGKUT WHERE ID = #{headerId} ORDER BY SERI_PENGANGKUT")
    @Results({
        @Result(id = true, property = "idPengangkut", column = "ID_PENGANGKUT"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriPengangkut", column = "SERI_PENGANGKUT"),
        @Result(property = "kodeBendera", column = "KODE_BENDERA"),
        @Result(property = "namaPengangkut", column = "NAMA_PENGANGKUT"),
        @Result(property = "nomorPengangkut", column = "NOMOR_PENGANGKUT"),
        @Result(property = "kodeCaraAngkut", column = "KODE_CARA_ANGKUT"),
        @Result(property = "caraPengangkutanLainnya", column = "CARA_PENGANGKUTAN_LAINNYA"),
    })
    List<PengangkutEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCPENGANGKUT (",
        "ID_PENGANGKUT, ID, SERI_PENGANGKUT, KODE_BENDERA, NAMA_PENGANGKUT, ",
        "NOMOR_PENGANGKUT, KODE_CARA_ANGKUT, CARA_PENGANGKUTAN_LAINNYA",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_PENGANGKUT.NEXTVAL, #{id}, #{seriPengangkut}, #{kodeBendera}, ",
        "#{namaPengangkut}, #{nomorPengangkut}, #{kodeCaraAngkut}, #{caraPengangkutanLainnya})",
    })
    void insert(PengangkutEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCPENGANGKUT WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
