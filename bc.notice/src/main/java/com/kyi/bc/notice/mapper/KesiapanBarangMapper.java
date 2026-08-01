package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.KesiapanBarangEntity;

@Mapper
public interface KesiapanBarangMapper {
    @Select("SELECT * FROM BCSYS.TB_BCKESIAPAN_BARANG WHERE ID = #{headerId}")
    @Results({
        @Result(id = true, property = "idKesiapan", column = "ID_KESIAPAN"),
        @Result(property = "id", column = "ID"),
        @Result(property = "kodeJenisBarang", column = "KODE_JENIS_BARANG"),
        @Result(property = "kodeJenisGudang", column = "KODE_JENIS_GUDANG"),
        @Result(property = "namaPic", column = "NAMA_PIC"),
        @Result(property = "alamat", column = "ALAMAT"),
        @Result(property = "nomorTelpPic", column = "NOMOR_TELP_PIC"),
        @Result(property = "jumlahContainer20", column = "JUMLAH_CONTAINER_20"),
        @Result(property = "jumlahContainer40", column = "JUMLAH_CONTAINER_40"),
        @Result(property = "lokasiSiapPeriksa", column = "LOKASI_SIAP_PERIKSA"),
        @Result(property = "kodeCaraStuffing", column = "KODE_CARA_STUFFING"),
        @Result(property = "kodeJenisPartOf", column = "KODE_JENIS_PART_OF"),
        @Result(property = "tanggalPkb", column = "TANGGAL_PKB"),
        @Result(property = "waktuSiapPeriksa", column = "WAKTU_SIAP_PERIKSA"),
    })
    List<KesiapanBarangEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCKESIAPAN_BARANG (",
        "ID_KESIAPAN, ID, KODE_JENIS_BARANG, KODE_JENIS_GUDANG, NAMA_PIC, ALAMAT, NOMOR_TELP_PIC, ",
        "JUMLAH_CONTAINER_20, JUMLAH_CONTAINER_40, LOKASI_SIAP_PERIKSA, KODE_CARA_STUFFING, ",
        "KODE_JENIS_PART_OF, TANGGAL_PKB, WAKTU_SIAP_PERIKSA",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_KESIAPAN_BARANG.NEXTVAL, #{id}, #{kodeJenisBarang}, #{kodeJenisGudang}, ",
        "#{namaPic}, #{alamat}, #{nomorTelpPic}, #{jumlahContainer20}, #{jumlahContainer40}, ",
        "#{lokasiSiapPeriksa}, #{kodeCaraStuffing}, #{kodeJenisPartOf}, #{tanggalPkb}, #{waktuSiapPeriksa})",
    })
    void insert(KesiapanBarangEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCKESIAPAN_BARANG WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
