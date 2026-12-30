package com.endy.leasing.repository;

import com.endy.leasing.model.entity.Property;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    // typeId and ownerId use 0 for "no filter": a null Long binds as bytea in PostgreSQL and breaks the query.

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @EntityGraph(attributePaths = {"propertyType", "owner"})
    Optional<Property> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"propertyType", "owner"})
    @Query("""
            select p from Property p
            where (:q is null
                   or lower(p.code) like lower(concat('%', cast(:q as string), '%'))
                   or lower(p.title) like lower(concat('%', cast(:q as string), '%'))
                   or lower(p.address) like lower(concat('%', cast(:q as string), '%'))
                   or lower(p.city) like lower(concat('%', cast(:q as string), '%')))
              and (:status is null or p.status = cast(:status as string))
              and (:typeId = 0L or p.propertyType.id = :typeId)
              and (:ownerId = 0L or p.owner.id = :ownerId)
            """)
    Page<Property> search(@Param("q") String q, @Param("status") String status,
            @Param("typeId") Long typeId, @Param("ownerId") Long ownerId, Pageable pageable);
}
