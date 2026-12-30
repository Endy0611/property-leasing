package com.endy.leasing.utils;

import com.endy.leasing.security.AuthUser;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    /** The signed-in user. Services use it for record scope. */
    public static AuthUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUser user)) {
            throw new BadCredentialsException("Not authenticated");
        }
        return user;
    }
}
