/*
 * Copyright (c) 2026 PT KA Yuen Indonesia. All rights reserved.
 * @author Tandi Maulana
 */
package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.Supplier;

@Mapper
public interface SupplierMapper {
  @Select({
    "<script>",
    "SELECT SUPP_NO as suppNo, ",
    "VENDER_NO as venderNo, ",
    "LOCAL_MK as localMk, ",
    "USE_MK as useMk, ",
    "CURR_NO as currNo, ",
    "TYPE_CD as typeCd, ",
    "SUPP_NM as suppNm, ",
    "SUPP_NMS as suppNms, ",
    "CTRY_NM as ctryNm, ",
    "AREA_ID as areaId ",
    "FROM TB_GWSUPP",
    "<where>",
    "<if test='filter != null and filter.search != null and filter.search != \"\"'>",
    "AND (UPPER(SUPP_NO) LIKE '%' || UPPER(#{filter.search}) || '%' ",
    "OR UPPER(SUPP_NM) LIKE '%' || UPPER(#{filter.search}) || '%')",
    "</if>",
    "</where>",
    "</script>",
  })
  List<Supplier> findAll();

  @Select(
    "SELECT SUPP_NO as suppNo, " +
      "VENDER_NO as venderNo, " +
      "LOCAL_MK as localMk, " +
      "USE_MK as useMk, " +
      "CURR_NO as currNo, " +
      "TYPE_CD as typeCd, " +
      "SUPP_NM as suppNm, " +
      "SUPP_NMS as suppNms, " +
      "CTRY_NM as ctryNm, " +
      "AREA_ID as areaId " +
      "FROM TB_GWSUPP WHERE SUPP_NO = #{suppNo}"
  )
  Supplier findBySuppNo(String suppNo);
}

