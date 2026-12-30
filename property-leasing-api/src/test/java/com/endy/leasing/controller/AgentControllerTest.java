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

class AgentControllerTest extends AbstractApiTest {

    private static final String URL = "/api/v1/agents";

    private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b, String token, Object body) throws Exception {
        b.header("Authorization", token);
        if (body != null) {
            b.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        }
        return mvc.perform(b);
    }

    private Map<String, Object> body(String name, String email, String extra) {
        Map<String, Object> m = new HashMap<>();
        m.put("fullName", name);
        if (email != null) {
            m.put("email", email);
        }
        m.put("phone", "+1 555 0100");
        m.put("licenseNo", extra);
        return m;
    }

    private long createAs(String token, String name, String email, String extra) throws Exception {
        String res = send(post(URL), token, body(name, email, extra))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(res).path("data").path("id").asLong();
    }

    private String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void managerCreatesReadsUpdatesDeletes() throws Exception {
        String token = bearerFor("MANAGER");
        String email = unique("m") + "@example.com";
        long id = createAs(token, "Jane Doe", email, unique("lic"));
        send(get(URL + "/" + id), token, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Jane Doe"))
                .andExpect(jsonPath("$.data.email").value(email));
        send(put(URL + "/" + id), token, body("Jane Roe", "", unique("lic"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Jane Roe"))
                .andExpect(jsonPath("$.data.email").doesNotExist());
        send(delete(URL + "/" + id), token, null).andExpect(status().isOk());
        send(get(URL + "/" + id), token, null).andExpect(status().isNotFound());
    }

    @Test
    void duplicateEmailIsConflictIgnoringCase() throws Exception {
        String token = bearerFor("ADMIN");
        String email = unique("dup") + "@example.com";
        createAs(token, "First", email, unique("lic"));
        send(post(URL), token, body("Second", email.toUpperCase(), unique("lic"))).andExpect(status().isConflict());
    }

    @Test
    void updateKeepingOwnEmailIsFineButTakingAnotherIsConflict() throws Exception {
        String token = bearerFor("ADMIN");
        String emailA = unique("a") + "@example.com";
        String emailB = unique("b") + "@example.com";
        long a = createAs(token, "A", emailA, unique("lic"));
        createAs(token, "B", emailB, unique("lic"));
        send(put(URL + "/" + a), token, body("A2", emailA, unique("lic"))).andExpect(status().isOk());
        send(put(URL + "/" + a), token, body("A3", emailB, unique("lic"))).andExpect(status().isConflict());
    }

    @Test
    void severalRecordsWithoutEmailAreAllowed() throws Exception {
        String token = bearerFor("ADMIN");
        createAs(token, "No mail 1", null, unique("lic"));
        createAs(token, "No mail 2", "", unique("lic"));
    }

    @Test
    void duplicateLicenseNoIsConflictIgnoringCase() throws Exception {
        String token = bearerFor("ADMIN");
        String value = unique("LIC");
        createAs(token, "A" + value, null, value);
        send(post(URL), token, body("B" + value, null, value.toLowerCase())).andExpect(status().isConflict());
    }

    @Test
    void missingLicenseNoIs400() throws Exception {
        Map<String, Object> b = new HashMap<>(body("No value", null, "x"));
        b.remove("licenseNo");
        send(post(URL), bearerFor("ADMIN"), b).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("licenseNo"));
    }

    @Test
    void blankNameAndBadEmailAre400() throws Exception {
        String token = bearerFor("ADMIN");
        send(post(URL), token, body(" ", null, "x")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("fullName"));
        send(post(URL), token, body("Valid Name", "not-an-email", "x")).andExpect(status().isBadRequest());
        send(post(URL), token, body("x".repeat(121), null, "x")).andExpect(status().isBadRequest());
    }

    @Test
    void viewerCanReadButNotWrite() throws Exception {
        String viewer = bearerFor("VIEWER");
        long id = createAs(bearerFor("ADMIN"), "Seen", null, unique("lic"));
        send(get(URL + "/" + id), viewer, null).andExpect(status().isOk());
        send(post(URL), viewer, body("Nope", null, unique("lic"))).andExpect(status().isForbidden());
        send(put(URL + "/" + id), viewer, body("Nope", null, "x")).andExpect(status().isForbidden());
        send(delete(URL + "/" + id), viewer, null).andExpect(status().isForbidden());
    }

    @Test
    void agentCanReadButNotWrite() throws Exception {
        String agent = bearerFor("AGENT");
        send(get(URL), agent, null).andExpect(status().isOk());
        send(post(URL), agent, body("Nope", null, unique("lic"))).andExpect(status().isForbidden());
    }

    @Test
    void anonymousIs401() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void searchPagingAndSortWhitelist() throws Exception {
        String token = bearerFor("ADMIN");
        String tag = unique("Zed");
        createAs(token, tag + "-1", null, unique("lic"));
        createAs(token, tag + "-2", null, unique("lic"));
        send(get(URL + "?q=" + tag.toLowerCase() + "&size=1&sort=fullName,desc"), token, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].fullName").value(tag + "-2"));
        send(get(URL + "?sort=passwordHash,desc"), token, null).andExpect(status().isOk());
        send(get(URL + "?size=5000"), token, null).andExpect(jsonPath("$.data.size").value(100));
    }

    @Test
    void missingIdIs404() throws Exception {
        send(get(URL + "/999999"), bearerFor("ADMIN"), null).andExpect(status().isNotFound());
        send(delete(URL + "/999999"), bearerFor("ADMIN"), null).andExpect(status().isNotFound());
    }
}
