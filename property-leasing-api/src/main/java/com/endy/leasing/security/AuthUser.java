package com.endy.leasing.security;

import java.util.Set;

/** The signed-in user as services see it. Loaded fresh from the database on every request. */
public record AuthUser(Long id, String email, String fullName, Long agentId, Set<String> roles, Set<String> permissions) {

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public boolean hasPermission(String code) {
        return permissions.contains(code);
    }
}
