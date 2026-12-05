package com.careerpilot.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AssessmentQuestionMigrationTest {

    @TempDir
    Path directory;

    @Test
    void migrationBackfillsExistingAnswersAndKeepsTheFlagWhenAnswersExpire() {
        JdbcTemplate jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:sqlite:" + directory.resolve("legacy.db")));
        jdbc.execute("CREATE TABLE assessment_question (id INTEGER PRIMARY KEY)");
        jdbc.execute("CREATE TABLE assessment_answer (question_id INTEGER NOT NULL)");
        jdbc.update("INSERT INTO assessment_question (id) VALUES (1), (2)");
        jdbc.update("INSERT INTO assessment_answer (question_id) VALUES (1)");

        new AssessmentQuestionMigration(jdbc);
        assertEquals(1, jdbc.queryForObject("SELECT ever_answered FROM assessment_question WHERE id = 1", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT ever_answered FROM assessment_question WHERE id = 2", Integer.class));

        jdbc.update("DELETE FROM assessment_answer");
        new AssessmentQuestionMigration(jdbc);
        assertEquals(1, jdbc.queryForObject("SELECT ever_answered FROM assessment_question WHERE id = 1", Integer.class));
    }
}
