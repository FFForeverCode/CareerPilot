package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    @Query("""
            select l from OperationLog l
            where (:userId is null or l.userId = :userId)
              and (:action is null or :action = '' or l.action = :action)
            order by l.id desc
            """)
    List<OperationLog> search(@Param("userId") Long userId, @Param("action") String action);
}
