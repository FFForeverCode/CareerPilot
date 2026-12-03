package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {
    Optional<UserFavorite> findByUserIdAndDirectionId(Long userId, Long directionId);

    List<UserFavorite> findByUserIdOrderByIdAsc(Long userId);

    boolean existsByDirectionId(Long directionId);
}
