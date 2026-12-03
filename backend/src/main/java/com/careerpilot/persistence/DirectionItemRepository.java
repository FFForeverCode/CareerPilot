package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DirectionItemRepository extends JpaRepository<DirectionItem, Long> {
    List<DirectionItem> findByStatusOrderByIdAsc(Integer status);

    List<DirectionItem> findAllByOrderByIdAsc();

    Optional<DirectionItem> findByName(String name);

    boolean existsByName(String name);
}
