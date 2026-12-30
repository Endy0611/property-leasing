package com.endy.leasing.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.endy.leasing.AbstractIntegrationTest;
import com.endy.leasing.model.entity.AppUser;
import com.endy.leasing.model.entity.Role;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class AuthSchemaTest extends AbstractIntegrationTest {

    @Autowired RoleRepository roles;
    @Autowired PermissionRepository permissions;
    @Autowired AppUserRepository users;
    @Autowired JdbcTemplate jdbc;

    @Test
    void seedHasFourRolesAndFortyPermissions() {
        assertThat(roles.count()).isEqualTo(4);
        assertThat(permissions.count()).isEqualTo(40);
    }

    @Test
    void rolePermissionMatrixMatchesTheDataDictionary() {
        Map<String, Integer> sizes = roles.findAll().stream()
                .collect(Collectors.toMap(Role::getName, r -> r.getPermissions().size()));
        assertThat(sizes).containsEntry("ADMIN", 40).containsEntry("MANAGER", 28)
                .containsEntry("AGENT", 13).containsEntry("VIEWER", 7);
        Role agent = roles.findByName("AGENT").orElseThrow();
        assertThat(agent.getPermissions()).extracting("code")
                .contains("LEASE:CREATE", "PAYMENT:UPDATE")
                .doesNotContain("LEASE:DELETE", "USER:READ", "PROPERTY:CREATE");
    }

    @Test
    void emailIsUniqueIgnoringCase() {
        users.saveAndFlush(user("Bob@Example.com"));
        assertThatThrownBy(() -> users.saveAndFlush(user("bob@example.COM")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void userLoadsWithRolesAndPermissions() {
        AppUser u = user("carol@example.com");
        u.getRoles().add(roles.findByName("VIEWER").orElseThrow());
        users.saveAndFlush(u);
        AppUser loaded = users.findByEmailIgnoreCase("CAROL@example.com").orElseThrow();
        assertThat(loaded.getRoles()).hasSize(1);
        assertThat(loaded.getRoles().iterator().next().getPermissions()).hasSize(7);
    }

    @Test
    void permissionCodeFormatIsChecked() {
        assertThatThrownBy(() -> jdbc.update("insert into permission (code) values ('bad code')"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private static AppUser user(String email) {
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setPasswordHash("$2a$10$0000000000000000000000000000000000000000000000000000");
        u.setFullName("Test User");
        return u;
    }
}
