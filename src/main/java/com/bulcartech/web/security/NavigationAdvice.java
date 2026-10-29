package com.bulcartech.web.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.Set;

@ControllerAdvice(annotations = Controller.class)
public class NavigationAdvice {
    private final AccessPolicy policy;
    public NavigationAdvice(AccessPolicy policy) { this.policy = policy; }

    public record Navigation(Set<Permission> permissions, String homeUrl, String roleLabel, String username) {
        public boolean can(String name) { return permissions.contains(Permission.valueOf(name)); }
    }

    @ModelAttribute("access")
    public Navigation access(Authentication authentication) {
        return new Navigation(policy.permissions(authentication), policy.home(authentication), policy.label(authentication),
                authentication == null ? "" : authentication.getName());
    }
}
