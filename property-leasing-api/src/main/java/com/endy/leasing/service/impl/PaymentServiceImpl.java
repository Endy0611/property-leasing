package com.endy.leasing.service.impl;

import com.endy.leasing.exception.BusinessRuleException;
import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.PaymentRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PaymentResponse;
import com.endy.leasing.model.entity.Lease;
import com.endy.leasing.model.entity.Payment;
import com.endy.leasing.repository.LeaseRepository;
import com.endy.leasing.repository.PaymentRepository;
import com.endy.leasing.security.RecordScope;
import com.endy.leasing.service.PaymentService;
import com.endy.leasing.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final String RESOURCE = "Payment";

    private final PaymentRepository repository;
    private final LeaseRepository leaseRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> list(String q, String method, Long leaseId, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        String m = method == null || method.isBlank() ? null : method.trim().toUpperCase();
        long scope = RecordScope.agentScope(SecurityUtils.currentUser());
        return PageResponse.from(repository.search(term, m, leaseId == null ? 0L : leaseId, scope, pageable), this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public PaymentResponse create(PaymentRequest r) {
        Lease lease = activeLease(r.leaseId());
        Payment p = new Payment();
        String number = clean(r.paymentNo());
        if (number == null) {
            number = generateNumber();
        } else if (repository.existsByPaymentNoIgnoreCase(number)) {
            throw new ConflictException("A payment with number '" + number + "' already exists");
        }
        p.setPaymentNo(number);
        p.setLease(lease);
        apply(p, r);
        return toResponse(find(repository.saveAndFlush(p).getId()));
    }

    @Override
    @Transactional
    public PaymentResponse update(Long id, PaymentRequest r) {
        Payment p = find(id);
        // A-11: a payment is never moved to another lease, and only changes while its lease is ACTIVE.
        if (!p.getLease().getId().equals(r.leaseId())) {
            throw new BusinessRuleException("A payment cannot be moved to another lease");
        }
        if (!Lease.ACTIVE.equals(p.getLease().getStatus())) {
            throw new BusinessRuleException("Only payments of an ACTIVE lease can be changed (lease is " + p.getLease().getStatus() + ")");
        }
        String number = clean(r.paymentNo());
        if (number != null && !number.equalsIgnoreCase(p.getPaymentNo())) {
            if (repository.existsByPaymentNoIgnoreCaseAndIdNot(number, id)) {
                throw new ConflictException("A payment with number '" + number + "' already exists");
            }
            p.setPaymentNo(number);
        }
        apply(p, r);
        repository.saveAndFlush(p);
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    /** BR-6: the lease must exist and be ACTIVE. Another agent's lease looks like a missing one (no id leak). */
    private Lease activeLease(Long leaseId) {
        long scope = RecordScope.agentScope(SecurityUtils.currentUser());
        Lease lease = leaseRepository.findById(leaseId)
                .filter(l -> scope == 0 || (scope > 0 && l.getAgent().getId().equals(scope)))
                .orElseThrow(() -> new BusinessRuleException("Lease " + leaseId + " does not exist"));
        if (!Lease.ACTIVE.equals(lease.getStatus())) {
            throw new BusinessRuleException("Lease " + lease.getLeaseNo() + " is " + lease.getStatus() + "; only an ACTIVE lease accepts payments");
        }
        return lease;
    }

    private void apply(Payment p, PaymentRequest r) {
        p.setPaymentDate(r.paymentDate());
        p.setPeriodMonth(r.periodMonth().withDayOfMonth(1));
        p.setAmount(r.amount());
        p.setMethod(r.method());
        p.setNote(clean(r.note()));
    }

    /** Record scope: payments follow their lease's agent; others answer 404. */
    private Payment find(Long id) {
        Payment p = repository.findDetailedById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
        long scope = RecordScope.agentScope(SecurityUtils.currentUser());
        if (scope != 0 && !p.getLease().getAgent().getId().equals(scope)) {
            throw NotFoundException.of(RESOURCE, id);
        }
        return p;
    }

    private String generateNumber() {
        String number;
        do {
            number = String.format("P-%06d", repository.nextPaymentNumber());
        } while (repository.existsByPaymentNoIgnoreCase(number));
        return number;
    }

    private PaymentResponse toResponse(Payment p) {
        Lease l = p.getLease();
        return new PaymentResponse(p.getId(), p.getPaymentNo(), l.getId(), l.getLeaseNo(), l.getTenant().getFullName(),
                l.getProperty().getTitle(), p.getPaymentDate(), p.getPeriodMonth(), p.getAmount(), p.getMethod(), p.getNote(),
                p.getCreatedAt(), p.getUpdatedAt());
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
