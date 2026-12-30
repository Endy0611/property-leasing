package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.LeaseRequest;
import com.endy.leasing.model.dto.response.LeaseResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface LeaseService {

    PageResponse<LeaseResponse> list(String q, String status, Long propertyId, Long tenantId, Long agentId, Pageable pageable);

    LeaseResponse get(Long id);

    LeaseResponse create(LeaseRequest request);

    LeaseResponse update(Long id, LeaseRequest request);

    LeaseResponse changeStatus(Long id, String status);

    void delete(Long id);
}
