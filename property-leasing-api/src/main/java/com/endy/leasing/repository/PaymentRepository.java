package com.endy.leasing.repository;

import com.endy.leasing.model.entity.Payment;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByPaymentNoIgnoreCase(String paymentNo);

    boolean existsByPaymentNoIgnoreCaseAndIdNot(String paymentNo, Long id);

    @EntityGraph(attributePaths = {"lease", "lease.tenant", "lease.property", "lease.agent"})
    Optional<Payment> findDetailedById(Long id);

    @Query(value = "select nextval('payment_no_seq')", nativeQuery = true)
    long nextPaymentNumber();

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.lease.id = :leaseId")
    BigDecimal totalForLease(@Param("leaseId") Long leaseId);

    /** Rows of [leaseId, sum] for the given leases (leases without payments are absent). */
    @Query("select p.lease.id, sum(p.amount) from Payment p where p.lease.id in :ids group by p.lease.id")
    List<Object[]> totalsForLeases(@Param("ids") Collection<Long> ids);

    // leaseId and agentId use 0 for "no filter" (a null Long binds as bytea in PostgreSQL).
    @EntityGraph(attributePaths = {"lease", "lease.tenant", "lease.property", "lease.agent"})
    @Query("""
            select p from Payment p
            where (:q is null
                   or lower(p.paymentNo) like lower(concat('%', cast(:q as string), '%'))
                   or lower(p.lease.leaseNo) like lower(concat('%', cast(:q as string), '%'))
                   or lower(p.lease.tenant.fullName) like lower(concat('%', cast(:q as string), '%')))
              and (:method is null or p.method = cast(:method as string))
              and (:leaseId = 0L or p.lease.id = :leaseId)
              and (:agentId = 0L or p.lease.agent.id = :agentId)
            """)
    Page<Payment> search(@Param("q") String q, @Param("method") String method, @Param("leaseId") long leaseId,
            @Param("agentId") long agentId, Pageable pageable);
}
