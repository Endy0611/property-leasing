package com.endy.leasing.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.endy.leasing.AbstractApiTest;
import com.endy.leasing.model.entity.Permission;
import com.endy.leasing.model.entity.Role;
import com.endy.leasing.repository.PermissionRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class RoleControllerTest extends AbstractApiTest {

    @Autowired PermissionRepository permissions;

    private long roleId(String name) {
        return roles.findByName(name).orElseThrow().getId();
    }

    private long permId(String code) {
        return permissions.findByCode(code).orElseThrow().getId();
    }

    @Test
    void adminListsRolesAndPermissions() throws Exception {
        String admin = bearerFor("ADMIN");
        mvc.perform(get("/api/v1/roles").header("Authorization", admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[?(@.name=='ADMIN')].permissions.length()").value(40))
                .andExpect(jsonPath("$.data[?(@.name=='VIEWER')].permissions.length()").value(7))
                .andExpect(jsonPath("$.data[?(@.name=='MANAGER')].permissions.length()").value(28));
        mvc.perform(get("/api/v1/roles/" + roleId("AGENT")).header("Authorization", admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("AGENT"))
                .andExpect(jsonPath("$.data.permissions[?(@=='LEASE:DELETE')]").doesNotExist());
        mvc.perform(get("/api/v1/permissions").header("Authorization", admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(40))
                .andExpect(jsonPath("$.data[0].code").value("AGENT:CREATE"))
                .andExpect(jsonPath("$.data[0].resource").value("AGENT"))
                .andExpect(jsonPath("$.data[0].action").value("CREATE"));
        mvc.perform(get("/api/v1/roles/999999").header("Authorization", admin)).andExpect(status().isNotFound());
    }

    @Test
    void changingRolePermissionsTakesEffectImmediatelyAndAdminIsFixed() throws Exception {
        String admin = bearerFor("ADMIN");
        String viewer = bearerFor("VIEWER");
        long viewerRole = roleId("VIEWER");
        Role before = roles.findAll().stream().filter(r -> r.getName().equals("VIEWER")).findFirst().orElseThrow();
        Set<Long> original = before.getPermissions().stream().map(Permission::getId).collect(Collectors.toSet());
        try {
            mvc.perform(get("/api/v1/payments").header("Authorization", viewer)).andExpect(status().isOk());
            // drop PAYMENT:READ from VIEWER
            Set<Long> reduced = original.stream().filter(id -> id != permId("PAYMENT:READ")).collect(Collectors.toSet());
            mvc.perform(put("/api/v1/roles/" + viewerRole + "/permissions").header("Authorization", admin)
                    .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("permissionIds", reduced))))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.permissions.length()").value(6));
            mvc.perform(get("/api/v1/payments").header("Authorization", viewer)).andExpect(status().isForbidden());
            mvc.perform(get("/api/v1/leases").header("Authorization", viewer)).andExpect(status().isOk());
        } finally {
            mvc.perform(put("/api/v1/roles/" + viewerRole + "/permissions").header("Authorization", admin)
                    .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("permissionIds", original))))
                    .andExpect(status().isOk());
        }
        mvc.perform(get("/api/v1/payments").header("Authorization", viewer)).andExpect(status().isOk());
        // ADMIN cannot be edited, unknown ids and roles are rejected
        mvc.perform(put("/api/v1/roles/" + roleId("ADMIN") + "/permissions").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("permissionIds", List.of(permId("LEASE:READ"))))))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(put("/api/v1/roles/" + viewerRole + "/permissions").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("permissionIds", List.of(999999)))))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(put("/api/v1/roles/" + viewerRole + "/permissions").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/roles/999999/permissions").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"permissionIds\":[]}")).andExpect(status().isNotFound());
    }

    @Test
    void onlyAdminCanSeeOrChangeRoles() throws Exception {
        for (String role : new String[] {"MANAGER", "AGENT", "VIEWER"}) {
            String t = bearerFor(role);
            mvc.perform(get("/api/v1/roles").header("Authorization", t)).andExpect(status().isForbidden());
            mvc.perform(get("/api/v1/permissions").header("Authorization", t)).andExpect(status().isForbidden());
            mvc.perform(put("/api/v1/roles/" + roleId("VIEWER") + "/permissions").header("Authorization", t)
                    .contentType(MediaType.APPLICATION_JSON).content("{\"permissionIds\":[]}")).andExpect(status().isForbidden());
        }
        mvc.perform(get("/api/v1/roles")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/permissions")).andExpect(status().isUnauthorized());
    }
}
