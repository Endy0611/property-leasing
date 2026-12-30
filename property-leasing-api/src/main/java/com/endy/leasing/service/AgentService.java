package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.AgentRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.AgentResponse;
import org.springframework.data.domain.Pageable;

public interface AgentService {

    PageResponse<AgentResponse> list(String q, Pageable pageable);

    AgentResponse get(Long id);

    AgentResponse create(AgentRequest request);

    AgentResponse update(Long id, AgentRequest request);

    void delete(Long id);
}
