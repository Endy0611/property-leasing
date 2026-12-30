package com.endy.leasing.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.endy.leasing.AbstractApiTest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class PropertyTypeControllerTest extends AbstractApiTest {

    private static final String URL = "/api/v1/property-types";

    private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b, String token, Object body) throws Exception {
        b.header("Authorization", token);
        if (body != null) {
            b.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        }
        return mvc.perform(b);
    }

    private long createAs(String token, String name) throws Exception {
        String res = send(post(URL), token, Map.of("name", name, "description", "d"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(res).path("data").path("id").asLong();
    }

    private String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void seededTypesAreListed() throws Exception {
        send(get(URL + "?size=50"), bearerFor("VIEWER"), null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[?(@.name=='Apartment')]").exists())
                .andExpect(jsonPath("$.data.totalElements").isNumber());
    }

    @Test
    void managerCreatesReadsUpdatesDeletes() throws Exception {
        String token = bearerFor("MANAGER");
        String name = unique("Loft");
        long id = createAs(token, name);
        send(get(URL + "/" + id), token, null).andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value(name));
        send(put(URL + "/" + id), token, Map.of("name", name + "-x", "description", "")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value(name + "-x")).andExpect(jsonPath("$.data.description").doesNotExist());
        send(delete(URL + "/" + id), token, null).andExpect(status().isOk());
        send(get(URL + "/" + id), token, null).andExpect(status().isNotFound());
    }

    @Test
    void duplicateNameIsConflictIgnoringCase() throws Exception {
        String token = bearerFor("ADMIN");
        String name = unique("Cabin");
        createAs(token, name);
        send(post(URL), token, Map.of("name", name.toUpperCase())).andExpect(status().isConflict());
    }

    @Test
    void renameToExistingNameIsConflictButSameNameIsFine() throws Exception {
        String token = bearerFor("ADMIN");
        String a = unique("A");
        long idA = createAs(token, a);
        createAs(token, unique("B"));
        send(put(URL + "/" + idA), token, Map.of("name", a, "description", "same")).andExpect(status().isOk());
        String other = unique("C");
        long idC = createAs(token, other);
        send(put(URL + "/" + idC), token, Map.of("name", a)).andExpect(status().isConflict());
    }

    @Test
    void blankAndTooLongNamesAre400() throws Exception {
        String token = bearerFor("ADMIN");
        send(post(URL), token, Map.of("name", " ")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"));
        send(post(URL), token, Map.of("name", "x".repeat(81))).andExpect(status().isBadRequest());
    }

    @Test
    void viewerCanReadButNotWrite() throws Exception {
        String viewer = bearerFor("VIEWER");
        long id = createAs(bearerFor("ADMIN"), unique("Barn"));
        send(get(URL + "/" + id), viewer, null).andExpect(status().isOk());
        send(post(URL), viewer, Map.of("name", unique("Nope"))).andExpect(status().isForbidden());
        send(put(URL + "/" + id), viewer, Map.of("name", unique("Nope"))).andExpect(status().isForbidden());
        send(delete(URL + "/" + id), viewer, null).andExpect(status().isForbidden());
    }

    @Test
    void agentCanReadButNotWrite() throws Exception {
        String agent = bearerFor("AGENT");
        send(get(URL), agent, null).andExpect(status().isOk());
        send(post(URL), agent, Map.of("name", unique("Nope"))).andExpect(status().isForbidden());
    }

    @Test
    void anonymousIs401() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void searchAndPagingAndSortWhitelist() throws Exception {
        String token = bearerFor("ADMIN");
        String tag = unique("Zed");
        createAs(token, tag + "-1");
        createAs(token, tag + "-2");
        send(get(URL + "?q=" + tag.toLowerCase() + "&size=1&sort=name,desc"), token, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].name").value(tag + "-2"));
        // unknown sort field must not break the request
        send(get(URL + "?sort=passwordHash,desc"), token, null).andExpect(status().isOk());
        // size is capped at 100
        send(get(URL + "?size=5000"), token, null).andExpect(jsonPath("$.data.size").value(100));
    }

    @Test
    void missingIdIs404() throws Exception {
        send(get(URL + "/999999"), bearerFor("ADMIN"), null).andExpect(status().isNotFound());
        send(delete(URL + "/999999"), bearerFor("ADMIN"), null).andExpect(status().isNotFound());
    }
}
