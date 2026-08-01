package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.BarangDokumenEntity;

@Mapper
public interface BarangDokumenMapper {
    @Select("SELECT * FROM BCSYS.TB_BCBARANG_DOKUMEN WHERE ID_BARANG = #{idBarang}")
    @Results({
        @Result(id = true, property = "idBarangDokumen", column = "ID_BARANG_DOKUMEN"),
        @Result(property = "idBarang", column = "ID_BARANG"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriDokumen", column = "SERI_DOKUMEN"),
        @Result(property = "seriIjin", column = "SERI_IJIN"),
    })
    List<BarangDokumenEntity> findByBarang(@Param("idBarang") Long idBarang);

    @Insert({
        "INSERT INTO BCSYS.TB_BCBARANG_DOKUMEN (",
        "ID_BARANG_DOKUMEN, ID_BARANG, ID, SERI_DOKUMEN, SERI_IJIN",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_BARANG_DOKUMEN.NEXTVAL, #{idBarang}, #{id}, #{seriDokumen}, #{seriIjin})",
    })
    void insert(BarangDokumenEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCBARANG_DOKUMEN WHERE ID_BARANG = #{idBarang}")
    int deleteByBarang(@Param("idBarang") Long idBarang);
}
