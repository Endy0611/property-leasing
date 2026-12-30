package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.PropertyTypeRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PropertyTypeResponse;
import org.springframework.data.domain.Pageable;

public interface PropertyTypeService {

    PageResponse<PropertyTypeResponse> list(String q, Pageable pageable);

    PropertyTypeResponse get(Long id);

    PropertyTypeResponse create(PropertyTypeRequest request);

    PropertyTypeResponse update(Long id, PropertyTypeRequest request);

    void delete(Long id);
}
