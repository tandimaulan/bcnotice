package com.kyi.bc.notice.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectKey;
import org.apache.ibatis.annotations.Update;

import com.kyi.bc.notice.model.BcHeadEntity;

@Mapper
public interface BcHeadMapper {

    @Select({
        "<script>",
        "SELECT ID, NOMOR_AJU, KODE_DOKUMEN, ASAL_DATA, NAMA_TTD, JABATAN_TTD, KOTA_TTD, ",
        "TANGGAL_AJU, TANGGAL_TTD, TANGGAL_TIBA, TANGGAL_EKSPOR, NILAI_BARANG, KODE_VALUTA, ",
        "BRUTO, NETTO, JUMLAH_KONTAINER, SERI, KODE_KANTOR, KODE_TUJUAN_TPB, KODE_JENIS_TPB, ",
        "KODE_TUJUAN_PENGIRIMAN, KODE_PEMBAYAR, KODE_CARA_BAYAR, KODE_LOKASI_BAYAR, ",
        "CREATED_AT, UPDATED_AT, STATUS ",
        "FROM BCSYS.TB_BCHEAD ",
        "<where>",
        "  <if test='kodeDokumen != null and kodeDokumen != \"\"'>AND KODE_DOKUMEN = #{kodeDokumen}</if>",
        "  <if test='query != null and query != \"\"'>AND (NOMOR_AJU LIKE '%' || #{query} || '%' OR NAMA_TTD LIKE '%' || #{query} || '%')</if>",
        "</where>",
        "ORDER BY CREATED_AT DESC",
        "</script>",
    })
    @Results({
        @Result(id = true, property = "id", column = "ID"),
        @Result(property = "nomorAju", column = "NOMOR_AJU"),
        @Result(property = "kodeDokumen", column = "KODE_DOKUMEN"),
        @Result(property = "asalData", column = "ASAL_DATA"),
        @Result(property = "namaTtd", column = "NAMA_TTD"),
        @Result(property = "jabatanTtd", column = "JABATAN_TTD"),
        @Result(property = "kotaTtd", column = "KOTA_TTD"),
        @Result(property = "tanggalAju", column = "TANGGAL_AJU"),
        @Result(property = "tanggalTtd", column = "TANGGAL_TTD"),
        @Result(property = "tanggalTiba", column = "TANGGAL_TIBA"),
        @Result(property = "tanggalEkspor", column = "TANGGAL_EKSPOR"),
        @Result(property = "nilaiBarang", column = "NILAI_BARANG"),
        @Result(property = "kodeValuta", column = "KODE_VALUTA"),
        @Result(property = "bruto", column = "BRUTO"),
        @Result(property = "netto", column = "NETTO"),
        @Result(property = "jumlahKontainer", column = "JUMLAH_KONTAINER"),
        @Result(property = "seri", column = "SERI"),
        @Result(property = "kodeKantor", column = "KODE_KANTOR"),
        @Result(property = "kodeTujuanTpb", column = "KODE_TUJUAN_TPB"),
        @Result(property = "kodeJenisTpb", column = "KODE_JENIS_TPB"),
        @Result(property = "kodeTujuanPengiriman", column = "KODE_TUJUAN_PENGIRIMAN"),
        @Result(property = "kodePembayar", column = "KODE_PEMBAYAR"),
        @Result(property = "kodeCaraBayar", column = "KODE_CARA_BAYAR"),
        @Result(property = "kodeLokasiBayar", column = "KODE_LOKASI_BAYAR"),
        @Result(property = "createdAt", column = "CREATED_AT"),
        @Result(property = "updatedAt", column = "UPDATED_AT"),
        @Result(property = "status", column = "STATUS"),
    })
    List<BcHeadEntity> findAll(@Param("kodeDokumen") String kodeDokumen, @Param("query") String query);

    @Select("SELECT ID, NOMOR_AJU, KODE_DOKUMEN, ASAL_DATA, NAMA_TTD, JABATAN_TTD, KOTA_TTD, "
        + "TANGGAL_AJU, TANGGAL_TTD, TANGGAL_TIBA, TANGGAL_EKSPOR, NILAI_BARANG, KODE_VALUTA, "
        + "BRUTO, NETTO, JUMLAH_KONTAINER, SERI, KODE_KANTOR, KODE_TUJUAN_TPB, KODE_JENIS_TPB, "
        + "KODE_TUJUAN_PENGIRIMAN, KODE_PEMBAYAR, KODE_CARA_BAYAR, KODE_LOKASI_BAYAR, "
        + "CREATED_AT, UPDATED_AT, STATUS FROM BCSYS.TB_BCHEAD WHERE ID = #{id}")
    @Results({
        @Result(id = true, property = "id", column = "ID"),
        @Result(property = "nomorAju", column = "NOMOR_AJU"),
        @Result(property = "kodeDokumen", column = "KODE_DOKUMEN"),
        @Result(property = "asalData", column = "ASAL_DATA"),
        @Result(property = "namaTtd", column = "NAMA_TTD"),
        @Result(property = "jabatanTtd", column = "JABATAN_TTD"),
        @Result(property = "kotaTtd", column = "KOTA_TTD"),
        @Result(property = "tanggalAju", column = "TANGGAL_AJU"),
        @Result(property = "tanggalTtd", column = "TANGGAL_TTD"),
        @Result(property = "tanggalTiba", column = "TANGGAL_TIBA"),
        @Result(property = "tanggalEkspor", column = "TANGGAL_EKSPOR"),
        @Result(property = "nilaiBarang", column = "NILAI_BARANG"),
        @Result(property = "kodeValuta", column = "KODE_VALUTA"),
        @Result(property = "bruto", column = "BRUTO"),
        @Result(property = "netto", column = "NETTO"),
        @Result(property = "jumlahKontainer", column = "JUMLAH_KONTAINER"),
        @Result(property = "seri", column = "SERI"),
        @Result(property = "kodeKantor", column = "KODE_KANTOR"),
        @Result(property = "kodeTujuanTpb", column = "KODE_TUJUAN_TPB"),
        @Result(property = "kodeJenisTpb", column = "KODE_JENIS_TPB"),
        @Result(property = "kodeTujuanPengiriman", column = "KODE_TUJUAN_PENGIRIMAN"),
        @Result(property = "kodePembayar", column = "KODE_PEMBAYAR"),
        @Result(property = "kodeCaraBayar", column = "KODE_CARA_BAYAR"),
        @Result(property = "kodeLokasiBayar", column = "KODE_LOKASI_BAYAR"),
        @Result(property = "createdAt", column = "CREATED_AT"),
        @Result(property = "updatedAt", column = "UPDATED_AT"),
        @Result(property = "status", column = "STATUS"),
    })
    BcHeadEntity findById(@Param("id") Long id);

    @Select("SELECT ID, NOMOR_AJU, KODE_DOKUMEN, ASAL_DATA, NAMA_TTD, JABATAN_TTD, KOTA_TTD, "
        + "TANGGAL_AJU, TANGGAL_TTD, TANGGAL_TIBA, TANGGAL_EKSPOR, NILAI_BARANG, KODE_VALUTA, "
        + "BRUTO, NETTO, JUMLAH_KONTAINER, SERI, KODE_KANTOR, KODE_TUJUAN_TPB, KODE_JENIS_TPB, "
        + "KODE_TUJUAN_PENGIRIMAN, KODE_PEMBAYAR, KODE_CARA_BAYAR, KODE_LOKASI_BAYAR, "
        + "CREATED_AT, UPDATED_AT, STATUS FROM BCSYS.TB_BCHEAD WHERE NOMOR_AJU = #{nomorAju}")
    @Results({
        @Result(id = true, property = "id", column = "ID"),
        @Result(property = "nomorAju", column = "NOMOR_AJU"),
        @Result(property = "kodeDokumen", column = "KODE_DOKUMEN"),
        @Result(property = "asalData", column = "ASAL_DATA"),
        @Result(property = "namaTtd", column = "NAMA_TTD"),
        @Result(property = "jabatanTtd", column = "JABATAN_TTD"),
        @Result(property = "kotaTtd", column = "KOTA_TTD"),
        @Result(property = "tanggalAju", column = "TANGGAL_AJU"),
        @Result(property = "tanggalTtd", column = "TANGGAL_TTD"),
        @Result(property = "tanggalTiba", column = "TANGGAL_TIBA"),
        @Result(property = "tanggalEkspor", column = "TANGGAL_EKSPOR"),
        @Result(property = "nilaiBarang", column = "NILAI_BARANG"),
        @Result(property = "kodeValuta", column = "KODE_VALUTA"),
        @Result(property = "bruto", column = "BRUTO"),
        @Result(property = "netto", column = "NETTO"),
        @Result(property = "jumlahKontainer", column = "JUMLAH_KONTAINER"),
        @Result(property = "seri", column = "SERI"),
        @Result(property = "kodeKantor", column = "KODE_KANTOR"),
        @Result(property = "kodeTujuanTpb", column = "KODE_TUJUAN_TPB"),
        @Result(property = "kodeJenisTpb", column = "KODE_JENIS_TPB"),
        @Result(property = "kodeTujuanPengiriman", column = "KODE_TUJUAN_PENGIRIMAN"),
        @Result(property = "kodePembayar", column = "KODE_PEMBAYAR"),
        @Result(property = "kodeCaraBayar", column = "KODE_CARA_BAYAR"),
        @Result(property = "kodeLokasiBayar", column = "KODE_LOKASI_BAYAR"),
        @Result(property = "createdAt", column = "CREATED_AT"),
        @Result(property = "updatedAt", column = "UPDATED_AT"),
        @Result(property = "status", column = "STATUS"),
    })
    BcHeadEntity findByNomorAju(@Param("nomorAju") String nomorAju);

    @Insert({
        "INSERT INTO BCSYS.TB_BCHEAD (",
        "ID, NOMOR_AJU, KODE_DOKUMEN, ASAL_DATA, NAMA_TTD, JABATAN_TTD, KOTA_TTD, ",
        "TANGGAL_AJU, TANGGAL_TTD, TANGGAL_TIBA, TANGGAL_EKSPOR, NILAI_BARANG, KODE_VALUTA, ",
        "BRUTO, NETTO, JUMLAH_KONTAINER, SERI, KODE_KANTOR, KODE_TUJUAN_TPB, KODE_JENIS_TPB, ",
        "KODE_TUJUAN_PENGIRIMAN, KODE_PEMBAYAR, KODE_CARA_BAYAR, KODE_LOKASI_BAYAR, ",
        "CREATED_AT, UPDATED_AT, STATUS",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_DOKUMEN_HEADER.NEXTVAL, ",
        "#{nomorAju}, #{kodeDokumen}, #{asalData}, #{namaTtd}, #{jabatanTtd}, #{kotaTtd}, ",
        "#{tanggalAju}, #{tanggalTtd}, #{tanggalTiba}, #{tanggalEkspor}, #{nilaiBarang}, #{kodeValuta}, ",
        "#{bruto}, #{netto}, #{jumlahKontainer}, #{seri}, #{kodeKantor}, #{kodeTujuanTpb}, #{kodeJenisTpb}, ",
        "#{kodeTujuanPengiriman}, #{kodePembayar}, #{kodeCaraBayar}, #{kodeLokasiBayar}, ",
        "CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, COALESCE(#{status}, 'Draft')",
        ")",
    })
    @SelectKey(statement = "SELECT BCSYS.SEQ_TB_BC_DOKUMEN_HEADER.CURRVAL FROM DUAL",
        keyProperty = "id", before = false, resultType = Long.class)
    void insert(BcHeadEntity entity);

    @Update({
        "<script>",
        "UPDATE BCSYS.TB_BCHEAD <set>",
        "<if test='namaTtd != null'>NAMA_TTD = #{namaTtd},</if>",
        "<if test='jabatanTtd != null'>JABATAN_TTD = #{jabatanTtd},</if>",
        "<if test='kotaTtd != null'>KOTA_TTD = #{kotaTtd},</if>",
        "<if test='tanggalAju != null'>TANGGAL_AJU = #{tanggalAju},</if>",
        "<if test='tanggalTtd != null'>TANGGAL_TTD = #{tanggalTtd},</if>",
        "<if test='tanggalTiba != null'>TANGGAL_TIBA = #{tanggalTiba},</if>",
        "<if test='tanggalEkspor != null'>TANGGAL_EKSPOR = #{tanggalEkspor},</if>",
        "<if test='nilaiBarang != null'>NILAI_BARANG = #{nilaiBarang},</if>",
        "<if test='kodeValuta != null'>KODE_VALUTA = #{kodeValuta},</if>",
        "<if test='bruto != null'>BRUTO = #{bruto},</if>",
        "<if test='netto != null'>NETTO = #{netto},</if>",
        "<if test='jumlahKontainer != null'>JUMLAH_KONTAINER = #{jumlahKontainer},</if>",
        "<if test='seri != null'>SERI = #{seri},</if>",
        "<if test='kodeKantor != null'>KODE_KANTOR = #{kodeKantor},</if>",
        "<if test='kodeTujuanTpb != null'>KODE_TUJUAN_TPB = #{kodeTujuanTpb},</if>",
        "<if test='kodeJenisTpb != null'>KODE_JENIS_TPB = #{kodeJenisTpb},</if>",
        "<if test='kodeTujuanPengiriman != null'>KODE_TUJUAN_PENGIRIMAN = #{kodeTujuanPengiriman},</if>",
        "<if test='kodePembayar != null'>KODE_PEMBAYAR = #{kodePembayar},</if>",
        "<if test='kodeCaraBayar != null'>KODE_CARA_BAYAR = #{kodeCaraBayar},</if>",
        "<if test='kodeLokasiBayar != null'>KODE_LOKASI_BAYAR = #{kodeLokasiBayar},</if>",
        "<if test='status != null'>STATUS = #{status},</if>",
        "UPDATED_AT = CURRENT_TIMESTAMP",
        "</set> WHERE ID = #{id}",
        "</script>",
    })
    int update(BcHeadEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCHEAD WHERE ID = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT BCSYS.SEQ_TB_BC_DOKUMEN_HEADER.NEXTVAL FROM DUAL")
    Long nextHeaderId();

    /** Convenience method that exposes the row count for {@code findAll}. */
    default long countAll() {
        return findAll(null, null).size();
    }

    /** Light projection used to populate summary lists. */
    default List<Map<String, Object>> summarize(String kodeDokumen, String query) {
        return findAll(kodeDokumen, query).stream()
            .map(line -> java.util.Map.<String, Object>of("summary", line.toString()))
            .toList();
    }
}
