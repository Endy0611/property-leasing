package com.endy.leasing.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** password is required on create; on update an empty password keeps the current one. */
public record UserRequest(
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 120) String fullName,
        @Size(max = 72) String password,
        Boolean enabled,
        Long agentId,
        @NotNull @NotEmpty Set<Long> roleIds) {}
