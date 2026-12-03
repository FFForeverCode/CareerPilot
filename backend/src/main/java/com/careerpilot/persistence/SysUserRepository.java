package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SysUserRepository extends JpaRepository<SysUser, Long> {
    Optional<SysUser> findByStudentNo(String studentNo);

    long countByRole(String role);

    @Query("""
            select u from SysUser u
            where u.role = 'student'
              and (:kw is null or :kw = '' or u.realName like concat('%', :kw, '%')
                   or u.studentNo like concat('%', :kw, '%'))
            order by u.id asc
            """)
    List<SysUser> searchStudents(@Param("kw") String kw);
}
