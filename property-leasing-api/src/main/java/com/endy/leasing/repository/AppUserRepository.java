package com.endy.leasing.repository;

import com.endy.leasing.model.entity.AppUser;
import java.util.Optional;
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
}
