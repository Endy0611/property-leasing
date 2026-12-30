package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.PaymentRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PaymentResponse;
import org.springframework.data.domain.Pageable;

public interface PaymentService {

    PageResponse<PaymentResponse> list(String q, String method, Long leaseId, Pageable pageable);

    PaymentResponse get(Long id);

    PaymentResponse create(PaymentRequest request);

    PaymentResponse update(Long id, PaymentRequest request);

    void delete(Long id);
}
