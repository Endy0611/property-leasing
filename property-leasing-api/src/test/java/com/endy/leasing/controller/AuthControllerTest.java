package com.endy.leasing.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.endy.leasing.AbstractApiTest;
import com.endy.leasing.model.entity.AppUser;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class AuthControllerTest extends AbstractApiTest {

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", email, "password", password))));
    }

    @Test
    void loginReturnsTokenAndUserWithPermissions() throws Exception {
        AppUser u = createUser("MANAGER");
        login(u.getEmail(), PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.email").value(u.getEmail()))
                .andExpect(jsonPath("$.data.user.roles[0]").value("MANAGER"))
                .andExpect(jsonPath("$.data.user.permissions.length()").value(28));
    }

    @Test
    void loginIsCaseInsensitiveOnEmail() throws Exception {
        AppUser u = createUser("VIEWER");
        login(u.getEmail().toUpperCase(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordIs401WithGenericMessage() throws Exception {
        AppUser u = createUser("VIEWER");
        login(u.getEmail(), "wrong-password").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void unknownUserIs401() throws Exception {
        login("nobody@test.local", PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void disabledUserCannotLogIn() throws Exception {
        AppUser u = createUser("VIEWER", false);
        login(u.getEmail(), PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidBodyIs400WithFieldErrors() throws Exception {
        login("not-an-email", "").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isNotEmpty());
    }

    @Test
    void meReturnsSignedInUser() throws Exception {
        AppUser u = createUser("ADMIN");
        mvc.perform(get("/api/v1/auth/me").header("Authorization", bearer(u)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(u.getEmail()))
                .andExpect(jsonPath("$.data.permissions.length()").value(40));
    }

    @Test
    void meWithoutTokenIs401Json() throws Exception {
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void meWithGarbageTokenIs401() throws Exception {
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenOfUserDisabledAfterIssueIs401() throws Exception {
        AppUser u = createUser("VIEWER");
        String token = bearer(u);
        u.setEnabled(false);
        users.save(u);
        mvc.perform(get("/api/v1/auth/me").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownRouteWithTokenIs404NotLeaked() throws Exception {
        mvc.perform(get("/api/v1/nope").header("Authorization", bearerFor("ADMIN"))).andExpect(status().isNotFound());
    }
}
