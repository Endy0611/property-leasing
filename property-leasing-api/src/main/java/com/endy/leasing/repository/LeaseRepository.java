package com.endy.leasing.repository;

import com.endy.leasing.model.entity.Lease;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeaseRepository extends JpaRepository<Lease, Long> {

    boolean existsByLeaseNoIgnoreCase(String leaseNo);

    boolean existsByLeaseNoIgnoreCaseAndIdNot(String leaseNo, Long id);

    @EntityGraph(attributePaths = {"property", "tenant", "agent"})
    Optional<Lease> findDetailedById(Long id);

    @Query(value = "select nextval('lease_no_seq')", nativeQuery = true)
    long nextLeaseNumber();

    /** Property ids (among ids) that have an ACTIVE lease covering the given day (BR-9). */
    @Query("""
            select distinct l.property.id from Lease l
            where l.status = 'ACTIVE' and l.startDate <= :today and l.endDate >= :today and l.property.id in :ids
            """)
    List<Long> leasedPropertyIds(@Param("ids") Collection<Long> ids, @Param("today") LocalDate today);

    // propertyId, tenantId, agentId use 0 for "no filter" (a null Long binds as bytea in PostgreSQL).
    @EntityGraph(attributePaths = {"property", "tenant", "agent"})
    @Query("""
            select l from Lease l
            where (:q is null
                   or lower(l.leaseNo) like lower(concat('%', cast(:q as string), '%'))
                   or lower(l.property.title) like lower(concat('%', cast(:q as string), '%'))
                   or lower(l.property.code) like lower(concat('%', cast(:q as string), '%'))
                   or lower(l.tenant.fullName) like lower(concat('%', cast(:q as string), '%'))
                   or lower(l.agent.fullName) like lower(concat('%', cast(:q as string), '%')))
              and (:status is null or l.status = cast(:status as string))
              and (:propertyId = 0L or l.property.id = :propertyId)
              and (:tenantId = 0L or l.tenant.id = :tenantId)
              and (:agentId = 0L or l.agent.id = :agentId)
            """)
    Page<Lease> search(@Param("q") String q, @Param("status") String status, @Param("propertyId") long propertyId,
            @Param("tenantId") long tenantId, @Param("agentId") long agentId, Pageable pageable);
}
