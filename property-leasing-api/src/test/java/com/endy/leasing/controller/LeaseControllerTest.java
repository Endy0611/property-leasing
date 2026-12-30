package com.endy.leasing.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.endy.leasing.AbstractApiTest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class LeaseControllerTest extends AbstractApiTest {

    private static final String URL = "/api/v1/leases";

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

    private long newProperty() throws Exception {
        long owner = create("/api/v1/owners", admin, Map.of("fullName", "Owner " + unique("o")));
        long type = create("/api/v1/property-types", admin, Map.of("name", unique("Type")));
        Map<String, Object> b = new HashMap<>();
        b.put("code", unique("PRP"));
        b.put("title", "Flat " + unique("t"));
        b.put("address", "1 Main Street");
        b.put("city", "Springfield");
        b.put("propertyTypeId", type);
        b.put("ownerId", owner);
        return create("/api/v1/properties", admin, b);
    }

    private long newTenant() throws Exception {
        return create("/api/v1/tenants", admin, Map.of("fullName", "Tenant " + unique("t")));
    }

    private long newAgent() throws Exception {
        return create("/api/v1/agents", admin, Map.of("fullName", "Agent " + unique("a"), "licenseNo", unique("LIC")));
    }

    private Map<String, Object> body(long propertyId, long tenantId, long agentId, String start, String end) {
        Map<String, Object> m = new HashMap<>();
        m.put("propertyId", propertyId);
        m.put("tenantId", tenantId);
        m.put("agentId", agentId);
        m.put("startDate", start);
        m.put("endDate", end);
        m.put("monthlyRent", 1200.50);
        m.put("deposit", 2400);
        return m;
    }

    private void move(long id, String token, String status) throws Exception {
        send(post(URL + "/" + id + "/status"), token, Map.of("status", status)).andExpect(status().isOk());
    }

    private void moveFails(long id, String token, String target, int code) throws Exception {
        send(post(URL + "/" + id + "/status"), token, Map.of("status", target)).andExpect(status().is(code));
    }

    @Test
    void managerCreatesDraftWithGeneratedNumberAndReadsIt() throws Exception {
        String token = bearerFor("MANAGER");
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long id = create(URL, token, body(property, tenant, agent, "2030-01-01", "2030-12-31"));
        send(get(URL + "/" + id), token, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.leaseNo").value(org.hamcrest.Matchers.matchesPattern("L-\\d{6}")))
                .andExpect(jsonPath("$.data.propertyTitle").isNotEmpty())
                .andExpect(jsonPath("$.data.tenantName").isNotEmpty())
                .andExpect(jsonPath("$.data.agentName").isNotEmpty())
                .andExpect(jsonPath("$.data.monthlyRent").value(1200.50))
                .andExpect(jsonPath("$.data.deposit").value(2400))
                .andExpect(jsonPath("$.data.paidTotal").value(0));
    }

    @Test
    void explicitNumberIsKeptAndDuplicateIsConflict() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        String no = unique("MY");
        Map<String, Object> b = body(property, tenant, agent, "2030-01-01", "2030-06-30");
        b.put("leaseNo", no);
        long id = create(URL, admin, b);
        send(get(URL + "/" + id), admin, null).andExpect(jsonPath("$.data.leaseNo").value(no));
        b.put("leaseNo", no.toLowerCase());
        send(post(URL), admin, b).andExpect(status().isConflict());
    }

    @Test
    void depositDefaultsToZero() throws Exception {
        Map<String, Object> b = body(newProperty(), newTenant(), newAgent(), "2030-01-01", "2030-06-30");
        b.remove("deposit");
        long id = create(URL, admin, b);
        send(get(URL + "/" + id), admin, null).andExpect(jsonPath("$.data.deposit").value(0));
    }

    @Test
    void invalidInputIs400Or422() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        // BR-4: end after start, rent > 0, deposit >= 0
        send(post(URL), admin, body(property, tenant, agent, "2030-05-01", "2030-05-01")).andExpect(status().isUnprocessableEntity());
        send(post(URL), admin, body(property, tenant, agent, "2030-05-02", "2030-05-01")).andExpect(status().isUnprocessableEntity());
        Map<String, Object> b = body(property, tenant, agent, "2030-01-01", "2030-06-30");
        b.put("monthlyRent", 0);
        send(post(URL), admin, b).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("monthlyRent"));
        b = body(property, tenant, agent, "2030-01-01", "2030-06-30");
        b.put("deposit", -1);
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = body(property, tenant, agent, "2030-01-01", "2030-06-30");
        b.remove("startDate");
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = body(property, tenant, agent, "not-a-date", "2030-06-30");
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        // unknown references and missing agent
        send(post(URL), admin, body(999999, tenant, agent, "2030-01-01", "2030-06-30")).andExpect(status().isUnprocessableEntity());
        send(post(URL), admin, body(property, 999999, agent, "2030-01-01", "2030-06-30")).andExpect(status().isUnprocessableEntity());
        send(post(URL), admin, body(property, tenant, 999999, "2030-01-01", "2030-06-30")).andExpect(status().isUnprocessableEntity());
        b = body(property, tenant, agent, "2030-01-01", "2030-06-30");
        b.remove("agentId");
        send(post(URL), admin, b).andExpect(status().isUnprocessableEntity());
    }

    // BR-5 -------------------------------------------------------------------------------------------

    @Test
    void statusMovesFollowTheLifeCycle() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long id = create(URL, admin, body(property, tenant, agent, "2031-01-01", "2031-12-31"));
        moveFails(id, admin, "EXPIRED", 422);
        moveFails(id, admin, "TERMINATED", 422);
        moveFails(id, admin, "DRAFT", 400);
        moveFails(id, admin, "BOGUS", 400);
        move(id, admin, "ACTIVE");
        send(get(URL + "/" + id), admin, null).andExpect(jsonPath("$.data.status").value("ACTIVE"));
        moveFails(id, admin, "ACTIVE", 422);
        moveFails(id, admin, "CANCELLED", 422);
        move(id, admin, "EXPIRED");
        for (String target : new String[] {"ACTIVE", "TERMINATED", "CANCELLED", "EXPIRED"}) {
            moveFails(id, admin, target, 422); // final state never changes
        }
    }

    @Test
    void draftCanBeCancelledAndActiveCanBeTerminated() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long draft = create(URL, admin, body(property, tenant, agent, "2032-01-01", "2032-12-31"));
        move(draft, admin, "CANCELLED");
        moveFails(draft, admin, "ACTIVE", 422);
        long active = create(URL, admin, body(property, tenant, agent, "2032-01-01", "2032-12-31"));
        move(active, admin, "ACTIVE");
        move(active, admin, "TERMINATED");
        moveFails(active, admin, "ACTIVE", 422);
    }

    // A-10 -------------------------------------------------------------------------------------------

    @Test
    void draftCanChangeEverything() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long id = create(URL, admin, body(property, tenant, agent, "2033-01-01", "2033-12-31"));
        long otherProperty = newProperty();
        Map<String, Object> b = body(otherProperty, newTenant(), newAgent(), "2033-02-01", "2033-11-30");
        b.put("monthlyRent", 999);
        send(put(URL + "/" + id), admin, b).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.propertyId").value(otherProperty))
                .andExpect(jsonPath("$.data.startDate").value("2033-02-01"))
                .andExpect(jsonPath("$.data.monthlyRent").value(999));
    }

    @Test
    void activeLeaseOnlyChangesEndDateRentAndDeposit() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long id = create(URL, admin, body(property, tenant, agent, "2034-01-01", "2034-12-31"));
        move(id, admin, "ACTIVE");
        Map<String, Object> ok = body(property, tenant, agent, "2034-01-01", "2035-03-31");
        ok.put("monthlyRent", 1500);
        ok.put("deposit", 3000);
        send(put(URL + "/" + id), admin, ok).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.endDate").value("2035-03-31"))
                .andExpect(jsonPath("$.data.monthlyRent").value(1500));
        send(put(URL + "/" + id), admin, body(property, tenant, agent, "2034-02-01", "2035-03-31")).andExpect(status().isUnprocessableEntity());
        send(put(URL + "/" + id), admin, body(newProperty(), tenant, agent, "2034-01-01", "2035-03-31")).andExpect(status().isUnprocessableEntity());
        send(put(URL + "/" + id), admin, body(property, newTenant(), agent, "2034-01-01", "2035-03-31")).andExpect(status().isUnprocessableEntity());
        send(put(URL + "/" + id), admin, body(property, tenant, newAgent(), "2034-01-01", "2035-03-31")).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void finalLeasesAreReadOnly() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        for (String finalState : new String[] {"EXPIRED", "TERMINATED", "CANCELLED"}) {
            long id = create(URL, admin, body(property, tenant, agent, "2035-01-01", "2035-12-31"));
            if (!finalState.equals("CANCELLED")) {
                move(id, admin, "ACTIVE");
            }
            move(id, admin, finalState);
            send(put(URL + "/" + id), admin, body(property, tenant, agent, "2035-01-01", "2035-12-31")).andExpect(status().isUnprocessableEntity());
        }
    }

    // BR-3 -------------------------------------------------------------------------------------------

    @Test
    void overlappingActiveLeasesAreRejectedAndAdjacentOnesAllowed() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long a = create(URL, admin, body(property, tenant, agent, "2036-01-01", "2036-06-30"));
        move(a, admin, "ACTIVE");
        // inclusive ends: sharing the last day overlaps
        long overlap = create(URL, admin, body(property, tenant, agent, "2036-06-30", "2036-12-31"));
        send(post(URL + "/" + overlap + "/status"), admin, Map.of("status", "ACTIVE")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("overlaps")));
        // inside the first lease
        long inside = create(URL, admin, body(property, tenant, agent, "2036-02-01", "2036-03-01"));
        moveFails(inside, admin, "ACTIVE", 409);
        // the day after the first ends is fine
        long next = create(URL, admin, body(property, tenant, agent, "2036-07-01", "2036-12-31"));
        move(next, admin, "ACTIVE");
        // extending an ACTIVE lease into the next one is rejected
        send(put(URL + "/" + a), admin, body(property, tenant, agent, "2036-01-01", "2036-07-15")).andExpect(status().isConflict());
        // a different property is independent
        long other = create(URL, admin, body(newProperty(), tenant, agent, "2036-01-01", "2036-06-30"));
        move(other, admin, "ACTIVE");
    }

    @Test
    void draftsMayOverlapAndFinishedLeasesFreeTheDates() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long d1 = create(URL, admin, body(property, tenant, agent, "2037-01-01", "2037-12-31"));
        long d2 = create(URL, admin, body(property, tenant, agent, "2037-03-01", "2037-09-30"));
        move(d1, admin, "ACTIVE");
        moveFails(d2, admin, "ACTIVE", 409);
        move(d1, admin, "TERMINATED");
        move(d2, admin, "ACTIVE");
    }

    // BR-9 / BR-8 ------------------------------------------------------------------------------------

    @Test
    void propertyIsLeasedOnlyWhileAnActiveLeaseCoversToday() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        LocalDate today = LocalDate.now();
        long future = create(URL, admin, body(property, tenant, agent, today.plusDays(10).toString(), today.plusDays(40).toString()));
        move(future, admin, "ACTIVE");
        send(get("/api/v1/properties/" + property), admin, null).andExpect(jsonPath("$.data.effectiveStatus").value("AVAILABLE"));
        long current = create(URL, admin, body(property, tenant, agent, today.minusDays(5).toString(), today.plusDays(5).toString()));
        move(current, admin, "ACTIVE");
        send(get("/api/v1/properties/" + property), admin, null)
                .andExpect(jsonPath("$.data.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.data.effectiveStatus").value("LEASED"));
        send(get("/api/v1/properties?q=" + "&size=100"), admin, null).andExpect(status().isOk());
        move(current, admin, "TERMINATED");
        send(get("/api/v1/properties/" + property), admin, null).andExpect(jsonPath("$.data.effectiveStatus").value("AVAILABLE"));
    }

    @Test
    void leasedPropertyShowsLeasedInListsAndLastDayCounts() throws Exception {
        long property = newProperty();
        LocalDate today = LocalDate.now();
        long id = create(URL, admin, body(property, newTenant(), newAgent(), today.minusDays(30).toString(), today.toString()));
        move(id, admin, "ACTIVE");
        send(get("/api/v1/properties?size=100&sort=id,desc"), admin, null)
                .andExpect(jsonPath("$.data.content[?(@.id==" + property + ")].effectiveStatus").value("LEASED"));
    }

    @Test
    void referencedRecordsCannotBeDeleted() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long id = create(URL, admin, body(property, tenant, agent, "2038-01-01", "2038-12-31"));
        send(delete("/api/v1/properties/" + property), admin, null).andExpect(status().isConflict());
        send(delete("/api/v1/tenants/" + tenant), admin, null).andExpect(status().isConflict());
        send(delete("/api/v1/agents/" + agent), admin, null).andExpect(status().isConflict());
        send(delete(URL + "/" + id), admin, null).andExpect(status().isOk());
        send(delete("/api/v1/properties/" + property), admin, null).andExpect(status().isOk());
        send(delete("/api/v1/tenants/" + tenant), admin, null).andExpect(status().isOk());
        send(delete("/api/v1/agents/" + agent), admin, null).andExpect(status().isOk());
    }

    // permissions and agent scope ------------------------------------------------------------------

    @Test
    void viewerReadsButCannotWrite() throws Exception {
        long id = create(URL, admin, body(newProperty(), newTenant(), newAgent(), "2039-01-01", "2039-12-31"));
        String viewer = bearerFor("VIEWER");
        send(get(URL + "/" + id), viewer, null).andExpect(status().isOk());
        send(get(URL), viewer, null).andExpect(status().isOk());
        send(post(URL), viewer, body(1, 1, 1, "2039-01-01", "2039-12-31")).andExpect(status().isForbidden());
        send(put(URL + "/" + id), viewer, body(1, 1, 1, "2039-01-01", "2039-12-31")).andExpect(status().isForbidden());
        send(post(URL + "/" + id + "/status"), viewer, Map.of("status", "ACTIVE")).andExpect(status().isForbidden());
        send(delete(URL + "/" + id), viewer, null).andExpect(status().isForbidden());
    }

    @Test
    void anonymousIs401AndMissingIs404() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
        mvc.perform(post(URL + "/1/status")).andExpect(status().isUnauthorized());
        send(get(URL + "/999999"), admin, null).andExpect(status().isNotFound());
        send(delete(URL + "/999999"), admin, null).andExpect(status().isNotFound());
        send(post(URL + "/999999/status"), admin, Map.of("status", "ACTIVE")).andExpect(status().isNotFound());
    }

    @Test
    void agentUserGetsOwnAgentForcedAndSeesOnlyOwnLeases() throws Exception {
        long myAgent = newAgent();
        long otherAgent = newAgent();
        String me = bearerForAgent(myAgent);
        long property = newProperty();
        long tenant = newTenant();
        // the agent id in the body is ignored: A-13
        long mine = create(URL, me, body(property, tenant, otherAgent, "2040-01-01", "2040-12-31"));
        send(get(URL + "/" + mine), me, null).andExpect(status().isOk()).andExpect(jsonPath("$.data.agentId").value(myAgent));
        long theirs = create(URL, admin, body(newProperty(), tenant, otherAgent, "2040-01-01", "2040-12-31"));
        // other agent's lease: 404 on read, update, status change, and absent from the list
        send(get(URL + "/" + theirs), me, null).andExpect(status().isNotFound());
        send(put(URL + "/" + theirs), me, body(property, tenant, otherAgent, "2040-01-01", "2040-12-31")).andExpect(status().isNotFound());
        send(post(URL + "/" + theirs + "/status"), me, Map.of("status", "ACTIVE")).andExpect(status().isNotFound());
        send(get(URL + "?size=100"), me, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[?(@.id==" + mine + ")]").exists())
                .andExpect(jsonPath("$.data.content[?(@.id==" + theirs + ")]").doesNotExist());
        // a manager asking for another agent's filter still sees it; an agent cannot widen the scope with agentId
        send(get(URL + "?agentId=" + otherAgent + "&size=100"), me, null)
                .andExpect(jsonPath("$.data.content[?(@.id==" + theirs + ")]").doesNotExist());
        send(get(URL + "?agentId=" + otherAgent + "&size=100"), bearerFor("MANAGER"), null)
                .andExpect(jsonPath("$.data.content[?(@.id==" + theirs + ")]").exists());
        // own lease: may update and move it, but has no DELETE permission
        send(put(URL + "/" + mine), me, body(property, tenant, otherAgent, "2040-01-01", "2040-11-30")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.agentId").value(myAgent));
        move(mine, me, "ACTIVE");
        send(delete(URL + "/" + mine), me, null).andExpect(status().isForbidden());
    }

    @Test
    void agentUserWithoutLinkedAgentSeesNothingAndCannotCreate() throws Exception {
        long id = create(URL, admin, body(newProperty(), newTenant(), newAgent(), "2041-01-01", "2041-12-31"));
        String unlinked = bearerFor("AGENT");
        send(get(URL + "?size=100"), unlinked, null).andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(0));
        send(get(URL + "/" + id), unlinked, null).andExpect(status().isNotFound());
        send(post(URL), unlinked, body(newProperty(), newTenant(), newAgent(), "2041-01-01", "2041-12-31")).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void searchFiltersPagingAndSortWhitelist() throws Exception {
        long property = newProperty();
        long tenant = newTenant();
        long agent = newAgent();
        long l1 = create(URL, admin, body(property, tenant, agent, "2042-01-01", "2042-03-31"));
        long l2 = create(URL, admin, body(property, tenant, agent, "2042-04-01", "2042-06-30"));
        move(l2, admin, "ACTIVE");
        send(get(URL + "?propertyId=" + property), admin, null).andExpect(jsonPath("$.data.totalElements").value(2));
        send(get(URL + "?propertyId=" + property + "&status=ACTIVE"), admin, null)
                .andExpect(jsonPath("$.data.totalElements").value(1)).andExpect(jsonPath("$.data.content[0].id").value(l2));
        send(get(URL + "?tenantId=" + tenant + "&size=1&sort=startDate,asc"), admin, null)
                .andExpect(jsonPath("$.data.totalPages").value(2)).andExpect(jsonPath("$.data.content[0].id").value(l1));
        send(get(URL + "?agentId=" + agent), admin, null).andExpect(jsonPath("$.data.totalElements").value(2));
        send(get(URL + "?q=" + "L-0"), admin, null).andExpect(status().isOk());
        send(get(URL + "?sort=passwordHash,desc"), admin, null).andExpect(status().isOk());
        send(get(URL + "?size=5000"), admin, null).andExpect(jsonPath("$.data.size").value(100));
    }
}
