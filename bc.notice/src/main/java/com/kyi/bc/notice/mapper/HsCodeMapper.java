/*
 * Copyright (c) 2026 PT KA Yuen Indonesia. All rights reserved.
 * @author Tandi Maulana
 */
package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.HsCode;

@Mapper
public interface HsCodeMapper {
  @Select({
    "<script>",
    "SELECT HS_ID as hsId, ",
    "DT_ADD as dtAdd, ",
    "HS_NO as hsNo, ",
    "TYPE_HS as typeHs, ",
    "UNIT_HS as unitHs, ",
    "OFEN_MK as ofenMk, ",
    "USE_MK as useMk, ",
    "DT_STP as dtStp, ",
    "TM_OPR as tmOpr, ",
    "HS_NOB as hsNob, ",
    "HS_NMB as hsNmb, ",
    "HS_NM as hsNm ",
    "FROM TB_GWHS",
    "<where>",
    "<if test='filter != null and filter.search != null and filter.search != \"\"'>",
    "AND (UPPER(HS_NO) LIKE '%' || UPPER(#{filter.search}) || '%' ",
    "OR UPPER(HS_NM) LIKE '%' || UPPER(#{filter.search}) || '%')",
    "</if>",
    "</where>",
    "</script>",
  })
  List<HsCode> findAll();
}

