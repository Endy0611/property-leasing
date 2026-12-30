package com.endy.leasing.service.impl;

import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.PropertyTypeRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PropertyTypeResponse;
import com.endy.leasing.model.entity.PropertyType;
import com.endy.leasing.repository.PropertyTypeRepository;
import com.endy.leasing.service.PropertyTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropertyTypeServiceImpl implements PropertyTypeService {

    private static final String RESOURCE = "Property type";

    private final PropertyTypeRepository repository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PropertyTypeResponse> list(String q, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        return PageResponse.from(repository.search(term, pageable), this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyTypeResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public PropertyTypeResponse create(PropertyTypeRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("A property type named '" + name + "' already exists");
        }
        PropertyType type = new PropertyType();
        apply(type, request);
        return toResponse(repository.saveAndFlush(type));
    }

    @Override
    @Transactional
    public PropertyTypeResponse update(Long id, PropertyTypeRequest request) {
        PropertyType type = find(id);
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("A property type named '" + name + "' already exists");
        }
        apply(type, request);
        return toResponse(repository.saveAndFlush(type));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        PropertyType type = find(id);
        try {
            repository.delete(type);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Property type '" + type.getName() + "' is used by properties and cannot be deleted");
        }
    }

    private PropertyType find(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
    }

    private void apply(PropertyType type, PropertyTypeRequest request) {
        type.setName(request.name().trim());
        type.setDescription(blankToNull(request.description()));
    }

    private PropertyTypeResponse toResponse(PropertyType t) {
        return new PropertyTypeResponse(t.getId(), t.getName(), t.getDescription(), t.getCreatedAt(), t.getUpdatedAt());
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
