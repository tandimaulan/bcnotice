package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.BankDevisaEntity;

@Mapper
public interface BankDevisaMapper {
    @Select("SELECT * FROM BCSYS.TB_BCBANK_DEVISA WHERE ID = #{headerId} ORDER BY SERI_BANK")
    @Results({
        @Result(id = true, property = "idBankDevisa", column = "ID_BANK_DEVISA"),
        @Result(property = "id", column = "ID"),
        @Result(property = "seriBank", column = "SERI_BANK"),
        @Result(property = "kodeBank", column = "KODE_BANK"),
        @Result(property = "namaBank", column = "NAMA_BANK"),
    })
    List<BankDevisaEntity> findByHeader(@Param("headerId") Long headerId);

    @Insert({
        "INSERT INTO BCSYS.TB_BCBANK_DEVISA (",
        "ID_BANK_DEVISA, ID, SERI_BANK, KODE_BANK, NAMA_BANK",
        ") VALUES (",
        "BCSYS.SEQ_TB_BC_BANK_DEVISA.NEXTVAL, #{id}, #{seriBank}, #{kodeBank}, #{namaBank})",
    })
    void insert(BankDevisaEntity entity);

    @Delete("DELETE FROM BCSYS.TB_BCBANK_DEVISA WHERE ID = #{headerId}")
    int deleteByHeader(@Param("headerId") Long headerId);
}
