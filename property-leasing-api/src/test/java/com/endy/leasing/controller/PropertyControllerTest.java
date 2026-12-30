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

class PropertyControllerTest extends AbstractApiTest {

    private static final String URL = "/api/v1/properties";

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

    private long newOwner(String token) throws Exception {
        return create("/api/v1/owners", token, Map.of("fullName", "Owner " + unique("o")));
    }

    private long newType(String token) throws Exception {
        return create("/api/v1/property-types", token, Map.of("name", unique("Type")));
    }

    private Map<String, Object> body(String code, long typeId, long ownerId) {
        Map<String, Object> m = new HashMap<>();
        m.put("code", code);
        m.put("title", "Sunny flat");
        m.put("address", "1 Main Street");
        m.put("city", "Springfield");
        m.put("bedrooms", 2);
        m.put("bathrooms", 1);
        m.put("areaSqm", 55.5);
        m.put("status", "AVAILABLE");
        m.put("propertyTypeId", typeId);
        m.put("ownerId", ownerId);
        return m;
    }

    @Test
    void managerCreatesReadsUpdatesDeletes() throws Exception {
        String token = bearerFor("MANAGER");
        long ownerId = newOwner(token);
        long typeId = newType(token);
        String code = unique("PRP");
        long id = create(URL, token, body(code, typeId, ownerId));
        send(get(URL + "/" + id), token, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value(code))
                .andExpect(jsonPath("$.data.ownerId").value(ownerId))
                .andExpect(jsonPath("$.data.ownerName").isNotEmpty())
                .andExpect(jsonPath("$.data.propertyTypeName").isNotEmpty())
                .andExpect(jsonPath("$.data.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.data.effectiveStatus").value("AVAILABLE"));
        Map<String, Object> upd = body(code, typeId, ownerId);
        upd.put("status", "MAINTENANCE");
        upd.put("bedrooms", 3);
        send(put(URL + "/" + id), token, upd).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("MAINTENANCE"))
                .andExpect(jsonPath("$.data.effectiveStatus").value("MAINTENANCE"))
                .andExpect(jsonPath("$.data.bedrooms").value(3));
        send(delete(URL + "/" + id), token, null).andExpect(status().isOk());
        send(get(URL + "/" + id), token, null).andExpect(status().isNotFound());
    }

    @Test
    void statusDefaultsToAvailableAndCountsDefaultToZero() throws Exception {
        String token = bearerFor("ADMIN");
        Map<String, Object> b = body(unique("PRP"), newType(token), newOwner(token));
        b.remove("status");
        b.remove("bedrooms");
        b.remove("bathrooms");
        b.remove("areaSqm");
        long id = create(URL, token, b);
        send(get(URL + "/" + id), token, null).andExpect(jsonPath("$.data.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.data.bedrooms").value(0))
                .andExpect(jsonPath("$.data.areaSqm").doesNotExist());
    }

    @Test
    void duplicateCodeIsConflictIgnoringCase() throws Exception {
        String token = bearerFor("ADMIN");
        long typeId = newType(token);
        long ownerId = newOwner(token);
        String code = unique("PRP");
        create(URL, token, body(code, typeId, ownerId));
        send(post(URL), token, body(code.toLowerCase(), typeId, ownerId)).andExpect(status().isConflict());
    }

    @Test
    void invalidFieldsAre400() throws Exception {
        String token = bearerFor("ADMIN");
        long typeId = newType(token);
        long ownerId = newOwner(token);
        Map<String, Object> b = body(" ", typeId, ownerId);
        send(post(URL), token, b).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("code"));
        b = body(unique("PRP"), typeId, ownerId);
        b.put("bedrooms", -1);
        send(post(URL), token, b).andExpect(status().isBadRequest());
        b = body(unique("PRP"), typeId, ownerId);
        b.put("areaSqm", 0);
        send(post(URL), token, b).andExpect(status().isBadRequest());
        b = body(unique("PRP"), typeId, ownerId);
        b.put("status", "LEASED");
        send(post(URL), token, b).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("status"));
        b = body(unique("PRP"), typeId, ownerId);
        b.remove("ownerId");
        send(post(URL), token, b).andExpect(status().isBadRequest());
    }

    @Test
    void unknownOwnerOrTypeIsRejected() throws Exception {
        String token = bearerFor("ADMIN");
        long typeId = newType(token);
        long ownerId = newOwner(token);
        send(post(URL), token, body(unique("PRP"), typeId, 999999)).andExpect(status().isUnprocessableEntity());
        send(post(URL), token, body(unique("PRP"), 999999, ownerId)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void referencedOwnerAndTypeCannotBeDeleted() throws Exception {
        String token = bearerFor("ADMIN");
        long typeId = newType(token);
        long ownerId = newOwner(token);
        long id = create(URL, token, body(unique("PRP"), typeId, ownerId));
        send(delete("/api/v1/owners/" + ownerId), token, null).andExpect(status().isConflict());
        send(delete("/api/v1/property-types/" + typeId), token, null).andExpect(status().isConflict());
        send(delete(URL + "/" + id), token, null).andExpect(status().isOk());
        send(delete("/api/v1/owners/" + ownerId), token, null).andExpect(status().isOk());
        send(delete("/api/v1/property-types/" + typeId), token, null).andExpect(status().isOk());
    }

    @Test
    void filtersSearchAndPaging() throws Exception {
        String token = bearerFor("ADMIN");
        long typeId = newType(token);
        long ownerA = newOwner(token);
        long ownerB = newOwner(token);
        String tag = unique("Zed");
        Map<String, Object> a = body(tag + "-1", typeId, ownerA);
        a.put("city", tag + "ville");
        create(URL, token, a);
        Map<String, Object> b = body(tag + "-2", typeId, ownerB);
        b.put("city", tag + "ville");
        b.put("status", "MAINTENANCE");
        create(URL, token, b);
        send(get(URL + "?q=" + tag.toLowerCase()), token, null).andExpect(jsonPath("$.data.totalElements").value(2));
        send(get(URL + "?q=" + tag.toLowerCase() + "&ownerId=" + ownerA), token, null).andExpect(jsonPath("$.data.totalElements").value(1));
        send(get(URL + "?q=" + tag.toLowerCase() + "&status=MAINTENANCE"), token, null)
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].code").value(tag + "-2"));
        send(get(URL + "?propertyTypeId=" + typeId + "&size=1&sort=code,desc"), token, null)
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].code").value(tag + "-2"));
        send(get(URL + "?sort=owner,desc"), token, null).andExpect(status().isOk());
        send(get(URL + "?size=5000"), token, null).andExpect(jsonPath("$.data.size").value(100));
    }

    @Test
    void viewerAndAgentReadOnly() throws Exception {
        String admin = bearerFor("ADMIN");
        long id = create(URL, admin, body(unique("PRP"), newType(admin), newOwner(admin)));
        for (String role : new String[] {"VIEWER", "AGENT"}) {
            String t = bearerFor(role);
            send(get(URL + "/" + id), t, null).andExpect(status().isOk());
            send(post(URL), t, body(unique("PRP"), 1, 1)).andExpect(status().isForbidden());
            send(put(URL + "/" + id), t, body(unique("PRP"), 1, 1)).andExpect(status().isForbidden());
            send(delete(URL + "/" + id), t, null).andExpect(status().isForbidden());
        }
    }

    @Test
    void anonymousIs401AndMissingIs404() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
        send(get(URL + "/999999"), bearerFor("ADMIN"), null).andExpect(status().isNotFound());
        send(delete(URL + "/999999"), bearerFor("ADMIN"), null).andExpect(status().isNotFound());
    }
}
