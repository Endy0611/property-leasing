package com.endy.leasing.security;

import com.endy.leasing.model.entity.AppUser;
import com.endy.leasing.repository.AppUserRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Turns a verified JWT into an Authentication. The user is loaded on every request, so a disabled user
 * or a changed role takes effect at once, without waiting for the token to expire.
 */
@Component
public class JwtAuthenticationConverter implements Converter<Jwt, UsernamePasswordAuthenticationToken> {

    private final AppUserRepository users;

    public JwtAuthenticationConverter(AppUserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UsernamePasswordAuthenticationToken convert(Jwt jwt) {
        long id;
        try {
            id = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException ex) {
            throw new BadCredentialsException("Invalid token");
        }
        AppUser user = users.findDetailedById(id).filter(AppUser::isEnabled)
                .orElseThrow(() -> new BadCredentialsException("User not found or disabled"));
        AuthUser principal = toAuthUser(user);
        List<GrantedAuthority> authorities = new java.util.ArrayList<>();
        principal.roles().forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));
        principal.permissions().forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
        return UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities);
    }

    public static AuthUser toAuthUser(AppUser user) {
        Set<String> roles = user.getRoles().stream().map(r -> r.getName()).collect(Collectors.toCollection(java.util.TreeSet::new));
        Set<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(p -> p.getCode())
                .collect(Collectors.toCollection(java.util.TreeSet::new));
        return new AuthUser(user.getId(), user.getEmail(), user.getFullName(), user.getAgentId(), roles, permissions);
    }
}
