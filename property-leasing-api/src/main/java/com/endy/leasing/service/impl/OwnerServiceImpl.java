package com.endy.leasing.service.impl;

import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.OwnerRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.OwnerResponse;
import com.endy.leasing.model.entity.Owner;
import com.endy.leasing.repository.OwnerRepository;
import com.endy.leasing.service.OwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OwnerServiceImpl implements OwnerService {

    private static final String RESOURCE = "Owner";

    private final OwnerRepository repository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OwnerResponse> list(String q, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        return PageResponse.from(repository.search(term, pageable), this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OwnerResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public OwnerResponse create(OwnerRequest request) {
        String email = clean(request.email());
        if (email != null && repository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A owner with email '" + email + "' already exists");
        }
        Owner entity = new Owner();
        apply(entity, request);
        return toResponse(repository.saveAndFlush(entity));
    }

    @Override
    @Transactional
    public OwnerResponse update(Long id, OwnerRequest request) {
        Owner entity = find(id);
        String email = clean(request.email());
        if (email != null && repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("A owner with email '" + email + "' already exists");
        }
        apply(entity, request);
        return toResponse(repository.saveAndFlush(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Owner entity = find(id);
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Owner '" + entity.getFullName() + "' is used by properties and cannot be deleted");
        }
    }

    private Owner find(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
    }

    private void apply(Owner entity, OwnerRequest request) {
        entity.setFullName(request.fullName().trim());
        entity.setEmail(clean(request.email()));
        entity.setPhone(clean(request.phone()));
        entity.setAddress(clean(request.address()));
    }

    private OwnerResponse toResponse(Owner e) {
        return new OwnerResponse(e.getId(), e.getFullName(), e.getEmail(), e.getPhone(), e.getAddress(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
