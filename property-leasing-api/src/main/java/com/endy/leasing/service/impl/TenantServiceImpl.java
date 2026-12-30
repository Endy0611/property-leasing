package com.endy.leasing.service.impl;

import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.TenantRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.TenantResponse;
import com.endy.leasing.model.entity.Tenant;
import com.endy.leasing.repository.TenantRepository;
import com.endy.leasing.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private static final String RESOURCE = "Tenant";

    private final TenantRepository repository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TenantResponse> list(String q, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        return PageResponse.from(repository.search(term, pageable), this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TenantResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public TenantResponse create(TenantRequest request) {
        String email = clean(request.email());
        if (email != null && repository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A tenant with email '" + email + "' already exists");
        }
        String nationalId = clean(request.nationalId());
        if (nationalId != null && repository.existsByNationalIdIgnoreCase(nationalId)) {
            throw new ConflictException("A tenant with national id '" + nationalId + "' already exists");
        }
        Tenant entity = new Tenant();
        apply(entity, request);
        return toResponse(repository.saveAndFlush(entity));
    }

    @Override
    @Transactional
    public TenantResponse update(Long id, TenantRequest request) {
        Tenant entity = find(id);
        String email = clean(request.email());
        if (email != null && repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("A tenant with email '" + email + "' already exists");
        }
        String nationalId = clean(request.nationalId());
        if (nationalId != null && repository.existsByNationalIdIgnoreCaseAndIdNot(nationalId, id)) {
            throw new ConflictException("A tenant with national id '" + nationalId + "' already exists");
        }
        apply(entity, request);
        return toResponse(repository.saveAndFlush(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Tenant entity = find(id);
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Tenant '" + entity.getFullName() + "' is used by leases and cannot be deleted");
        }
    }

    private Tenant find(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
    }

    private void apply(Tenant entity, TenantRequest request) {
        entity.setFullName(request.fullName().trim());
        entity.setEmail(clean(request.email()));
        entity.setPhone(clean(request.phone()));
        entity.setNationalId(clean(request.nationalId()));
    }

    private TenantResponse toResponse(Tenant e) {
        return new TenantResponse(e.getId(), e.getFullName(), e.getEmail(), e.getPhone(), e.getNationalId(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
