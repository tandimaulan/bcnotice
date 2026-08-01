package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.BarangPemilikEntity;

@Mapper
public interface BarangPemilikMapper {
    @Select("SELECT * FROM BCSYS.TB_BCBARANG_PEMILIK WHERE ID_BARANG = #{idBarang}")
    @Results({
        @Result(id = true, property = "idBarangPemilik", column = "ID_BARANG_PEMILIK"),
        @Result(property = "idBarang", column = "ID_BARANG"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriEntitas", column = "SERI_ENTITAS"),
    })
    List<BarangPemilikEntity> findByBarang(@Param("idBarang") Long idBarang);

    @Insert({
        "INSERT INTO BCSYS.TB_BCBARANG_PEMILIK (",
        "ID_BARANG_PEMILIK, ID_BARANG, ID, SERI_ENTITAS",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_BARANG_PEMILIK.NEXTVAL, #{idBarang}, #{id}, #{seriEntitas})",
    })
    void insert(BarangPemilikEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCBARANG_PEMILIK WHERE ID_BARANG = #{idBarang}")
    int deleteByBarang(@Param("idBarang") Long idBarang);
}
