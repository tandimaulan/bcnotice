package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.BarangSpekKhususEntity;

@Mapper
public interface BarangSpekKhususMapper {
    @Select("SELECT * FROM BCSYS.TB_BCBARANG_SPEK_KHUSUS WHERE ID_BARANG = #{idBarang}")
    @Results(id = "spkkhususResult", value = {
        @Result(id = true, property = "idBarangSpekKhusus", column = "ID_BARANG_SPEK_KHUSUS"),
        @Result(property = "idBarang", column = "ID_BARANG"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriBarangSpekKhusus", column = "SERI_BARANG_SPEK_KHUSUS"),
        @Result(property = "kodeSpekKhusus", column = "KODE_SPEK_KHUSUS"),
        @Result(property = "uraianBarangSpekKhusus", column = "URAIAN_BARANG_SPEK_KHUSUS"),
    })
    List<BarangSpekKhususEntity> findByBarang(@Param("idBarang") Long idBarang);

    @Insert({
        "INSERT INTO BCSYS.TB_BCBARANG_SPEK_KHUSUS (",
        "ID_BARANG_SPEK_KHUSUS, ID_BARANG, ID, SERI_BARANG_SPEK_KHUSUS, KODE_SPEK_KHUSUS, URAIAN_BARANG_SPEK_KHUSUS",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_BARANG_SPEK.NEXTVAL, #{idBarang}, #{id}, #{seriBarangSpekKhusus}, ",
        "#{kodeSpekKhusus}, #{uraianBarangSpekKhusus})",
    })
    void insert(BarangSpekKhususEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCBARANG_SPEK_KHUSUS WHERE ID_BARANG = #{idBarang}")
    int deleteByBarang(@Param("idBarang") Long idBarang);
}
