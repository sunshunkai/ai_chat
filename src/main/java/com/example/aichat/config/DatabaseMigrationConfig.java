package com.example.aichat.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@ConditionalOnProperty(name = "app.migration.enabled", havingValue = "true", matchIfMissing = true)
public class DatabaseMigrationConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigrationConfig.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigrationConfig(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void runMigrations() {
        log.info("开始执行数据库迁移...");

        // 创建迁移记录表
        createMigrationsTableIfNotExists();

        // 获取所有迁移脚本（按文件名排序）
        List<String> migrations = getMigrationScripts();
        if (migrations.isEmpty()) {
            log.info("未找到迁移脚本");
            return;
        }

        // 执行每个迁移脚本
        for (String migration : migrations) {
            String version = extractVersion(migration);
            if (version == null) continue;

            if (isMigrationExecuted(version)) {
                log.debug("迁移 {} 已执行，跳过", version);
                continue;
            }

            log.info("执行迁移脚本: {}", migration);
            executeMigration(migration, version);
        }

        log.info("数据库迁移完成");
    }

    private void createMigrationsTableIfNotExists() {
        String createTableSql = """
            CREATE TABLE IF NOT EXISTS schema_migrations (
                version VARCHAR(64) PRIMARY KEY,
                executed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """;
        jdbcTemplate.execute(createTableSql);
    }

    private List<String> getMigrationScripts() {
        List<String> scripts = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource("db/migration/");
            if (!resource.exists()) {
                return scripts;
            }
            String[] files = resource.getFile().list();
            if (files != null) {
                for (String file : files) {
                    if (file.endsWith(".sql")) {
                        scripts.add(file);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("无法读取迁移脚本目录", e);
        }
        scripts.sort(String::compareTo);
        return scripts;
    }

    private String extractVersion(String filename) {
        // 从文件名提取版本号，如 V1__init_schema.sql -> 1
        if (filename.startsWith("V") && filename.contains("__")) {
            int endIdx = filename.indexOf("__");
            return filename.substring(1, endIdx);
        }
        return null;
    }

    private boolean isMigrationExecuted(String version) {
        String sql = "SELECT COUNT(*) FROM schema_migrations WHERE version = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, version);
        return count != null && count > 0;
    }

    private void executeMigration(String filename, String version) {
        try {
            ClassPathResource resource = new ClassPathResource("db/migration/" + filename);
            String sql = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));

            // 分割并执行每条SQL语句
            for (String statement : splitStatements(sql)) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    jdbcTemplate.execute(trimmed);
                }
            }

            // 记录迁移已执行
            jdbcTemplate.update("INSERT INTO schema_migrations (version) VALUES (?)", version);
            log.info("迁移 {} 执行成功", version);
        } catch (Exception e) {
            log.error("迁移 {} 执行失败: {}", version, e.getMessage());
            throw new RuntimeException("迁移执行失败: " + filename, e);
        }
    }

    private List<String> splitStatements(String sql) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String line : sql.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                continue;
            }
            current.append(" ").append(trimmed);
            if (trimmed.endsWith(";")) {
                statements.add(current.toString());
                current = new StringBuilder();
            }
        }

        if (current.length() > 0) {
            String last = current.toString().trim();
            if (!last.isEmpty()) {
                statements.add(last);
            }
        }

        return statements;
    }
}
