package com.endy.leasing.utils;

import com.endy.leasing.model.dto.response.CurrentUserResponse;
import com.endy.leasing.security.AuthUser;

public final class UserMapper {

    private UserMapper() {}

    public static CurrentUserResponse toCurrent(AuthUser u) {
        return new CurrentUserResponse(u.id(), u.email(), u.fullName(), u.agentId(), u.roles(), u.permissions());
    }
}
