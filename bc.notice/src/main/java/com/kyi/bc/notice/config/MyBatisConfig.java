package com.kyi.bc.notice.config;

import java.time.LocalDateTime;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyBatisConfig {

    @Bean
    public ConfigurationCustomizer mybatisConfigurationCustomizer() {
        return configuration -> {
            configuration.setMapUnderscoreToCamelCase(true);
            // Register a custom LocalDateTime handler that reads TIMESTAMP values via
            // rs.getTimestamp(...) instead of the default jdbc4.2 rs.getObject(...).
            // The default handler in mybatis-3.5.19 returns null for Oracle 11g
            // TIMESTAMP columns when used with the ojdbc11 driver, which causes
            // downstream NPEs in code that touches the timestamp.
            LocalDateTimeTypeHandler typeHandler = new LocalDateTimeTypeHandler();
            configuration.getTypeHandlerRegistry().register(LocalDateTime.class, typeHandler);
            configuration.getTypeHandlerRegistry().register(LocalDateTime.class, JdbcType.TIMESTAMP, typeHandler);
        };
    }
}
