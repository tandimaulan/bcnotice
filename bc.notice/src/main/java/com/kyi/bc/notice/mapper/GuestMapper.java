/*
 * Copyright (c) 2026 PT KA Yuen Indonesia. All rights reserved.
 * @author Tandi Maulana
 */
package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.Guest;

@Mapper
public interface GuestMapper {
  // Find all
  @Select({
    "<script>",
    "SELECT CUST_NO as custNo, ",
    "CUSTOM_NO as customNo, ",
    "LOCAL_MK as localMk, ",
    "USE_MK as useMk, ",
    "CURR_NO as currNo, ",
    "TYPE_CD as typeCd, ",
    "CUST_NM as custNm, ",
    "CUST_NMS as custNms, ",
    "CTRY_NM as ctryNm, ",
    "AREA_ID as areaId ",
    "FROM TB_GWCUST",
    "<where>",
    "<if test='filter != null and filter.search != null and filter.search != \"\"'>",
    "AND (UPPER(CUST_NO) LIKE '%' || UPPER(#{filter.search}) || '%' ",
    "OR UPPER(CUST_NM) LIKE '%' || UPPER(#{filter.search}) || '%')",
    "</if>",
    "</where>",
    "</script>",
  })
  List<Guest> findAll();

  // Find by ID (CUST_NO)
  @Select(
    "SELECT CUST_NO as custNo, " +
      "CUSTOM_NO as customNo, " +
      "LOCAL_MK as localMk, " +
      "USE_MK as useMk, " +
      "CURR_NO as currNo, " +
      "TYPE_CD as typeCd, " +
      "CUST_NM as custNm, " +
      "CUST_NMS as custNms, " +
      "CTRY_NM as ctryNm, " +
      "AREA_ID as areaId " +
      "FROM TB_GWCUST WHERE CUST_NO = #{custNo}"
  )
  Guest findByCustNo();
}

