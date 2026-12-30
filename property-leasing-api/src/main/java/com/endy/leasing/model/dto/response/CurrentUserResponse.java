package com.endy.leasing.model.dto.response;

import java.util.Set;

public record CurrentUserResponse(Long id, String email, String fullName, Long agentId, Set<String> roles, Set<String> permissions) {}
