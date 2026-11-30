package com.projects.ecommerce.Config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Ensures the database and all tables use utf8mb4 charset to support Arabic and other Unicode characters.
 * Runs once on application startup to fix any existing tables created with latin1 charset.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CharsetInitializer {

    private final DataSource dataSource;

    @PostConstruct
    @Transactional
    public void fixCharset() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            // Set connection charset to utf8mb4
            statement.execute("SET NAMES utf8mb4");
            statement.execute("SET character_set_connection = utf8mb4");
            log.info("Set connection charset to utf8mb4");

            // Get database name
            String dbName;
            try (ResultSet rs = statement.executeQuery("SELECT DATABASE()")) {
                dbName = rs.next() ? rs.getString(1) : null;
            }

            if (dbName == null) {
                log.warn("Could not determine database name, skipping charset fix");
                return;
            }

            log.info("Fixing charset for database: {}", dbName);

            // Set database default charset
            statement.execute("ALTER DATABASE `" + dbName + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            log.info("Set database default charset to utf8mb4");

            // Get all tables in the database
            List<String> tables = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery(
                    "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = '" + dbName + "'")) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME"));
                }
            }

            log.info("Found {} tables to convert", tables.size());

            // Convert each table to utf8mb4
            int successCount = 0;
            int errorCount = 0;
            for (String table : tables) {
                try {
                    statement.execute("ALTER TABLE `" + table + "` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                    log.info("Successfully converted table '{}' to utf8mb4", table);
                    successCount++;
                } catch (Exception e) {
                    log.warn("Could not convert table '{}': {}", table, e.getMessage());
                    errorCount++;
                }
            }

            log.info("Charset conversion complete: {} succeeded, {} failed out of {} tables", 
                     successCount, errorCount, tables.size());

        } catch (Exception e) {
            log.error("Failed to initialize charset: {}", e.getMessage(), e);
        }
    }
}
