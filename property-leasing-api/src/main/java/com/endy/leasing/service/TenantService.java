package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.TenantRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.TenantResponse;
import org.springframework.data.domain.Pageable;

public interface TenantService {

    PageResponse<TenantResponse> list(String q, Pageable pageable);

    TenantResponse get(Long id);

    TenantResponse create(TenantRequest request);

    TenantResponse update(Long id, TenantRequest request);

    void delete(Long id);
}
