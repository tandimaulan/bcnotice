/*
 * Copyright (c) 2026 PT KA Yuen Indonesia. All rights reserved.
 * @author Tandi Maulana
 */
package com.kyi.bc.notice.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.kyi.bc.notice.model.Material;

@Mapper
public interface MaterialMapper {
  @Select({
    "<script>",
    "SELECT MAT_ID as matId, ",
    "TYPE_MATG as typeMatg, ",
    "MAT_NO as matNo, ",
    "UNIT_MAT as unitMat, ",
    "WT_PER as wtPer, ",
    "FROM_MK as fromMk, ",
    "USE_MK as useMk, ",
    "RT_WST as rtWst, ",
    "MAT_NM as matNm, ",
    "MAT_NM2 as matNm2, ",
    "DT_E as dtE, ",
    "TM_OPR as tmOpr ",
    "FROM TB_GWMAT",
    "<where>",
    "<if test='filter != null and filter.search != null and filter.search != \"\"'>",
    "AND (UPPER(MAT_NO) LIKE '%' || UPPER(#{filter.search}) || '%' ",
    "OR UPPER(MAT_NM) LIKE '%' || UPPER(#{filter.search}) || '%')",
    "</if>",
    "<if test='filter != null and filter.typeSno != null and filter.typeSno != \"\"'>",
    "AND TYPE_MATG = #{filter.typeSno}",
    "</if>",
    "</where>",
    "</script>",
  })
  List<Material> findAll();
}

