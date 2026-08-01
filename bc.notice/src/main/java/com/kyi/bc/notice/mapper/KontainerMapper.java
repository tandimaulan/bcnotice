package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.KontainerEntity;

@Mapper
public interface KontainerMapper {
    @Select("SELECT * FROM BCSYS.TB_BCKONTAINER WHERE ID = #{headerId} ORDER BY SERI_KONTAINER")
    @Results({
        @Result(id = true, property = "idKontainer", column = "ID_KONTAINER"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriKontainer", column = "SERI_KONTAINER"),
        @Result(property = "kodeJenisKontainer", column = "KODE_JENIS_KONTAINER"),
        @Result(property = "kodeTipeKontainer", column = "KODE_TIPE_KONTAINER"),
        @Result(property = "kodeUkuranKontainer", column = "KODE_UKURAN_KONTAINER"),
        @Result(property = "nomorKontainer", column = "NOMOR_KONTAINER"),
    })
    List<KontainerEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCKONTAINER (",
        "ID_KONTAINER, ID, SERI_KONTAINER, KODE_JENIS_KONTAINER, KODE_TIPE_KONTAINER, ",
        "KODE_UKURAN_KONTAINER, NOMOR_KONTAINER",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_KONTAINER.NEXTVAL, #{id}, #{seriKontainer}, #{kodeJenisKontainer}, ",
        "#{kodeTipeKontainer}, #{kodeUkuranKontainer}, #{nomorKontainer})",
    })
    void insert(KontainerEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCKONTAINER WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
