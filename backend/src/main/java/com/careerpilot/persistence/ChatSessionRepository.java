package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    List<ChatSession> findByUserIdAndDeletedFlagOrderByIdDesc(Long userId, Integer deletedFlag);

    Optional<ChatSession> findByIdAndUserIdAndDeletedFlag(Long id, Long userId, Integer deletedFlag);

    long countByDeletedFlag(Integer deletedFlag);
}
