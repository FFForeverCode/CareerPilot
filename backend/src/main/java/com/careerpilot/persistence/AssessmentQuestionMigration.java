package com.careerpilot.persistence;

import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@DependsOnDatabaseInitialization
class AssessmentQuestionMigration {

    AssessmentQuestionMigration(JdbcTemplate jdbc) {
        Integer columnCount = jdbc.queryForObject("""
                SELECT count(*) FROM pragma_table_info('assessment_question')
                WHERE name = 'ever_answered'
                """, Integer.class);
        if (Integer.valueOf(0).equals(columnCount)) {
            jdbc.execute("""
                    ALTER TABLE assessment_question ADD COLUMN ever_answered INTEGER
                    NOT NULL DEFAULT 0 CHECK (ever_answered IN (0, 1))
                    """);
        }
        jdbc.update("""
                UPDATE assessment_question
                SET ever_answered = 1
                WHERE ever_answered = 0 AND EXISTS (
                    SELECT 1 FROM assessment_answer
                    WHERE question_id = assessment_question.id
                )
                """);
    }
}
