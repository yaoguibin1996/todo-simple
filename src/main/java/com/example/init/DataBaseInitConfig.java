package com.example.init;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * @author ygb
 */
@Component
public class DataBaseInitConfig {
    private final SqlSessionFactory sqlSessionFactory;

    /**
     * 构造函数，初始化数据库会话工厂
     * @param sqlSessionFactory SQL会话工厂对象，用于创建数据库会话
     */
    public DataBaseInitConfig(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }


    /**
     * 数据库初始化器Bean，用于在应用启动时执行数据库初始化脚本
     * @return ApplicationRunner 应用启动运行器，包含数据库初始化逻辑
     */
    @Bean
    public ApplicationRunner databaseInitializer() {
        return args -> {
            try (SqlSession session = sqlSessionFactory.openSession();
                 InputStream schemaIs = Resources.getResourceAsStream("schema.sql")) {

                // 创建脚本执行器并配置
                ScriptRunner scriptRunner = new ScriptRunner(session.getConnection());
                scriptRunner.setLogWriter(null);

                // 执行数据库初始化脚本
                scriptRunner.runScript(new InputStreamReader(schemaIs, StandardCharsets.UTF_8));
                session.commit();
            } catch (Exception e) {
                throw new RuntimeException("数据库初始化失败", e);
            }
        };
    }
}

