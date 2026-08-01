package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.PungutanEntity;

@Mapper
public interface PungutanMapper {
    @Select("SELECT * FROM BCSYS.TB_BCPUNGUTAN WHERE ID = #{headerId}")
    @Results({
        @Result(id = true, property = "idPungutan", column = "ID_PUNGUTAN"),
        @Result(property = "id", column = "ID"),
        @Result(property = "kodeFasilitasTarif", column = "KODE_FASILITAS_TARIF"),
        @Result(property = "kodeJenisPungutan", column = "KODE_JENIS_PUNGUTAN"),
        @Result(property = "nilaiPungutan", column = "NILAI_PUNGUTAN"),
    })
    List<PungutanEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCPUNGUTAN (",
        "ID_PUNGUTAN, ID, KODE_FASILITAS_TARIF, KODE_JENIS_PUNGUTAN, NILAI_PUNGUTAN",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_PUNGUTAN.NEXTVAL, #{id}, #{kodeFasilitasTarif}, ",
        "#{kodeJenisPungutan}, #{nilaiPungutan})",
    })
    void insert(PungutanEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCPUNGUTAN WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
