package com.bulcartech.web.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component("viewAccessPolicy")
public class ViewAccessPolicy {

    private static final Set<String> ADMIN_AUTHORITIES = Set.of("ROLE_ADMIN", "ROLE_ADMINISTRADOR");
    private static final Map<String, Set<String>> VIEW_ROLES = Map.of(
            "PRODUCTION", Set.of("ROLE_PRODUCCION"),
            "EXTRACTION", Set.of("ROLE_EXTRACCION"),
            "ADMIN", Set.of()
    );

    public boolean canAccess(Authentication authentication, String view) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return false;
        }

        Set<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        if (authorities.stream().anyMatch(ADMIN_AUTHORITIES::contains)) {
            return true;
        }

        Set<String> allowedRoles = VIEW_ROLES.get(view);
        return allowedRoles != null && authorities.stream().anyMatch(allowedRoles::contains);
    }

    public boolean canAccessCurrentUser(String view) {
        return canAccess(SecurityContextHolder.getContext().getAuthentication(), view);
    }

    public boolean currentUserCanAccess(String view) {
        return canAccessCurrentUser(view);
    }
}
