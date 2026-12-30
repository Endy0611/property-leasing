package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.UserRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    PageResponse<UserResponse> list(String q, Boolean enabled, Long roleId, Pageable pageable);

    UserResponse get(Long id);

    UserResponse create(UserRequest request);

    UserResponse update(Long id, UserRequest request);

    void delete(Long id);
}
