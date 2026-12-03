package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByOfflineOrderByPinnedDescIdDesc(Integer offline);

    List<Announcement> findAllByOrderByPinnedDescIdDesc();
}
