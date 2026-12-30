package com.endy.leasing.service.impl;

import com.endy.leasing.exception.BusinessRuleException;
import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.PropertyRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PropertyResponse;
import com.endy.leasing.model.entity.Owner;
import com.endy.leasing.model.entity.Property;
import com.endy.leasing.model.entity.PropertyType;
import com.endy.leasing.repository.LeaseRepository;
import com.endy.leasing.repository.OwnerRepository;
import com.endy.leasing.repository.PropertyRepository;
import com.endy.leasing.repository.PropertyTypeRepository;
import com.endy.leasing.service.PropertyService;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {

    private static final String RESOURCE = "Property";

    private final PropertyRepository repository;
    private final PropertyTypeRepository typeRepository;
    private final OwnerRepository ownerRepository;
    private final LeaseRepository leaseRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PropertyResponse> list(String q, String status, Long propertyTypeId, Long ownerId, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        String st = status == null || status.isBlank() ? null : status.trim().toUpperCase();
        // LEASED is derived, so it is not a stored value to filter on here.
        var page = repository.search(term, st, propertyTypeId == null ? 0L : propertyTypeId, ownerId == null ? 0L : ownerId, pageable);
        Set<Long> leased = leasedAmong(page.getContent().stream().map(Property::getId).toList());
        return PageResponse.from(page, p -> toResponse(p, leased.contains(p.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyResponse get(Long id) {
        return toResponse(find(id), isLeased(id));
    }

    @Override
    @Transactional
    public PropertyResponse create(PropertyRequest request) {
        String code = request.code().trim();
        if (repository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("A property with code '" + code + "' already exists");
        }
        Property property = new Property();
        apply(property, request);
        Long newId = repository.saveAndFlush(property).getId();
        return toResponse(find(newId), false);
    }

    @Override
    @Transactional
    public PropertyResponse update(Long id, PropertyRequest request) {
        Property property = find(id);
        String code = request.code().trim();
        if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new ConflictException("A property with code '" + code + "' already exists");
        }
        apply(property, request);
        repository.saveAndFlush(property);
        return toResponse(find(id), isLeased(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Property property = find(id);
        try {
            repository.delete(property);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Property '" + property.getCode() + "' has leases and cannot be deleted");
        }
    }

    private Property find(Long id) {
        return repository.findDetailedById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
    }

    private void apply(Property p, PropertyRequest r) {
        PropertyType type = typeRepository.findById(r.propertyTypeId())
                .orElseThrow(() -> new BusinessRuleException("Property type " + r.propertyTypeId() + " does not exist"));
        Owner owner = ownerRepository.findById(r.ownerId())
                .orElseThrow(() -> new BusinessRuleException("Owner " + r.ownerId() + " does not exist"));
        p.setCode(r.code().trim());
        p.setTitle(r.title().trim());
        p.setAddress(r.address().trim());
        p.setCity(r.city().trim());
        p.setBedrooms((short) (r.bedrooms() == null ? 0 : r.bedrooms().shortValue()));
        p.setBathrooms((short) (r.bathrooms() == null ? 0 : r.bathrooms().shortValue()));
        p.setAreaSqm(r.areaSqm());
        p.setStatus(r.status() == null || r.status().isBlank() ? Property.AVAILABLE : r.status());
        p.setPropertyType(type);
        p.setOwner(owner);
    }

    private Set<Long> leasedAmong(List<Long> ids) {
        return ids.isEmpty() ? Set.of() : new HashSet<>(leaseRepository.leasedPropertyIds(ids, LocalDate.now()));
    }

    private boolean isLeased(Long id) {
        return !leasedAmong(List.of(id)).isEmpty();
    }

    private PropertyResponse toResponse(Property p, boolean leased) {
        return new PropertyResponse(p.getId(), p.getCode(), p.getTitle(), p.getAddress(), p.getCity(),
                p.getBedrooms(), p.getBathrooms(), p.getAreaSqm(), p.getStatus(), leased ? Property.LEASED : p.getStatus(),
                p.getPropertyType().getId(), p.getPropertyType().getName(), p.getOwner().getId(), p.getOwner().getFullName(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
