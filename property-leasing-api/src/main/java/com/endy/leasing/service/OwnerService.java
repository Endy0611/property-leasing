package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.OwnerRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.OwnerResponse;
import org.springframework.data.domain.Pageable;

public interface OwnerService {

    PageResponse<OwnerResponse> list(String q, Pageable pageable);

    OwnerResponse get(Long id);

    OwnerResponse create(OwnerRequest request);

    OwnerResponse update(Long id, OwnerRequest request);

    void delete(Long id);
}
