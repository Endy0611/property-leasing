package com.endy.leasing.service;

import com.endy.leasing.model.dto.response.PermissionResponse;
import com.endy.leasing.model.dto.response.RoleResponse;
import java.util.List;
import java.util.Set;

public interface RoleService {

    List<RoleResponse> list();

    RoleResponse get(Long id);

    RoleResponse setPermissions(Long id, Set<Long> permissionIds);

    List<PermissionResponse> permissions();
}
