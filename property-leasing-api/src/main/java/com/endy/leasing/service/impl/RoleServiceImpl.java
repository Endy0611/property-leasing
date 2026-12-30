package com.endy.leasing.service.impl;

import com.endy.leasing.exception.BusinessRuleException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.response.PermissionResponse;
import com.endy.leasing.model.dto.response.RoleResponse;
import com.endy.leasing.model.entity.Permission;
import com.endy.leasing.model.entity.Role;
import com.endy.leasing.repository.AppUserRepository;
import com.endy.leasing.repository.PermissionRepository;
import com.endy.leasing.repository.RoleRepository;
import com.endy.leasing.service.RoleService;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The four roles are fixed; the admin screen only edits which permissions a role holds (data dictionary section 4). */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private static final String RESOURCE = "Role";

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AppUserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> list() {
        return roleRepository.findAll().stream().sorted(Comparator.comparing(Role::getId)).map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public RoleResponse setPermissions(Long id, Set<Long> permissionIds) {
        Role role = find(id);
        if ("ADMIN".equals(role.getName())) {
            throw new BusinessRuleException("The ADMIN role always holds every permission and cannot be changed");
        }
        Set<Permission> permissions = new HashSet<>();
        for (Long pid : permissionIds) {
            permissions.add(permissionRepository.findById(pid).orElseThrow(() -> new BusinessRuleException("Permission " + pid + " does not exist")));
        }
        role.getPermissions().clear();
        role.getPermissions().addAll(permissions);
        roleRepository.saveAndFlush(role);
        return toResponse(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> permissions() {
        return permissionRepository.findAll().stream().sorted(Comparator.comparing(Permission::getCode)).map(p -> {
            String[] parts = p.getCode().split(":", 2);
            return new PermissionResponse(p.getId(), p.getCode(), parts[0], parts.length > 1 ? parts[1] : "");
        }).toList();
    }

    private Role find(Long id) {
        return roleRepository.findById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
    }

    private RoleResponse toResponse(Role r) {
        List<Permission> sorted = r.getPermissions().stream().sorted(Comparator.comparing(Permission::getCode)).toList();
        return new RoleResponse(r.getId(), r.getName(), sorted.stream().map(Permission::getId).toList(),
                sorted.stream().map(Permission::getCode).toList(), userRepository.countByRoleId(r.getId()));
    }
}
