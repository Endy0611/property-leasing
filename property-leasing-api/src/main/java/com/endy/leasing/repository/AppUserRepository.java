package com.endy.leasing.repository;

import com.endy.leasing.model.entity.AppUser;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<AppUser> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    @Query("select u from AppUser u where u.id = :id")
    Optional<AppUser> findDetailedById(@Param("id") Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByAgentId(Long agentId);

    boolean existsByAgentIdAndIdNot(Long agentId, Long id);

    @Query("select count(u) from AppUser u where u.enabled = true and exists (select r from u.roles r where r.name = 'ADMIN')")
    long countEnabledAdmins();

    @Query("select count(u) from AppUser u where exists (select r from u.roles r where r.id = :roleId)")
    long countByRoleId(@Param("roleId") Long roleId);

    // enabledFilter: 0 any, 1 enabled only, 2 disabled only. roleId 0 = any (a null Long binds as bytea in PostgreSQL).
    @Query("""
            select u from AppUser u
            where (:q is null
                   or lower(u.email) like lower(concat('%', cast(:q as string), '%'))
                   or lower(u.fullName) like lower(concat('%', cast(:q as string), '%')))
              and (:enabledFilter = 0 or (:enabledFilter = 1 and u.enabled = true) or (:enabledFilter = 2 and u.enabled = false))
              and (:roleId = 0L or exists (select r from u.roles r where r.id = :roleId))
            """)
    Page<AppUser> search(@Param("q") String q, @Param("enabledFilter") int enabledFilter, @Param("roleId") long roleId, Pageable pageable);
}
