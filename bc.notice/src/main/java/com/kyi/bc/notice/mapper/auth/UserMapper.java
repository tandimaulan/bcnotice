package com.kyi.bc.notice.mapper.auth;

import com.kyi.bc.notice.model.auth.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.type.BooleanTypeHandler;
import org.apache.ibatis.type.JdbcType;

@Mapper
public interface UserMapper {
    String SELECT_COLUMNS = """
            ID, USERNAME, EMAIL, PASSWORD_HASH, FULL_NAME, ACTIVE,
            FAILED_LOGIN_ATTEMPTS, LOCKED_UNTIL, EMAIL_VERIFIED, EMAIL_VERIFIED_AT,
            CREATED_AT, UPDATED_AT
            """;

    @Select("SELECT " + SELECT_COLUMNS + " FROM TB_SYSUSER WHERE ID = #{id}")
    @Results(id = "userResultMap", value = {
            @Result(property = "id", column = "ID"),
            @Result(property = "username", column = "USERNAME"),
            @Result(property = "email", column = "EMAIL"),
            @Result(property = "passwordHash", column = "PASSWORD_HASH"),
            @Result(property = "fullName", column = "FULL_NAME"),
            @Result(property = "active", column = "ACTIVE", javaType = Boolean.class,
                    jdbcType = JdbcType.NUMERIC, typeHandler = BooleanTypeHandler.class),
            @Result(property = "failedLoginAttempts", column = "FAILED_LOGIN_ATTEMPTS"),
            @Result(property = "lockedUntil", column = "LOCKED_UNTIL"),
            @Result(property = "emailVerified", column = "EMAIL_VERIFIED", javaType = Boolean.class,
                    jdbcType = JdbcType.NUMERIC, typeHandler = BooleanTypeHandler.class),
            @Result(property = "emailVerifiedAt", column = "EMAIL_VERIFIED_AT"),
            @Result(property = "createdAt", column = "CREATED_AT"),
            @Result(property = "updatedAt", column = "UPDATED_AT")
    })
    User findById(@Param("id") Long id);

    @Select("SELECT " + SELECT_COLUMNS + " FROM TB_SYSUSER WHERE USERNAME = #{identifier} OR EMAIL = #{identifier}")
    @ResultMap("userResultMap")
    User findByUsernameOrEmail(@Param("identifier") String identifier);

    @Select("SELECT " + SELECT_COLUMNS + " FROM TB_SYSUSER WHERE EMAIL = #{email}")
    @ResultMap("userResultMap")
    User findByEmail(@Param("email") String email);

    @Update("""
            UPDATE TB_SYSUSER
            SET EMAIL = #{email}, FULL_NAME = #{fullName}, UPDATED_AT = #{updatedAt, jdbcType=TIMESTAMP}
            WHERE ID = #{id}
            """)
    int updateProfile(User user);

    @Update("""
            UPDATE TB_SYSUSER
            SET PASSWORD_HASH = #{passwordHash}, UPDATED_AT = #{updatedAt, jdbcType=TIMESTAMP}
            WHERE ID = #{id}
            """)
    int updatePassword(User user);

    @Update("""
            UPDATE TB_SYSUSER
            SET FAILED_LOGIN_ATTEMPTS = #{failedLoginAttempts},
                LOCKED_UNTIL = #{lockedUntil, jdbcType=TIMESTAMP},
                UPDATED_AT = #{updatedAt, jdbcType=TIMESTAMP}
            WHERE ID = #{id}
            """)
    int updateLoginSecurity(User user);
}
