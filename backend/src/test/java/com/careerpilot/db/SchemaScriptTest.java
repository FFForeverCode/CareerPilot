package com.careerpilot.db;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import java.nio.charset.StandardCharsets;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchemaScriptTest {

    @Test
    void deletingTheFileAndRunningScriptsRebuildsSeed() throws Exception {
        Path dir = Files.createTempDirectory("career-schema");
        Path db = dir.resolve("career.db");
        load(db);
        assertSeed(db);
        Files.delete(db);
        load(db);
        assertSeed(db);
    }

    private void load(Path db) throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + db.toAbsolutePath().toString().replace('\\', '/'))) {
            ScriptUtils.executeSqlScript(connection, new EncodedResource(new ClassPathResource("db/career_schema.sql"), StandardCharsets.UTF_8));
            ScriptUtils.executeSqlScript(connection, new EncodedResource(new ClassPathResource("db/career_seed.sql"), StandardCharsets.UTF_8));
        }
    }

    private void assertSeed(Path db) throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + db.toAbsolutePath().toString().replace('\\', '/'))) {
            assertEquals(14, count(connection, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'"));
            assertEquals(14, count(connection, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name NOT LIKE 'sqlite_%'"));
            assertEquals(24, count(connection, "SELECT COUNT(*) FROM assessment_question"));
            assertEquals(8, count(connection, "SELECT COUNT(*) FROM (SELECT type_a AS t FROM assessment_question UNION ALL SELECT type_b FROM assessment_question) WHERE t = 'R'"));
            assertEquals(8, count(connection, "SELECT COUNT(*) FROM (SELECT type_a AS t FROM assessment_question UNION ALL SELECT type_b FROM assessment_question) WHERE t = 'I'"));
            assertEquals(8, count(connection, "SELECT COUNT(*) FROM direction_item"));
            assertEquals(4, count(connection, "SELECT COUNT(DISTINCT category) FROM direction_item"));
            assertEquals(1, count(connection, "SELECT COUNT(*) FROM announcement WHERE pinned = 1 AND offline = 0 AND content LIKE '%实训演示%'"));
            assertEquals(1, count(connection, "SELECT COUNT(*) FROM sys_config WHERE timeout_seconds = 30 AND mock_on = 0 AND assistant_on = 1"));
            assertEquals(3, count(connection, "SELECT COUNT(*) FROM sys_user WHERE length(password_hash) = 60 AND password_hash LIKE '$2%'"));
            assertEquals(0, count(connection, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'direction_item' AND lower(sql) LIKE '%salary%'"));
            assertEquals(0, count(connection, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'sys_config' AND (lower(sql) LIKE '%apikey%' OR lower(sql) LIKE '%secret%')"));
            try (Statement statement = connection.createStatement();
                 ResultSet keys = statement.executeQuery("PRAGMA foreign_key_check")) {
                assertTrue(!keys.next());
            }
        }
    }

    private int count(Connection connection, String sql) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getInt(1);
        }
    }
}
