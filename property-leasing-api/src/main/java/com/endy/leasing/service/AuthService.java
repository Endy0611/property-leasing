package com.endy.leasing.service;

import com.endy.leasing.model.dto.request.LoginRequest;
import com.endy.leasing.model.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
