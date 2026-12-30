package com.endy.leasing;

import com.endy.leasing.model.entity.AppUser;
import com.endy.leasing.model.entity.Role;
import com.endy.leasing.repository.AppUserRepository;
import com.endy.leasing.repository.RoleRepository;
import com.endy.leasing.security.JwtService;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

/** Base for API tests: MockMvc over the real stack and database, plus helpers that create users with a role and a token. */
@AutoConfigureMockMvc
public abstract class AbstractApiTest extends AbstractIntegrationTest {

    public static final String PASSWORD = "Test#Pass1234";
    private static final AtomicInteger SEQ = new AtomicInteger();

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;
    @Autowired protected AppUserRepository users;
    @Autowired protected RoleRepository roles;
    @Autowired protected PasswordEncoder passwordEncoder;
    @Autowired protected JwtService jwtService;

    protected AppUser createUser(String role, boolean enabled) {
        Role r = roles.findByName(role).orElseThrow();
        AppUser u = new AppUser();
        u.setEmail(role.toLowerCase() + "-" + SEQ.incrementAndGet() + "-" + System.nanoTime() + "@test.local");
        u.setPasswordHash(passwordEncoder.encode(PASSWORD));
        u.setFullName("Test " + role);
        u.setEnabled(enabled);
        u.setRoles(Set.of(r));
        return users.save(u);
    }

    protected AppUser createUser(String role) {
        return createUser(role, true);
    }

    protected String bearer(AppUser user) {
        return "Bearer " + jwtService.issue(user.getId(), user.getEmail());
    }

    /** An AGENT user linked to the given agent row (record scope). */
    protected String bearerForAgent(long agentId) {
        AppUser u = createUser("AGENT");
        u.setAgentId(agentId);
        return bearer(users.save(u));
    }

    protected String bearerFor(String role) {
        return bearer(createUser(role));
    }
}
