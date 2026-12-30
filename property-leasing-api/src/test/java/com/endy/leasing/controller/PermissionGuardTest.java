package com.endy.leasing.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.endy.leasing.AbstractApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Proves @PreAuthorize on permission codes works end to end with the JSON 403 body. */
@Import(PermissionGuardTest.Probe.class)
class PermissionGuardTest extends AbstractApiTest {

    @TestConfiguration
    static class Probe {
        @RestController
        static class ProbeController {
            @GetMapping("/api/v1/_probe/user-read")
            @PreAuthorize("hasAuthority('USER:READ')")
            String read() {
                return "ok";
            }
        }
    }

    @Test
    void adminHasUserRead() throws Exception {
        mvc.perform(get("/api/v1/_probe/user-read").header("Authorization", bearerFor("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void viewerLacksUserRead() throws Exception {
        mvc.perform(get("/api/v1/_probe/user-read").header("Authorization", bearerFor("VIEWER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void anonymousIs401() throws Exception {
        mvc.perform(get("/api/v1/_probe/user-read")).andExpect(status().isUnauthorized());
    }
}
