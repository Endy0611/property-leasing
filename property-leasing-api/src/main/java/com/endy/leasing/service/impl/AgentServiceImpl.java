package com.endy.leasing.service.impl;

import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.AgentRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.AgentResponse;
import com.endy.leasing.model.entity.Agent;
import com.endy.leasing.repository.AgentRepository;
import com.endy.leasing.service.AgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private static final String RESOURCE = "Agent";

    private final AgentRepository repository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AgentResponse> list(String q, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        return PageResponse.from(repository.search(term, pageable), this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AgentResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public AgentResponse create(AgentRequest request) {
        String email = clean(request.email());
        if (email != null && repository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A agent with email '" + email + "' already exists");
        }
        String licenseNo = clean(request.licenseNo());
        if (licenseNo != null && repository.existsByLicenseNoIgnoreCase(licenseNo)) {
            throw new ConflictException("A agent with licence number '" + licenseNo + "' already exists");
        }
        Agent entity = new Agent();
        apply(entity, request);
        return toResponse(repository.saveAndFlush(entity));
    }

    @Override
    @Transactional
    public AgentResponse update(Long id, AgentRequest request) {
        Agent entity = find(id);
        String email = clean(request.email());
        if (email != null && repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("A agent with email '" + email + "' already exists");
        }
        String licenseNo = clean(request.licenseNo());
        if (licenseNo != null && repository.existsByLicenseNoIgnoreCaseAndIdNot(licenseNo, id)) {
            throw new ConflictException("A agent with licence number '" + licenseNo + "' already exists");
        }
        apply(entity, request);
        return toResponse(repository.saveAndFlush(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Agent entity = find(id);
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Agent '" + entity.getFullName() + "' is used by leases or user accounts and cannot be deleted");
        }
    }

    private Agent find(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
    }

    private void apply(Agent entity, AgentRequest request) {
        entity.setFullName(request.fullName().trim());
        entity.setEmail(clean(request.email()));
        entity.setPhone(clean(request.phone()));
        entity.setLicenseNo(clean(request.licenseNo()));
    }

    private AgentResponse toResponse(Agent e) {
        return new AgentResponse(e.getId(), e.getFullName(), e.getEmail(), e.getPhone(), e.getLicenseNo(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
