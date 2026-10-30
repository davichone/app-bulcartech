package com.bulcartech.web.controllers;

import com.bulcartech.web.security.AuthenticatedUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentRoleModelAdvice {

    @ModelAttribute("currentRole")
    public String currentRole(@AuthenticationPrincipal AuthenticatedUser user) {
        return user == null ? "" : user.getRole();
    }
}
