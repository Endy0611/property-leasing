package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.LoginRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.CurrentUserResponse;
import com.endy.leasing.model.dto.response.LoginResponse;
import com.endy.leasing.security.AuthUser;
import com.endy.leasing.service.AuthService;
import com.endy.leasing.utils.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Sign in and get a JWT access token")
    @SecurityRequirements
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Signed in", authService.login(request));
    }

    @Operation(summary = "The signed-in user with roles and permissions")
    @GetMapping("/me")
    public ApiResponse<CurrentUserResponse> me(@AuthenticationPrincipal AuthUser user) {
        return ApiResponse.ok(UserMapper.toCurrent(user));
    }
}
