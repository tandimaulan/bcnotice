package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.BarangTarifEntity;

@Mapper
public interface BarangTarifMapper {

    @Select("SELECT * FROM BCSYS.TB_BCBARANG_TARIF WHERE ID_BARANG = #{idBarang} ORDER BY ID_BARANG")
    @Results({
        @Result(id = true, property = "idBarangTarif", column = "ID_BARANG_TARIF"),
        @Result(property = "idBarang", column = "ID_BARANG"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriBarang", column = "SERI_BARANG"),
        @Result(property = "kodeJenisTarif", column = "KODE_JENIS_TARIF"),
        @Result(property = "kodeFasilitasTarif", column = "KODE_FASILITAS_TARIF"),
        @Result(property = "kodeJenisPungutan", column = "KODE_JENIS_PUNGUTAN"),
        @Result(property = "kodeSatuanBarang", column = "KODE_SATUAN_BARANG"),
        @Result(property = "jumlahSatuan", column = "JUMLAH_SATUAN"),
        @Result(property = "tarif", column = "TARIF"),
        @Result(property = "tarifFasilitas", column = "TARIF_FASILITAS"),
        @Result(property = "nilaiBayar", column = "NILAI_BAYAR"),
        @Result(property = "nilaiFasilitas", column = "NILAI_FASILITAS"),
        @Result(property = "nilaiSudahDilunasi", column = "NILAI_SUDAH_DILUNASI"),
    })
    List<BarangTarifEntity> findByBarang(@Param("idBarang") Long idBarang);

    @Insert({
        "INSERT INTO BCSYS.TB_BCBARANG_TARIF (",
        "ID_BARANG_TARIF, ID_BARANG, ID, SERI_BARANG, KODE_JENIS_TARIF, KODE_FASILITAS_TARIF, ",
        "KODE_JENIS_PUNGUTAN, KODE_SATUAN_BARANG, JUMLAH_SATUAN, TARIF, TARIF_FASILITAS, ",
        "NILAI_BAYAR, NILAI_FASILITAS, NILAI_SUDAH_DILUNASI",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_BARANG_TARIF.NEXTVAL, #{idBarang}, #{id}, #{seriBarang}, ",
        "#{kodeJenisTarif}, #{kodeFasilitasTarif}, #{kodeJenisPungutan}, #{kodeSatuanBarang}, ",
        "#{jumlahSatuan}, #{tarif}, #{tarifFasilitas}, #{nilaiBayar}, #{nilaiFasilitas}, ",
        "#{nilaiSudahDilunasi})",
    })
    void insert(BarangTarifEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCBARANG_TARIF WHERE ID_BARANG = #{idBarang}")
    int deleteByBarang(@Param("idBarang") Long idBarang);
}
