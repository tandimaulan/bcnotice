package com.kyi.bc.notice.mapper.auth;

import com.kyi.bc.notice.model.auth.Session;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SessionMapper {
    String COLUMNS = "TOKEN, USER_ID, REFRESH_TOKEN, CREATED_AT, EXPIRES_AT";

    @Insert("""
            INSERT INTO TB_SYSSESSION (TOKEN, USER_ID, REFRESH_TOKEN, CREATED_AT, EXPIRES_AT)
            VALUES (#{token}, #{userId}, #{refreshToken}, #{createdAt}, #{expiresAt})
            """)
    int insert(Session session);

    // Define the named result map on this method so MyBatis registers it.
    // Explicit column-to-property mapping prevents the auto-mapper from silently
    // dropping timestamp fields (the previous auto-only mapping combined with the
    // default LocalDateTimeTypeHandler returned null for Oracle TIMESTAMP columns).
    @Select("SELECT " + COLUMNS + " FROM TB_SYSSESSION WHERE TOKEN = #{token}")
    @Results(id = "sessionResultMap", value = {
            @Result(property = "token", column = "TOKEN"),
            @Result(property = "userId", column = "USER_ID"),
            @Result(property = "refreshToken", column = "REFRESH_TOKEN"),
            @Result(property = "createdAt", column = "CREATED_AT"),
            @Result(property = "expiresAt", column = "EXPIRES_AT")
    })
    Session findByToken(@Param("token") String token);

    @Select("SELECT " + COLUMNS + " FROM TB_SYSSESSION WHERE REFRESH_TOKEN = #{refreshToken}")
    @ResultMap("sessionResultMap")
    Session findByRefreshToken(@Param("refreshToken") String refreshToken);

    @Delete("DELETE FROM TB_SYSSESSION WHERE TOKEN = #{token}")
    int deleteByToken(@Param("token") String token);

    @Delete("DELETE FROM TB_SYSSESSION WHERE USER_ID = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Update("UPDATE TB_SYSSESSION SET EXPIRES_AT = #{expiresAt} WHERE TOKEN = #{token}")
    int updateExpiresAtByToken(@Param("token") String token, @Param("expiresAt") LocalDateTime expiresAt);

    @Delete("DELETE FROM TB_SYSSESSION WHERE EXPIRES_AT < #{now}")
    int deleteExpired(@Param("now") LocalDateTime now);
}
