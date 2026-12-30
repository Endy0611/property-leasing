package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.PropertyRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PropertyResponse;
import org.springframework.data.domain.Pageable;

public interface PropertyService {

    PageResponse<PropertyResponse> list(String q, String status, Long propertyTypeId, Long ownerId, Pageable pageable);

    PropertyResponse get(Long id);

    PropertyResponse create(PropertyRequest request);

    PropertyResponse update(Long id, PropertyRequest request);

    void delete(Long id);
}
