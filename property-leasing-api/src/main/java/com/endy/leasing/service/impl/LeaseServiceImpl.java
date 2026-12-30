package com.endy.leasing.service.impl;

import com.endy.leasing.exception.BusinessRuleException;
import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.LeaseRequest;
import com.endy.leasing.model.dto.response.LeaseResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.entity.Agent;
import com.endy.leasing.model.entity.Lease;
import com.endy.leasing.model.entity.Property;
import com.endy.leasing.model.entity.Tenant;
import com.endy.leasing.repository.AgentRepository;
import com.endy.leasing.repository.LeaseRepository;
import com.endy.leasing.repository.PaymentRepository;
import com.endy.leasing.repository.PropertyRepository;
import com.endy.leasing.repository.TenantRepository;
import com.endy.leasing.security.RecordScope;
import com.endy.leasing.service.LeaseService;
import com.endy.leasing.utils.SecurityUtils;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeaseServiceImpl implements LeaseService {

    private static final String RESOURCE = "Lease";

    /** BR-5: the only allowed status moves. Final states have no entry. */
    private static final Map<String, Set<String>> MOVES = Map.of(
            Lease.DRAFT, Set.of(Lease.ACTIVE, Lease.CANCELLED),
            Lease.ACTIVE, Set.of(Lease.EXPIRED, Lease.TERMINATED));

    private final LeaseRepository repository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;
    private final AgentRepository agentRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LeaseResponse> list(String q, String status, Long propertyId, Long tenantId, Long agentId, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        String st = status == null || status.isBlank() ? null : status.trim().toUpperCase();
        long scope = RecordScope.agentScope(SecurityUtils.currentUser());
        long agentFilter = scope != 0 ? scope : (agentId == null ? 0L : agentId);
        var page = repository.search(term, st, propertyId == null ? 0L : propertyId,
                tenantId == null ? 0L : tenantId, agentFilter, pageable);
        Map<Long, BigDecimal> totals = new java.util.HashMap<>();
        if (!page.isEmpty()) {
            for (Object[] row : paymentRepository.totalsForLeases(page.getContent().stream().map(Lease::getId).toList())) {
                totals.put((Long) row[0], (BigDecimal) row[1]);
            }
        }
        return PageResponse.from(page, l -> toResponse(l, totals.getOrDefault(l.getId(), BigDecimal.ZERO)));
    }

    @Override
    @Transactional(readOnly = true)
    public LeaseResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public LeaseResponse create(LeaseRequest r) {
        checkDates(r);
        Lease lease = new Lease();
        lease.setStatus(Lease.DRAFT);
        String number = clean(r.leaseNo());
        if (number == null) {
            number = generateNumber();
        } else if (repository.existsByLeaseNoIgnoreCase(number)) {
            throw new ConflictException("A lease with number '" + number + "' already exists");
        }
        lease.setLeaseNo(number);
        lease.setProperty(property(r.propertyId()));
        lease.setTenant(tenant(r.tenantId()));
        lease.setAgent(agent(resolveAgentId(r.agentId(), null)));
        lease.setStartDate(r.startDate());
        lease.setEndDate(r.endDate());
        lease.setMonthlyRent(r.monthlyRent());
        lease.setDeposit(r.deposit() == null ? BigDecimal.ZERO : r.deposit());
        return toResponse(find(repository.saveAndFlush(lease).getId()));
    }

    @Override
    @Transactional
    public LeaseResponse update(Long id, LeaseRequest r) {
        Lease lease = find(id);
        checkDates(r);
        switch (lease.getStatus()) {
            case Lease.DRAFT -> {
                String number = clean(r.leaseNo());
                if (number != null && !number.equalsIgnoreCase(lease.getLeaseNo())) {
                    if (repository.existsByLeaseNoIgnoreCaseAndIdNot(number, id)) {
                        throw new ConflictException("A lease with number '" + number + "' already exists");
                    }
                    lease.setLeaseNo(number);
                }
                lease.setProperty(property(r.propertyId()));
                lease.setTenant(tenant(r.tenantId()));
                lease.setAgent(agent(resolveAgentId(r.agentId(), lease.getAgent().getId())));
                lease.setStartDate(r.startDate());
            }
            case Lease.ACTIVE -> {
                // A-10: an ACTIVE lease may only change end date, rent and deposit.
                String number = clean(r.leaseNo());
                boolean same = r.propertyId().equals(lease.getProperty().getId())
                        && r.tenantId().equals(lease.getTenant().getId())
                        && (r.agentId() == null || r.agentId().equals(lease.getAgent().getId()))
                        && r.startDate().equals(lease.getStartDate())
                        && (number == null || number.equalsIgnoreCase(lease.getLeaseNo()));
                if (!same) {
                    throw new BusinessRuleException("An ACTIVE lease can only change end date, monthly rent and deposit");
                }
            }
            default -> throw new BusinessRuleException("A " + lease.getStatus() + " lease cannot be changed");
        }
        lease.setEndDate(r.endDate());
        lease.setMonthlyRent(r.monthlyRent());
        lease.setDeposit(r.deposit() == null ? BigDecimal.ZERO : r.deposit());
        repository.saveAndFlush(lease); // the overlap exclusion constraint answers 409 here (BR-3)
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public LeaseResponse changeStatus(Long id, String target) {
        Lease lease = find(id);
        Set<String> allowed = MOVES.getOrDefault(lease.getStatus(), Set.of());
        if (!allowed.contains(target)) {
            throw new BusinessRuleException("A " + lease.getStatus() + " lease cannot move to " + target
                    + (allowed.isEmpty() ? " (final state)" : " (allowed: " + String.join(", ", new java.util.TreeSet<>(allowed)) + ")"));
        }
        lease.setStatus(target);
        repository.saveAndFlush(lease); // DRAFT -> ACTIVE hits the overlap constraint when dates clash (BR-3)
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Lease lease = find(id);
        try {
            repository.delete(lease);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Lease '" + lease.getLeaseNo() + "' has payments and cannot be deleted");
        }
    }

    /** Record scope: an AGENT user sees only own leases; others answer 404 (not 403) so ids are not leaked. */
    private Lease find(Long id) {
        Lease lease = repository.findDetailedById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
        long scope = RecordScope.agentScope(SecurityUtils.currentUser());
        if (scope != 0 && !lease.getAgent().getId().equals(scope)) {
            throw NotFoundException.of(RESOURCE, id);
        }
        return lease;
    }

    private void checkDates(LeaseRequest r) {
        if (!r.endDate().isAfter(r.startDate())) {
            throw new BusinessRuleException("End date must be after start date");
        }
    }

    /** A-13: AGENT users always get their own agent; others must name one (the current one stays on update). */
    private Long resolveAgentId(Long requested, Long current) {
        long scope = RecordScope.agentScope(SecurityUtils.currentUser());
        if (scope > 0) {
            return scope;
        }
        if (scope < 0) {
            throw new BusinessRuleException("This user is not linked to an agent");
        }
        Long id = requested != null ? requested : current;
        if (id == null) {
            throw new BusinessRuleException("agentId is required");
        }
        return id;
    }

    private String generateNumber() {
        String number;
        do {
            number = String.format("L-%06d", repository.nextLeaseNumber());
        } while (repository.existsByLeaseNoIgnoreCase(number));
        return number;
    }

    private Property property(Long id) {
        return propertyRepository.findById(id).orElseThrow(() -> new BusinessRuleException("Property " + id + " does not exist"));
    }

    private Tenant tenant(Long id) {
        return tenantRepository.findById(id).orElseThrow(() -> new BusinessRuleException("Tenant " + id + " does not exist"));
    }

    private Agent agent(Long id) {
        return agentRepository.findById(id).orElseThrow(() -> new BusinessRuleException("Agent " + id + " does not exist"));
    }

    private LeaseResponse toResponse(Lease l) {
        return toResponse(l, paymentRepository.totalForLease(l.getId()));
    }

    private LeaseResponse toResponse(Lease l, BigDecimal paidTotal) {
        return new LeaseResponse(l.getId(), l.getLeaseNo(), l.getProperty().getId(), l.getProperty().getCode(), l.getProperty().getTitle(),
                l.getTenant().getId(), l.getTenant().getFullName(), l.getAgent().getId(), l.getAgent().getFullName(),
                l.getStartDate(), l.getEndDate(), l.getMonthlyRent(), l.getDeposit(), l.getStatus(), paidTotal,
                l.getCreatedAt(), l.getUpdatedAt());
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
