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

class PaymentControllerTest extends AbstractApiTest {

    private static final String URL = "/api/v1/payments";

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
        send(post(LEASES + "/" + id + "/status"), token, Map.of("status", status)).andExpect(status().isOk());
    }

    private void moveFails(long id, String token, String target, int code) throws Exception {
        send(post(LEASES + "/" + id + "/status"), token, Map.of("status", target)).andExpect(status().is(code));
    }

    private static final String LEASES = "/api/v1/leases";

    /** A lease for a new property/tenant, moved to ACTIVE unless status is DRAFT. */
    private long newLease(String token, long agent, String status) throws Exception {
        long id = create(LEASES, token, body(newProperty(), newTenant(), agent, "2030-01-01", "2030-12-31"));
        if (!status.equals("DRAFT")) {
            move(id, token, "ACTIVE");
            if (!status.equals("ACTIVE")) {
                move(id, token, status);
            }
        }
        return id;
    }

    private Map<String, Object> pay(long leaseId) {
        Map<String, Object> m = new HashMap<>();
        m.put("leaseId", leaseId);
        m.put("paymentDate", "2030-02-05");
        m.put("periodMonth", "2030-02-01");
        m.put("amount", 1200.50);
        m.put("method", "CASH");
        m.put("note", "February rent");
        return m;
    }

    @Test
    void managerCreatesPaymentWithGeneratedNumberAndLeaseTotalsUpdate() throws Exception {
        String token = bearerFor("MANAGER");
        long lease = newLease(admin, newAgent(), "ACTIVE");
        long id = create(URL, token, pay(lease));
        send(get(URL + "/" + id), token, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentNo").value(org.hamcrest.Matchers.matchesPattern("P-\\d{6}")))
                .andExpect(jsonPath("$.data.leaseId").value(lease))
                .andExpect(jsonPath("$.data.leaseNo").isNotEmpty())
                .andExpect(jsonPath("$.data.tenantName").isNotEmpty())
                .andExpect(jsonPath("$.data.amount").value(1200.50))
                .andExpect(jsonPath("$.data.method").value("CASH"))
                .andExpect(jsonPath("$.data.periodMonth").value("2030-02-01"));
        // same month paid twice is allowed (A-12); lease paidTotal sums both
        Map<String, Object> second = pay(lease);
        second.put("amount", 300);
        create(URL, token, second);
        send(get(LEASES + "/" + lease), token, null).andExpect(jsonPath("$.data.paidTotal").value(1500.50));
        send(get(LEASES + "?size=100"), token, null)
                .andExpect(jsonPath("$.data.content[?(@.id==" + lease + ")].paidTotal").value(1500.50));
    }

    @Test
    void periodMonthIsNormalisedToFirstDayAndNumbersAreUnique() throws Exception {
        long lease = newLease(admin, newAgent(), "ACTIVE");
        Map<String, Object> b = pay(lease);
        b.put("periodMonth", "2030-03-17");
        String no = unique("PAY");
        b.put("paymentNo", no);
        long id = create(URL, admin, b);
        send(get(URL + "/" + id), admin, null).andExpect(jsonPath("$.data.periodMonth").value("2030-03-01"))
                .andExpect(jsonPath("$.data.paymentNo").value(no));
        b.put("paymentNo", no.toLowerCase());
        send(post(URL), admin, b).andExpect(status().isConflict());
    }

    // BR-6 -------------------------------------------------------------------------------------------

    @Test
    void onlyAnActiveLeaseAcceptsPayments() throws Exception {
        long agent = newAgent();
        for (String st : new String[] {"DRAFT", "EXPIRED", "TERMINATED", "CANCELLED"}) {
            long lease = st.equals("CANCELLED") ? newLease(admin, agent, "DRAFT") : newLease(admin, agent, st);
            if (st.equals("CANCELLED")) {
                move(lease, admin, "CANCELLED");
            }
            send(post(URL), admin, pay(lease)).andExpect(status().isUnprocessableEntity());
        }
        send(post(URL), admin, pay(999999)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void invalidFieldsAreRejected() throws Exception {
        long lease = newLease(admin, newAgent(), "ACTIVE");
        Map<String, Object> b = pay(lease);
        b.put("amount", 0);
        send(post(URL), admin, b).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("amount"));
        b.put("amount", -5);
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = pay(lease);
        b.put("amount", 10.123);
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = pay(lease);
        b.put("method", "BITCOIN");
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = pay(lease);
        b.remove("method");
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = pay(lease);
        b.remove("paymentDate");
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = pay(lease);
        b.remove("periodMonth");
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = pay(lease);
        b.remove("leaseId");
        send(post(URL), admin, b).andExpect(status().isBadRequest());
        b = pay(lease);
        b.put("note", "x".repeat(256));
        send(post(URL), admin, b).andExpect(status().isBadRequest());
    }

    @Test
    void updateChangesFieldsOnlyWhileLeaseIsActiveAndNeverMovesLease() throws Exception {
        long agent = newAgent();
        long lease = newLease(admin, agent, "ACTIVE");
        long id = create(URL, admin, pay(lease));
        Map<String, Object> b = pay(lease);
        b.put("amount", 999);
        b.put("method", "CARD");
        b.put("note", "");
        send(put(URL + "/" + id), admin, b).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value(999))
                .andExpect(jsonPath("$.data.method").value("CARD"))
                .andExpect(jsonPath("$.data.note").doesNotExist());
        // A-11: cannot move to another lease
        long other = newLease(admin, agent, "ACTIVE");
        send(put(URL + "/" + id), admin, pay(other)).andExpect(status().isUnprocessableEntity());
        // lease ends: payment stays readable but is frozen
        move(lease, admin, "EXPIRED");
        send(get(URL + "/" + id), admin, null).andExpect(status().isOk());
        send(put(URL + "/" + id), admin, pay(lease)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void leaseWithPaymentsCannotBeDeletedButPaymentCanBe() throws Exception {
        long lease = newLease(admin, newAgent(), "ACTIVE");
        long id = create(URL, admin, pay(lease));
        send(delete(LEASES + "/" + lease), admin, null).andExpect(status().isConflict());
        send(delete(URL + "/" + id), admin, null).andExpect(status().isOk());
        send(get(URL + "/" + id), admin, null).andExpect(status().isNotFound());
        send(get(LEASES + "/" + lease), admin, null).andExpect(jsonPath("$.data.paidTotal").value(0));
    }

    // permissions and agent scope ------------------------------------------------------------------

    @Test
    void viewerReadsButCannotWrite() throws Exception {
        long lease = newLease(admin, newAgent(), "ACTIVE");
        long id = create(URL, admin, pay(lease));
        String viewer = bearerFor("VIEWER");
        send(get(URL + "/" + id), viewer, null).andExpect(status().isOk());
        send(get(URL), viewer, null).andExpect(status().isOk());
        send(post(URL), viewer, pay(lease)).andExpect(status().isForbidden());
        send(put(URL + "/" + id), viewer, pay(lease)).andExpect(status().isForbidden());
        send(delete(URL + "/" + id), viewer, null).andExpect(status().isForbidden());
    }

    @Test
    void anonymousIs401AndMissingIs404() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
        mvc.perform(post(URL)).andExpect(status().isUnauthorized());
        send(get(URL + "/999999"), admin, null).andExpect(status().isNotFound());
        send(delete(URL + "/999999"), admin, null).andExpect(status().isNotFound());
        send(put(URL + "/999999"), admin, pay(1)).andExpect(status().isNotFound());
    }

    @Test
    void agentUserSeesAndPaysOnlyOwnLeases() throws Exception {
        long myAgent = newAgent();
        long otherAgent = newAgent();
        String me = bearerForAgent(myAgent);
        long myLease = newLease(admin, myAgent, "ACTIVE");
        long theirLease = newLease(admin, otherAgent, "ACTIVE");
        long mine = create(URL, me, pay(myLease));
        long theirs = create(URL, admin, pay(theirLease));
        // paying another agent's lease looks like a missing lease
        send(post(URL), me, pay(theirLease)).andExpect(status().isUnprocessableEntity());
        send(get(URL + "/" + mine), me, null).andExpect(status().isOk());
        send(get(URL + "/" + theirs), me, null).andExpect(status().isNotFound());
        send(put(URL + "/" + theirs), me, pay(theirLease)).andExpect(status().isNotFound());
        send(delete(URL + "/" + theirs), me, null).andExpect(status().isForbidden());
        send(get(URL + "?size=100"), me, null)
                .andExpect(jsonPath("$.data.content[?(@.id==" + mine + ")]").exists())
                .andExpect(jsonPath("$.data.content[?(@.id==" + theirs + ")]").doesNotExist());
        send(get(URL + "?leaseId=" + theirLease), me, null).andExpect(jsonPath("$.data.totalElements").value(0));
        send(get(URL + "?leaseId=" + theirLease), bearerFor("MANAGER"), null).andExpect(jsonPath("$.data.totalElements").value(1));
        send(put(URL + "/" + mine), me, pay(myLease)).andExpect(status().isOk());
        send(delete(URL + "/" + mine), me, null).andExpect(status().isForbidden());
    }

    @Test
    void agentUserWithoutLinkedAgentSeesNothingAndCannotPay() throws Exception {
        long lease = newLease(admin, newAgent(), "ACTIVE");
        long id = create(URL, admin, pay(lease));
        String unlinked = bearerFor("AGENT");
        send(get(URL + "?size=100"), unlinked, null).andExpect(jsonPath("$.data.totalElements").value(0));
        send(get(URL + "/" + id), unlinked, null).andExpect(status().isNotFound());
        send(post(URL), unlinked, pay(lease)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void searchFiltersPagingAndSortWhitelist() throws Exception {
        long lease = newLease(admin, newAgent(), "ACTIVE");
        Map<String, Object> a = pay(lease);
        a.put("paymentDate", "2030-02-05");
        long p1 = create(URL, admin, a);
        Map<String, Object> b = pay(lease);
        b.put("paymentDate", "2030-03-05");
        b.put("method", "CARD");
        long p2 = create(URL, admin, b);
        send(get(URL + "?leaseId=" + lease), admin, null).andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.content[0].id").value(p2)); // newest payment date first
        send(get(URL + "?leaseId=" + lease + "&method=card"), admin, null)
                .andExpect(jsonPath("$.data.totalElements").value(1)).andExpect(jsonPath("$.data.content[0].id").value(p2));
        send(get(URL + "?leaseId=" + lease + "&size=1&sort=paymentDate,asc"), admin, null)
                .andExpect(jsonPath("$.data.totalPages").value(2)).andExpect(jsonPath("$.data.content[0].id").value(p1));
        send(get(URL + "?q=L-0"), admin, null).andExpect(status().isOk());
        send(get(URL + "?sort=lease.agent,desc"), admin, null).andExpect(status().isOk());
        send(get(URL + "?size=5000"), admin, null).andExpect(jsonPath("$.data.size").value(100));
    }
}
