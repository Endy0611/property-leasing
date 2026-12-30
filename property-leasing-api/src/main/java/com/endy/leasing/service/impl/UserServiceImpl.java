package com.endy.leasing.service.impl;

import com.endy.leasing.exception.BusinessRuleException;
import com.endy.leasing.exception.ConflictException;
import com.endy.leasing.exception.NotFoundException;
import com.endy.leasing.model.dto.request.UserRequest;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.UserResponse;
import com.endy.leasing.model.entity.Agent;
import com.endy.leasing.model.entity.AppUser;
import com.endy.leasing.model.entity.Role;
import com.endy.leasing.repository.AgentRepository;
import com.endy.leasing.repository.AppUserRepository;
import com.endy.leasing.repository.RoleRepository;
import com.endy.leasing.service.UserService;
import com.endy.leasing.utils.SecurityUtils;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String RESOURCE = "User";
    private static final String ADMIN = "ADMIN";
    private static final String AGENT = "AGENT";
    /** At least 8 characters with a letter and a digit (BCrypt reads at most 72 bytes). */
    private static final Pattern STRONG = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,72}$");

    private final AppUserRepository repository;
    private final RoleRepository roleRepository;
    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(String q, Boolean enabled, Long roleId, Pageable pageable) {
        String term = q == null || q.isBlank() ? null : q.trim();
        int filter = enabled == null ? 0 : enabled ? 1 : 2;
        return PageResponse.from(repository.search(term, filter, roleId == null ? 0L : roleId, pageable), this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public UserResponse create(UserRequest r) {
        String email = r.email().trim();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A user with email '" + email + "' already exists");
        }
        if (r.password() == null || r.password().isBlank()) {
            throw new BusinessRuleException("Password is required for a new user");
        }
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(checkPassword(r.password())));
        apply(u, r);
        return save(u);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserRequest r) {
        AppUser u = find(id);
        String email = r.email().trim();
        if (!email.equalsIgnoreCase(u.getEmail()) && repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("A user with email '" + email + "' already exists");
        }
        u.setEmail(email);
        if (r.password() != null && !r.password().isBlank()) {
            u.setPasswordHash(passwordEncoder.encode(checkPassword(r.password())));
        }
        boolean wasAdmin = isAdmin(u) && u.isEnabled();
        apply(u, r);
        if (wasAdmin && !(isAdmin(u) && u.isEnabled())) {
            guardLastAdmin(u);
        }
        return save(u);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        AppUser u = find(id);
        if (u.getId().equals(SecurityUtils.currentUser().id())) {
            throw new BusinessRuleException("You cannot delete your own account");
        }
        if (isAdmin(u) && u.isEnabled()) {
            guardLastAdmin(u);
        }
        repository.delete(u);
    }

    private void apply(AppUser u, UserRequest r) {
        u.setFullName(r.fullName().trim());
        u.setEnabled(r.enabled() == null || r.enabled());
        Set<Role> roles = new HashSet<>();
        for (Long roleId : r.roleIds()) {
            roles.add(roleRepository.findById(roleId).orElseThrow(() -> new BusinessRuleException("Role " + roleId + " does not exist")));
        }
        u.setRoles(roles);
        boolean agentRole = roles.stream().anyMatch(x -> AGENT.equals(x.getName()));
        if (agentRole && r.agentId() == null) {
            throw new BusinessRuleException("A user with role AGENT must be linked to an agent");
        }
        if (!agentRole && r.agentId() != null) {
            throw new BusinessRuleException("Only users with role AGENT can be linked to an agent");
        }
        if (r.agentId() != null) {
            if (!agentRepository.existsById(r.agentId())) {
                throw new BusinessRuleException("Agent " + r.agentId() + " does not exist");
            }
            boolean taken = u.getId() == null ? repository.existsByAgentId(r.agentId()) : repository.existsByAgentIdAndIdNot(r.agentId(), u.getId());
            if (taken) {
                throw new ConflictException("Agent " + r.agentId() + " is already linked to another user");
            }
        }
        u.setAgentId(r.agentId());
        // Own account: an administrator cannot lock themselves out.
        if (u.getId() != null && u.getId().equals(SecurityUtils.currentUser().id()) && (!u.isEnabled() || !isAdmin(u)) && SecurityUtils.currentUser().roles().contains(ADMIN)) {
            throw new BusinessRuleException("You cannot disable your own account or remove your own ADMIN role");
        }
    }

    private UserResponse save(AppUser u) {
        try {
            return toResponse(repository.saveAndFlush(u));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Email or agent link is already used by another user");
        }
    }

    private void guardLastAdmin(AppUser u) {
        if (repository.countEnabledAdmins() <= 1) {
            throw new BusinessRuleException("At least one enabled ADMIN user must remain");
        }
    }

    private static boolean isAdmin(AppUser u) {
        return u.getRoles().stream().anyMatch(r -> ADMIN.equals(r.getName()));
    }

    private static String checkPassword(String password) {
        if (!STRONG.matcher(password).matches()) {
            throw new BusinessRuleException("Password must be 8-72 characters with at least one letter and one digit");
        }
        return password;
    }

    private AppUser find(Long id) {
        return repository.findDetailedById(id).orElseThrow(() -> NotFoundException.of(RESOURCE, id));
    }

    private UserResponse toResponse(AppUser u) {
        String agentName = u.getAgentId() == null ? null : agentRepository.findById(u.getAgentId()).map(Agent::getFullName).orElse(null);
        List<Role> sorted = u.getRoles().stream().sorted(Comparator.comparing(Role::getName)).toList();
        return new UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.isEnabled(), u.getAgentId(), agentName,
                sorted.stream().map(Role::getId).toList(), sorted.stream().map(Role::getName).toList(), u.getCreatedAt(), u.getUpdatedAt());
    }
}
