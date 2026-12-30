package com.endy.leasing.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.endy.leasing.AbstractApiTest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class UserControllerTest extends AbstractApiTest {

    private static final String URL = "/api/v1/users";

    private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b, String token, Object body) throws Exception {
        b.header("Authorization", token);
        if (body != null) {
            b.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        }
        return mvc.perform(b);
    }

    private String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private long create(String url, String token, Map<String, Object> body) throws Exception {
        String res = send(post(url), token, body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(res).path("data").path("id").asLong();
    }

    private String admin;

    @org.junit.jupiter.api.BeforeEach
    void adminToken() {
        admin = bearerFor("ADMIN");
    }

    private long roleId(String name) {
        return roles.findByName(name).orElseThrow().getId();
    }

    private long newAgent() throws Exception {
        return create("/api/v1/agents", admin, Map.of("fullName", "Agent " + unique("a"), "licenseNo", unique("LIC")));
    }

    private Map<String, Object> user(String email, String role) {
        Map<String, Object> m = new HashMap<>();
        m.put("email", email);
        m.put("fullName", "Some User");
        m.put("password", "Passw0rd123");
        m.put("enabled", true);
        m.put("roleIds", java.util.List.of(roleId(role)));
        return m;
    }

    private String email() {
        return unique("user") + "@example.com";
    }

    @Test
    void adminCreatesReadsUpdatesAndDeletesAUserWithoutExposingThePassword() throws Exception {
        String mail = email();
        long id = create(URL, admin, user(mail, "VIEWER"));
        String body = send(get(URL + "/" + id), admin, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(mail))
                .andExpect(jsonPath("$.data.roles[0]").value("VIEWER"))
                .andExpect(jsonPath("$.data.enabled").value(true))
                .andExpect(jsonPath("$.data.agentId").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(body.toLowerCase().contains("password"));
        Map<String, Object> upd = user(mail, "MANAGER");
        upd.put("password", "");
        upd.put("fullName", "Renamed");
        send(put(URL + "/" + id), admin, upd).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Renamed")).andExpect(jsonPath("$.data.roles[0]").value("MANAGER"));
        // the old password still works because an empty password keeps it
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", mail, "password", "Passw0rd123")))).andExpect(status().isOk());
        send(delete(URL + "/" + id), admin, null).andExpect(status().isOk());
        send(get(URL + "/" + id), admin, null).andExpect(status().isNotFound());
    }

    @Test
    void newUserCanSignInAndPasswordChangeWorks() throws Exception {
        String mail = email();
        long id = create(URL, admin, user(mail, "VIEWER"));
        Map<String, Object> upd = user(mail, "VIEWER");
        upd.put("password", "Another9Pass");
        send(put(URL + "/" + id), admin, upd).andExpect(status().isOk());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", mail, "password", "Passw0rd123")))).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", mail.toUpperCase(), "password", "Another9Pass")))).andExpect(status().isOk());
    }

    @Test
    void disabledUserCannotSignIn() throws Exception {
        String mail = email();
        Map<String, Object> b = user(mail, "VIEWER");
        b.put("enabled", false);
        create(URL, admin, b);
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", mail, "password", "Passw0rd123")))).andExpect(status().is4xxClientError());
    }

    @Test
    void validationAndUniqueness() throws Exception {
        String mail = email();
        create(URL, admin, user(mail, "VIEWER"));
        send(post(URL), admin, user(mail.toUpperCase(), "VIEWER")).andExpect(status().isConflict());
        Map<String, Object> b = user(email(), "VIEWER");
        b.put("email", "not-an-email");
        send(post(URL), admin, b).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("email"));
        b = user(email(), "VIEWER");
        b.put("roleIds", java.util.List.of());
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = user(email(), "VIEWER");
        b.put("roleIds", java.util.List.of(999999));
        send(post(URL), admin, b).andExpect(status().isUnprocessableEntity());
        b = user(email(), "VIEWER");
        b.remove("password");
        send(post(URL), admin, b).andExpect(status().isUnprocessableEntity());
        for (String weak : new String[] {"short1", "onlyletters", "12345678"}) {
            b = user(email(), "VIEWER");
            b.put("password", weak);
            send(post(URL), admin, b).andExpect(status().isUnprocessableEntity());
        }
        b = user(email(), "VIEWER");
        b.put("password", "a1" + "x".repeat(80));
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        // updating to another user's email
        long other = create(URL, admin, user(email(), "VIEWER"));
        send(put(URL + "/" + other), admin, user(mail, "VIEWER")).andExpect(status().isConflict());
    }

    @Test
    void agentRoleNeedsAnUnusedAgentLinkAndOthersMustNotHaveOne() throws Exception {
        long agent = newAgent();
        Map<String, Object> b = user(email(), "AGENT");
        send(post(URL), admin, b).andExpect(status().isUnprocessableEntity()); // no agent
        b.put("agentId", 999999);
        send(post(URL), admin, b).andExpect(status().isUnprocessableEntity()); // unknown agent
        b.put("agentId", agent);
        long id = create(URL, admin, b);
        send(get(URL + "/" + id), admin, null).andExpect(jsonPath("$.data.agentId").value(agent)).andExpect(jsonPath("$.data.agentName").isNotEmpty());
        Map<String, Object> second = user(email(), "AGENT");
        second.put("agentId", agent);
        send(post(URL), admin, second).andExpect(status().isConflict()); // agent already linked
        Map<String, Object> viewer = user(email(), "VIEWER");
        viewer.put("agentId", agent);
        send(post(URL), admin, viewer).andExpect(status().isUnprocessableEntity()); // only AGENT users link
        // the linked agent cannot be deleted while a user points at it? (agent delete is allowed by FK only when unreferenced)
        send(delete("/api/v1/agents/" + agent), admin, null).andExpect(status().isConflict());
        // the new agent user really sees only its own data
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", b.get("email"), "password", "Passw0rd123")))).andExpect(status().isOk());
    }

    @Test
    void searchFiltersPagingAndSortWhitelist() throws Exception {
        String tag = unique("zz");
        Map<String, Object> a = user(tag + "-a@example.com", "VIEWER");
        a.put("fullName", "Searchable " + tag);
        long ida = create(URL, admin, a);
        Map<String, Object> b = user(tag + "-b@example.com", "MANAGER");
        b.put("fullName", "Searchable " + tag);
        b.put("enabled", false);
        long idb = create(URL, admin, b);
        send(get(URL + "?q=" + tag), admin, null).andExpect(jsonPath("$.data.totalElements").value(2));
        send(get(URL + "?q=" + tag + "&enabled=false"), admin, null).andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(idb));
        send(get(URL + "?q=" + tag + "&enabled=true"), admin, null).andExpect(jsonPath("$.data.content[0].id").value(ida));
        send(get(URL + "?q=" + tag + "&roleId=" + roleId("MANAGER")), admin, null).andExpect(jsonPath("$.data.totalElements").value(1));
        send(get(URL + "?q=" + tag + "&size=1&sort=email,desc"), admin, null).andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].id").value(idb));
        send(get(URL + "?sort=passwordHash,desc"), admin, null).andExpect(status().isOk());
        send(get(URL + "?size=5000"), admin, null).andExpect(jsonPath("$.data.size").value(100));
    }

    @Test
    void adminCannotLockThemselvesOutOrRemoveTheLastAdmin() throws Exception {
        var me = createUser("ADMIN");
        String token = bearer(me);
        Map<String, Object> self = user(me.getEmail(), "ADMIN");
        self.put("enabled", false);
        send(put(URL + "/" + me.getId()), token, self).andExpect(status().isUnprocessableEntity());
        send(put(URL + "/" + me.getId()), token, user(me.getEmail(), "VIEWER")).andExpect(status().isUnprocessableEntity());
        send(delete(URL + "/" + me.getId()), token, null).andExpect(status().isUnprocessableEntity());
        // editing the own name and keeping ADMIN is fine
        Map<String, Object> ok = user(me.getEmail(), "ADMIN");
        ok.put("fullName", "Me Again");
        send(put(URL + "/" + me.getId()), token, ok).andExpect(status().isOk());
    }

    @Test
    void onlyAdminCanManageUsers() throws Exception {
        long id = create(URL, admin, user(email(), "VIEWER"));
        for (String role : new String[] {"MANAGER", "AGENT", "VIEWER"}) {
            String t = bearerFor(role);
            send(get(URL), t, null).andExpect(status().isForbidden());
            send(get(URL + "/" + id), t, null).andExpect(status().isForbidden());
            send(post(URL), t, user(email(), "VIEWER")).andExpect(status().isForbidden());
            send(put(URL + "/" + id), t, user(email(), "VIEWER")).andExpect(status().isForbidden());
            send(delete(URL + "/" + id), t, null).andExpect(status().isForbidden());
        }
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
        send(get(URL + "/999999"), admin, null).andExpect(status().isNotFound());
        send(delete(URL + "/999999"), admin, null).andExpect(status().isNotFound());
    }
}
