package com.endy.leasing.repository;

import com.endy.leasing.model.entity.Agent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByLicenseNoIgnoreCase(String value);

    boolean existsByLicenseNoIgnoreCaseAndIdNot(String value, Long id);

    @Query("""
            select e from Agent e
            where :q is null
               or lower(e.fullName) like lower(concat('%', cast(:q as string), '%'))
               or lower(coalesce(e.email, '')) like lower(concat('%', cast(:q as string), '%'))
               or lower(coalesce(e.phone, '')) like lower(concat('%', cast(:q as string), '%'))
               or lower(coalesce(e.licenseNo, '')) like lower(concat('%', cast(:q as string), '%'))
            """)
    Page<Agent> search(@Param("q") String q, Pageable pageable);
}
